package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

import static com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;

public class IntersectionEntityHandler<RowEntity extends Identifiable<U>, U, CellEntity extends SelfSerializing<CellEntity, W, Long>, W extends DtoWrapper<CellEntity, W, Long>, ColumnEntity extends Identifiable<I>, I> {

    private final JpaRepository<ColumnEntity, I> columnEntityJpaRepository;

    private final JpaRepository<RowEntity, U> rowEntityUJpaRepository;

    private final JpaRepository<CellEntity, Long> cellEntityLongJpaRepository;

    private final BiFunction<ColumnEntity, CellEntity, Boolean> columnAlignmentBiPredicate;

    public IntersectionEntityHandler(JpaRepository<RowEntity, U> rowEntityUJpaRepository, JpaRepository<ColumnEntity, I> columnEntityJpaRepository, JpaRepository<CellEntity, Long> cellEntityLongJpaRepository, BiFunction<ColumnEntity, CellEntity, Boolean> columnAlignmentBiPredicate) {
        this.rowEntityUJpaRepository = rowEntityUJpaRepository;
        this.columnEntityJpaRepository = columnEntityJpaRepository;
        this.cellEntityLongJpaRepository = cellEntityLongJpaRepository;
        this.columnAlignmentBiPredicate = columnAlignmentBiPredicate;
    }

    public List<W> createIntersectionEntitiesFromDtoList(List<W> dtoList, BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper, Function<W, I> columnIdPath, Function<W, U> rowIdPath, BiConsumer<W, CellEntity> patchingFunction) {
        Map<I, ColumnEntity> iColumnEntityMap = MappingFunctions.mapIdsToEntities(columnEntityJpaRepository.findAllById(dtoList.stream().map(columnIdPath).toList()));
        Map<U, RowEntity> uRowEntityMap = MappingFunctions.mapIdsToEntities(rowEntityUJpaRepository.findAllById(dtoList.stream().map(rowIdPath).toList()));
        List<CellEntity> newEntityList = new ArrayList<>();
        for (W w : dtoList) {
            if (w.getId() < TRANSIENT_ID_OFFSET) continue;
            ColumnEntity columnEntity = iColumnEntityMap.get(columnIdPath.apply(w));
            RowEntity rowEntity = uRowEntityMap.get(rowIdPath.apply(w));
            CellEntity newCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
            patchingFunction.accept(w, newCellEntity);
            newEntityList.add(newCellEntity);
        }
        cellEntityLongJpaRepository.saveAll(newEntityList);
        return newEntityList.stream().map(CellEntity::convertToDto).toList();
    }

    /**
     * Inserts transient entities in place of null values for the cross-product.
     * */
    public Map<U, List<W>> buildTable(@NotNull Map<RowEntity, List<CellEntity>> map, @NotNull List<U> rowIdList, List<I> columnIdList, @NotNull BiFunction<ColumnEntity, RowEntity, CellEntity> intersectionMapper) {
        Map<I, ColumnEntity> iColumnEntityMap = MappingFunctions.mapIdsToEntities((columnEntityJpaRepository.findAllById(columnIdList)));
        Map<U, RowEntity> uRowEntityMap = MappingFunctions.mapIdsToEntities(rowEntityUJpaRepository.findAllById(rowIdList));
        Map<U, List<W>> dtoMap = new HashMap<>();
        for (U rowId : rowIdList) {
            RowEntity rowEntity = uRowEntityMap.get(rowId);
            List<CellEntity> cellEntityList = Optional.ofNullable(map.get(rowEntity)).orElse(new ArrayList<>());

            List<W> dtoList = new ArrayList<>();

            int nextCellIndex = 0;
            for (I columnEntityId : columnIdList) {
                ColumnEntity columnEntity = iColumnEntityMap.get(columnEntityId);
                if (nextCellIndex < cellEntityList.size()) {
                    CellEntity cellEntity = cellEntityList.get(nextCellIndex);
                    if (this.columnAlignmentBiPredicate.apply(columnEntity, cellEntity)) {
                        W w = cellEntity.convertToDto();
                        dtoList.add(w);
                        nextCellIndex++;
                        continue;
                    }
                }
                CellEntity transientCellEntity = intersectionMapper.apply(columnEntity, rowEntity);
                dtoList.add(transientCellEntity.convertToDto());
            }
            dtoMap.put(rowEntity.getId(), dtoList);
        }
        return dtoMap;
    }
}
