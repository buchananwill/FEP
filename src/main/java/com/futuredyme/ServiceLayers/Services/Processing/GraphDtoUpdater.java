package com.futuredyme.ServiceLayers.Services.Processing;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.CircularHierarchyException;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphDtoUpdater<N extends ClosureNode<N, C> & SelfSerializing<N, W>, C extends Closure<N, C>, W extends DtoWrapper<N, W>> {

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
    public GraphDto<W> putGraphDto(GraphDtoPutRequestBody<W> graphDtoPutRequestBody) throws CircularHierarchyException {
        List<N> nodesForDeletion = nodeRepository.findAllById(graphDtoPutRequestBody.getDeletedNodeIdList());
        Set<N> setOfNodesForDeletion = new HashSet<>(nodesForDeletion);

        // Add any non-direct closures to the user-deleted ones.
        Set<Long> closureDeletionIdSet = new HashSet<>(graphDtoPutRequestBody.getDeletedClosureIdList());
        setOfNodesForDeletion.stream().map(ClosureNode::getAllClosures).flatMap(List::stream).map(Closure::getId).forEach(closureDeletionIdSet::add);
        List<C> closuresForDeletion = closureRepository.findAllById(closureDeletionIdSet);
        Set<C> setOfClosuresForDeletion = new HashSet<>(closuresForDeletion);

        // Find the direct children of the deleted nodes and links, which are not themselves deleted.
        Set<N> childrenNodesNotGettingDeleted = setOfClosuresForDeletion.stream()
                .filter(c -> c.getDepth() == 1)
                .map(Closure::getChild)
                .filter(n -> !setOfNodesForDeletion.contains(n))
                .collect(Collectors.toCollection(HashSet::new));

//        closuresForDeletion.stream()
//                .map(Closure::getChild)
//                .filter(n -> !setOfNodesForDeletion.contains(n))
//                .forEach(childrenNodesNotGettingDeleted::add);

        // Make transient (DTO) copies of the surviving direct upstream connections these surviving nodes have.
        List<ClosureDto> survivingClosuresForReattachment = childrenNodesNotGettingDeleted.stream()
                .map(ClosureNode::getClosuresAsChild)
                .flatMap(List::stream)
                .filter(c -> c.getDepth() == 1)
                .filter(c -> !setOfClosuresForDeletion.contains(c))
                .filter(c -> !setOfNodesForDeletion.contains(c.getParent())) // Should be screened already but double check
                .map(ClosureDto::extractWithLongId)
                .toList();

        // Detach these nodes and put the invalid closures in a collection.
        List<C> invalidClosuresForDeletion = childrenNodesNotGettingDeleted.stream()
                .map(ClosureNode::detachFromParents)
                .flatMap(List::stream)
                .toList();
        setOfClosuresForDeletion.addAll(invalidClosuresForDeletion);

//        closureRepository.deleteAll(invalidClosuresForDeletion); // Now covered by aggregated delete

        setOfClosuresForDeletion.forEach(c -> {
            c.getParent().getClosuresAsParent().remove(c);
            c.getChild().getClosuresAsChild().remove(c);
        });

        List<Long> list = setOfClosuresForDeletion.stream().map(Closure::getId).toList();

        // Carry out the node and link deletions.
//        closureRepository.deleteAll(setOfClosuresForDeletion);
        closureRepository.deleteAllById(list);
        closureRepository.flush();
        nodeRepository.deleteAll(nodesForDeletion);
        nodeRepository.flush();


        // Re-attach the surviving child nodes according to the DTO copies
        Set<Long> parentIdsToReattachTo = survivingClosuresForReattachment.stream().map(ClosureDto::getTarget).collect(Collectors.toSet());
        Map<Long, N> parentMap = GraphFunctions.mapIdsToEntities(nodeRepository.findAllById(parentIdsToReattachTo));
        Map<Long, N> childMap = GraphFunctions.mapIdsToEntities(childrenNodesNotGettingDeleted);
        for (ClosureDto closureDto : survivingClosuresForReattachment) {
            N parent = parentMap.get(closureDto.getTarget());
            N child = childMap.get(closureDto.getSource());
            child.attachToParent(parent);
        }


        GraphDto<W> graphDto = graphDtoPutRequestBody.getGraphDto();
        Map<Boolean, List<W>> partitionByIsNotTransient = graphDto.nodes().stream().map(DataNode::data).collect(Collectors.partitioningBy(dto -> dto.getId() < GraphFunctions.TRANSIENT_NODE_OFFSET));
        List<ClosureDto> closureDtos = graphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();

        List<W> nodeDtosExisting = partitionByIsNotTransient.get(true);
        List<N> updatedNodes = updateDtoListToExistingEntityList.apply(nodeDtosExisting);

//        List<Long> existingNodeIds = GraphFunctions.getIds(nodeDtosExisting);
//        List<N> alreadyExistingNodes = nodeRepository.findAllById(existingNodeIds);
//        List<C> relationships = alreadyExistingNodes.stream().map(N::detachFromParents).flatMap(List::stream).toList();
//        closureRepository.deleteAll(relationships);

        List<W> unPersistedNodes = partitionByIsNotTransient.get(false);
        Map<Long, N> newNodesMap = unPersistedDtoListToNewEntityList.apply(unPersistedNodes);
        nodeRepository.saveAll(newNodesMap.values());

        Map<Long, N> existingNodesMap = GraphFunctions.mapIdsToEntities(updatedNodes);
        List<N> allNodes = new ArrayList<>(updatedNodes);
        allNodes.addAll(newNodesMap.values());

        for (ClosureDto closureDto : closureDtos) {
            Long source = closureDto.getSource();
            Long target = closureDto.getTarget();
            N sourceNonNull = GraphFunctions.getEntityNonNull(existingNodesMap, source, newNodesMap);
            N targetNonNull = GraphFunctions.getEntityNonNull(existingNodesMap, target, newNodesMap);
            sourceNonNull.attachToParent(targetNonNull);
        }

        List<C> allClosures = allNodes.stream().map(ClosureNode::getAllClosures).flatMap(List::stream).toList();


        nodeRepository.flush();
//        closureRepository.flush();
        N organizationRoot = allNodes.stream().sorted(Comparator.comparingInt(n -> n.getClosuresAsChild().size())).toList().get(0);

        GraphDtoBuilder<N,C,W> graphDtoBuilder = new GraphDtoBuilder<>();
        return graphDtoBuilder.getGraphDto(allNodes);


    }

}
