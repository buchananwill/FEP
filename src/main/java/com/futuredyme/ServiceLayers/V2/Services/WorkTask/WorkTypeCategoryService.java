package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategoryRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;
@Service
public class WorkTypeCategoryService extends AbstractBaseService<WorkTypeCategory, WorkTypeCategoryDto> {
    private final WorkTypeCategoryRepository workTypeCategoryRepository;

    public WorkTypeCategoryService(WorkTypeCategoryRepository workTypeCategoryRepository) {
        super();
        this.workTypeCategoryRepository = workTypeCategoryRepository;
    }

    @Override
    protected Function<WorkTypeCategoryDto, WorkTypeCategory> getEntityCreationFunction() {
        return dto -> new WorkTypeCategory(dto.name());
    }

    @Override
    protected PatchFromDto<WorkTypeCategory, WorkTypeCategoryDto> getPatchingFunction() {
        return (workTypeName, workTypeNameDto) -> {
            workTypeName.setName(workTypeNameDto.name());
            return workTypeName;
        };
    }

    @Override
    protected JpaRepository<WorkTypeCategory, Long> getRepository() {
        return workTypeCategoryRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkTypeCategory> getSpecificationExecutor() {
        return workTypeCategoryRepository;
    }
}
