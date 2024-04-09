package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeClosureRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkTaskTypeGraphService extends AbstractGraphService<WorkTaskType, WorkTaskTypeDto, WorkTaskTypeClosure> {

    private final WorkTaskTypeService workTaskTypeService;

    private final WorkTaskTypeBatchService workTaskTypeBatchService;

    private final WorkTaskTypeClosureRepository workTaskTypeClosureRepository;

    private final WorkTaskTypeRepository workTaskTypeRepository;

    public WorkTaskTypeGraphService(WorkTaskTypeService workTaskTypeService, WorkTaskTypeBatchService workTaskTypeBatchService, WorkTaskTypeClosureRepository workTaskTypeClosureRepository, WorkTaskTypeRepository workTaskTypeRepository) {
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeBatchService = workTaskTypeBatchService;
        this.workTaskTypeClosureRepository = workTaskTypeClosureRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
    }

    @Override
    protected AbstractBaseService<WorkTaskType, WorkTaskTypeDto, Long> getBaseService() {
        return workTaskTypeService;
    }

    @Override
    protected AbstractBatchService<WorkTaskType, WorkTaskTypeDto, Long> getBatchingService() {
        return workTaskTypeBatchService;
    }

    @Override
    protected JpaRepository<WorkTaskTypeClosure, Long> getClosureRepository() {
        return workTaskTypeClosureRepository;
    }

    @Transactional
    public GraphDto<WorkTaskTypeDto> getWorkTaskTypeDtoGraphDtoByNameLike(String typeNameLike) {
        List<WorkTaskType> workTaskTypes = workTaskTypeRepository.findByNameLikeIgnoreCase(String.format("%%%s%%", typeNameLike))
                .stream()
                .toList();

        return getGraphDtoBuilder().getExhaustiveGraphDto(workTaskTypes);
    }
}
