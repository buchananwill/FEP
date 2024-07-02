package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeClosureRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import com.futuredyme.ServiceLayers.V2.Services.NameSearchHandler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkTaskTypeGraphService extends AbstractGraphService<WorkTaskType, WorkTaskTypeDto, WorkTaskTypeClosure> {

    private final WorkTaskTypeService workTaskTypeService;

    private final WorkTaskTypeBatchService workTaskTypeBatchService;

    private final WorkTaskTypeClosureRepository workTaskTypeClosureRepository;

    private final GenericClosureService<WorkTaskType> workTaskTypeGenericClosureService;

    public WorkTaskTypeGraphService(WorkTaskTypeService workTaskTypeService, WorkTaskTypeBatchService workTaskTypeBatchService, WorkTaskTypeClosureRepository workTaskTypeClosureRepository, GenericClosureService<WorkTaskType> workTaskTypeGenericClosureService) {
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeBatchService = workTaskTypeBatchService;
        this.workTaskTypeClosureRepository = workTaskTypeClosureRepository;
        this.workTaskTypeGenericClosureService = workTaskTypeGenericClosureService;
    }

    @Override
    protected GenericClosureService<WorkTaskType> getGenericClosureService() {
        return workTaskTypeGenericClosureService;
    }

    @Override
    protected Class<WorkTaskType> getEntityClass() {
        return WorkTaskType.class;
    }

    @Override
    protected Class<WorkTaskTypeClosure> getEntityClosureClass() {
        return WorkTaskTypeClosure.class;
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
        List<WorkTaskType> entitiesByNameLike = workTaskTypeService.getEntitiesByNameLike(typeNameLike);

        return getGraphDtoBuilder().getExhaustiveGraphDto(entitiesByNameLike);
    }
}
