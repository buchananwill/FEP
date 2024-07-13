package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class WorkProjectSeriesAssignmentBatchService extends AbstractBatchService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {

    private final WorkProjectSeriesAssignmentService workProjectSeriesAssignmentService;

    public WorkProjectSeriesAssignmentBatchService(WorkProjectSeriesAssignmentService workProjectSeriesAssignmentService) {
        this.workProjectSeriesAssignmentService = workProjectSeriesAssignmentService;
    }

    @Override
    protected AbstractBaseService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> getAbstractBaseService() {
        return workProjectSeriesAssignmentService;
    }
}
