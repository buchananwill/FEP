package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.ServiceLayers.Controllers.Generic.WorkTaskTypeClosureRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDtoPutRequestBody;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoSaver;
import com.futuredyme.ServiceLayers.Services.Processing.GraphFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class WorkTaskTypeService {

    private final GraphDtoSaver<WorkTaskType, WorkTaskTypeClosure, WorkTaskTypeDto> graphDtoSaver;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;

    private final ServiceCategoryRepository serviceCategoryRepository;

    private final WorkTaskTypeClosureRepository workTaskTypeClosureRepository;

    private final ValidationTypeRepository validationTypeRepository;

    private final WorkTaskRepository workTaskRepository;

    public WorkTaskTypeService(WorkTaskTypeRepository workTaskTypeRepository, KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, ServiceCategoryRepository serviceCategoryRepository, WorkTaskTypeClosureRepository workTaskTypeClosureRepository, ValidationTypeRepository deliveryValidationTypeRepository, WorkTaskRepository workTaskRepository) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.workTaskTypeClosureRepository = workTaskTypeClosureRepository;
        this.validationTypeRepository = deliveryValidationTypeRepository;
        this.workTaskRepository = workTaskRepository;

        graphDtoSaver = new GraphDtoSaver<>(workTaskTypeClosureRepository, workTaskTypeRepository, this::createNewWorkTaskTypesFromDtoList, this::updateWorkTaskTypesFromDtoList);
    }

    private Map<Long, WorkTaskType> createNewWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {

        Map<Long, ValidationType> idToValidationTypeMap = getIdToValidationTypeMap(workTaskTypeDtoList);
        Map<Long, KnowledgeDomain> idToKnowledgeDomainMap = getIdToKnowledgeDomainMap(workTaskTypeDtoList);
        Map<Long, KnowledgeLevel> idToKnowledgeLevelMap = getIdToKnowledgeLevelMap(workTaskTypeDtoList);
        Map<Long, ServiceCategory> idToServiceCategoryMap = getIdToServiceCategoryMap(workTaskTypeDtoList);
        Map<Long, WorkTaskType> newWorkTaskTypeMap = new HashMap<>();
        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkTaskType newWorkTaskType = new WorkTaskType.Builder()
                    .setName(workTaskTypeDto.getName())
                    .setKnowledgeDomain(idToKnowledgeDomainMap.get(workTaskTypeDto.getKnowledgeDomainId()))
                    .setKnowledgeLevel(idToKnowledgeLevelMap.get(workTaskTypeDto.getKnowledgeLevelId()))
                    .setDeliveryValidationType(idToValidationTypeMap.get(workTaskTypeDto.getDeliveryValidationTypeId()))
                    .setServiceCategory(idToServiceCategoryMap.get(workTaskTypeDto.getServiceCategoryId()))
                    .build();
            newWorkTaskTypeMap.put(workTaskTypeDto.getId(), newWorkTaskType);
        }
        return newWorkTaskTypeMap;
    }


    private @NotNull Map<Long, ServiceCategory> getIdToServiceCategoryMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> serviceCategoryIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getServiceCategoryId).distinct().toList();
        List<ServiceCategory> allById = serviceCategoryRepository.findAllById(serviceCategoryIdList);
        return GraphFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, KnowledgeLevel> getIdToKnowledgeLevelMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> knowledgeLevelIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getKnowledgeLevelId).distinct().toList();
        List<KnowledgeLevel> allById = knowledgeLevelRepository.findAllById(knowledgeLevelIdList);
        return GraphFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, KnowledgeDomain> getIdToKnowledgeDomainMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> knowledgeDomainIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getKnowledgeDomainId).distinct().toList();
        List<KnowledgeDomain> allById = knowledgeDomainRepository.findAllById(knowledgeDomainIdList);
        return GraphFunctions.mapIdsToEntities(allById);
    }

    private @NotNull Map<Long, ValidationType> getIdToValidationTypeMap(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> deliveryValidationTypeIds = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getDeliveryValidationTypeId).distinct().toList();
        List<ValidationType> allById = validationTypeRepository.findAllById(deliveryValidationTypeIds);
        return GraphFunctions.mapIdsToEntities(allById);
    }

    /**
     * Only updates the name, because all other fields are treated as immutable.
     * */
    private List<WorkTaskType> updateWorkTaskTypesFromDtoList(List<WorkTaskTypeDto> workTaskTypeDtoList) {
        List<Long> existingWorkTaskTypeIdList = workTaskTypeDtoList.stream().map(WorkTaskTypeDto::getId).distinct().toList();
        List<WorkTaskType> allById = workTaskTypeRepository.findAllById(existingWorkTaskTypeIdList);
        Map<Long, WorkTaskType> longWorkTaskTypeMap = GraphFunctions.mapIdsToEntities(allById);

        for (WorkTaskTypeDto workTaskTypeDto : workTaskTypeDtoList) {
            WorkTaskType workTaskType = longWorkTaskTypeMap.get(workTaskTypeDto.getId());
           workTaskType.setName(workTaskTypeDto.getName());
        }
        return allById;
    }

    @Transactional
    public List<WorkTaskTypeDto> getWorkTaskTypesByServiceCategoryAndKnowledgeLevelOrdinal(Long serviceCategoryId, Integer levelOrdinal) {
        List<WorkTaskType> workTaskTypes = workTaskTypeRepository.findByServiceCategory_IdAndKnowledgeLevel_LevelOrdinalOrderByNameAsc(serviceCategoryId, levelOrdinal);
        return workTaskTypes.stream().map(WorkTaskTypeDto::new).toList();
    }

    @Transactional
    public GraphDto<WorkTaskTypeDto> getWorkTaskTypeDtoGraphDto(String typeNameLike) {
        List<WorkTaskType> teachingLessonTypes = workTaskTypeRepository.findByNameLikeIgnoreCase(String.format("%%%s%%", typeNameLike))
                .stream()
//                .filter(wtt -> !wtt.getClosuresAsParent().stream()
//                        .map(WorkTaskTypeClosure::getChild)
//                        .map(WorkTaskType::getWorkProjectSeriesSchemas)
//                        .flatMap(Collection::stream)
//                        .toList().isEmpty())
                .toList();


        Function<WorkTaskType, WorkTaskTypeDto> dtoMapper = WorkTaskType::convertToDto;
        GraphDtoBuilder<WorkTaskType, WorkTaskTypeClosure, WorkTaskTypeDto> workTaskTypeGraphDtoBuilder = new GraphDtoBuilder<>();
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphDtoBuilder.getGraphDto(teachingLessonTypes);
        return graphDto;
    }
    @Transactional
    public GraphDto<WorkTaskTypeDto> putWorkTaskTypeGraphDto(GraphDtoPutRequestBody<WorkTaskTypeDto> graphDtoPutRequestBody) {
        workTaskTypeClosureRepository.deleteAllById(graphDtoPutRequestBody.getDeletedClosureIdList());
        workTaskTypeRepository.deleteAllById(graphDtoPutRequestBody.getDeletedNodeIdList());
        return graphDtoSaver.putGraphDto(graphDtoPutRequestBody.getGraphDto());
    }
}
