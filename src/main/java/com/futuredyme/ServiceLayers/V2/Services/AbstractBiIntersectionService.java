package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

/**
 * Facilitates the data access for intersection tables.
 * Agnostic about tri-intersection entities, but can be applied to them providing that the arguments encapsulate any necessary references.
 * The difference between IntersectionEntityHandler and IntersectionCollectionHandler is mostly one of presentation/perspective.
 * CollectionEntity implies that from a pool of items, we are collecting a subset, potentially with metadata about the inclusion of each item in the set.
 * IntersectionEntity implies that from two pools of items, we want store metadata about the cross-product. Hence, the spreadsheet terminology.
 * */

public abstract class AbstractBiIntersectionService<
        CellEntity extends SelfSerializing<CellEntity, CellDto, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        CellDto extends DtoWrapper<CellEntity, CellDto, Long> & IntersectionDto<RowIdClass, I>,
        RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        ColumnEntity extends Identifiable<I>,
        I
        >
        extends AbstractIntersectionService<CellEntity, CellDto, RowEntity, RowIdClass, ColumnEntity, I>
        implements BiIntersectionService<CellEntity, CellDto, RowEntity, RowIdClass, ColumnEntity, I> {

    protected abstract BiFunction<ColumnEntity, RowEntity, CellEntity> getIntersectionMapper();

    @Override
    protected Function<CellDto, CellEntity> getEntityCreationFunction() {
        return (cellDto -> {
            BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper = getIntersectionMapper();
            RowEntity rowEntity = getRowEntityUJpaRepository().getReferenceById(cellDto.getIdEntityA());
            ColumnEntity columnEntity = getColumnEntityJpaRepository().getReferenceById(cellDto.getIdEntityB());
            return intersectionMapper.apply(columnEntity, rowEntity);
        });
    }

    protected Object convertColumnEntityToDto(ColumnEntity columnEntity) {
        throw new UnsupportedOperationException("Must be implemented by descendent");
    }
    protected Object convertRowEntityToDto(RowEntity rowEntity) {
        throw new UnsupportedOperationException("Must be implemented by descendent");
    }

    @Override
    public List<CellDto> createAndSaveEntitiesFromDtoList(List<CellDto> dtoList) {
        return getIntersectionHandler().createIntersectionEntitiesFromDtoList(
                dtoList,
                getIntersectionMapper(),
                (dto, cellEntity) -> getPatchingFunction().apply(dto, cellEntity)
        );
    }

    @Override
    public @org.jetbrains.annotations.NotNull List<CellEntity> createAndSaveEntities(List<CellDto> dtoList) {
        return getIntersectionHandler().createAndSaveCellEntities(
                dtoList,
                getIntersectionMapper(),
                (dto, cellEntity) -> getPatchingFunction().apply(dto, cellEntity)
        );
    }

    /**
     * Inserts transient entities in place of null values for the cross-product.
     * */
    @Override
    public Map<RowIdClass, List<CellDto>> getIntersectionTable(@NotNull List<RowIdClass> rowIdList, List<I> columnIdList) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Map<RowEntity, List<CellEntity>> map = getEntitiesWithSpecification(specificationInRowList).stream().collect(Collectors.groupingBy(IntersectionEntityRead::getEntityA));
        return getIntersectionHandler().buildTable(map, rowIdList, columnIdList, getIntersectionMapper());
    }

    public GenericTableRecord<RowEntity, ColumnEntity, CellEntity, RowIdClass, I, Long, Long> getGenericEntityTable(@NotNull List<RowIdClass> rowIdList) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Map<RowEntity, List<CellEntity>> map = getEntitiesWithSpecification(specificationInRowList).stream().collect(Collectors.groupingBy(IntersectionEntityRead::getEntityA));
        List<I> list = map.values().stream().flatMap(List::stream)
                .map(CellEntity::getEntityB)
                .map(ColumnEntity::getId)
                .distinct()
                .toList();
        return getIntersectionHandler().createGenericEntityTable(map, rowIdList, list);
    }

    @Override
    public GenericTableRecord<Object, Object, CellDto, RowIdClass, I, Long, Long> getGenericDtoTable(@NotNull List<RowIdClass> rowIdList) {
        GenericTableRecord<RowEntity, ColumnEntity, CellEntity, RowIdClass, I, Long, Long> genericTable = getGenericEntityTable(rowIdList);
        Map<Long, CellDto> dtoMap = MappingFunctions.replaceValuesKeepKeys(genericTable.cellIdCellContentMap(), SelfSerializing::convertToDto);
        List<Object> columnDtoList = MappingFunctions.listToOtherList(genericTable.columnList(), this::convertColumnEntityToDto);
        List<Object> rowDtoList = MappingFunctions.listToOtherList(genericTable.rowList(), this::convertRowEntityToDto);
        return new GenericTableRecord<>(
                columnDtoList,
                rowDtoList,
                genericTable.rowColumnCellReferenceMap(),
                dtoMap
        );
    }

    @Override
    public Map<RowIdClass, List<CellDto>> getFilteredIntersectionLists(List<RowIdClass> rowIdList, List<I> columnIdList) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        Specification<CellEntity> combinedSpec = specificationInRowList.and(specificationInColumnList);
        List<CellEntity> cellEntityList = getEntitiesWithSpecification(combinedSpec);
        return getDtoMapGroupedByU(cellEntityList);
    }

    @Override
    public Map<RowIdClass, List<CellDto>> getRowLists(List<RowIdClass> rowIdList) {
        return getDtoMapGroupedByU(getEntitiesWithSpecification(getSpecificationInRowList(rowIdList)));
    }

    @Override
    public Map<RowIdClass, List<CellDto>> getColumnLists(List<I> columnIdList) {
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        List<CellEntity> cellEntitiesWithSpecification = getEntitiesWithSpecification(specificationInColumnList);
        return getDtoMapGroupedByU(cellEntitiesWithSpecification);
    }

    @Override
    public List<CellDto> updateEntitiesFromDtoListAndSave(List<CellDto> cellDtos) {
        Map<Boolean, List<CellDto>> isExistingAlreadyMap = cellDtos.stream().collect(Collectors.partitioningBy(cellDto -> cellDto.getId() < TRANSIENT_ID_OFFSET));
        List<CellDto> patchedIntersectionEntityDtos = getIntersectionHandler().getPatchedIntersectionEntityDtos(
                isExistingAlreadyMap,
                getSaveTransientEntityPredicate(),
                getIntersectionMapper(),
                (entity, dto) -> getPatchingFunction().apply(entity, dto)
        );
        getRepository().flush();
        return patchedIntersectionEntityDtos;
    }


}
