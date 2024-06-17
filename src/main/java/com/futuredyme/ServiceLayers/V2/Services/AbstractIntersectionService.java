package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.SetEntityHandler;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

public abstract class AbstractIntersectionService<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>, W extends DtoWrapper<CellEntity, W, Long> & IntersectionDto<RowIdClass, ColumnIdClass>, RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        ColumnEntity extends Identifiable<ColumnIdClass>,
        ColumnIdClass
        >
        extends AbstractBaseService<CellEntity, W, Long> implements IntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, ColumnIdClass> {

    @org.jetbrains.annotations.NotNull
    public static AtomicLong getTransientIdCounter() {
        return new AtomicLong(TRANSIENT_ID_OFFSET);
    }


    protected abstract JpaRepository<RowEntity, RowIdClass> getRowEntityUJpaRepository();

    protected abstract JpaRepository<ColumnEntity, ColumnIdClass> getColumnEntityJpaRepository();



    protected SetEntityHandler<RowEntity, RowIdClass, CellEntity, W, ColumnEntity, ColumnIdClass> getIntersectionHandler() {
        return new SetEntityHandler<>(
                getRowEntityUJpaRepository(),
                getColumnEntityJpaRepository(),
                getRepository()
        );
    }


    protected abstract Predicate<W> getSaveTransientEntityPredicate();

    @Override
    public void deleteEntitiesFromIdList(List<Long> idList) {
        getRepository().deleteAllByIdInBatch(idList);
    }



    @org.jetbrains.annotations.NotNull
    protected Specification<CellEntity> getSpecificationInColumnList(List<ColumnIdClass> columnIdList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get(getEntityBFieldName()).get("id"), columnIdList);
    }
    abstract protected String  getEntityBFieldName();

    @org.jetbrains.annotations.NotNull
    protected Specification<CellEntity> getSpecificationInRowList(List<RowIdClass> rowIdList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get(getEntityAFieldName()).get("id"), rowIdList);
    }
    abstract protected String getEntityAFieldName();


    @org.jetbrains.annotations.NotNull
    protected Map<RowIdClass, List<W>> getDtoMapGroupedByU(List<CellEntity> cellEntityList) {
        return cellEntityList.stream().map(CellEntity::convertToDto).collect(Collectors.groupingBy(W::getIdEntityA));
    }

    @Override
    protected Specification<CellEntity> createSpecFromDto(W w) {
        List<RowIdClass> rowIdClasses = Optional.ofNullable(w.getIdEntityA()).map(List::of).orElse(new ArrayList<>());
        List<ColumnIdClass> columnIdClasses = Optional.ofNullable(w.getIdEntityB()).map(List::of).orElse(new ArrayList<>());
        return getSpecificationInColumnList(columnIdClasses).and(getSpecificationInRowList(rowIdClasses));
    }
}
