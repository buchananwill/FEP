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
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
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
        List<String> parallelNames = workPlanRequest.repeatCountToParallelWorkPlanRequests().values()
                .stream()
                .map(ParallelWorkPlanRequest::name)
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
    protected Map<Long, ParallelWorkPlanRequest> generateParallelWorkPlans(Collection<ParallelWorkPlanRequest> parallelWorkPlanRequests) {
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
            nodes.add(new WorkSchemaNode(String.format("%s.%d", parentName, Maths.offsetToOneIndexing(i))));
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
            WorkSchemaNode carouselNode = new WorkSchemaNode(String.format("%s::%s", parallelWorkPlanRequest.name(), schema.getKnowledgeDomain().getName())); // TODO: add validation to ensure only one Knowledge domain per request, or otherwise fix.
            carouselNode.setChildrenAs(ChildrenCollectionType.CAROUSEL);
            allNodes.add(carouselNode);
            List<WorkSchemaNode> workSchemaNodeLeaves = new ArrayList<>();
            Consumer<WorkSchemaNode> processNode = node -> {
                node.setWorkProjectSeriesSchema(schema);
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
        return node -> node.setName(String.format("%s::%s", parentNode, node.getKnowledgeDomainName()));
    }

    private static int calculateLeafNodesNeeded(ParallelWorkPlanRequest parallelWorkPlanRequest, WorkProjectSeriesSchema schema) {
        return (int) Math.round(Math.ceil((float) parallelWorkPlanRequest.userCount() / (schema.getUserToProviderRatio() * parallelWorkPlanRequest.organizationRepeatCount())));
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
