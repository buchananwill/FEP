package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Utils.Specifications.WorkTaskTypeSpec;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class WorkTaskTypeBatchService extends AbstractBatchService<
        WorkTaskType,
        WorkTaskTypeDto,
        Long> {

    private final WorkTaskTypeService workTaskTypeService;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;

    private final ValidationTypeRepository validationTypeRepository;

    public WorkTaskTypeBatchService(WorkTaskTypeService workTaskTypeService, WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, ValidationTypeRepository deliveryValidationTypeRepository) {
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.validationTypeRepository = deliveryValidationTypeRepository;

    }



    private Map<Long, WorkTaskType> createNewWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {

        Map<Long, ValidationType> idToValidationTypeMap = getIdToValidationTypeMap(workTaskTypeDtoList);
        Map<Long, KnowledgeDomain> idToKnowledgeDomainMap = getIdToKnowledgeDomainMap(workTaskTypeDtoList);
        Map<Long, KnowledgeLevel> idToKnowledgeLevelMap = getIdToKnowledgeLevelMap(workTaskTypeDtoList);
        Map<Long, WorkTaskType> newWorkTaskTypeMap = new HashMap<>();
        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkTaskType newWorkTaskType = new WorkTaskType(
                    workTaskTypeService.findOrCreateName(workTaskTypeDto.getName()),
                    idToKnowledgeDomainMap.get(workTaskTypeDto.getKnowledgeDomainId()),
                    idToKnowledgeLevelMap.get(workTaskTypeDto.getKnowledgeLevelId()),
                    idToValidationTypeMap.get(workTaskTypeDto.getDeliveryValidationTypeId())
            );

            newWorkTaskTypeMap.put(workTaskTypeDto.getId(), newWorkTaskType);
        }
        return newWorkTaskTypeMap;
    }



    @Transactional
    public List<WorkTaskTypeDto> findWithAndFilters(Long knowledgeLevelSeriesId, Long knowledgeDomainId, Integer knowledgeLevelOrdinal, Long validationTypeId) {
        Specification<WorkTaskType> spec = Specification.where(null);
        spec = spec.and(WorkTaskTypeSpec.hasKnowledgeLevelSeriesId(knowledgeLevelSeriesId))
                .and(WorkTaskTypeSpec.hasKnowledgeLevelOrdinal(knowledgeLevelOrdinal))
                .and(WorkTaskTypeSpec.hasKnowledgeDomainId(knowledgeDomainId))
                .and(WorkTaskTypeSpec.hasValidationTypeId(validationTypeId));
        List<WorkTaskType> workTaskTypeList = workTaskTypeRepository.findAll(spec);
        return workTaskTypeList.stream().map(WorkTaskType::convertToDto).toList();
    }


    private @NotNull Map<Long, KnowledgeLevel> getIdToKnowledgeLevelMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> knowledgeLevelIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getKnowledgeLevelId).distinct().toList();
        List<KnowledgeLevel> allById = knowledgeLevelRepository.findAllById(knowledgeLevelIdList);
        return MappingFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, KnowledgeDomain> getIdToKnowledgeDomainMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> knowledgeDomainIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getKnowledgeDomainId).distinct().toList();
        List<KnowledgeDomain> allById = knowledgeDomainRepository.findAllById(knowledgeDomainIdList);
        return MappingFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, ValidationType> getIdToValidationTypeMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> deliveryValidationTypeIds = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getDeliveryValidationTypeId).distinct().toList();
        List<ValidationType> allById = validationTypeRepository.findAllById(deliveryValidationTypeIds);
        return MappingFunctions.mapIdsToEntities(allById);
    }

    @Override
    public List<WorkTaskTypeDto> updateEntitiesFromDtoListAndSave(List<WorkTaskTypeDto> workTaskTypeDtos) {
        return updateEntities(workTaskTypeDtos).stream().map(WorkTaskType::convertToDto).toList();
    }

    @Override
    protected @NotNull List<WorkTaskType> updateEntities(List<WorkTaskTypeDto> workTaskTypeDtos) {
        return updateWorkTaskTypesFromDtoList(workTaskTypeDtos);
    }

    /**
     * Only updates the name, because all other fields are treated as immutable.
     * */
    private List<WorkTaskType> updateWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> existingWorkTaskTypeIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getId).distinct().toList();
        List<WorkTaskType> allById = workTaskTypeRepository.findAllById(existingWorkTaskTypeIdList);
        Map<Long, WorkTaskType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(allById);

        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkTaskType workTaskType = longWorkTaskTypeMap.get(workTaskTypeDto.getId());
           workTaskType.setName(workTaskTypeDto.getName());
        }
        return allById;
    }

    @Override
    public @NotNull List<WorkTaskType> createAndSaveEntities(List<WorkTaskTypeDto> entityDto) {
        return createNewWorkTaskTypesFromDtoList(entityDto).values().stream().toList();
    }

    @Override
    protected AbstractBaseService<WorkTaskType, WorkTaskTypeDto, Long> getAbstractBaseService() {
        return workTaskTypeService;
    }

    public List<WorkTaskTypeDto> getWorkTaskTypesBySchemaIdList(List<UUID> uuidList) {
        return workTaskTypeRepository.findByWorkProjectSeriesSchemaIdList(uuidList).stream().map(WorkTaskType::convertToDto).toList();
    }
}
