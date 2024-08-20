package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkSchemaNodeGraphService extends AbstractGraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {


    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    private final GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService;

    public WorkSchemaNodeGraphService(WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService, GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
        this.workSchemaNodeGenericClosureService = workSchemaNodeGenericClosureService;
    }

    @Override
    protected GenericClosureService<WorkSchemaNode> getGenericClosureService() {
        return workSchemaNodeGenericClosureService;
    }

    @Override
    protected Class<WorkSchemaNode> getEntityClass() {
        return WorkSchemaNode.class;
    }

    @Override
    protected Class<WorkSchemaClosure> getEntityClosureClass() {
        return WorkSchemaClosure.class;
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

    public GenericNestedNode<?> getNestedWorkSchemaNodeGraph(Long rootId) {
        WorkSchemaNode rootNode = workSchemaNodeService.getEntityById(rootId);
        switch (rootNode.getResolutionMode()) {
            case LEAF -> {
                return this.createKnowledgeDomainGroup(rootNode.getWorkProjectSeriesSchema());
            }
            default -> throw new UnsupportedOperationException();
        }
    }

    private GenericNestedNode<?> createKnowledgeDomainGroup(WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkTaskType workTaskType = workProjectSeriesSchema.getWorkTaskType();
        List<DeliveryAllocationList> list = workProjectSeriesSchema.getDeliveryAllocations()
                .stream().map(DeliveryAllocation::convertToAllocationLeafList)
                .map(DeliveryAllocationList::extract)
                .toList();
        KnowledgeDomainGroup knowledgeDomainGroup = new KnowledgeDomainGroup(List.of(workTaskType.getKnowledgeDomain().convertToDto()), list);
        return new GenericNestedNode<>(knowledgeDomainGroup, knowledgeDomainGroup.getType());

    }


}
