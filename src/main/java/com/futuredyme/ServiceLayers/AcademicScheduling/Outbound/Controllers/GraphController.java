package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Controllers;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Party.*;
import com.futuredyme.Data.Generic.Scheduling.Work.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.PartyDto;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile("update-academic")
public class GraphController {

    private final OrganizationRepository organizationRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    public GraphController(OrganizationRepository organizationRepository, WorkTaskTypeRepository workTaskTypeRepository) {
        this.organizationRepository = organizationRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @GetMapping(value = "/organizations")
    @Transactional
    public ResponseEntity<GraphDto<ClosureNodeDto<Party>>> getOrganizations() {
        Organization organization = organizationRepository.findByName("All Classes").orElseThrow(NoSuchElementException::new);
        Function<Party, ClosureNodeDto<Party>> dtoMapper = PartyDto::extract;
        return ResponseEntity.ok(getGraphDto(organization, dtoMapper));
    }

    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<ClosureNodeDto<WorkTaskType>>> getWorkTaskTypes() {
        Optional<WorkTaskType> byId = workTaskTypeRepository.findById(17L);
        if (byId.isEmpty()) return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        Function<WorkTaskType, ClosureNodeDto<WorkTaskType>> dtoMapper = WorkTaskTypeDto::new;
        GraphDto<ClosureNodeDto<WorkTaskType>> graphDto = getGraphDto(byId.get(), dtoMapper);
        return ResponseEntity.ok(graphDto);
    }

    private <N extends ClosureNode<N, C>, C extends Closure<N, C>> GraphDto<ClosureNodeDto<N>> getGraphDto(ClosureNode<N, C> rootNode, Function<N,ClosureNodeDto<N>> dtoMapper) {
        Set<N> allNodes = rootNode.getAllNodes();
        Set<C> allClosures = allNodes.stream().map(ClosureNode::getAllClosures).flatMap(List::stream).collect(Collectors.toSet());
        List<ClosureDto> closureDtoList = allClosures.stream().map(ClosureDto::extractWithLongId).toList();
        List<ClosureNodeDto<N>> closureNodeDtoList = allNodes.stream().map(dtoMapper).toList();
        Map<Long, Integer> depthFromRootMap = new HashMap<>();
        allClosures.forEach(closure -> {
                    Integer depth = closure.getDepth();
            N child = closure.getChild();
            depthFromRootMap.compute(child.getId(), (k, v) -> v == null || depth > v ? depth : v );
                }
        );
        Function<ClosureNodeDto<N>, DataNode<ClosureNodeDto<N>>> nodeMappingFunction = DataNode.getNodeMappingFunction(depthFromRootMap);
        List<DataNode<ClosureNodeDto<N>>> dataNodeList = closureNodeDtoList.stream().map(nodeMappingFunction).sorted(Comparator.comparingInt(DataNode::distanceFromRoot)).toList();
        return new GraphDto<>(dataNodeList, closureDtoList);
    }
}
