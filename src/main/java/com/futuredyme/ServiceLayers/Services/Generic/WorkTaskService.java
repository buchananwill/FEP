package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import com.futuredyme.ServiceLayers.Services.Processing.GraphDtoBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

@Service
public class WorkTaskService {

    private final WorkTaskTypeRepository workTaskTypeRepository;

    private final WorkTaskRepository workTaskRepository;

    public WorkTaskService(WorkTaskTypeRepository workTaskTypeRepository, WorkTaskRepository workTaskRepository) {
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.workTaskRepository = workTaskRepository;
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
                .filter(wtt -> !wtt.getClosuresAsParent().stream()
                        .map(WorkTaskTypeClosure::getChild)
                        .map(WorkTaskType::getWorkProjectSeriesSchemas)
                        .flatMap(Collection::stream)
                        .toList().isEmpty())
                .toList();


        Function<WorkTaskType, WorkTaskTypeDto> dtoMapper = WorkTaskType::convertToDto;
        GraphDtoBuilder<WorkTaskType, WorkTaskTypeClosure, WorkTaskTypeDto> workTaskTypeGraphDtoBuilder = new GraphDtoBuilder<>();
        GraphDto<WorkTaskTypeDto> graphDto = workTaskTypeGraphDtoBuilder.getGraphDto(teachingLessonTypes);
        return graphDto;
    }
    @Transactional
    public GraphDto<WorkTaskTypeDto> putWorkTaskTypeGraphDto(GraphDto<WorkTaskTypeDto> graphDto) {
        return null;
    }
}
