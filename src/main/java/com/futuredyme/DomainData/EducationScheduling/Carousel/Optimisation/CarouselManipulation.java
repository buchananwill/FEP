package com.futuredyme.DomainData.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.GenericData.CarouselScheduling.Carousel;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOption;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrder;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.Utils.CartesianProduct;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class CarouselManipulation {


    // Find all the Carousel Options that have only a single parallel class.
    // Find all the other Options of these courses.
    // Starting with the Option that has the smallest distance to the next lowest break point, attempt to swap students via the carousel balancing algorithm

    private final Map<Carousel, Set<CarouselOption>> carouselOptionHashMap = new HashMap<>();

    private final Map<ServiceProductCycleSchema, Integer> individualSchemaPopularityMap = new HashMap<>();

    private final Map<CarouselOrder, Set<ServiceProductCycleSchema>> orderToSchemaSetMap = new HashMap<>();

    private final Map<Set<ServiceProductCycleSchema>, Integer> schemaCombinationPopularityMap = new HashMap<>();
    private final Map<CarouselOption, Set<CarouselOrderItem>> balancedCarouselOptionMap = new HashMap<>();
    private final Map<Set<ServiceProductCycleSchema>, Set<Set<CarouselOption>>> fungibleOptionSetMap = new HashMap<>();
    private final Map<CarouselOrder, List<CarouselOrderItem>> serviceProductCycleOrderListMap;

    public CarouselManipulation(List<CarouselOption> carouselOptionList, List<CarouselOrderItem> activeOrderList) {
        carouselOptionList.forEach(carouselOption -> carouselOptionHashMap.computeIfAbsent(carouselOption.getCarousel(), k-> new HashSet<>()).add(carouselOption));
        compileFungibleOptionSetMap();

        serviceProductCycleOrderListMap = activeOrderList.stream().collect(Collectors.groupingBy(CarouselOrderItem::getServiceProductCycleOrder));

        serviceProductCycleOrderListMap.forEach((key, value) -> {
            Set<ServiceProductCycleSchema> serviceProductCycleSchemas = mapOrderToSchemaSet(key);
            orderToSchemaSetMap.put(key, serviceProductCycleSchemas);
            schemaCombinationPopularityMap.merge(serviceProductCycleSchemas, 1, Integer::sum);
            serviceProductCycleSchemas.forEach(schema -> individualSchemaPopularityMap.merge(schema, 1, Integer::sum));
        });



        balanceCarousels();

    }

    public void balanceCarousels() {
        Comparator<CarouselOrder> orderComparator = getCarouselBalancingComparator();

        List<CarouselOrder> carouselOrders = new ArrayList<>(serviceProductCycleOrderListMap.keySet());
        carouselOrders.sort(orderComparator);

        inputAndBalanceOrders(carouselOrders);

        updateCarouselOptionAssignments();
    }

    private void updateCarouselOptionAssignments() {
        for (Map.Entry<CarouselOption, Set<CarouselOrderItem>> entry : balancedCarouselOptionMap.entrySet()) {
            CarouselOption option = entry.getKey();
            Set<CarouselOrderItem> orderItemSet = entry.getValue();
            for (CarouselOrderItem carouselOrderItem : orderItemSet) {
                carouselOrderItem.setCarouselOption(option);
            }
        }
    }

    private void compileFungibleOptionSetMap() {
        List<List<CarouselOption>> listList = carouselOptionHashMap.values().stream().map(set -> {
                    List<CarouselOption> carouselOptionsList = new ArrayList<>(set);
                    carouselOptionsList.add(null);
                    return carouselOptionsList;
                })
                .toList();
        CartesianProduct<CarouselOption> carouselOptionCartesianProduct = new CartesianProduct<>(listList);
        while (carouselOptionCartesianProduct.hasNextList()) {
            Set<CarouselOption> carouselOptionsSet = carouselOptionCartesianProduct.getNextList().stream().filter(Objects::nonNull).collect(Collectors.toSet());
            if (carouselOptionsSet.isEmpty()) continue;
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet = carouselOptionsSet.stream().map(CarouselOption::getServiceProductCycleSchema).collect(Collectors.toSet());
            fungibleOptionSetMap.computeIfAbsent(serviceProductCycleSchemaSet, k -> new HashSet<>()).add(carouselOptionsSet);
        }
    }

    private Set<ServiceProductCycleSchema> mapOrderToSchemaSet(CarouselOrder order) {
        return serviceProductCycleOrderListMap.get(order).stream().map(CarouselOrderItem::getserviceProductCycleSchema).collect(Collectors.toSet());
    }



    @NotNull
    private Comparator<CarouselOrder> getCarouselBalancingComparator() {

        return (order1, order2) -> {
            if (order1.equals(order2)) return 0;
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet1 = orderToSchemaSetMap.get(order1);
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet2 = orderToSchemaSetMap.get(order2);

            if (serviceProductCycleSchemaSet1 == null || serviceProductCycleSchemaSet2 == null)
                throw new IllegalStateException("Why no schemas?");

            Comparator<Set<ServiceProductCycleSchema>> optionSetSizeComparison = getOptionSetSizeComparison();

            // Then try comparing by the popularity of each combination.
            Comparator<Set<ServiceProductCycleSchema>> comparatorOnCombinationPopularity = getComparatorOnCombinationPopularity();

            // Then try comparing individual schemas
            Comparator<Set<ServiceProductCycleSchema>> comparatorOnHighestPopularitySchema = getComparatorOnHighestPopularitySchema();

            int compare = optionSetSizeComparison
                    .thenComparing(comparatorOnCombinationPopularity)
                    .thenComparing(comparatorOnHighestPopularitySchema)
                    .compare(serviceProductCycleSchemaSet1, serviceProductCycleSchemaSet2);

            if (compare != 0) return compare;
            return order1.hashCode() - order2.hashCode();
        };
    }

    private Comparator<Set<ServiceProductCycleSchema>> getComparatorOnCombinationPopularity() {
        return (schemaSet1, schemaSet2) -> {

            Integer popularCombinationCount1 = schemaCombinationPopularityMap.get(schemaSet1);
            Integer popularCombinationCount2 = schemaCombinationPopularityMap.get(schemaSet2);
            return popularCombinationCount1 - popularCombinationCount2;
        };
    }

    private Comparator<Set<ServiceProductCycleSchema>> getComparatorOnHighestPopularitySchema() {
        return (schemaSet1, schemaSet2) -> {
            Integer highestPopularityFromSet1 = schemaSet1.stream().map(individualSchemaPopularityMap::get).max(Comparator.naturalOrder()).orElse(0);
            Integer highestPopularityFromSet2 = schemaSet2.stream().map(individualSchemaPopularityMap::get).max(Comparator.naturalOrder()).orElse(0);
            return highestPopularityFromSet1 - highestPopularityFromSet2;
        };
    }

    private Comparator<Set<ServiceProductCycleSchema>> getOptionSetSizeComparison() {
        return (schemaSet1, schemaSet2) -> {
            // Try comparing by number of fungible alternatives available.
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

            List<CarouselOrderItem> carouselOrderItems = serviceProductCycleOrderListMap.get(carouselOrder);
            Map<ServiceProductCycleSchema, CarouselOrderItem> schemaOrderItemMap = carouselOrderItems.stream()
                    .collect(Collectors.toMap(
                            CarouselOrderItem::getserviceProductCycleSchema,
                            item -> item
                    ));
            Set<ServiceProductCycleSchema> serviceProductCycleSchemas = orderToSchemaSetMap.get(carouselOrder);
            Set<Set<CarouselOption>> sets = fungibleOptionSetMap.get(serviceProductCycleSchemas);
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
                CarouselOrderItem carouselOrderItem = schemaOrderItemMap.get(carouselOption.getServiceProductCycleSchema());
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
    private Comparator<ServiceProductCycleSchema> getIndividualSchemaPopularityComparator() {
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
        int breakPoint = (int) carouselOption.getServiceProductCycleSchema().getStudentToTeacherRatio();
        return breakPoint - (currentOrderCount % breakPoint);
    }

    private int calculateBreakpointsCrossed(CarouselOption carouselOption) {
        int size = Optional.ofNullable(balancedCarouselOptionMap.get(carouselOption)).map(Set::size).orElse(0);
        float breakPoint = carouselOption.getServiceProductCycleSchema().getStudentToTeacherRatio();
        return (int) Math.ceil(size / breakPoint);
    }

}
