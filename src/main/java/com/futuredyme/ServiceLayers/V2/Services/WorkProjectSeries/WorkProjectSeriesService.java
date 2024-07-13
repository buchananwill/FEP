package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Function;

@Service
public class WorkProjectSeriesService extends AbstractBaseService<WorkProjectSeries, WorkProjectSeriesDto, UUID> {

    private final WorkProjectSeriesRepository workProjectSeriesRepository;

    public WorkProjectSeriesService(WorkProjectSeriesRepository workProjectSeriesRepository) {
        this.workProjectSeriesRepository = workProjectSeriesRepository;
    }

    @Override
    protected Function<WorkProjectSeriesDto, WorkProjectSeries> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProjectSeries, WorkProjectSeriesDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProjectSeries, UUID> getRepository() {
        return workProjectSeriesRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeries> getSpecificationExecutor() {
        return workProjectSeriesRepository;
    }
}
