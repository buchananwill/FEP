package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;
@Service
public class WorkTaskTypeNameService extends AbstractBaseService<WorkTaskTypeName, WorkTaskTypeNameDto> {
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;

    public WorkTaskTypeNameService(WorkTaskTypeNameRepository workTaskTypeNameRepository) {
        super();
        this.workTaskTypeNameRepository = workTaskTypeNameRepository;
    }

    @Override
    protected Function<WorkTaskTypeNameDto, WorkTaskTypeName> getEntityCreationFunction() {
        return dto -> new WorkTaskTypeName(dto.name());
    }

    @Override
    protected PatchFromDto<WorkTaskTypeName, WorkTaskTypeNameDto> getPatchingFunction() {
        return (workTaskTypeName, workTaskTypeNameDto) -> {
            workTaskTypeName.setName(workTaskTypeNameDto.name());
            return workTaskTypeName;
        };
    }

    @Override
    protected JpaRepository<WorkTaskTypeName, Long> getRepository() {
        return workTaskTypeNameRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkTaskTypeName> getSpecificationExecutor() {
        return workTaskTypeNameRepository;
    }
}
