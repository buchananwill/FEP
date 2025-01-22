package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectAssignmentDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesAssignmentBatchService extends AbstractBatchService<WorkProjectAssignment, WorkProjectAssignmentDto> {

    private final WorkProjectAssignmentService workProjectAssignmentService;

    public WorkProjectSeriesAssignmentBatchService(WorkProjectAssignmentService workProjectAssignmentService) {
        this.workProjectAssignmentService = workProjectAssignmentService;
    }

    @Override
    protected AbstractBaseService<WorkProjectAssignment, WorkProjectAssignmentDto> getAbstractBaseService() {
        return workProjectAssignmentService;
    }
}
