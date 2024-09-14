package com.futuredyme.Scheduling.Carousel.Optimisation;

import com.futuredyme.Entities.CarouselScheduling.*;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.*;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Utils.CartesianProduct;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CarouselManipulation {


    // Find all the Carousel Options that have only a single parallel class.
    // Find all the other Options of these courses.
    // Starting with the Option that has the smallest distance to the next lowest break point, attempt to swap students via the carousel balancing algorithm

    /**
     * Used to be a map of sets - had to change to align Carousel with other collections. TODO: check for side effects...
     * */
    private final Map<Carousel, List<CarouselOption>> carouselOptionHashMap = new HashMap<>();

    private final Map<WorkProjectSeriesSchema, Integer> individualSchemaPopularityMap = new HashMap<>();

    private final Map<CarouselOrder, Set<WorkProjectSeriesSchema>> orderToSchemaSetMap = new HashMap<>();

    private final Map<Set<WorkProjectSeriesSchema>, Integer> schemaCombinationPopularityMap = new HashMap<>();
    private final Map<CarouselOption, Set<CarouselOrderItem>> balancedCarouselOptionMap = new HashMap<>();
    private final Map<Set<WorkProjectSeriesSchema>, Set<Set<CarouselOption>>> fungibleOptionSetMap = new HashMap<>();
    private final Map<CarouselOrder, List<CarouselOrderItem>> serviceProductSeriesOrderListMap;

    public CarouselManipulation(List<CarouselOption> carouselOptionList, List<CarouselOrderItem> activeOrderList) {
        carouselOptionList.forEach(carouselOption -> carouselOptionHashMap.computeIfAbsent(carouselOption.getCarousel(), k-> new ArrayList<>()).add(carouselOption));

        serviceProductSeriesOrderListMap = activeOrderList.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOrder));

        serviceProductSeriesOrderListMap.forEach((key, value) -> {
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemas = mapOrderToSchemaSet(key);
            orderToSchemaSetMap.put(key, workProjectSeriesSchemas);
            schemaCombinationPopularityMap.merge(workProjectSeriesSchemas, 1, Integer::sum);
            workProjectSeriesSchemas.forEach(schema -> individualSchemaPopularityMap.merge(schema, 1, Integer::sum));
        });





    }

    public void balanceCarousels() {
        compileFungibleOptionSetMap(this.carouselOptionHashMap);
        Comparator<CarouselOrder> orderComparator = getCarouselBalancingComparator();

        List<CarouselOrder> carouselOrders = new ArrayList<>(serviceProductSeriesOrderListMap.keySet());
        carouselOrders.sort(orderComparator);

        inputAndBalanceOrders(carouselOrders);

        updateCarouselOptionAssignments();
    }

    public void splitCarousels(Session session, int howMany) {
        compileSplitFungibleSets(howMany, session);

        fungibleOptionSetMap.values().stream()
                .flatMap(Set::stream)
                .flatMap(Set::stream)
                .forEach(session::persist);

        Comparator<CarouselOrder> carouselSplittingComparator = getCarouselSplittingComparator();

        List<CarouselOrder> carouselOrders = new ArrayList<>(serviceProductSeriesOrderListMap.keySet());
        carouselOrders.sort(carouselSplittingComparator);

        inputAndBalanceOrders(carouselOrders);
        updateCarouselOptionAssignments();

        carouselOptionHashMap.keySet().stream().map(Carousel::getCarouselGroup).distinct().forEach(session::remove);
    }

    private Comparator<CarouselOrder> getCarouselSplittingComparator() {
        return (order1, order2) -> {
            Comparator<CarouselOrder> carouselBalancingComparator = getCarouselBalancingComparator();
            Set<WorkProjectSeriesSchema> schemaSet1 = orderToSchemaSetMap.get(order1);
            Set<WorkProjectSeriesSchema> schemaSet2 = orderToSchemaSetMap.get(order2);

            Comparator<Set<WorkProjectSeriesSchema>> comparatorOnLowestPopularitySchema = getComparatorOnLowestPopularitySchema();
            int compare = comparatorOnLowestPopularitySchema.compare(schemaSet1, schemaSet2);
            if (compare != 0) return compare;
            else return carouselBalancingComparator.compare(order1, order2);

        };
    }

    private Comparator<Set<WorkProjectSeriesSchema>> getComparatorOnLowestPopularitySchema() {
        return (schemaSet1, schemaSet2) -> {
            int lowestPopularity1 = schemaSet1.stream().mapToInt(individualSchemaPopularityMap::get).min().orElse(0);
            int lowestPopularity2 = schemaSet2.stream().mapToInt(individualSchemaPopularityMap::get).min().orElse(0);
            return lowestPopularity1 - lowestPopularity2;
        };
    }

    private void compileSplitFungibleSets(int howMany, Session session) {
        Function<String, WorkSchemaNode> schemaNodeFunction = ElectiveCarouselOptimisation.getStringWorkSchemaNodeFunction(session);
        CarouselGroup carouselGroupOriginal = carouselOptionHashMap.keySet().stream().findFirst().orElseThrow().getCarouselGroup();
        String currentName = carouselGroupOriginal.getName();
        List<CarouselGroup> carouselGroups = new ArrayList<>();
        for (int i = 0; i < howMany; i++) {
            String newName = currentName + "." + i;
            CarouselGroup carouselGroup = Factory.create(schemaNodeFunction, newName);
            carouselGroups.add(carouselGroup);
            carouselGroup.setName(newName);
            carouselGroup.setKnowledgeLevel(carouselGroupOriginal.getKnowledgeLevel());
        }
        for (Carousel carousel : carouselOptionHashMap.keySet()) {
            carouselGroups.forEach(carouselGroup -> carousel.copyToCarouselGroup(carouselGroup, schemaNodeFunction));
        }
        Map<CarouselGroup, Map<Carousel, List<CarouselOption>>> carouselGroupMapMap = carouselGroups.stream().collect(Collectors.toMap(
                carouselGroup -> carouselGroup,
                carouselGroup -> carouselGroup.getCarousels().stream().collect(Collectors.toMap(
                        carousel -> carousel,
                        Carousel::getCarouselOptions
                ))
        ));
        carouselGroupMapMap.values().forEach(this::compileFungibleOptionSetMap);
    }


    private void updateCarouselOptionAssignments() {
        for (Map.Entry<CarouselOption, Set<CarouselOrderItem>> entry : balancedCarouselOptionMap.entrySet()) {

            CarouselOption option = entry.getKey();
            Set<CarouselOrderItem> orderItemSet = entry.getValue();
            for (CarouselOrderItem carouselOrderItem : orderItemSet) {
                carouselOrderItem.setCarouselOption(option);
                carouselOrderItem.getCarouselOrder().setCarouselGroup(option.getCarousel().getCarouselGroup()); // TODO Replace with more detailed code connected an order with a CarouselGroup
            }
        }
    }

    private void compileFungibleOptionSetMap(Map<Carousel, List<CarouselOption>> carouselOptionHashMap) {
        List<List<CarouselOption>> listList = carouselOptionHashMap.values().stream().map(list -> {
                    List<CarouselOption> carouselOptionsList = new ArrayList<>(list);
                    carouselOptionsList.add(null);
                    return carouselOptionsList;
                })
                .toList();
        CartesianProduct<CarouselOption> carouselOptionCartesianProduct = new CartesianProduct<>(listList);
        while (carouselOptionCartesianProduct.hasNextList()) {
            Set<CarouselOption> carouselOptionsSet = carouselOptionCartesianProduct.getNextList().stream().filter(Objects::nonNull).collect(Collectors.toSet());
            if (carouselOptionsSet.isEmpty()) continue;
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemaSet = carouselOptionsSet.stream().map(CarouselOption::getWorkProjectSeriesSchema).collect(Collectors.toSet());
            fungibleOptionSetMap.computeIfAbsent(workProjectSeriesSchemaSet, k -> new HashSet<>()).add(carouselOptionsSet);
        }
    }

    private Set<WorkProjectSeriesSchema> mapOrderToSchemaSet(CarouselOrder order) {
        return serviceProductSeriesOrderListMap.get(order).stream().map(CarouselOrderItem::getWorkProjectSeriesSchema).collect(Collectors.toSet());
    }



    @NotNull
    private Comparator<CarouselOrder> getCarouselBalancingComparator() {

        return (order1, order2) -> {
            if (order1.equals(order2)) return 0;
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemaSet1 = orderToSchemaSetMap.get(order1);
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemaSet2 = orderToSchemaSetMap.get(order2);

            if (workProjectSeriesSchemaSet1 == null || workProjectSeriesSchemaSet2 == null)
                throw new IllegalStateException("Why no schemas?");

            Comparator<Set<WorkProjectSeriesSchema>> countFungibleAlternativesComparison = getOptionSetSizeComparison();

            // Then try comparing by the popularity of each combination.
            Comparator<Set<WorkProjectSeriesSchema>> comparatorOnCombinationPopularity = getComparatorOnCombinationPopularity();

            // Then try comparing individual schemas
            Comparator<Set<WorkProjectSeriesSchema>> comparatorOnHighestPopularitySchema = getComparatorOnHighestPopularitySchema();

            int compare = countFungibleAlternativesComparison
                    .thenComparing(comparatorOnCombinationPopularity)
                    .thenComparing(comparatorOnHighestPopularitySchema)
                    .compare(workProjectSeriesSchemaSet1, workProjectSeriesSchemaSet2);

            if (compare != 0) return compare;
            return order1.hashCode() - order2.hashCode();
        };
    }

    private Comparator<Set<WorkProjectSeriesSchema>> getComparatorOnCombinationPopularity() {
        return (schemaSet1, schemaSet2) -> {

            Integer popularCombinationCount1 = schemaCombinationPopularityMap.get(schemaSet1);
            Integer popularCombinationCount2 = schemaCombinationPopularityMap.get(schemaSet2);
            return popularCombinationCount1 - popularCombinationCount2;
        };
    }

    private Comparator<Set<WorkProjectSeriesSchema>> getComparatorOnHighestPopularitySchema() {
        return (schemaSet1, schemaSet2) -> {
            Integer highestPopularityFromSet1 = schemaSet1.stream().map(individualSchemaPopularityMap::get).max(Comparator.naturalOrder()).orElse(0);
            Integer highestPopularityFromSet2 = schemaSet2.stream().map(individualSchemaPopularityMap::get).max(Comparator.naturalOrder()).orElse(0);
            return highestPopularityFromSet1 - highestPopularityFromSet2;
        };
    }

    private Comparator<Set<WorkProjectSeriesSchema>> getOptionSetSizeComparison() {
        return (schemaSet1, schemaSet2) -> {
            // Comparing by number of fungible alternatives available.
            Set<Set<CarouselOption>> fungibleOptionSets1 = fungibleOptionSetMap.get(schemaSet1);
            Set<Set<CarouselOption>> fungibleOptionSets2 = fungibleOptionSetMap.get(schemaSet2);
            if (fungibleOptionSets1 == null || fungibleOptionSets2 == null)
                throw new IllegalStateException("Why no fungible options set?");
            return fungibleOptionSets1.size() - fungibleOptionSets2.size();
        };
    }

    /**
     * Avoid crossing a breakpoint if possible.
     * Once a breakpoint is crossed, it's better to fill the mostly empty class until that class is as full as the others.
     * If two classes are the same distance from the breakpoint, better to fill the nth class in the less busy Option.
     */
    private void inputAndBalanceOrders(List<CarouselOrder> carouselOrders) {
        Comparator<Set<CarouselOption>> fungibleOptionComparator = getFungibleSetComparator();


        for (CarouselOrder carouselOrder : carouselOrders) {

            List<CarouselOrderItem> carouselOrderItems = serviceProductSeriesOrderListMap.get(carouselOrder);
            Map<WorkProjectSeriesSchema, CarouselOrderItem> schemaOrderItemMap = carouselOrderItems.stream()
                    .collect(Collectors.toMap(
                            CarouselOrderItem::getWorkProjectSeriesSchema,
                            item -> item
                    ));
            Set<WorkProjectSeriesSchema> workProjectSeriesSchemas = orderToSchemaSetMap.get(carouselOrder);
            Set<Set<CarouselOption>> sets = fungibleOptionSetMap.get(workProjectSeriesSchemas);
            if (sets.isEmpty()) throw new IllegalStateException("Should be sets. Why no sets?");
            Set<CarouselOption> carouselOptionSet;
            if (sets.size() == 1) {
                carouselOptionSet = sets.iterator().next();
            } else {
                List<Set<CarouselOption>> setArrayList = new ArrayList<>(sets);
                setArrayList.sort(fungibleOptionComparator);
                carouselOptionSet = setArrayList.get(0);
            }
            for (CarouselOption carouselOption : carouselOptionSet) {
                CarouselOrderItem carouselOrderItem = schemaOrderItemMap.get(carouselOption.getWorkProjectSeriesSchema());
                balancedCarouselOptionMap.computeIfAbsent(carouselOption, k -> new HashSet<>()).add(carouselOrderItem);
            }
        }
    }

    @NotNull
    private Comparator<Set<CarouselOption>> getFungibleSetComparator() {
        return (set1, set2) -> {
            if (set1.equals(set2)) return 0;
            List<Integer> breakPointDistances1 = set1.stream().map(this::calculateBreakPointDistance).toList();
            List<Integer> breakPointDistances2 = set2.stream().map(this::calculateBreakPointDistance).toList();

            // Compare on the penny machine that's closest to dropping in each set, but go for the set where this is largest.
            Integer nearestBreakPointSet1 = breakPointDistances1.stream().min(Comparator.naturalOrder()).orElseThrow();
            Integer nearestBreakPointSet2 = breakPointDistances2.stream().min(Comparator.naturalOrder()).orElseThrow();
            int differenceBetweenBreakPoints = nearestBreakPointSet2 - nearestBreakPointSet1;
            if (differenceBetweenBreakPoints != 0) return differenceBetweenBreakPoints;

            // Compare on the number of machines with that value ad return the set with the fewest equaling that value.
            long countOfNearestBreakPoints1 = breakPointDistances1.stream().filter(integer -> integer.equals(nearestBreakPointSet1)).count();
            long countOfNearestBreakPoints2 = breakPointDistances2.stream().filter(integer -> integer.equals(nearestBreakPointSet2)).count();
            long differenceInNearestBreakPointSetCounts = countOfNearestBreakPoints1 - countOfNearestBreakPoints2;
            if (differenceInNearestBreakPointSetCounts != 0) return (int) differenceInNearestBreakPointSetCounts;

            // Compare on the number of breakpoints crossed
            Integer maxBreakpointsCrossed1 = set1.stream().map(this::calculateBreakpointsCrossed).max(Comparator.naturalOrder()).orElse(0);
            Integer maxBreakpointsCrossed2 = set2.stream().map(this::calculateBreakpointsCrossed).max(Comparator.naturalOrder()).orElse(0);
            int maxCrossedBreakpointsDifference = maxBreakpointsCrossed1 - maxBreakpointsCrossed2;
            if (maxCrossedBreakpointsDifference != 0) return maxCrossedBreakpointsDifference;

            else return Integer.compare(set1.hashCode(), set2.hashCode());
        };
    }

    @NotNull
    private Comparator<WorkProjectSeriesSchema> getIndividualSchemaPopularityComparator() {
        return (schema1, schema2) -> {
            if (schema1.equals(schema2)) return 0;
            Integer popularity1 = individualSchemaPopularityMap.get(schema1);
            Integer popularity2 = individualSchemaPopularityMap.get(schema2);
            return popularity1 - popularity2;
        };
    }

    // Two-pence seaside arcade machine test
    private int calculateBreakPointDistance(CarouselOption carouselOption) {
        int currentOrderCount = Optional.ofNullable(balancedCarouselOptionMap.get(carouselOption)).map(Set::size).orElse(0);
        int breakPoint = (int) carouselOption.getWorkProjectSeriesSchema().getUserToProviderRatio();
        return breakPoint - (currentOrderCount % breakPoint);
    }

    private int calculateBreakpointsCrossed(CarouselOption carouselOption) {
        int size = Optional.ofNullable(balancedCarouselOptionMap.get(carouselOption)).map(Set::size).orElse(0);
        float breakPoint = carouselOption.getWorkProjectSeriesSchema().getUserToProviderRatio();
        return (int) Math.ceil(size / breakPoint);
    }

}
