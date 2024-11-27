package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeGraphService extends AbstractGraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {

    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    private final GenericClosureService<WorkSchemaNode, WorkSchemaClosure> workSchemaNodeGenericClosureService;
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;


    public WorkSchemaNodeGraphService(WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService, GenericClosureService<WorkSchemaNode, WorkSchemaClosure> workSchemaNodeGenericClosureService, KnowledgeLevelSeriesService knowledgeLevelSeriesService,
                                      WorkSchemaNodeRepository workSchemaNodeRepository, WorkTaskTypeNameRepository workTaskTypeNameRepository1) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
        this.workSchemaNodeGenericClosureService = workSchemaNodeGenericClosureService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository1;
    }

    @Override
    protected GenericClosureService<WorkSchemaNode, WorkSchemaClosure> getGenericClosureService() {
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
    protected AbstractBaseService<WorkSchemaNode, WorkSchemaNodeDto> getBaseService() {
        return workSchemaNodeService;
    }

    @Override
    protected AbstractBatchService<WorkSchemaNode, WorkSchemaNodeDto> getBatchingService() {
        return workSchemaNodeBatchService;
    }

    @Override
    protected JpaRepository<WorkSchemaClosure, Long> getClosureRepository() {
        return this.workSchemaClosureRepository;
    }

    public GenericNestedNode<?> getNestedWorkSchemaNodeGraph(Long rootId) {
        WorkSchemaNode rootNode = workSchemaNodeService.getEntityById(rootId);
        KnowledgeTreeNode knowledgeTreeNode = new BundleBuilder(rootNode).build();
        return GenericNestedNode.wrap(knowledgeTreeNode);
    }



    public GenericNestedNode<KnowledgeLevelSeriesGroup<DeliveryAllocationList>> getKnowledgeLevelSeriesGroupAndWorkTaskTypeName(Long id, String workTaskTypeName) {
        List<WorkSchemaNode> workSchemaNodes = workSchemaNodeRepository.findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_KnowledgeLevelSeries_IdAndWorkProjectSeriesSchema_WorkTaskType_Name_Name(id,workTaskTypeName);
        KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getEntityById(id);
        Optional<WorkTaskTypeName> workTaskTypeNameRepositoryByName = workTaskTypeNameRepository.findByName(workTaskTypeName);
        List<KnowledgeLevelGroup<DeliveryAllocationList>> knowledgeLevelGroupList = workSchemaNodes.stream()
                .collect(Collectors.groupingBy(wsn -> wsn.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeLevel()))
                .entrySet().stream()
                .map((entry) -> {
                            List<Bundle<DeliveryAllocationList>> list = entry.getValue().stream()
                                    .map(WorkSchemaNode::getRoot)
                                    .distinct()
                                    .map(BundleBuilder::new)
                                    .map(BundleBuilder::build)
                                    .toList();
                            return new KnowledgeLevelGroup<>(
                                    entry.getKey().getId().toString(),
                                    entry.getKey().convertToDto(),
                                    list);
                        }
                ).toList();
        KnowledgeLevelSeriesGroup<DeliveryAllocationList> knowledgeLevelSeriesGroup = new KnowledgeLevelSeriesGroup<>(
                id.toString(),
                knowledgeLevelSeries.convertToDto(),
                null,
                knowledgeLevelGroupList,
                workTaskTypeNameRepositoryByName.map(WorkTaskTypeName::convertToDto).orElseThrow(NoSuchElementException::new),
                null
        );
        knowledgeLevelSeriesGroup.normalizePaths(null, 0);
        return GenericNestedNode.wrap(knowledgeLevelSeriesGroup);

    }

}
