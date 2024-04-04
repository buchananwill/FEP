package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Graph.DataNode;
import com.futuredyme.ServiceLayers.Dto.Generic.Graph.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphDtoUpdater<N extends ClosureNode<N, C> & SelfSerializing<N, W, Long>, C extends Closure<N, C>, W extends DtoWrapper<N, W, Long>> {

        private final JpaRepository<C, Long> closureRepository;

        private final JpaRepository<N, Long> nodeRepository;

        private final Function<List<W>, Map<Long, N>> unPersistedDtoListToNewEntityList;

        private final Function<List<W>, List<N>> updateDtoListToExistingEntityList;

    public GraphDtoUpdater(JpaRepository<C, Long> closureRepository, JpaRepository<N, Long> nodeRepository, Function<List<W>, Map<Long, N>> unPersistedDtoListToNewEntityList, Function<List<W>, List<N>> updateDtoListToExistingEntityList) {
        this.closureRepository = closureRepository;
        this.nodeRepository = nodeRepository;
        this.unPersistedDtoListToNewEntityList = unPersistedDtoListToNewEntityList;
        this.updateDtoListToExistingEntityList = updateDtoListToExistingEntityList;
    }




    @Transactional
    public GraphDto<W> putGraphDto(GraphDtoPutRequestBody<W> graphDtoPutRequestBody) {
        List<N> nodesForDeletion = nodeRepository.findAllById(graphDtoPutRequestBody.getDeletedNodeIdList());
        Set<N> setOfNodesForDeletion = new HashSet<>(nodesForDeletion);

        List<C> listOfClosuresForDeletion = closureRepository.findAllById(graphDtoPutRequestBody.getDeletedClosureIdList());
        Set<C> setOfClosuresForDeletion = new HashSet<>(listOfClosuresForDeletion);


        // Find the direct children of the deleted nodes and links, which are not themselves deleted.
        Set<N> childrenNodesNotGettingDeleted = nodesForDeletion.stream()
                .map(ClosureNode::getClosuresAsParent)
                .flatMap(List::stream)
                .filter(c -> c.getDepth() == 1)
                .map(Closure::getChild)
                .filter(n -> !setOfNodesForDeletion.contains(n))
                .collect(Collectors.toCollection(HashSet::new));

        listOfClosuresForDeletion.stream()
                .map(Closure::getChild)
                .filter(n -> !setOfNodesForDeletion.contains(n))
                .forEach(childrenNodesNotGettingDeleted::add);

        // Make transient (DTO) copies of the surviving direct upstream connections these surviving nodes have.
        List<ClosureDto> survivingClosuresForReattachment = childrenNodesNotGettingDeleted.stream()
                .map(ClosureNode::getClosuresAsChild)
                .flatMap(List::stream)
                .filter(c -> c.getDepth() == 1)
                .filter(c -> !setOfClosuresForDeletion.contains(c))
                .filter(c -> !setOfNodesForDeletion.contains(c.getParent()))
                .map(ClosureDto::extractWithLongId)
                .toList();

        // Detach these nodes and put the invalid closures in a collection.
        List<C> invalidClosuresForDeletion = childrenNodesNotGettingDeleted.stream()
                .map(ClosureNode::getClosureManager)
                .map(ClosureManager::detachFromParents)
                .flatMap(List::stream)
                .toList();
        // Add to the deletion set.
        setOfClosuresForDeletion.addAll(invalidClosuresForDeletion);

        removeClosuresFromNodeLists(setOfClosuresForDeletion);

        // Carry out the node and link deletions.
        closureRepository.deleteAll(setOfClosuresForDeletion);
        nodeRepository.deleteAll(nodesForDeletion);

        // Re-attach the surviving child nodes according to the DTO copies
        Set<Long> parentIdsToReattachTo = survivingClosuresForReattachment.stream().map(ClosureDto::getTarget).collect(Collectors.toSet());
        Map<Long, N> parentMap = MappingFunctions.mapIdsToEntities(nodeRepository.findAllById(parentIdsToReattachTo));
        Map<Long, N> childMap = MappingFunctions.mapIdsToEntities(childrenNodesNotGettingDeleted);
        for (ClosureDto closureDto : survivingClosuresForReattachment) {
            N parent = parentMap.get(closureDto.getTarget());
            N child = childMap.get(closureDto.getSource());
            child.getClosureManager().attachToParent(parent);
        }

        // Get the new nodes and closures from the request body.
        GraphDto<W> graphDto = graphDtoPutRequestBody.getGraphDto();
        Map<Boolean, List<W>> partitionByIsNotTransient = graphDto.nodes().stream().map(DataNode::data).collect(Collectors.partitioningBy(dto -> dto.getId() < MappingFunctions.TRANSIENT_ID_OFFSET));
        List<ClosureDto> closureDtos = graphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();

        // Update the existing nodes.
        List<W> nodeDtosExisting = partitionByIsNotTransient.get(true);
        List<N> updatedNodes = updateDtoListToExistingEntityList.apply(nodeDtosExisting);

        // Create the new nodes.
        List<W> unPersistedNodes = partitionByIsNotTransient.get(false);
        Map<Long, N> newNodesMap = unPersistedDtoListToNewEntityList.apply(unPersistedNodes);
        nodeRepository.saveAll(newNodesMap.values());

        Map<Long, N> existingNodesMap = MappingFunctions.mapIdsToEntities(updatedNodes);
        List<N> allNodes = new ArrayList<>(updatedNodes);
        allNodes.addAll(newNodesMap.values());

        // Make any new direct attachments.
        for (ClosureDto closureDto : closureDtos) {
            Long source = closureDto.getSource();
            Long target = closureDto.getTarget();
            N sourceNonNull = MappingFunctions.getEntityNonNull(existingNodesMap, source, newNodesMap);
            N targetNonNull = MappingFunctions.getEntityNonNull(existingNodesMap, target, newNodesMap);
            sourceNonNull.getClosureManager().attachToParent(targetNonNull);
        }



        N organizationRoot = allNodes.stream().sorted(Comparator.comparingInt(n -> n.getClosuresAsChild().size())).toList().get(0);
        nodeRepository.flush();
        GraphDtoBuilder<N,C,W> graphDtoBuilder = new GraphDtoBuilder<>();
        return graphDtoBuilder.getExhaustiveGraphDto(allNodes);


    }

    public static <N extends ClosureNode<N, C> & SelfSerializing<N, W, Long>, C extends Closure<N, C>, W extends DtoWrapper<N, W, Long>> void removeClosuresFromNodeLists(Set<C> setOfClosuresForDeletion) {
        for (C c : setOfClosuresForDeletion) {
            c.getChild().getClosuresAsChild().remove(c);
            c.getParent().getClosuresAsParent().remove(c);
        }
    }

}
