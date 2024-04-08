package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;
@Service
public class WorkTaskTypeService extends AbstractTypeService<
        WorkTask,
        WorkTaskType,
        WorkTaskTypeDto
        > {
    @Override
    public WorkTaskType getOrCreateType(WorkTaskTypeDto dto) {
        return null;
    }

    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreateAndSaveFunction() {
        return null;
    }

    @Override
    protected Function<WorkTaskTypeDto, WorkTaskType> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkTaskType, Long> getRepository() {
        return null;
    }

    @Override
    protected JpaSpecificationExecutor<WorkTaskType> getSpecificationExecutor() {
        return null;
    }
}
