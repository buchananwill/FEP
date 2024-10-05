package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class CarouselOrderGenerator {

    private final Map<String, Integer> orderItemFrequencyMap;
    private final List<Predicate<CarouselOrder>> orderValidationPredicates;
    private final CarouselGroup carouselGroup;


    public CarouselOrderGenerator(Map<String, Integer> orderItemFrequencyMap, List<Predicate<CarouselOrder>> orderValidationPredicates, CarouselGroup carouselGroup) {
        this.orderItemFrequencyMap = orderItemFrequencyMap;
        this.orderValidationPredicates = orderValidationPredicates;
        this.carouselGroup = carouselGroup;
    }

    public CarouselOrder generateOrder(UserRole userRole) {

        CarouselOrder carouselOrder = carouselGroup.addOrder(userRole);
        carouselOrder.setCarouselGroup(carouselGroup);
        List<WorkProjectSeriesSchema> randomSchemaList = getRandomSchemaList(this.orderItemFrequencyMap);
        Set<WorkProjectSeriesSchema> bannedSchemas = new HashSet<>();
        Set<WorkProjectSeriesSchema> includedSchemas = new HashSet<>();
        for (int i = 0; i < carouselGroup.getCarousels().size(); i++) {
            boolean findingSchema = true;
            while (findingSchema) {
                WorkProjectSeriesSchema next = randomSchemaList.remove(0);
                if (bannedSchemas.contains(next) || includedSchemas.contains(next)) continue;
                CarouselOrderItem carouselOrderItem = new CarouselOrderItem(carouselOrder, next);
                boolean orderRemainsValid = orderValidationPredicates.stream().allMatch(pred -> pred.test(carouselOrder));
                if (!orderRemainsValid) {
                    carouselOrder.getOrderItems().remove(carouselOrderItem);
                    bannedSchemas.add(next);
                } else {
                    includedSchemas.add(next);
                    findingSchema = false;
                    carouselOrderItem.setPreferencePosition(includedSchemas.size());
                }
            }
        }
        return carouselOrder;
    }

    ;

    private List<WorkProjectSeriesSchema> getRandomSchemaList(Map<String, Integer> orderItemFrequencyMap) {
        List<WorkProjectSeriesSchema> schemaList = carouselGroup.getCarouselGroupOptions().stream()
                .map(CarouselGroupOption::getWorkProjectSeriesSchema)
                .collect(Collectors.toMap(
                        CarouselOrderGenerator::trimToSimpleName,
                        Function.identity()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    int frequency = Optional.ofNullable(orderItemFrequencyMap.get(entry.getKey())).orElse(0);
                    List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = new ArrayList<>();
                    for (int i = 0; i < frequency; i++) {
                        workProjectSeriesSchemaList.add(entry.getValue());
                    }
                    return workProjectSeriesSchemaList;
                })
                .flatMap(List::stream)
                .collect(Collectors.toCollection(LinkedList::new));
        Collections.shuffle(schemaList);
        return schemaList;
    }

    @NotNull
    public static String trimToSimpleName(WorkProjectSeriesSchema wpss) {
        String rawName = wpss.getWorkTaskType().getName();
        int containsColon = rawName.indexOf(":");
        if (containsColon < 0) return rawName;
        else return rawName.substring(0, containsColon);
    }
}
