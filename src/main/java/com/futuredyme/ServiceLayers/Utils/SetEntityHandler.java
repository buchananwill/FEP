package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Facilitates the data access for intersection tables.
 * Agnostic about tri-intersection entities, but can be applied to them providing that the arguments encapsulate any necessary references.
 * The difference between {@link SetEntityHandler} and {@link ListEntityHandler} is whether the Collection (Row) can hold multiple references to the ReferencedEntity (Row).
 * CollectionEntity implies that from a pool of items, we are collecting a subset, potentially with metadata about the inclusion of each item in the set.
 * IntersectionEntity implies that from two pools of items, we want store metadata about the cross-product. Hence, the spreadsheet terminology.
 * */
public class SetEntityHandler<
        RowEntity extends Identifiable<RowId>, RowId,
        CellEntity extends SelfSerializing<CellEntity, CellDto, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        CellDto extends DtoWrapper<CellEntity, CellDto, Long> & IntersectionDto<RowId, ColumnId>,
        ColumnEntity extends Identifiable<ColumnId>, ColumnId
        > {

    private final JpaRepository<ColumnEntity, ColumnId> columnEntityJpaRepository;

    private final JpaRepository<RowEntity, RowId> rowEntityUJpaRepository;

    private final JpaRepository<CellEntity, Long> cellEntityLongJpaRepository;

    public SetEntityHandler(JpaRepository<RowEntity, RowId> rowEntityUJpaRepository, JpaRepository<ColumnEntity, ColumnId> columnEntityJpaRepository, JpaRepository<CellEntity, Long> cellEntityLongJpaRepository) {
        this.rowEntityUJpaRepository = rowEntityUJpaRepository;
        this.columnEntityJpaRepository = columnEntityJpaRepository;
        this.cellEntityLongJpaRepository = cellEntityLongJpaRepository;
    }

    public List<CellDto> createIntersectionEntitiesFromDtoList(List<CellDto> dtoList, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, CellDto> patchingFunction) {
        List<CellEntity> newEntityList = createAndSaveCellEntities(dtoList, intersectionMapper, patchingFunction);
        return convertCellEntityListToDtoList(newEntityList);
    }

    @org.jetbrains.annotations.NotNull
    public List<CellEntity> createAndSaveCellEntities(List<CellDto> dtoList, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, CellDto> patchingFunction) {
        List<ColumnId> columnIdList = getColumnIdList(dtoList);
        Map<ColumnId, ColumnEntity> iColumnEntityMap = getIdToColumnEntityMap(columnIdList);
        List<RowId> getRowIdList = getRowIdList(dtoList);
        Map<RowId, RowEntity> uRowEntityMap = getIdToRowEntityMap(getRowIdList);
        List<CellEntity> newEntityList = new ArrayList<>();
        for (CellDto cellDto : dtoList) {
            ColumnEntity columnEntity = iColumnEntityMap.get(cellDto.getIdEntityB());
            RowEntity rowEntity = uRowEntityMap.get(cellDto.getIdEntityA());
            CellEntity newCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
            patchingFunction.accept(newCellEntity, cellDto);
            newEntityList.add(newCellEntity);
        }
        List<CellEntity> cellEntities = cellEntityLongJpaRepository.saveAll(newEntityList);
        return cellEntities;
    }

    @org.jetbrains.annotations.NotNull
    public List<CellDto> getPatchedIntersectionEntityDtos(Map<Boolean, List<CellDto>> isExistingPartitionMap, Predicate<CellDto> saveEntityPredicate, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, CellDto> patchingFunction) {
        List<CellEntity> allById = patchAndCreateEntities(isExistingPartitionMap, saveEntityPredicate, intersectionMapper, patchingFunction);

        return convertCellEntityListToDtoList(allById);
    }

    @org.jetbrains.annotations.NotNull
    public List<CellEntity> patchAndCreateEntities(Map<Boolean, List<CellDto>> isExistingPartitionMap, Predicate<CellDto> saveEntityPredicate, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, BiConsumer<CellEntity, CellDto> patchingFunction) {
        List<CellDto> list = isExistingPartitionMap.get(false).stream().filter(saveEntityPredicate).distinct().toList();

        @org.jetbrains.annotations.NotNull List<CellEntity> newEntitiesFromDtoList = this.createAndSaveCellEntities(
                list,
                intersectionMapper,
                patchingFunction
        );
        List<CellDto> existingEntityDtosToPatch = isExistingPartitionMap.get(true);
        Map<Long, CellDto> idToDtoMap = MappingFunctions.mapIdsToEntities(existingEntityDtosToPatch);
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
    public Map<RowId, List<CellDto>> buildTable(@NotNull Map<RowEntity, List<CellEntity>> map, @NotNull List<RowId> rowIdList, List<ColumnId> columnIdList, @NotNull BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper) {
        Map<ColumnId, ColumnEntity> iColumnEntityMap = getIdToColumnEntityMap(columnIdList);
        Map<RowId, RowEntity> uRowEntityMap = getIdToRowEntityMap(rowIdList);
        Map<RowId, List<CellDto>> dtoMap = new HashMap<>();
        for (RowId rowId : rowIdList) {
            RowEntity rowEntity = uRowEntityMap.get(rowId);
            List<CellEntity> cellEntityList = Optional.ofNullable(map.get(rowEntity)).orElse(new ArrayList<>());
            cellEntityList.sort(Comparator.comparingInt(cell -> columnIdList.indexOf(cell.getEntityB().getId())));
            List<CellDto> dtoList = new ArrayList<>();

            int nextCellIndex = 0;
            for (ColumnId columnEntityId : columnIdList) {
                ColumnEntity columnEntity = iColumnEntityMap.get(columnEntityId);
                if (nextCellIndex < cellEntityList.size()) {
                    CellEntity cellEntity = cellEntityList.get(nextCellIndex);
                    // Check the cell matches the intended column
                    if (cellEntity.getEntityB().equals(columnEntity)) {
                        CellDto cellDto = cellEntity.convertToDto();
                        dtoList.add(cellDto);
                        nextCellIndex++;
                        continue;
                    }
                }
                // If we run out of cells or the next cell doesn't match this column, fill it in.
                CellEntity transientCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
                dtoList.add(transientCellEntity.convertToDto());
            }
            dtoMap.put(rowEntity.getId(), dtoList);
        }
        return dtoMap;
    }

    public GenericTableRecord<RowEntity, ColumnEntity, CellEntity, RowId, ColumnId, Long, Long> createGenericEntityTable(@NotNull Map<RowEntity, List<CellEntity>> map, @NotNull List<RowId> rowIdList, List<ColumnId> columnIdList) {
        Map<RowId, Map<ColumnId, Long>> collect = map.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().getId(),
                entry -> entry.getValue().stream().collect(Collectors.toMap(
                        cellEntity -> cellEntity.getEntityB().getId(),
                        Identifiable::getId
                ))
        ));
        Map<Long, CellEntity> cellEntityMap = map.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toMap(
                        CellEntity::getId,
                        Function.identity()
                ));

        List<ColumnEntity> columnEntityList = getEntityList(columnIdList, columnEntityJpaRepository);
        List<RowEntity> rowEntities = getEntityList(rowIdList, rowEntityUJpaRepository);

        return new GenericTableRecord<>(rowEntities, columnEntityList, collect, cellEntityMap);
    }

    private <T extends Identifiable<U>, U> @org.jetbrains.annotations.NotNull List<T> getEntityList(List<U> idList, JpaRepository<T, U> repository) {
        List<T> columnEntityList = repository.findAllById(idList);
        columnEntityList.sort(Comparator.comparing(colEnt -> idList.indexOf(colEnt.getId())));
        return columnEntityList;
    }

    @org.jetbrains.annotations.NotNull
    private List<CellDto> convertCellEntityListToDtoList(List<CellEntity> allById) {
        return allById.stream().map(CellEntity::convertToDto).toList();
    }


    @org.jetbrains.annotations.NotNull
    private static <U, CellEntity extends SelfSerializing<CellEntity, W, Long>, W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<U, I>, I> List<U> getRowIdList(List<W> dtoList) {
        return dtoList.stream().map(W::getIdEntityA).toList();
    }

    @org.jetbrains.annotations.NotNull
    private Map<RowId, RowEntity> getIdToRowEntityMap(List<RowId> getRowIdList) {
        return MappingFunctions.mapIdsToEntities(rowEntityUJpaRepository.findAllById(getRowIdList));
    }

    @org.jetbrains.annotations.NotNull
    private Map<ColumnId, ColumnEntity> getIdToColumnEntityMap(List<ColumnId> columnIdList) {
        return MappingFunctions.mapIdsToEntities(columnEntityJpaRepository.findAllById(columnIdList));
    }

    @org.jetbrains.annotations.NotNull
    private List<ColumnId> getColumnIdList(List<CellDto> dtoList) {
        return dtoList.stream().map(CellDto::getIdEntityB).toList();
    }
}
