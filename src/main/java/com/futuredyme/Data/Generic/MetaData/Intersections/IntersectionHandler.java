package com.futuredyme.Data.Generic.MetaData.Intersections;

import com.futuredyme.Data.Generic.Interfaces.*;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.Services.Processing.GraphFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class IntersectionHandler<
        C extends CollectionEntity<C, I, E, J, D>,
        I extends IntersectionEntity<C, I, E, J> & LongIdentifiable,
        E extends Identifiable<J>,
        J,
        D extends DtoWrapper<C, D> & CollectionDto<J> & Nameable
        > {
    
    private final JpaRepository<C, Long> cLongJpaRepository;

    private final JpaRepository<I, Long> iLongJpaRepository;

    private final JpaRepository<E, J> ejJpaRepository;

    private final BiFunction<C, E, I> collectionElementItemFunction;

    public IntersectionHandler(JpaRepository<C, Long> cLongJpaRepository, JpaRepository<I, Long> iLongJpaRepository, JpaRepository<E, J> ejJpaRepository, BiFunction<C, E, I> collectionElementItemFunction) {
        this.cLongJpaRepository = cLongJpaRepository;
        this.iLongJpaRepository = iLongJpaRepository;
        this.ejJpaRepository = ejJpaRepository;
        this.collectionElementItemFunction = collectionElementItemFunction;
    }

    @NotNull
    private Map<J, E> getIdToElementMap(List<D> bundleList) {
        Set<J> schemaIds = bundleList.stream().map(D::getElementIdList).flatMap(List::stream).collect(Collectors.toSet());
        return GraphFunctions.mapIdsToEntities(ejJpaRepository.findAllById(schemaIds));
    }


    public List<D> putCollections(List<D> dtoList) {
        List<Long> ids = GraphFunctions.getIds(dtoList);
        List<C> allById = cLongJpaRepository.findAllById(ids);
        Map<J, E> idToSchemaMap = getIdToElementMap(dtoList);
        Map<Long, C> idToBundleMap = GraphFunctions.mapIdsToEntities(allById);
        Set<I> deletionSet = new HashSet<>();

        for (D collectionDto : dtoList) {
            C collectionEntity = idToBundleMap.get(collectionDto.getId());
            Set<J> elementIds = new HashSet<>(collectionDto.getElementIdList());
            List<I> intersectionItems = collectionEntity.getIntersectionItems();
            Map<J, I> schemaIdToItemMap = intersectionItems.stream().collect(Collectors.toMap(
                            item -> item.getElementEntity().getId(),
                            Function.identity()
                    )
            );
            Map<Boolean, List<I>> deleteIfTrue = intersectionItems.stream().collect(Collectors.partitioningBy(item -> !elementIds.contains(item.getElementEntity().getId())));
            List<I> notDeleting = new ArrayList<>(deleteIfTrue.get(false));
            intersectionItems.clear();
            intersectionItems.addAll(notDeleting);
            deletionSet.addAll(deleteIfTrue.get(true));

            for (J elementId : elementIds) {
                if (!schemaIdToItemMap.containsKey(elementId)) {
                    intersectionItems.add(collectionElementItemFunction.apply(collectionEntity, idToSchemaMap.get(elementId)));
                }
            }

            collectionEntity.setName(collectionDto.getName());

        }
        iLongJpaRepository.deleteAll(deletionSet);
        cLongJpaRepository.saveAllAndFlush(allById);

        return allById.stream().map(C::convertToDto).toList();
    }
}
