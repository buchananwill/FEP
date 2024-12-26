package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Utils.Maths;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Component
public class WorkPlanRequestSchemaNodeGenerator {

    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final CarouselGroupRepository carouselGroupRepository;
    private final CarouselRepository carouselRepository;

    public WorkPlanRequestSchemaNodeGenerator(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, WorkSchemaNodeRepository workSchemaNodeRepository, CarouselGroupRepository carouselGroupRepository, CarouselRepository carouselRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.carouselGroupRepository = carouselGroupRepository;
        this.carouselRepository = carouselRepository;
    }

    /**
     * Returns a root bundle even if the list of schemas is empty.
     * To avoid creating 1 Organization for every User, provide a schema with no Delivery Allocations.
     * */
    @Transactional
    protected Long generateIndependentSchemaNodes(List<Long> schemaIds, String planName) {
        String rootNodeNameForIndependentSchemas = getRootNodeNameForIndependentSchemas(planName);
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAllById(schemaIds);
        List<WorkSchemaNode> workSchemaNodes = workProjectSeriesSchemaList.stream().map(WorkSchemaNode::new).collect(Collectors.toCollection(ArrayList::new));
        WorkSchemaNode rootNode = new WorkSchemaNode(rootNodeNameForIndependentSchemas);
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

    public void checkNames(WorkPlanRequest workPlanRequest) {
        String rootNodeNameForIndependentSchemas = getRootNodeNameForIndependentSchemas(workPlanRequest.planName());
        List<String> parallelNames = workPlanRequest.synchronizedWorkPlanRequests()
                .stream()
                .map(SynchronizedWorkPlanRequest::name)
                .toList();
        ArrayList<String> combinedList = new ArrayList<>(parallelNames);
        combinedList.add(rootNodeNameForIndependentSchemas);
        checkNames(combinedList);
    }

    private void checkNames(List<String> names) {
        Specification<WorkSchemaNode> nodeSpec = names.stream().map(name -> {
                    Specification<WorkSchemaNode> spec = SpecificationUtils.createSpecification(root -> root.get("name"), name);
                    return spec;
                })
                .reduce(Specification::or)
                .orElseThrow();

        if (workSchemaNodeRepository.exists(nodeSpec)) {
            throw new IllegalArgumentException("Root node with this name already exists");
        };
    }

    private static @NotNull String getRootNodeNameForIndependentSchemas(String planName) {
        return String.format("%s::Independent Nodes", planName);
    }

    @Transactional
    protected Map<Long, SynchronizedWorkPlanRequest> generateParallelWorkPlans(Collection<SynchronizedWorkPlanRequest> synchronizedWorkPlanRequests) {
        Map<Integer, List<SynchronizedWorkPlanRequest>> repeatCountToPlanRequestMap = synchronizedWorkPlanRequests.stream()
                .sorted(Comparator.comparing(SynchronizedWorkPlanRequest::groupSize))
                .collect(Collectors.groupingBy(SynchronizedWorkPlanRequest::organizationRepeatCount));
        return repeatCountToPlanRequestMap.entrySet().stream().collect(Collectors.toMap(
                this::processSynchronizedWorkRequestList,
                this::aggregateMultipleRequests
        ));

    }

    private Long processSynchronizedWorkRequestList(Map.Entry<Integer, List<SynchronizedWorkPlanRequest>> integerListEntry) {
        List<SynchronizedWorkPlanRequest> planRequests = integerListEntry.getValue();
        int size = planRequests.size();
        if (size == 1) {
            return processSynchronizedWorkRequest(planRequests.get(0)).getId();
        } else {
            return wrapMatchingPlanRequestsWithRootNode(planRequests);
        }
    }

    private Long wrapMatchingPlanRequestsWithRootNode(List<SynchronizedWorkPlanRequest> requestList) {
        WorkSchemaNode workSchemaNode = workSchemaNodeRepository.saveAndFlush(new WorkSchemaNode(String.format("Root - %s", requestList.get(0).name())));
        requestList.stream().map(this::processSynchronizedWorkRequest)
                .map(WorkSchemaNode::getClosureManager)
                .forEach(cm -> cm.attachToParent(workSchemaNode));
        return workSchemaNode.getId();
    }

    private SynchronizedWorkPlanRequest aggregateMultipleRequests(Map.Entry<Integer, List<SynchronizedWorkPlanRequest>> listEntry) {


        List<SynchronizedWorkPlanRequest> planRequests = listEntry.getValue();
        int numberOfRequests = planRequests.size();
        if (numberOfRequests == 0) {
            throw new IllegalStateException("Empty list received.");
        }
        SynchronizedWorkPlanRequest firstRequest = planRequests.get(0);
        if (numberOfRequests == 1) {
            return firstRequest;
        } else {
            List<Long> allSchemaIds = planRequests.stream().map(SynchronizedWorkPlanRequest::workSchemaList)
                    .flatMap(Collection::stream)
                    .toList();
            return new SynchronizedWorkPlanRequest(
                    firstRequest.name(),
                    allSchemaIds,
                    firstRequest.userCount(),
                    firstRequest.organizationRepeatCount(),
                    firstRequest.groupSize()
            );
        }
    }

    private WorkSchemaNode processSynchronizedWorkRequest(SynchronizedWorkPlanRequest synchronizedWorkPlanRequest) {
        if (synchronizedWorkPlanRequest.groupSize() == 1) {
            return createSingleParallelNode(synchronizedWorkPlanRequest);
        } else {
            return createParallelNodeGroup(synchronizedWorkPlanRequest);
        }
    }

    private WorkSchemaNode createParallelNodeGroup(SynchronizedWorkPlanRequest synchronizedWorkPlanRequest) {
        WorkSchemaNode groupNode = new WorkSchemaNode(synchronizedWorkPlanRequest.name());
        List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();
        workSchemaNodes.add(groupNode);
        workSchemaNodes.addAll(generateChildNodes(synchronizedWorkPlanRequest.name(), synchronizedWorkPlanRequest.groupSize()));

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

        processSchemas(synchronizedWorkPlanRequest, carouselGroup::addItem);

        return groupNode;
    }

    private static List<WorkSchemaNode> generateChildNodes(String parentName, int childCount) {
        List<WorkSchemaNode> nodes = new ArrayList<>();
        for (int i = 0; i < childCount; i++) {
            nodes.add(new WorkSchemaNode(String.format("%s.%d", parentName, Maths.offsetToOneIndexing(i))));
        }
        return nodes;
    }

    private void processSchemas(SynchronizedWorkPlanRequest synchronizedWorkPlanRequest, Consumer<WorkProjectSeriesSchema> processSchema) {
        workProjectSeriesSchemaRepository.findAllById(synchronizedWorkPlanRequest.workSchemaList()).forEach(processSchema);
    }

    private WorkSchemaNode createSingleParallelNode(SynchronizedWorkPlanRequest synchronizedWorkPlanRequest) {
        List<WorkSchemaNode> allNodes = new ArrayList<>();

        WorkSchemaNode rootNode = new WorkSchemaNode(synchronizedWorkPlanRequest.name());
        allNodes.add(rootNode);

        Map<Integer, WorkSchemaNode> splitOutcomeToIntermediateNodeMap = new HashMap<>();
        Map<Long, WorkSchemaNode> workSchemaIdToCarouselNodeMap = new HashMap<>();
        Map<Long, List<WorkSchemaNode>> workSchemaIdToLeafListMap = new HashMap<>();

        Consumer<WorkProjectSeriesSchema> processSchema = (schema) -> {
            WorkSchemaNode carouselNode = new WorkSchemaNode(String.format("%s::%s", synchronizedWorkPlanRequest.name(), schema.getKnowledgeDomain().getName())); // TODO: add validation to ensure only one Knowledge domain per request, or otherwise fix.
            carouselNode.setChildrenAs(ChildrenCollectionType.CAROUSEL);
            allNodes.add(carouselNode);
            List<WorkSchemaNode> workSchemaNodeLeaves = new ArrayList<>();
            Consumer<WorkSchemaNode> processNode = node -> {
                node.setWorkProjectSeriesSchema(schema);
                workSchemaNodeLeaves.add(node);
            };

            int totalLeafNodesNeeded = calculateLeafNodesNeeded(synchronizedWorkPlanRequest, schema);
            generateChildNodes(carouselNode.getName(), totalLeafNodesNeeded).forEach(processNode);
            Long schemaId = schema.getId();
            workSchemaIdToLeafListMap.put(schemaId, workSchemaNodeLeaves);
            workSchemaIdToCarouselNodeMap.put(schemaId, carouselNode);
            splitOutcomeToIntermediateNodeMap.put(workSchemaNodeLeaves.size(), null);
            allNodes.addAll(workSchemaNodeLeaves);
        };

        processSchemas(synchronizedWorkPlanRequest, processSchema);
        if (splitOutcomeToIntermediateNodeMap.size() > 1) {
            new ArrayList<>(splitOutcomeToIntermediateNodeMap.keySet()).forEach(size -> splitOutcomeToIntermediateNodeMap.put(size, new WorkSchemaNode(String.format("%s::%d-parallel", synchronizedWorkPlanRequest.name(), size))));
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


        return rootNode;
    }

    private Consumer<WorkSchemaNode> getNodeNamer(String parentNode) {
        return node -> node.setName(String.format("%s::%s", parentNode, node.getKnowledgeDomainName()));
    }

    private static int calculateLeafNodesNeeded(SynchronizedWorkPlanRequest synchronizedWorkPlanRequest, WorkProjectSeriesSchema schema) {
        return (int) Math.round(Math.ceil((float) synchronizedWorkPlanRequest.userCount() / (schema.getUserToProviderRatio() * synchronizedWorkPlanRequest.organizationRepeatCount())));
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


}
