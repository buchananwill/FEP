package com.futuredyme.Scheduling.Carousel.Optimisation;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.*;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Carousel.Matrix.CarouselElement;
import com.futuredyme.Scheduling.Carousel.Matrix.CarouselMatrix;
import com.futuredyme.Scheduling.Carousel.Matrix.GraphAffinityCarouselMatrix;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ElectiveCarouselOptimisation {
    private static final Logger log = LoggerFactory.getLogger(ElectiveCarouselOptimisation.class);
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final CarouselRepository carouselRepository;
    private final CarouselOptionRepository carouselOptionRepository;

    public ElectiveCarouselOptimisation(WorkSchemaNodeRepository workSchemaNodeRepository,
                                        CarouselRepository carouselRepository,
                                        CarouselOptionRepository carouselOptionRepository) {
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.carouselRepository = carouselRepository;
        this.carouselOptionRepository = carouselOptionRepository;
    }

    public static CarouselMatrix<WorkProjectSeriesSchema> convertElectiveRankingsToMatrix(List<CarouselOrder> carouselOrderList, CarouselGroup carouselGroup) {
        List<List<WorkProjectSeriesSchema>> courseElectiveList = carouselOrderList.stream()
                .map(ElectiveCarouselOptimisation::convertElectiveRankingToCourseList)
                .toList();

        Map<WorkProjectSeriesSchema, CarouselElement<WorkProjectSeriesSchema>> courseCarouselElementMap = getWorkProjectSeriesSchemaCarouselElementMap(carouselGroup);
        List<LinkedHashSet<CarouselElement<WorkProjectSeriesSchema>>> carouselElementSetList = courseElectiveList.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toCollection(LinkedHashSet::new))).toList();
        Set<CarouselElement<WorkProjectSeriesSchema>> carouselElements = new HashSet<>(courseCarouselElementMap.values());
        Map<CarouselElement<WorkProjectSeriesSchema>, Integer> carouselElementIntegerMap = getSplitPointMap(carouselElements);

        return new GraphAffinityCarouselMatrix<>(carouselElements, carouselGroup.getCarousels().size(), carouselElementSetList, carouselElementIntegerMap);

    }

    @NotNull
    public static Map<WorkProjectSeriesSchema, CarouselElement<WorkProjectSeriesSchema>> getWorkProjectSeriesSchemaCarouselElementMap(CarouselGroup carouselGroup) {
        Map<WorkProjectSeriesSchema, CarouselElement<WorkProjectSeriesSchema>> courseCarouselElementMap = new HashMap<>();
        Set<WorkProjectSeriesSchema> uniqueValues = new HashSet<>(carouselGroup.getCarouselGroupOptions().stream().map(CarouselGroupOption::getWorkProjectSeriesSchema).toList());
        uniqueValues.forEach(course -> courseCarouselElementMap.put(course, new CarouselElement<>(course)));
        return courseCarouselElementMap;
    }

    @NotNull
    public static Map<CarouselElement<WorkProjectSeriesSchema>, Integer> getSplitPointMap(Set<CarouselElement<WorkProjectSeriesSchema>> carouselElements) {
        return carouselElements.stream().collect(Collectors.toMap(
                Function.identity(),
                cElement -> Math.round(cElement.getMappedElement().getUserToProviderRatio())
        ));
    }

    private static List<WorkProjectSeriesSchema> convertElectiveRankingToCourseList(CarouselOrder carouselOrder) {
        return carouselOrder.getOrderItems().stream()
                .filter(CarouselOrderItem::isActive)
                .map(CarouselOrderItem::getWorkProjectSeriesSchema).toList();

    }

    public void assignOrderItemsToCarousels(CarouselMatrix<WorkProjectSeriesSchema> matrix, List<CarouselOrder> carouselOrderList, List<Carousel> carousels, Function<String, WorkSchemaNode> stringToNode) {
        ArrayDeque<Carousel> carouselArrayDeque = new ArrayDeque<>(carousels);
        List<CarouselOption> allOptions = new ArrayList<>();
        int numberOfNodesNeeded = matrix.getSize();
        List<WorkSchemaNode> nodes = createNodes(numberOfNodesNeeded);
        Deque<WorkSchemaNode> workSchemaNodes = new ArrayDeque<>(nodes);

        List<List<CarouselElement<WorkProjectSeriesSchema>>> fullGroupingsList = matrix.getFullGroupingsList();
        if (fullGroupingsList.size() != carouselArrayDeque.size()) throw new IllegalArgumentException(String.format("Carousel number and grouping number not matching: %s, %s", carouselArrayDeque, fullGroupingsList));
        fullGroupingsList.stream()
                .map(list -> list.stream()
                        .map(CarouselElement::getMappedElement)
                        .toList()
                )
                .forEach(list -> {
                    Carousel carousel = carouselArrayDeque.pollFirst();
                    if (carousel != null) {
                        list.forEach(schema -> {
                            WorkSchemaNode workSchemaNode = workSchemaNodes.poll();
                            if (workSchemaNode == null) {throw new IllegalStateException("Insufficient matrix nodes to create options");}
                            CarouselOption carouselOption = carousel.addItem(schema).setWorkSchemaNode(workSchemaNode);
                            allOptions.add(carouselOption);
                        });
                    }
                });

        carouselOptionRepository.saveAllAndFlush(allOptions);


        Map<Set<WorkProjectSeriesSchema>, List<WorkProjectSeriesSchema>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        carouselOrderList.forEach(electiveRanking -> {
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemaSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<CarouselOrderItem> listOfActiveCarouselOrderItems = electiveRanking.getListOfActiveElectives();
            Map<WorkProjectSeriesSchema, CarouselOrderItem> courseElectiveMap = new HashMap<>();
            listOfActiveCarouselOrderItems.forEach(elective -> courseElectiveMap.put(elective.getWorkProjectSeriesSchema(), elective));
            List<WorkProjectSeriesSchema> course = carouselElementSequenceMap.get(workProjectSeriesSchemaSet);
            if (course.stream().anyMatch(Objects::isNull)) {
                System.out.println("About to error!");
            }
            for (int i = 0; i < carousels.size(); i++) {
                Carousel carousel = carousels.get(i);
                carousel.setCarouselOrdinal(i+1);
                CarouselOrderItem carouselOrderItem = courseElectiveMap.get(course.get(i));
                carouselOrderItem.setAssignedCarousel(carousel);
            }
        });


    }

    private List<WorkSchemaNode> createNodes(int numberOfNodesNeeded) {
        List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();
        for (int i = 0; i < numberOfNodesNeeded; i++) {
            workSchemaNodes.add(new WorkSchemaNode(true));
        }
        return workSchemaNodeRepository.saveAllAndFlush(workSchemaNodes);
    }

    protected static @NotNull Function<String, WorkSchemaNode> getStringWorkSchemaNodeFunction(WorkSchemaNodeRepository workSchemaNodeRepository) {
        return (String string) -> Factory.getWorkSchemaNode(workSchemaNodeRepository, string);
    }

    @Transactional
    public void initialiseAndPersistCarouselOptions(CarouselGroup carouselGroup) {
        List<CarouselOrder> carouselOrders = carouselGroup.getCarouselOrders();

        CarouselMatrix<WorkProjectSeriesSchema> carouselMatrix = convertElectiveRankingsToMatrix(carouselOrders, carouselGroup);
        List<Carousel> carousels = carouselGroup.getCarousels();
        Function<String, WorkSchemaNode> stringToNode = getStringWorkSchemaNodeFunction(workSchemaNodeRepository);
        assignOrderItemsToCarousels(carouselMatrix, carouselOrders, carousels, stringToNode);

        carouselRepository.saveAll(carousels);

        List<CarouselOrderItem> activeItems = carouselOrders.stream().map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();

        balanceCarouselOptions(activeItems);
    }

    public void balanceCarouselOptions(List<CarouselOrderItem> activeItems) {

        Map<CarouselOption, List<CarouselOrderItem>> activeItemsGroupedByCarouselOption = activeItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOption));

        CarouselManipulation carouselManipulation = new CarouselManipulation(new ArrayList<>(activeItemsGroupedByCarouselOption.keySet()), activeItems);

        carouselManipulation.balanceCarousels();
    }


}
