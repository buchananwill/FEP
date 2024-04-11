package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionEntityHandler;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

/**
 * Facilitates the data access for intersection tables.
 * Agnostic about tri-intersection entities, but can be applied to them providing that the arguments encapsulate any necessary references.
 * The difference between IntersectionEntityHandler and IntersectionCollectionHandler is mostly one of presentation/perspective.
 * CollectionEntity implies that from a pool of items, we are collecting a subset, potentially with metadata about the inclusion of each item in the set.
 * IntersectionEntity implies that from two pools of items, we want store metadata about the cross-product. Hence, the spreadsheet terminology.
 * */

public abstract class AbstractIntersectionService<
        RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>,
        W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<RowIdClass, I>,
        ColumnEntity extends Identifiable<I>,
        I
        >
        extends AbstractBaseService<CellEntity, W, Long>
        implements IntersectionService<RowEntity, RowIdClass, CellEntity, W, ColumnEntity, I> {

    @org.jetbrains.annotations.NotNull
    public static AtomicLong getTransientIdCounter() {
        return new AtomicLong(TRANSIENT_ID_OFFSET);
    }

    @Override
    protected Function<W, CellEntity> getEntityCreateAndSaveFunction() {
        return dto -> getRepository().save(getEntityCreationFunction().apply(dto));
    }

    protected abstract BiFunction<ColumnEntity, RowEntity, CellEntity> getIntersectionMapper();

    protected abstract JpaRepository<RowEntity, RowIdClass> getRowEntityUJpaRepository();

    protected abstract JpaRepository<ColumnEntity, I> getColumnEntityJpaRepository();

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
                (dto, cellEntity) -> getPuttingFunction().apply(dto, cellEntity)
        );
    }

    protected IntersectionEntityHandler<RowEntity, RowIdClass, CellEntity, W, ColumnEntity, I> getIntersectionHandler() {
        return new IntersectionEntityHandler<>(
                getRowEntityUJpaRepository(),
                getColumnEntityJpaRepository(),
                getRepository()
        );
    }

    @Override
    public List<W> updateEntitiesFromDtoList(List<W> ws) {
        Map<Boolean, List<W>> isExistingAlreadyMap = ws.stream().collect(Collectors.partitioningBy(w -> w.getId() < TRANSIENT_ID_OFFSET));
        return getIntersectionHandler().getPatchedIntersectionEntityDtos(
                isExistingAlreadyMap,
                getSaveTransientEntityPredicate(),
                getIntersectionMapper(),
                (entity, dto) -> getPuttingFunction().apply(entity, dto)
        );
    }

    protected abstract Predicate<W> getSaveTransientEntityPredicate();

    @Override
    public void deleteEntitiesFromIdList(List<Long> dtoList) {
        getRepository().deleteAllByIdInBatch(dtoList);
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

    @org.jetbrains.annotations.NotNull
    private Specification<CellEntity> getSpecificationInColumnList(List<I> columnIdList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get(getEntityBFieldName()).get("id"), columnIdList);
    }

    @org.jetbrains.annotations.NotNull
    private Specification<CellEntity> getSpecificationInRowList(List<RowIdClass> rowIdList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get(getEntityAFieldName()).get("id"), rowIdList);
    }

    abstract protected String  getEntityBFieldName();

    @org.jetbrains.annotations.NotNull
    private Map<RowIdClass, List<W>> getDtoMapGroupedByU(List<CellEntity> cellEntityList) {
        return cellEntityList.stream().map(CellEntity::convertToDto).collect(Collectors.groupingBy(W::getIdEntityA));
    }

    abstract protected String getEntityAFieldName();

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
}
