package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.WorkTaskTypeDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
}
