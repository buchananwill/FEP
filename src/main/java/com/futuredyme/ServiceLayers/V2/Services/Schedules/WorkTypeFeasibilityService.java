package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.TaskAreaPerWorkType;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerWorkTypeRepository;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowGraphService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkTypeFeasibilityService {


    private final TaskAreaPerWorkTypeRepository taskAreaPerWorkTypeRepository;
    private final ResourceFlowGraphService resourceFlowGraphService;

    public WorkTypeFeasibilityService(TaskAreaPerWorkTypeRepository taskAreaPerWorkTypeRepository, ResourceFlowGraphService resourceFlowGraphService) {
        this.taskAreaPerWorkTypeRepository = taskAreaPerWorkTypeRepository;
        this.resourceFlowGraphService = resourceFlowGraphService;
    }

    public ResourceFlowResponse getResourceFlowAnalysis(List<Long> workTypeIdList) {
        List<TaskAreaPerWorkType> taskAreaPerWorkTypes = taskAreaPerWorkTypeRepository.findAllById(workTypeIdList);
        return resourceFlowGraphService.flowTestWorkTypeArea(taskAreaPerWorkTypes);
    }
}
