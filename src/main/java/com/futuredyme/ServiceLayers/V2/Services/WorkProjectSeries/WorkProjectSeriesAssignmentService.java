package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignmentRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class WorkProjectSeriesAssignmentService extends AbstractBaseService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {

    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;

    public WorkProjectSeriesAssignmentService(WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository) {
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
    }

    @Override
    protected Function<WorkProjectSeriesAssignmentDto, WorkProjectSeriesAssignment> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesAssignment, Long> getRepository() {
        return workProjectSeriesAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeriesAssignment> getSpecificationExecutor() {
        return workProjectSeriesAssignmentRepository;
    }
}
