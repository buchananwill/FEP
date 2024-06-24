package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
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
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<RowIdClass, I>,
        RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        ColumnEntity extends Identifiable<I>,
        I
        >
        extends AbstractIntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, I>
        implements BiIntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, I> {

    protected abstract BiFunction<ColumnEntity, RowEntity, CellEntity> getIntersectionMapper();

    @Override
    protected Function<W, CellEntity> getEntityCreationFunction() {
        return (w -> {
            BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper = getIntersectionMapper();
            RowEntity rowEntity = getRowEntityUJpaRepository().getReferenceById(w.getIdEntityA());
            ColumnEntity columnEntity = getColumnEntityJpaRepository().getReferenceById(w.getIdEntityB());
            return intersectionMapper.apply(columnEntity, rowEntity);
        });
    }

    @Override
    public List<W> createAndSaveEntitiesFromDtoList(List<W> dtoList) {
        return getIntersectionHandler().createIntersectionEntitiesFromDtoList(
                dtoList,
                getIntersectionMapper(),
                (dto, cellEntity) -> getPatchingFunction().apply(dto, cellEntity)
        );
    }

    @Override
    public @org.jetbrains.annotations.NotNull List<CellEntity> createAndSaveEntities(List<W> dtoList) {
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
    public Map<RowIdClass, List<W>> getIntersectionTable(@NotNull List<RowIdClass> rowIdList, List<I> columnIdList) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Map<RowEntity, List<CellEntity>> map = getEntitiesWithSpecification(specificationInRowList).stream().collect(Collectors.groupingBy(cellEntity -> cellEntity.getEntityA()));
        return getIntersectionHandler().buildTable(map, rowIdList, columnIdList, getIntersectionMapper());
    }

    @Override
    public Map<RowIdClass, List<W>> getFilteredIntersectionLists(List<RowIdClass> rowIdList, List<I> columnIdList) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        Specification<CellEntity> combinedSpec = specificationInRowList.and(specificationInColumnList);
        List<CellEntity> cellEntityList = getEntitiesWithSpecification(combinedSpec);
        return getDtoMapGroupedByU(cellEntityList);
    }

    @Override
    public Map<RowIdClass, List<W>> getRowLists(List<RowIdClass> rowIdList) {
        return getDtoMapGroupedByU(getEntitiesWithSpecification(getSpecificationInRowList(rowIdList)));
    }

    @Override
    public Map<RowIdClass, List<W>> getColumnLists(List<I> columnIdList) {
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        List<CellEntity> cellEntitiesWithSpecification = getEntitiesWithSpecification(specificationInColumnList);
        return getDtoMapGroupedByU(cellEntitiesWithSpecification);
    }

    @Override
    public List<W> updateEntitiesFromDtoListAndSave(List<W> ws) {
        Map<Boolean, List<W>> isExistingAlreadyMap = ws.stream().collect(Collectors.partitioningBy(w -> w.getId() < TRANSIENT_ID_OFFSET));
        List<W> patchedIntersectionEntityDtos = getIntersectionHandler().getPatchedIntersectionEntityDtos(
                isExistingAlreadyMap,
                getSaveTransientEntityPredicate(),
                getIntersectionMapper(),
                (entity, dto) -> getPatchingFunction().apply(entity, dto)
        );
        getRepository().flush();
        return patchedIntersectionEntityDtos;
    }


}
