package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkPlanGeneratorService {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final CarouselGroupRepository carouselGroupRepository;
    private final CarouselRepository carouselRepository;

    public WorkPlanGeneratorService(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkSchemaNodeRepository workSchemaNodeRepository, CarouselGroupRepository carouselGroupRepository,
                                    CarouselRepository carouselRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.carouselRepository = carouselRepository;
    }

    @Transactional
    public WorkPlanResponse generateWorkPlan(WorkPlanRequest workPlanRequest) {
        Long independentSchemaNodesRootId = generateIndependentSchemaNodes(workPlanRequest.independentWorkSchemas(), workPlanRequest.planName());
        Map<Long, ParallelWorkPlanRequest> nodeIdToRequestMap = generateParallelWorkPlans(workPlanRequest.parallelWorkPlanRequests());
        List<Long> organizationIdList =

        return  new WorkPlanResponse(null, null);
    }

    private Map<Long, ParallelWorkPlanRequest> generateParallelWorkPlans(List<ParallelWorkPlanRequest> parallelWorkPlanRequests) {
        return parallelWorkPlanRequests.stream().collect(Collectors.toMap(
                this::processParallelWorkRequest,
                Function.identity()
        ));

    }

    private Long processParallelWorkRequest(ParallelWorkPlanRequest parallelWorkPlanRequest) {
        if (parallelWorkPlanRequest.groupSize() == 1) {
            return createSingleParallelNode(parallelWorkPlanRequest);
        } else {
            return createParallelNodeGroup(parallelWorkPlanRequest);
        }
    }

    private Long createParallelNodeGroup(ParallelWorkPlanRequest parallelWorkPlanRequest) {
        WorkSchemaNode groupNode = new WorkSchemaNode(parallelWorkPlanRequest.name());
        List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();
        workSchemaNodes.add(groupNode);
        workSchemaNodes.addAll(generateChildNodes(parallelWorkPlanRequest.name(), parallelWorkPlanRequest.groupSize()));

        workSchemaNodeRepository.saveAllAndFlush(workSchemaNodes);
        CarouselGroup carouselGroup = new CarouselGroup(groupNode);
        carouselGroupRepository.saveAndFlush(carouselGroup);
        List<Carousel> carousels = new ArrayList<>();

        for (int i = 1; i < workSchemaNodes.size(); i++) {
            WorkSchemaNode workSchemaNode = workSchemaNodes.get(i);
            Carousel carousel = carouselGroup.addCarousel(workSchemaNode);
            carousels.add(carousel);
        }

        carouselRepository.saveAllAndFlush(carousels);

        processSchemas(parallelWorkPlanRequest, carouselGroup::addItem);

        return groupNode.getId();
    }

    private static List<WorkSchemaNode> generateChildNodes(String parentName, int childCount) {
        List<WorkSchemaNode> nodes = new ArrayList<>();
        for (int i = 0; i < childCount; i++) {
            nodes.add(new WorkSchemaNode(String.format("%s.%d", parentName, i)));
        }
        return nodes;
    }

    private void processSchemas(ParallelWorkPlanRequest parallelWorkPlanRequest, Consumer<WorkProjectSeriesSchema> processSchema) {
        workProjectSeriesSchemaRepository.findAllById(parallelWorkPlanRequest.workSchemaList()).forEach(processSchema);
    }

    private Long createSingleParallelNode(ParallelWorkPlanRequest parallelWorkPlanRequest) {
        List<WorkSchemaNode> allNodes = new ArrayList<>();

        WorkSchemaNode rootNode = new WorkSchemaNode(parallelWorkPlanRequest.name());
        allNodes.add(rootNode);

        Map<Integer, WorkSchemaNode> splitOutcomeToIntermediateNodeMap = new HashMap<>();
        Map<Long, WorkSchemaNode> workSchemaIdToCarouselNodeMap = new HashMap<>();
        Map<Long, List<WorkSchemaNode>> workSchemaIdToLeafListMap = new HashMap<>();

        Consumer<WorkProjectSeriesSchema> processSchema = (schema) -> {
            WorkSchemaNode carouselNode = new WorkSchemaNode(String.format("%s::%s", parallelWorkPlanRequest.name(), schema.getName()));
            carouselNode.setChildrenAs(ChildrenCollectionType.CAROUSEL);
            allNodes.add(carouselNode);
            List<WorkSchemaNode> workSchemaNodeLeaves = new ArrayList<>();
            Consumer<WorkSchemaNode> processNode = node -> {
                getNodeNamer(carouselNode.getName()).accept(node);
                workSchemaNodeLeaves.add(node);
            };

            int totalLeafNodesNeeded = calculateLeafNodesNeeded(parallelWorkPlanRequest, schema);
            generateChildNodes(carouselNode.getName(), totalLeafNodesNeeded).forEach(processNode);
            Long schemaId = schema.getId();
            workSchemaIdToLeafListMap.put(schemaId, workSchemaNodeLeaves);
            workSchemaIdToCarouselNodeMap.put(schemaId, carouselNode);
            splitOutcomeToIntermediateNodeMap.put(workSchemaNodeLeaves.size(), null);
            allNodes.addAll(workSchemaNodeLeaves);
        };

        processSchemas(parallelWorkPlanRequest, processSchema);
        if (splitOutcomeToIntermediateNodeMap.size() > 1) {
            new ArrayList<>(splitOutcomeToIntermediateNodeMap.keySet()).forEach(size -> splitOutcomeToIntermediateNodeMap.put(size, new WorkSchemaNode(String.format("%s::%d-parallel", parallelWorkPlanRequest.name(), size))));
            allNodes.addAll(splitOutcomeToIntermediateNodeMap.values());
        }
        workSchemaNodeRepository.saveAllAndFlush(allNodes);

        workSchemaIdToCarouselNodeMap.keySet().forEach(schemaId -> {
            List<WorkSchemaNode> leafNodes = workSchemaIdToLeafListMap.get(schemaId);
            WorkSchemaNode carouselNode = workSchemaIdToCarouselNodeMap.get(schemaId);

            leafNodes.forEach(leaf -> leaf.getClosureManager().attachToParent(carouselNode));

            WorkSchemaNode firstChild = attachCarouselToIntermediateForMixedSplitSizes(
                    splitOutcomeToIntermediateNodeMap,
                    leafNodes.size(),
                    carouselNode
            );

            firstChild.getClosureManager().attachToParent(rootNode);
        });


        return rootNode.getId();
    }

    private Consumer<WorkSchemaNode> getNodeNamer(String parentNode) {
        return node -> node.setName(String.format("%s::%s", parentNode, node.getWorkProjectSeriesSchemaName()));
    }

    private static int calculateLeafNodesNeeded(ParallelWorkPlanRequest parallelWorkPlanRequest, WorkProjectSeriesSchema schema) {
        return (int) Math.round(Math.ceil((float) parallelWorkPlanRequest.userCount() / (schema.getUserToProviderRatio() * parallelWorkPlanRequest.repeatCount())));
    }

    private @NotNull WorkSchemaNode attachCarouselToIntermediateForMixedSplitSizes(Map<Integer, WorkSchemaNode> splitOutcomeToIntermediateNodeMap, int size, WorkSchemaNode carouselNode) {
        if (splitOutcomeToIntermediateNodeMap.size() > 1) {
            WorkSchemaNode intermediateNode = splitOutcomeToIntermediateNodeMap.get(size);
            carouselNode.getClosureManager().attachToParent(intermediateNode);
            return intermediateNode;
        } else {
            return carouselNode;
        }
    }

    private Long generateIndependentSchemaNodes(List<Long> schemaIds, String planName) {
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAllById(schemaIds);
        List<WorkSchemaNode> workSchemaNodes = workProjectSeriesSchemaList.stream().map(WorkSchemaNode::new).collect(Collectors.toCollection(ArrayList::new));
        WorkSchemaNode rootNode = new WorkSchemaNode(String.format("%s::Independent Nodes", planName));
        workSchemaNodes.add(rootNode);
        Consumer<WorkSchemaNode> updateNodeName = this.getNodeNamer(planName);
        workSchemaNodeRepository.saveAllAndFlush(workSchemaNodes);
        workSchemaNodes.forEach(updateNodeName);
        workSchemaNodes.forEach(node -> {
            if (!node.equals(rootNode)) {
                node.getClosureManager().attachToParent(rootNode);
            }
        });
        return rootNode.getId();
    }
}
