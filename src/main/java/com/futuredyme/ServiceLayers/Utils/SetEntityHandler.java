package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Predicate;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

/**
 * Facilitates the data access for intersection tables.
 * Agnostic about tri-intersection entities, but can be applied to them providing that the arguments encapsulate any necessary references.
 * The difference between {@link SetEntityHandler} and {@link ListEntityHandler} is whether the Collection (Row) can hold multiple references to the ReferencedEntity (Row).
 * CollectionEntity implies that from a pool of items, we are collecting a subset, potentially with metadata about the inclusion of each item in the set.
 * IntersectionEntity implies that from two pools of items, we want store metadata about the cross-product. Hence, the spreadsheet terminology.
 * */
public class SetEntityHandler<
        RowEntity extends Identifiable<U>, U,
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>,
        ColumnEntity extends Identifiable<I>, I
        > {

    private final JpaRepository<ColumnEntity, I> columnEntityJpaRepository;

    private final JpaRepository<RowEntity, U> rowEntityUJpaRepository;

    private final JpaRepository<CellEntity, Long> cellEntityLongJpaRepository;

    public SetEntityHandler(JpaRepository<RowEntity, U> rowEntityUJpaRepository, JpaRepository<ColumnEntity, I> columnEntityJpaRepository, JpaRepository<CellEntity, Long> cellEntityLongJpaRepository) {
        this.rowEntityUJpaRepository = rowEntityUJpaRepository;
        this.columnEntityJpaRepository = columnEntityJpaRepository;
        this.cellEntityLongJpaRepository = cellEntityLongJpaRepository;
    }

    public List<W> createIntersectionEntitiesFromDtoList(List<W> dtoList, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, W> patchingFunction) {
        List<CellEntity> newEntityList = createAndSaveCellEntities(dtoList, intersectionMapper, patchingFunction);
        return convertCellEntityListToDtoList(newEntityList);
    }

    @org.jetbrains.annotations.NotNull
    public List<CellEntity> createAndSaveCellEntities(List<W> dtoList, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, W> patchingFunction) {
        List<I> columnIdList = getColumnIdList(dtoList);
        Map<I, ColumnEntity> iColumnEntityMap = getIdToColumnEntityMap(columnIdList);
        List<U> getRowIdList = getRowIdList(dtoList);
        Map<U, RowEntity> uRowEntityMap = getIdToRowEntityMap(getRowIdList);
        List<CellEntity> newEntityList = new ArrayList<>();
        for (W w : dtoList) {
            if (w.getId() < TRANSIENT_ID_OFFSET) continue;
            ColumnEntity columnEntity = iColumnEntityMap.get(w.getIdEntityB());
            RowEntity rowEntity = uRowEntityMap.get(w.getIdEntityA());
            CellEntity newCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
            patchingFunction.accept(newCellEntity, w);
            newEntityList.add(newCellEntity);
        }
        cellEntityLongJpaRepository.saveAllAndFlush(newEntityList);
        return newEntityList;
    }

    @org.jetbrains.annotations.NotNull
    public List<W> getPatchedIntersectionEntityDtos(Map<Boolean, List<W>> isExistingPartitionMap, Predicate<W> saveEntityPredicate, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, W> patchingFunction) {
        List<CellEntity> allById = patchAndCreateEntities(isExistingPartitionMap, saveEntityPredicate, intersectionMapper, patchingFunction);

        return convertCellEntityListToDtoList(allById);
    }

    @org.jetbrains.annotations.NotNull
    public List<CellEntity> patchAndCreateEntities(Map<Boolean, List<W>> isExistingPartitionMap, Predicate<W> saveEntityPredicate, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, W> patchingFunction) {
        List<W> list = isExistingPartitionMap.get(false).stream().filter(saveEntityPredicate).distinct().toList();

        @org.jetbrains.annotations.NotNull List<CellEntity> newEntitiesFromDtoList = this.createAndSaveCellEntities(
                list,
                intersectionMapper,
                patchingFunction
        );
        List<W> existingEntityDtosToPatch = isExistingPartitionMap.get(true);
        Map<Long, W> idToDtoMap = MappingFunctions.mapIdsToEntities(existingEntityDtosToPatch);
        List<CellEntity> allById = cellEntityLongJpaRepository.findAllById(idToDtoMap.keySet());
        for (CellEntity cellEntity : allById) {
            patchingFunction.accept(cellEntity, idToDtoMap.get(cellEntity.getId()));
        }
        List<CellEntity> allEntities = new ArrayList<>(newEntitiesFromDtoList);
        cellEntityLongJpaRepository.flush();
        allEntities.addAll(allById);
        return allEntities;
    }

    /**
     * Inserts transient entities in place of null values for the cross-product.
     * */
    public Map<U, List<W>> buildTable(@NotNull Map<RowEntity, List<CellEntity>> map, @NotNull List<U> rowIdList, List<I> columnIdList, @NotNull BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper) {
        AtomicLong transientIdCounter = AbstractBiIntersectionService.getTransientIdCounter();
        Map<I, ColumnEntity> iColumnEntityMap = getIdToColumnEntityMap(columnIdList);
        Map<U, RowEntity> uRowEntityMap = getIdToRowEntityMap(rowIdList);
        Map<U, List<W>> dtoMap = new HashMap<>();
        for (U rowId : rowIdList) {
            RowEntity rowEntity = uRowEntityMap.get(rowId);
            List<CellEntity> cellEntityList = Optional.ofNullable(map.get(rowEntity)).orElse(new ArrayList<>());
            cellEntityList.sort(Comparator.comparingInt(cell -> columnIdList.indexOf(cell.getEntityB().getId())));
            List<W> dtoList = new ArrayList<>();

            int nextCellIndex = 0;
            for (I columnEntityId : columnIdList) {
                ColumnEntity columnEntity = iColumnEntityMap.get(columnEntityId);
                if (nextCellIndex < cellEntityList.size()) {
                    CellEntity cellEntity = cellEntityList.get(nextCellIndex);
                    // Check the cell matches the intended column
                    if (cellEntity.getEntityB().equals(columnEntity)) {
                        W w = cellEntity.convertToDto();
                        dtoList.add(w);
                        nextCellIndex++;
                        continue;
                    }
                }
                // If we run out of cells or the next cell doesn't match this column, fill it in.
                CellEntity transientCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
                transientCellEntity.setId(transientIdCounter.incrementAndGet());
                dtoList.add(transientCellEntity.convertToDto());
            }
            dtoMap.put(rowEntity.getId(), dtoList);
        }
        return dtoMap;
    }

    @org.jetbrains.annotations.NotNull
    private List<W> convertCellEntityListToDtoList(List<CellEntity> allById) {
        return allById.stream().map(CellEntity::convertToDto).toList();
    }


    @org.jetbrains.annotations.NotNull
    private static <U, CellEntity extends SelfSerializing<CellEntity, W, Long>, W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>, I> List<U> getRowIdList(List<W> dtoList) {
        return dtoList.stream().map(W::getIdEntityA).toList();
    }

    @org.jetbrains.annotations.NotNull
    private Map<U, RowEntity> getIdToRowEntityMap(List<U> getRowIdList) {
        return MappingFunctions.mapIdsToEntities(rowEntityUJpaRepository.findAllById(getRowIdList));
    }

    @org.jetbrains.annotations.NotNull
    private Map<I, ColumnEntity> getIdToColumnEntityMap(List<I> columnIdList) {
        return MappingFunctions.mapIdsToEntities(columnEntityJpaRepository.findAllById(columnIdList));
    }

    @org.jetbrains.annotations.NotNull
    private List<I> getColumnIdList(List<W> dtoList) {
        return dtoList.stream().map(W::getIdEntityB).toList();
    }
}
