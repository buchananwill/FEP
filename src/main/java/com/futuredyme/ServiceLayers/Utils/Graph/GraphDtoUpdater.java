package com.futuredyme.ServiceLayers.Utils.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class GraphDtoUpdater<N extends ClosureNode<N, C> & SelfSerializing<N, W, Long>, C extends Closure<N, C>, W extends DtoWrapper<N, W, Long> & LongIdentifiable> {

        private final JpaRepository<C, Long> closureRepository;

        private final JpaRepository<N, Long> nodeRepository;

        private final Function<List<W>, Map<W, N>> unPersistedDtoListToNewEntityMappper;

        private final Function<List<W>, List<N>> updateDtoListToExistingEntityList;

    public GraphDtoUpdater(JpaRepository<C, Long> closureRepository, JpaRepository<N, Long> nodeRepository, Function<List<W>, Map<W, N>> unPersistedDtoListToNewEntityMappper, Function<List<W>, List<N>> updateDtoListToExistingEntityList) {
        this.closureRepository = closureRepository;
        this.nodeRepository = nodeRepository;
        this.unPersistedDtoListToNewEntityMappper = unPersistedDtoListToNewEntityMappper;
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
        closureRepository.flush();
        nodeRepository.flush();

        // Re-attach the surviving child nodes according to the DTO copies
        Set<Long> parentIdsToReattachTo = survivingClosuresForReattachment.stream().map(ClosureDto::getSource).collect(Collectors.toSet());
        Map<Long, N> parentMap = MappingFunctions.mapIdsToEntities(nodeRepository.findAllById(parentIdsToReattachTo));
        Map<Long, N> childMap = MappingFunctions.mapIdsToEntities(childrenNodesNotGettingDeleted);
        for (ClosureDto closureDto : survivingClosuresForReattachment) {
            N parent = parentMap.get(closureDto.getSource());
            N child = childMap.get(closureDto.getTarget());
            child.getClosureManager().attachToParent(parent);
        }

        // Get the new nodes and closures from the request body.
        GraphDto<W> graphDto = graphDtoPutRequestBody.getGraphDto();
        List<DataNodeDto<W>> nodes = graphDto.nodes();
        Map<Long, W> dtoMap = nodes.stream().map(DataNodeDto::data).collect(Collectors.toMap(
                Identifiable::getId,
                Function.identity()
        ));
        Map<Boolean, List<W>> partitionByIsNotTransient = nodes.stream().map(DataNodeDto::data).collect(Collectors.partitioningBy(AbstractBiIntersectionService::idIsNotTransient));
        List<ClosureDto> closureDtos = graphDto.closureDtos().stream().filter(closure -> closure.getValue() == 1).toList();

        // Update the existing nodes.
        List<W> nodeDtosExisting = partitionByIsNotTransient.get(true);
        List<N> updatedNodes = updateDtoListToExistingEntityList.apply(nodeDtosExisting);

        // Create the new nodes.
        List<W> unPersistedNodes = partitionByIsNotTransient.get(false);
        Map<W, N> newNodesMap = unPersistedDtoListToNewEntityMappper.apply(unPersistedNodes);
        nodeRepository.saveAll(newNodesMap.values());

        Map<Long, N> existingNodesMap = MappingFunctions.mapIdsToEntities(updatedNodes);
        List<N> allNodes = new ArrayList<>(updatedNodes);
        allNodes.addAll(newNodesMap.values());

        // Make any new direct attachments. todo:  THIS IS PROCESSING ALL EDGES: EVEN EXISTING ONES. wrong?
        for (ClosureDto closureDto : closureDtos) {
            W source = dtoMap.get(closureDto.getTarget());
            W target = dtoMap.get(closureDto.getSource());
            N sourceNonNull = getEntityNonNull(existingNodesMap, source, newNodesMap);
            N targetNonNull = getEntityNonNull(existingNodesMap, target, newNodesMap);
            sourceNonNull.getClosureManager().attachToParent(targetNonNull);
        }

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

    @NotNull
    private N getEntityNonNull(Map<Long, N> idToOrganizationMap, W sourceOrTarget, Map<W, N> newEntities) {
        return Optional.ofNullable(idToOrganizationMap.get(sourceOrTarget.getId())).orElseGet(() ->
                newEntities.get(sourceOrTarget));
    }

}
