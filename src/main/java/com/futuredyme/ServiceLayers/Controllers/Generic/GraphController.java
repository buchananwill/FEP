package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.Data.Generic.Party.*;
import com.futuredyme.ServiceLayers.Dto.Generic.OrganizationDto;
import com.futuredyme.ServiceLayers.Dto.Interfaces.NodeDtoWrapper;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskTypeRepository;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.Services.Generic.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Generic.GraphService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api/graphs")
@Profile("update-academic")
public class GraphController {



    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final GraphService graphService;

    public GraphController(WorkTaskTypeRepository workTaskTypeRepository, GraphService graphService) {

        this.workTaskTypeRepository = workTaskTypeRepository;
        this.graphService = graphService;
    }

    @GetMapping(value = "/organizations")
    public ResponseEntity<GraphDto<OrganizationDto>> getOrganizations() {
        GraphDto<OrganizationDto> graphDto = graphService.getGraphDto();
        return ResponseEntity.ok(graphDto);
    }
    @PutMapping(value = "/organizations")

    public ResponseEntity<GraphDto<OrganizationDto>> putOrganizations(@RequestBody GraphDto<OrganizationDto> organizationGraphDto) {
        GraphDto<OrganizationDto> graphDto = graphService.putGraphDto(organizationGraphDto);
        return ResponseEntity.ok(graphDto);
    }

    @DeleteMapping(value = "/organizations")
    public ResponseEntity<String> deleteOrganizations(@RequestBody List<Long> nodeIds) {
        try {
            graphService.deleteNodes(nodeIds);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok("Success");
    }
    @DeleteMapping(value = "/organizations/relationships")
    public ResponseEntity<String> deleteLinkOrganizations(@RequestBody List<Long> linkIds) {
        try {
            graphService.deleteLinks(linkIds);
        } catch (Exception e) {
            System.out.println(e);
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok("Success");
    }



    @GetMapping(value = "/workTaskTypes")
    @Transactional
    public ResponseEntity<GraphDto<WorkTaskTypeDto>> getWorkTaskTypes() {
        Optional<WorkTaskType> byId = workTaskTypeRepository.findById(17L);
        if (byId.isEmpty()) return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        Function<WorkTaskType, WorkTaskTypeDto> dtoMapper = WorkTaskTypeDto::new;
        GraphDtoBuilder<WorkTaskType, WorkTaskTypeClosure, WorkTaskTypeDto> workTaskTypeGraphDtoBuilder = new GraphDtoBuilder<>();
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphDtoBuilder.getGraphDto(byId.get(), dtoMapper);
        return ResponseEntity.ok(graphDto);
    }


}
