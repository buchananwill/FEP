package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkTaskTypeBatchService extends AbstractBatchService<
        WorkType,
        WorkTaskTypeDto
        > {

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



    private Map<Long, WorkType> createNewWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {

        Map<Long, KnowledgeDomain> idToKnowledgeDomainMap = getIdToKnowledgeDomainMap(workTaskTypeDtoList);
        Map<Long, KnowledgeLevel> idToKnowledgeLevelMap = getIdToKnowledgeLevelMap(workTaskTypeDtoList);
        Map<Long, WorkType> newWorkTaskTypeMap = new HashMap<>();
        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkType newWorkType = new WorkType(
                    workTaskTypeService.findOrCreateName(workTaskTypeDto.getName()),
                    idToKnowledgeDomainMap.get(workTaskTypeDto.getKnowledgeDomainId()),
                    idToKnowledgeLevelMap.get(workTaskTypeDto.getKnowledgeLevelId())
            );

            newWorkTaskTypeMap.put(workTaskTypeDto.getId(), newWorkType);
        }
        return newWorkTaskTypeMap;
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

    @Override
    public List<WorkTaskTypeDto> updateEntitiesFromDtoListAndSave(List<WorkTaskTypeDto> workTaskTypeDtos) {
        return updateEntities(workTaskTypeDtos).stream().map(WorkType::convertToDto).toList();
    }

    @Override
    protected @NotNull List<WorkType> updateEntities(List<WorkTaskTypeDto> workTaskTypeDtos) {
        return updateWorkTaskTypesFromDtoList(workTaskTypeDtos);
    }

    /**
     * Only updates the name, because all other fields are treated as immutable.
     * */
    private List<WorkType> updateWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> existingWorkTaskTypeIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getId).distinct().toList();
        List<WorkType> allById = workTaskTypeRepository.findAllById(existingWorkTaskTypeIdList);
        Map<Long, WorkType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(allById);

        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkType workType = longWorkTaskTypeMap.get(workTaskTypeDto.getId());
           workType.setName(workTaskTypeDto.getName());
        }
        return allById;
    }

    @Override
    public @NotNull List<WorkType> createAndSaveEntities(List<WorkTaskTypeDto> entityDto) {
        return createNewWorkTaskTypesFromDtoList(entityDto).values().stream().toList();
    }

    @Override
    protected AbstractBaseService<WorkType, WorkTaskTypeDto> getAbstractBaseService() {
        return workTaskTypeService;
    }

}
