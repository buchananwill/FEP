package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ValidationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTypeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WorkTypeBatchService extends AbstractBatchService<
        WorkType,
        WorkTypeDto
        > {

    private final WorkTypeService workTypeService;

    private final WorkTypeRepository workTypeRepository;

    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final WorkTypeCategoryRepository workTypeCategoryRepository;

    public WorkTypeBatchService(WorkTypeService workTypeService, WorkTypeRepository workTypeRepository, KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, ValidationTypeRepository deliveryValidationTypeRepository, WorkTypeCategoryRepository workTypeCategoryRepository) {
        this.workTypeService = workTypeService;
        this.workTypeRepository = workTypeRepository;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.workTypeCategoryRepository = workTypeCategoryRepository;
    }



    private Map<Long, WorkType> createNewWorkTypesFromDtoList(List<WorkTypeDto> workTypeDtoList) {

        Map<Long, KnowledgeDomain> idToKnowledgeDomainMap = getIdToKnowledgeDomainMap(workTypeDtoList);
        Map<Long, KnowledgeLevel> idToKnowledgeLevelMap = getIdToKnowledgeLevelMap(workTypeDtoList);
        Map<Long, WorkTypeCategory> idToWorkTypeCategoryMap = getIdToWorkTypeCategoryMap(workTypeDtoList);
        Map<Long, WorkType> newWorkTypeMap = new HashMap<>();
        for (WorkTypeDto workTypeDto : workTypeDtoList) {
            WorkType newWorkType = new WorkType(
                    idToWorkTypeCategoryMap.get(workTypeDto.getWorkTypeCategory().getId()),
                    idToKnowledgeDomainMap.get(workTypeDto.getKnowledgeDomainId()),
                    idToKnowledgeLevelMap.get(workTypeDto.getKnowledgeLevelId())
            );

            newWorkTypeMap.put(workTypeDto.getId(), newWorkType);
        }
        return newWorkTypeMap;
    }

    private Map<Long, WorkTypeCategory> getIdToWorkTypeCategoryMap(List<WorkTypeDto> workTypeDtoList) {
        Collection<Long> categoryIds = workTypeDtoList.stream().map(WorkTypeDto::getWorkTypeCategory).map(LongIdentifiable::getId).collect(Collectors.toSet());
        List<WorkTypeCategory> workTypeCategories = workTypeCategoryRepository.findAllById(categoryIds);
        return MappingFunctions.mapIdsToEntities(workTypeCategories);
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
        return updateWorkTypesFromDtoList(workTypeDtos);
    }

    /**
     * Only updates the name, because all other fields are treated as immutable.
     * */
    private List<WorkType> updateWorkTypesFromDtoList(List<WorkTypeDto> workTypeDtoList) {
        List<Long> existingWorkTypeIdList = workTypeDtoList.stream().map(WorkTypeDto::getId).distinct().toList();
        List<WorkType> allById = workTypeRepository.findAllById(existingWorkTypeIdList);
        Map<Long, WorkType> longWorkTypeMap = MappingFunctions.mapIdsToEntities(allById);
        Map<Long, WorkTypeCategory> idToWorkTypeCategoryMap = getIdToWorkTypeCategoryMap(workTypeDtoList);

        for (WorkTypeDto workTypeDto : workTypeDtoList) {
            WorkType workType = longWorkTypeMap.get(workTypeDto.getId());
           workType.setWorkTypeCategory(idToWorkTypeCategoryMap.get(workTypeDto.getWorkTypeCategory().getId()));
        }
        return allById;
    }

    @Override
    public @NotNull List<WorkType> createAndSaveEntities(List<WorkTypeDto> entityDto) {
        return createNewWorkTypesFromDtoList(entityDto).values().stream().toList();
    }

    @Override
    protected AbstractBaseService<WorkType, WorkTypeDto> getAbstractBaseService() {
        return workTypeService;
    }

}
