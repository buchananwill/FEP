package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.DataSummaries.TaskAreaPerKnowledgeDomainDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Dto.mapping.TaskAreaPerKnowledgeDomainMapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerWorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerKnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class KnowledgeDomainFeasibilityService {

    private final TaskAreaPerKnowledgeDomainRepository taskAreaPerKnowledgeDomainRepository;
    private final TaskAreaPerKnowledgeDomainMapper taskAreaPerKnowledgeDomainMapper;
    private final WorkTypeFeasibilityService workTypeFeasibilityService;
    private final TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;

    public KnowledgeDomainFeasibilityService(TaskAreaPerKnowledgeDomainRepository taskAreaPerKnowledgeDomainRepository,
                                             TaskAreaPerKnowledgeDomainMapper taskAreaPerKnowledgeDomainMapper, WorkTypeFeasibilityService workTypeFeasibilityService, TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository, WorkTaskTypeRepository workTaskTypeRepository) {
        this.taskAreaPerKnowledgeDomainRepository = taskAreaPerKnowledgeDomainRepository;
        this.taskAreaPerKnowledgeDomainMapper = taskAreaPerKnowledgeDomainMapper;
        this.workTypeFeasibilityService = workTypeFeasibilityService;
        this.taskAreaPerWorkTaskTypeRepository = taskAreaPerWorkTaskTypeRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    public List<TaskAreaPerKnowledgeDomainDto> getTaskAreasPerKnowledgeDomain() {
        return taskAreaPerKnowledgeDomainRepository.findAll()
                .stream()
                .map(taskAreaPerKnowledgeDomainMapper::toDto)
                .collect(Collectors.toList());
    }

    public ResourceFlowResponse getResourceFlowAnalysis(Long knowledgeDomainId) {
        List<Long> workTaskTypeIdList = workTaskTypeRepository.findByKnowledgeDomain_Id(knowledgeDomainId).stream().map(WorkType::getId).toList();
        return workTypeFeasibilityService.getResourceFlowAnalysis(workTaskTypeIdList);
    }
}
