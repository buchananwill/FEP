package com.futuredyme.ServiceLayers.V2.Services.WorkProject;

import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Dto.WorkProjectWithSchemaLabelsDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class WorkProjectService extends AbstractBaseService<WorkProject, WorkProjectDto> {

    private final WorkProjectRepository workProjectRepository;

    public WorkProjectService(WorkProjectRepository workProjectRepository) {
        this.workProjectRepository = workProjectRepository;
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
    protected JpaRepository<WorkProject, Long> getRepository() {
        return workProjectRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProject> getSpecificationExecutor() {
        return workProjectRepository;
    }

    public List<WorkProjectWithSchemaLabelsDto> getDtosByBuildMetricId(Long id) {
        return getEntitiesByBuildMetricId(id).stream().map(WorkProject::convertToWorkProjectWithLabelsDto).toList();
    }

    private List<WorkProject> getEntitiesByBuildMetricId(Long id) {
        return workProjectRepository.findBySchedule_Id(id);
    }

    public List<WorkProjectWithSchemaLabelsDto> getDtosWithSchemaLabels(List<Long> uuidList) {
        List<WorkProject> workProject = workProjectRepository
                .findAllById(uuidList);
        List<WorkProjectWithSchemaLabelsDto> list = workProject.stream()
                .map(WorkProject::convertToWorkProjectWithLabelsDto)
                .toList();
        return list;
    }
}
