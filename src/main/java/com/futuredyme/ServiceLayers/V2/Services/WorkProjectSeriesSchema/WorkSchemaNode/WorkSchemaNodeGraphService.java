package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class WorkSchemaNodeGraphService extends AbstractGraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {


    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    public WorkSchemaNodeGraphService(WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
    }

    @Override
    protected GenericClosureService<WorkSchemaNode> getGenericClosureService() {
        return null;
    }

    @Override
    protected Class<WorkSchemaNode> getEntityClass() {
        return null;
    }

    @Override
    protected Class<WorkSchemaClosure> getEntityClosureClass() {
        return null;
    }

    @Override
    protected AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBaseService() {
        return workSchemaNodeService;
    }

    @Override
    protected AbstractBatchService<WorkSchemaNode, WorkSchemaNodeDto, Long> getBatchingService() {
        return workSchemaNodeBatchService;
    }

    @Override
    protected JpaRepository<WorkSchemaClosure, Long> getClosureRepository() {
        return this.workSchemaClosureRepository;
    }
}
