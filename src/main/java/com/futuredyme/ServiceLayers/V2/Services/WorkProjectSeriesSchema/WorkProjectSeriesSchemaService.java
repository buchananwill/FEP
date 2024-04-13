package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.DeliveryAllocationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class WorkProjectSeriesSchemaService extends AbstractCollectionBatchService<
        WorkProjectSeriesSchema,
        WorkProjectSeriesSchemaDto, UUID,
        DeliveryAllocation,
        WorkTaskType,
        Long
        > {

    protected Function<Root<WorkProjectSeriesSchema>, Path<WorkTaskType>> WORK_TASK_TYPE_PATH_FUNCTION = root -> root.get("workTaskType");

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    private final DeliveryAllocationRepository deliveryAllocationRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final WorkTaskTypeService workTaskTypeService;



    public WorkProjectSeriesSchemaService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, DeliveryAllocationRepository deliveryAllocationRepository, WorkTaskTypeRepository workTaskTypeRepository, WorkTaskTypeService workTaskTypeService) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.deliveryAllocationRepository = deliveryAllocationRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskTypeService = workTaskTypeService;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeriesSchema> getSpecificationExecutor() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected Function<WorkProjectSeriesSchemaDto, WorkProjectSeriesSchema> getEntityCreationWithoutItemsFunction() {
        return (workProjectSeriesSchemaDto -> {
            WorkTaskType orCreateType = workTaskTypeService.getOrCreateEntity(workProjectSeriesSchemaDto.workTaskType());
            return new WorkProjectSeriesSchema(orCreateType);
        });
    }

    @Override
    protected Specification<WorkProjectSeriesSchema> createSpecFromDto(WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto) {
        WorkTaskTypeDto workTaskTypeDto = workProjectSeriesSchemaDto.workTaskType();
        if (workTaskTypeDto!=null) {
            String name = workTaskTypeDto.getName();
            Long knowledgeDomainId = workTaskTypeDto.getKnowledgeDomainId();
            Long knowledgeLevelId = workTaskTypeDto.getKnowledgeLevelId();
            Integer knowledgeLevelLevelOrdinal = workTaskTypeDto.getKnowledgeLevelLevelOrdinal();
            Long deliveryValidationTypeId = workTaskTypeDto.getDeliveryValidationTypeId();
            Long serviceCategoryId = workTaskTypeDto.getServiceCategoryId();
            Specification<WorkProjectSeriesSchema> specificationName = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("name")), name);
            Specification<WorkProjectSeriesSchema> specificationDomainId = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("knowledgeDomain").get("id")), knowledgeDomainId);
            Specification<WorkProjectSeriesSchema> specificationLevelId = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("knowledgeLevel").get("id")), knowledgeLevelId);
            Specification<WorkProjectSeriesSchema> specificationLevelOrdinal = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("knowledgeLevel").get("levelOrdinal")), knowledgeLevelLevelOrdinal);
            Specification<WorkProjectSeriesSchema> specificationValidationTypeId = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("validationType").get("id")), deliveryValidationTypeId);
            Specification<WorkProjectSeriesSchema> specificationServiceCategoryId = SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION.andThen(node -> node.get("knowledgeDomain").get("serviceCategory").get("id")), serviceCategoryId);
            return specificationDomainId.and(specificationLevelId).and(specificationLevelOrdinal).and(specificationValidationTypeId).and(specificationServiceCategoryId).and(specificationName);
        } else {
            return SpecificationUtils.createSpecification(WORK_TASK_TYPE_PATH_FUNCTION, null);
        }
    }

    @Override
    protected JpaRepository<DeliveryAllocation, Long> getItemRepository() {
        return deliveryAllocationRepository;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getEntityReferencedRepository() {
        return workTaskTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<DeliveryAllocation> getItemExecutor() {
        return deliveryAllocationRepository;
    }

    @Override
    protected Specification<DeliveryAllocation> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("workProjectSeriesSchema").get("id"), idList);
    }

    @Override
    protected BiFunction<WorkProjectSeriesSchema, WorkTaskType, DeliveryAllocation> getCollectionElementItemMapper() {
        return (DeliveryAllocation::new);
    }

    @Override
    protected PatchFromDto<WorkProjectSeriesSchema, WorkProjectSeriesSchemaDto> getPutEntityItselfFunction() {
        return ((workProjectSeriesSchema, workProjectSeriesSchemaDto) -> {
            workProjectSeriesSchema.setWorkProjectBandwidth(workProjectSeriesSchemaDto.workProjectBandwidth());
            workProjectSeriesSchema.setName(workProjectSeriesSchemaDto.name());
            workProjectSeriesSchema.setShortCode(workProjectSeriesSchemaDto.shortCode());
            workProjectSeriesSchema.setUserToProviderRatio(workProjectSeriesSchemaDto.userToProviderRatio());
            return workProjectSeriesSchema;
        });
    }

    public List<WorkProjectSeriesSchemaDto> getWorkProjectSeriesSchemasByWorkTaskTypeIdList(List<Long> workTaskTypeIdList) {
        Specification<WorkProjectSeriesSchema> specificationInWorkTaskTypeIdList = SpecificationUtils.createSpecificationIn(root -> root.get("workTaskType").get("id"), workTaskTypeIdList);
        return getSpecificationExecutor().findAll(specificationInWorkTaskTypeIdList).stream().map(WorkProjectSeriesSchema::convertToDto).toList();
    }

    @Override
    protected Function<Map<WorkProjectSeriesSchema, List<DeliveryAllocation>>, List<WorkProjectSeriesSchemaDto>> getMapToDtoListFunction() {
        return map -> map.keySet().stream().map(WorkProjectSeriesSchema::convertToDto).toList();
    }
}
