package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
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
        List<Long> independentSchemaNodeIds = generateIndependentSchemaNodes(workPlanRequest.independentWorkSchemas(), workPlanRequest.planName());
        Map<Long, ParallelWorkPlanRequest> nodeIdToRequestMap = generateParallelWorkPlans(workPlanRequest.parallelWorkPlanRequests());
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
        for (int i = 0; i < parallelWorkPlanRequest.groupSize(); i++) {
            workSchemaNodes.add(new WorkSchemaNode(String.format("%s.%d", parallelWorkPlanRequest.name(), i)));
        }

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

        workProjectSeriesSchemaRepository.findAllById(parallelWorkPlanRequest.workSchemaList())
                .forEach(carouselGroup::addItem);

        return groupNode.getId();
    }

    private Long createSingleParallelNode(ParallelWorkPlanRequest parallelWorkPlanRequest) {

        return null;
    }

    private List<Long> generateIndependentSchemaNodes(List<Long> schemaIds, String planName) {
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = workProjectSeriesSchemaRepository.findAllById(schemaIds);
        List<WorkSchemaNode> workSchemaNodes = workProjectSeriesSchemaList.stream().map(WorkSchemaNode::new).collect(Collectors.toCollection(ArrayList::new));
        WorkSchemaNode rootNode = new WorkSchemaNode(String.format("%s::Independent Nodes", planName));
        workSchemaNodes.add(rootNode);
        workSchemaNodeRepository.saveAllAndFlush(workSchemaNodes);
        workSchemaNodes.forEach(node -> node.setName(String.format("%s::%s", planName, node.getWorkProjectSeriesSchemaName())));
        workSchemaNodes.forEach(node -> {
            if (!node.equals(rootNode)) {
                node.getClosureManager().attachToParent(rootNode);
            }
        });
        return MappingFunctions.getIds(workSchemaNodes);
    }
}
