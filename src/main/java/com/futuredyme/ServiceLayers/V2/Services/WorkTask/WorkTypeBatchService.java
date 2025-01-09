package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkTypeBatchService extends AbstractBatchService<
        WorkType,
        WorkTypeDto
        > {

    private final WorkTypeService workTypeService;

    private final WorkTypeRepository workTypeRepository;

    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;

    private final ValidationTypeRepository validationTypeRepository;

    public WorkTypeBatchService(WorkTypeService workTypeService, WorkTypeRepository workTypeRepository, KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, ValidationTypeRepository deliveryValidationTypeRepository) {
        this.workTypeService = workTypeService;
        this.workTypeRepository = workTypeRepository;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.validationTypeRepository = deliveryValidationTypeRepository;

    }



    private Map<Long, WorkType> createNewWorkTaskTypesFromDtoList(List<WorkTypeDto> workTypeDtoList) {

        Map<Long, KnowledgeDomain> idToKnowledgeDomainMap = getIdToKnowledgeDomainMap(workTypeDtoList);
        Map<Long, KnowledgeLevel> idToKnowledgeLevelMap = getIdToKnowledgeLevelMap(workTypeDtoList);
        Map<Long, WorkType> newWorkTypeMap = new HashMap<>();
        for (WorkTypeDto workTypeDto : workTypeDtoList) {
            WorkType newWorkType = new WorkType(
                    workTypeService.findOrCreateName(workTypeDto.getName()),
                    idToKnowledgeDomainMap.get(workTypeDto.getKnowledgeDomainId()),
                    idToKnowledgeLevelMap.get(workTypeDto.getKnowledgeLevelId())
            );

            newWorkTypeMap.put(workTypeDto.getId(), newWorkType);
        }
        return newWorkTypeMap;
    }


    private @NotNull Map<Long, KnowledgeLevel> getIdToKnowledgeLevelMap(List<WorkTypeDto> workTypeDtoList) {
        List<Long> knowledgeLevelIdList = workTypeDtoList.stream().map(WorkTypeDto::getKnowledgeLevelId).distinct().toList();
        List<KnowledgeLevel> allById = knowledgeLevelRepository.findAllById(knowledgeLevelIdList);
        return MappingFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, KnowledgeDomain> getIdToKnowledgeDomainMap(List<WorkTypeDto> workTypeDtoList) {
        List<Long> knowledgeDomainIdList = workTypeDtoList.stream().map(WorkTypeDto::getKnowledgeDomainId).distinct().toList();
        List<KnowledgeDomain> allById = knowledgeDomainRepository.findAllById(knowledgeDomainIdList);
        return MappingFunctions.mapIdsToEntities(allById);
    }

    @Override
    public List<WorkTypeDto> updateEntitiesFromDtoListAndSave(List<WorkTypeDto> workTypeDtos) {
        return updateEntities(workTypeDtos).stream().map(WorkType::convertToDto).toList();
    }

    @Override
    protected @NotNull List<WorkType> updateEntities(List<WorkTypeDto> workTypeDtos) {
        return updateWorkTaskTypesFromDtoList(workTypeDtos);
    }

    /**
     * Only updates the name, because all other fields are treated as immutable.
     * */
    private List<WorkType> updateWorkTaskTypesFromDtoList(List<WorkTypeDto> workTypeDtoList) {
        List<Long> existingWorkTaskTypeIdList = workTypeDtoList.stream().map(WorkTypeDto::getId).distinct().toList();
        List<WorkType> allById = workTypeRepository.findAllById(existingWorkTaskTypeIdList);
        Map<Long, WorkType> longWorkTaskTypeMap = MappingFunctions.mapIdsToEntities(allById);

        for (WorkTypeDto workTypeDto : workTypeDtoList) {
            WorkType workType = longWorkTaskTypeMap.get(workTypeDto.getId());
           workType.setWorkTypeCategory(workTypeDto.getName());
        }
        return allById;
    }

    @Override
    public @NotNull List<WorkType> createAndSaveEntities(List<WorkTypeDto> entityDto) {
        return createNewWorkTaskTypesFromDtoList(entityDto).values().stream().toList();
    }

    @Override
    protected AbstractBaseService<WorkType, WorkTypeDto> getAbstractBaseService() {
        return workTypeService;
    }

}
