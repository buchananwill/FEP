package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseServiceUUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Service
public class WorkProjectSeriesService extends AbstractBaseServiceUUID<WorkProject, WorkProjectDto> {

    private final WorkProjectSeriesRepository workProjectSeriesRepository;

    public WorkProjectSeriesService(WorkProjectSeriesRepository workProjectSeriesRepository) {
        this.workProjectSeriesRepository = workProjectSeriesRepository;
    }

    @Override
    protected Function<WorkProjectDto, WorkProject> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProject, WorkProjectDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProject, UUID> getRepository() {
        return workProjectSeriesRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProject> getSpecificationExecutor() {
        return workProjectSeriesRepository;
    }

    public List<WorkProjectSeriesWithSchemaLabelsDto> getDtosByBuildMetricId(Long id) {
        return getEntitiesByBuildMetricId(id).stream().map(WorkProject::convertToWorkProjectSeriesWithLabelsDto).toList();
    }

    private List<WorkProject> getEntitiesByBuildMetricId(Long id) {
        return workProjectSeriesRepository.findBySchedule_Id(id);
    }

    public List<WorkProjectSeriesWithSchemaLabelsDto> getDtosWithSchemaLabels(List<UUID> uuidList) {
        List<WorkProject> workProjectSeries = workProjectSeriesRepository
                .findAllById(uuidList);
        List<WorkProjectSeriesWithSchemaLabelsDto> list = workProjectSeries.stream()
                .map(WorkProject::convertToWorkProjectSeriesWithLabelsDto)
                .toList();
        return list;
    }
}
