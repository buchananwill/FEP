package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.*;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeName;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeNameRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaClosureRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WorkSchemaNodeGraphService extends AbstractGraphService<WorkSchemaNode, WorkSchemaNodeDto, WorkSchemaClosure> {

    private final WorkSchemaClosureRepository workSchemaClosureRepository;

    private final WorkSchemaNodeService workSchemaNodeService;

    private final WorkSchemaNodeBatchService workSchemaNodeBatchService;

    private final GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService;
    private final WorkSchemaNodeTransformer workSchemaNodeTransformer;
    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;
    private final KnowledgeLevelService knowledgeLevelService;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkTaskTypeNameRepository workTaskTypeNameRepository;
    private final OrganizationTransformer organizationTransformer;

    public WorkSchemaNodeGraphService(WorkSchemaClosureRepository workSchemaClosureRepository, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeBatchService workSchemaNodeBatchService, GenericClosureService<WorkSchemaNode> workSchemaNodeGenericClosureService, WorkSchemaNodeTransformer workSchemaNodeTransformer, KnowledgeLevelSeriesService knowledgeLevelSeriesService, KnowledgeLevelService knowledgeLevelService,
                                      WorkSchemaNodeRepository workSchemaNodeRepository, WorkTaskTypeNameRepository workTaskTypeNameRepository, WorkTaskTypeNameRepository workTaskTypeNameRepository1, OrganizationTransformer organizationTransformer) {
        this.workSchemaClosureRepository = workSchemaClosureRepository;
        this.workSchemaNodeService = workSchemaNodeService;
        this.workSchemaNodeBatchService = workSchemaNodeBatchService;
        this.workSchemaNodeGenericClosureService = workSchemaNodeGenericClosureService;
        this.workSchemaNodeTransformer = workSchemaNodeTransformer;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.knowledgeLevelService = knowledgeLevelService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workTaskTypeNameRepository = workTaskTypeNameRepository1;
        this.organizationTransformer = organizationTransformer;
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
        DeliveryAllocationBase deliveryAllocationBase = new BundleBuilder(rootNode).build();
        return GenericNestedNode.wrap(deliveryAllocationBase);
    }

    @Transactional
    public boolean postKnowledgeLevelSeriesGroup(KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        List<WorkSchemaNode> nodes = workSchemaNodeTransformer.apply(knowledgeLevelSeriesGroup);
        organizationTransformer.accept(nodes, knowledgeLevelSeriesGroup);
//        workSchemaNodeRepository.saveAllAndFlush(nodes);
        return true;
    }

    public GenericNestedNode<KnowledgeLevelSeriesGroup> getKnowledgeLevelSeriesGroupAndWorkTaskTypeName(Long id, String workTaskTypeName) {
        List<WorkSchemaNode> workSchemaNodes = workSchemaNodeRepository.findByWorkProjectSeriesSchema_WorkTaskType_KnowledgeLevel_KnowledgeLevelSeries_IdAndWorkProjectSeriesSchema_WorkTaskType_Name_Name(id,workTaskTypeName);
        KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getEntityById(id);
        Optional<WorkTaskTypeName> workTaskTypeNameRepositoryByName = workTaskTypeNameRepository.findByName(workTaskTypeName);
        List<KnowledgeLevelGroup> knowledgeLevelGroupList = workSchemaNodes.stream()
                .collect(Collectors.groupingBy(wsn -> wsn.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeLevel()))
                .entrySet().stream()
                .map((entry) -> {
                            List<Bundle> list = entry.getValue().stream()
                                    .map(WorkSchemaNode::getRoot)
                                    .distinct()
                                    .map(BundleBuilder::new)
                                    .map(BundleBuilder::build)
                                    .toList();
                            return new KnowledgeLevelGroup(
                                    entry.getKey().getId().toString(),
                                    entry.getKey().convertToDto(),
                                    workTaskTypeNameRepositoryByName.map(WorkTaskTypeNameDto::extract).orElse(null),
                                    null,
                                    list);
                        }
                ).toList();
        KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup = new KnowledgeLevelSeriesGroup(
                id.toString(),
                knowledgeLevelSeries.convertToDto(),
                null,
                knowledgeLevelGroupList
        );
        knowledgeLevelSeriesGroup.normalizeIds(null, 0);
        return GenericNestedNode.wrap(knowledgeLevelSeriesGroup);

    }
}
