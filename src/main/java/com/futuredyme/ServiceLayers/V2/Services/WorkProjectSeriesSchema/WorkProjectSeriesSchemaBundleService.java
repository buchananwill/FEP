package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkSeriesSchemaBundleLeanDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleItemRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesSchemaBundleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkProjectSeriesSchemaBundleService extends AbstractCollectionBatchService<
        WorkSeriesSchemaBundle, Long, WorkSeriesBundleItem, WorkProjectSeriesSchema, UUID, WorkSeriesSchemaBundleLeanDto> {
    private final WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository;

    private final WorkSeriesBundleItemRepository workSeriesBundleItemRepository;

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public WorkProjectSeriesSchemaBundleService(WorkSeriesSchemaBundleRepository workSeriesSchemaBundleRepository, WorkSeriesBundleItemRepository workSeriesBundleItemRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.workSeriesSchemaBundleRepository = workSeriesSchemaBundleRepository;
        this.workSeriesBundleItemRepository = workSeriesBundleItemRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaRepository<WorkSeriesSchemaBundle, Long> getRepository() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSeriesSchemaBundle> getSpecificationExecutor() {
        return workSeriesSchemaBundleRepository;
    }

    @Override
    protected Function<WorkSeriesSchemaBundleLeanDto, WorkSeriesSchemaBundle> getEntityCreationWithoutItemsFunction() {
        return (workSeriesSchemaBundleLeanDto -> new WorkSeriesSchemaBundle(workSeriesSchemaBundleLeanDto.getName()));
    }

    @Override
    protected JpaRepository<WorkSeriesBundleItem, Long> getItemRepository() {
        return workSeriesBundleItemRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkSeriesBundleItem> getItemExecutor() {
        return workSeriesBundleItemRepository;
    }

    @Override
    protected Specification<WorkSeriesBundleItem> getCollectionIdItemSpecification(List<Long> idList) {
        return SpecificationUtils.createSpecificationIn(workSeriesBundleItemRoot -> workSeriesBundleItemRoot.get("workSeriesSchemaBundle").get("id"), idList);
    }

    @Override
    protected BiFunction<WorkSeriesSchemaBundle, WorkProjectSeriesSchema, WorkSeriesBundleItem> getCollectionElementItemMapper() {
        return (WorkSeriesBundleItem::new);
    }

    @Override
    protected PatchFromDto<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleLeanDto> getPutEntityItselfFunction() {
        return ((workSeriesSchemaBundle, workSeriesSchemaBundleLeanDto) -> {
            if (!workSeriesSchemaBundle.getName().equals(workSeriesSchemaBundleLeanDto.getName())) {
                workSeriesSchemaBundle.setName(workSeriesSchemaBundleLeanDto.getName());
            }
            return workSeriesSchemaBundle;
        });
    }

    @Override
    protected Function<Map<WorkSeriesSchemaBundle, List<WorkSeriesBundleItem>>, List<WorkSeriesSchemaBundleLeanDto>> getMapToDtoListFunction() {
        return (workSeriesSchemaBundleListMap -> workSeriesSchemaBundleListMap.keySet()
                .stream()
                .map(workSeriesSchemaBundle -> new WorkSeriesSchemaBundleLeanDto(
                        workSeriesSchemaBundle.getId(),
                        workSeriesSchemaBundle.getName(),
                        workSeriesSchemaBundleListMap.get(workSeriesSchemaBundle).stream().map(workSeriesBundleItem -> workSeriesBundleItem.getWorkProjectSeriesSchema().getId()).map(UUID::toString).toList()
                )).toList());
    }

    @Transactional
    public List<WorkSeriesSchemaBundleLeanDto> getBundlesByItemSchemaIdList(List<UUID> schemaIdList) {
        List<WorkSeriesBundleItem> byWorkProjectSeriesSchemaIdIn = workSeriesBundleItemRepository.findByWorkProjectSeriesSchema_IdIn(schemaIdList);
        return byWorkProjectSeriesSchemaIdIn.stream().collect(Collectors.groupingBy(
                WorkSeriesBundleItem::getWorkSeriesSchemaBundle
        )).entrySet().stream().map(WorkSeriesSchemaBundleLeanDto::extract).toList();
    }
}
