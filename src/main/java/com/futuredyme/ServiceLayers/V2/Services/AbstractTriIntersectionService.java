package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.TriIntersectionService;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractTriIntersectionService<
        CellEntity extends SelfSerializing<CellEntity, W, Long> & IntersectionEntityRead<RowEntity, ColumnEntity> & IdSettable<Long>, 
        W extends DtoWrapper<CellEntity, W, Long> & TriIntersectionDto<RowIdClass, ColumnIdClass, LayerIdClass>, 
        RowEntity extends Identifiable<RowIdClass>,
        RowIdClass,
        ColumnEntity extends Identifiable<ColumnIdClass>,
        ColumnIdClass,
        Layer extends Identifiable<LayerIdClass>,
        LayerIdClass
        > extends AbstractIntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, ColumnIdClass> 
        implements TriIntersectionService<CellEntity, W, RowEntity, RowIdClass, ColumnEntity, ColumnIdClass, Layer, LayerIdClass> {

    public static Long _16_BIT_RANGE = 1L << 16;
    public static Long _32_BIT_RANGE = 1L << 32;

    protected abstract JpaRepository<Layer, LayerIdClass> getLayerRepository();
    
    protected abstract BiFunction<ColumnEntity, RowEntity, CellEntity> getIntersectionMapper(Layer layerContext);

    @Override
    protected Function<W, CellEntity> getEntityCreationFunction() {
        return (w -> {
            Layer layer = getLayerRepository().getReferenceById(w.getIdEntityC());
            BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper = getIntersectionMapper(layer);
            RowEntity rowEntity = getRowEntityUJpaRepository().getReferenceById(w.getIdEntityA());
            ColumnEntity columnEntity = getColumnEntityJpaRepository().getReferenceById(w.getIdEntityB());
            return intersectionMapper.apply(columnEntity, rowEntity);
        });
    }

    @Override
    public List<W> createSaveAndFlushEntitiesFromDtoList(List<W> dtoList) {
        List<CellEntity> cellEntities = createAndSaveEntities(dtoList);
        return cellEntities.stream().map(CellEntity::convertToDto).toList();

    }

    @Override
    @org.jetbrains.annotations.NotNull
    public List<CellEntity> createAndSaveEntities(List<W> dtoList) {
        Function<Map.Entry<Layer, List<W>>, List<CellEntity>> layerMapper = entry -> getIntersectionHandler().createAndSaveCellEntities(
                entry.getValue(),
                getIntersectionMapper(entry.getKey()),
                (dto, cellEntity) -> getPatchingFunction().apply(dto, cellEntity));

        return applyLayerMapper(dtoList, layerMapper);
    }


    @org.jetbrains.annotations.NotNull
    private List<CellEntity> applyLayerMapper(List<W> dtoList, Function<Map.Entry<Layer, List<W>>, List<CellEntity>> layerMapper) {
        Map<LayerIdClass, List<W>> layerIdList = dtoList.stream().collect(Collectors.groupingBy(W::getIdEntityC));
        Map<LayerIdClass, Layer> layerIdClassLayerMap = MappingFunctions.mapIdsToEntities(getLayerRepository().findAllById(layerIdList.keySet()));
        Map<Layer, List<W>> layerToListMap = MappingFunctions.joinMapsOnCommonKey(layerIdClassLayerMap, layerIdList);

        List<CellEntity> list = layerToListMap.entrySet().stream().map(layerMapper).flatMap(Collection::stream).toList();
//        JpaRepository<CellEntity, Long> repository = getRepository();
        return list;
    }

    @Transactional
    @Override
    public List<W> updateEntitiesFromDtoListAndSave(List<W> ws) {
        Function<Map.Entry<Layer, List<W>>, List<CellEntity>> layerMapper = entry -> {
            Set<Long> existingCellIds = new HashSet<>(getRepository().findAllById(entry.getValue().stream().map(W::getId).toList()).stream().map(CellEntity::getId).toList());
            Map<Boolean, List<W>> isExistingAlreadyMap = entry.getValue().stream().collect(Collectors.partitioningBy(w -> existingCellIds.contains(w.getId())));
                return getIntersectionHandler().patchAndCreateEntities(
                isExistingAlreadyMap,
                getSaveTransientEntityPredicate(),
                getIntersectionMapper(entry.getKey()),
                (entity, dto) -> getPatchingFunction().apply(entity, dto));

        };
        return applyLayerMapper(ws, layerMapper).stream().map(CellEntity::convertToDto).toList();
    }

    /**
     * Inserts transient entities in place of null values for the cross-product.
     * */
    
    @Override
    public Map<RowIdClass, List<W>> getIntersectionTable(@NotNull List<RowIdClass> rowIdList, List<ColumnIdClass> columnIdList, LayerIdClass layerId) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        Specification<CellEntity> specificationLayerId = getSpecificationLayerId(layerId);
        Layer layer = getLayerRepository().findById(layerId).orElseThrow();
        Map<RowEntity, List<CellEntity>> map = getEntitiesWithSpecification(specificationInRowList.and(specificationLayerId).and(specificationInColumnList)).stream().collect(Collectors.groupingBy(IntersectionEntityRead::getEntityA));
        return getIntersectionHandler().buildTable(map, rowIdList, columnIdList, getIntersectionMapper(layer));
    }

    protected Specification<CellEntity> getSpecificationLayerId(LayerIdClass layerId) {
        return SpecificationUtils.createSpecification(root -> root.get(getEntityCFieldName()).get("id"), layerId);
    }

    protected abstract String getEntityCFieldName();

    @Override
    public Map<RowIdClass, List<W>> getFilteredIntersectionLists(List<RowIdClass> rowIdList, List<ColumnIdClass> columnIdList, LayerIdClass layerId) {
        Specification<CellEntity> specificationInRowList = getSpecificationInRowList(rowIdList);
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        Specification<CellEntity> specificationLayerId = getSpecificationLayerId(layerId);
        Specification<CellEntity> combinedSpec = specificationInRowList.and(specificationInColumnList).and(specificationLayerId);
        List<CellEntity> cellEntityList = getEntitiesWithSpecification(combinedSpec);
        return getDtoMapGroupedByU(cellEntityList);
    }

    @Override
    public Map<RowIdClass, List<W>> getRowLists(List<RowIdClass> rowIdList, LayerIdClass layerId) {
        return getDtoMapGroupedByU(getEntitiesWithSpecification(getSpecificationInRowList(rowIdList)));
    }

    @Override
    public Map<RowIdClass, List<W>> getColumnLists(List<ColumnIdClass> columnIdList, LayerIdClass layerId) {
        Specification<CellEntity> specificationInColumnList = getSpecificationInColumnList(columnIdList);
        List<CellEntity> cellEntitiesWithSpecification = getEntitiesWithSpecification(specificationInColumnList);
        return getDtoMapGroupedByU(cellEntitiesWithSpecification);
    }


    
}
