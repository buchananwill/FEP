package com.futuredyme.ServiceLayers.Services.Processing;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphDtoSaver<N extends ClosureNode<N, C> & SelfSerializing<N, W>, C extends Closure<N, C>, W extends DtoWrapper<N, W>> {

        private final JpaRepository<C, Long> closureRepository;

        private final JpaRepository<N, Long> nodeRepository;

        private final Function<List<W>, Map<Long, N>> unPersistedDtoListToNewEntityList;

        private final Function<List<W>, List<N>> updateDtoListToExistingEntityList;

    public GraphDtoSaver(JpaRepository<C, Long> closureRepository, JpaRepository<N, Long> nodeRepository, Function<List<W>, Map<Long, N>> unPersistedDtoListToNewEntityList, Function<List<W>, List<N>> updateDtoListToExistingEntityList) {
        this.closureRepository = closureRepository;
        this.nodeRepository = nodeRepository;
        this.unPersistedDtoListToNewEntityList = unPersistedDtoListToNewEntityList;
        this.updateDtoListToExistingEntityList = updateDtoListToExistingEntityList;
    }

    public GraphDto<W> putGraphDto(GraphDto<W> graphDto) {
        Map<Boolean, List<W>> partitionByIsNotTransient = graphDto.nodes().stream().map(DataNode::data).collect(Collectors.partitioningBy(dto -> dto.getId() < GraphFunctions.TRANSIENT_NODE_OFFSET));
        List<ClosureDto> closureDtos = graphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();

        List<W> organizationDtos = partitionByIsNotTransient.get(true);
        List<Long> organizationIds = GraphFunctions.getIds(organizationDtos);

        List<N> alreadyExistingNodes = nodeRepository.findAllById(organizationIds);
        List<C> relationships = alreadyExistingNodes.stream().map(N::detachFromParents).flatMap(List::stream).toList();
        closureRepository.deleteAll(relationships);
        List<W> unPersistedNodes = partitionByIsNotTransient.get(false);
        Map<Long, N> newNodes = unPersistedDtoListToNewEntityList.apply(unPersistedNodes);

        List<N> updatedNodes = updateDtoListToExistingEntityList.apply(organizationDtos);
        nodeRepository.saveAll(newNodes.values());
        List<N> allNodes = new ArrayList<>(updatedNodes);
        allNodes.addAll(newNodes.values());

        Map<Long, N> idToOrganizationMap = GraphFunctions.mapIdsToEntities(allNodes);
        for (ClosureDto closureDto : closureDtos) {
            Long source = closureDto.getSource();
            Long target = closureDto.getTarget();
            N sourceNonNull = GraphFunctions.getEntityNonNull(idToOrganizationMap, source, newNodes);
            N targetNonNull = GraphFunctions.getEntityNonNull(idToOrganizationMap, target, newNodes);
            sourceNonNull.attachToParent(targetNonNull);

        }


        nodeRepository.saveAllAndFlush(allNodes);
        N organizationRoot = allNodes.stream().sorted(Comparator.comparingInt(n -> n.getClosuresAsChild().size())).toList().get(0);

        GraphDtoBuilder<N,C,W> graphDtoBuilder = new GraphDtoBuilder<>();
        return graphDtoBuilder.getGraphDto(allNodes);


    }

}
