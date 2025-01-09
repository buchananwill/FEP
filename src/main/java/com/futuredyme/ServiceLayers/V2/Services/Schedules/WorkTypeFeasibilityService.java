package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.TaskAreaPerWorkType;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerWorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraphService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkTypeFeasibilityService {


    private final TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository;
    private final ResourceFlowGraphService resourceFlowGraphService;

    public WorkTypeFeasibilityService(TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository, ResourceFlowGraphService resourceFlowGraphService) {
        this.taskAreaPerWorkTaskTypeRepository = taskAreaPerWorkTaskTypeRepository;
        this.resourceFlowGraphService = resourceFlowGraphService;
    }

    public ResourceFlowResponse getResourceFlowAnalysis(List<Long> workTaskTypeIdList) {
        List<TaskAreaPerWorkType> taskAreaPerWorkTypes = taskAreaPerWorkTaskTypeRepository.findAllById(workTaskTypeIdList);
        return resourceFlowGraphService.flowTestWorkTaskTypeArea(taskAreaPerWorkTypes);
    }
}
