package com.futuredyme.Data.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.ElectiveService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;

public class ElectiveCarouselOptimisation {
    public static LeanCarouselOptionMatrix<ServiceProductCycleSchema> convertElectiveRankingsToMatrix(List<ServiceProductCycleOrder> serviceProductCycleOrderList, Integer electiveCarouselLength) {
        List<List<ServiceProductCycleSchema>> courseElectiveList = serviceProductCycleOrderList.stream()
                .map(ElectiveCarouselOptimisation::convertElectiveRankingToCourseList)
                .toList();

        Map<ServiceProductCycleSchema, CarouselElement<ServiceProductCycleSchema>> courseCarouselElementMap = courseElectiveList.stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toMap(
                        course -> course,
                        CarouselElement::new
                ));

        List<Set<CarouselElement<ServiceProductCycleSchema>>> carouselElementSetList = courseElectiveList.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();

        return new LeanCarouselOptionMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electiveCarouselLength, carouselElementSetList);
    }

    private static List<ServiceProductCycleSchema> convertElectiveRankingToCourseList(ServiceProductCycleOrder serviceProductCycleOrder) {
        return serviceProductCycleOrder.getElectives().stream()
                .filter(ServiceProductCycleOrderItem::isActive)
                .map(ServiceProductCycleOrderItem::getserviceProductCycleSchema).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanCarouselOptionMatrix<ServiceProductCycleSchema> matrix, List<ServiceProductCycleOrder> serviceProductCycleOrderList, ServiceProductCategory serviceProductGroup) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel();
                    carousel.addAll(list);
                    carousel.setYearGroupProductCategory(serviceProductGroup);
                    return carousel;
                })
                .toList();
        Map<Set<ServiceProductCycleSchema>, List<ServiceProductCycleSchema>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        serviceProductCycleOrderList.forEach(electiveRanking -> {
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<ServiceProductCycleOrderItem> listOfActiveServiceProductCycleOrderItems = electiveRanking.getListOfActiveElectives();
            Map<ServiceProductCycleSchema, ServiceProductCycleOrderItem> courseElectiveMap = new HashMap<>();
            listOfActiveServiceProductCycleOrderItems.forEach(elective -> courseElectiveMap.put(elective.getserviceProductCycleSchema(), elective));
            List<ServiceProductCycleSchema> cours = carouselElementSequenceMap.get(serviceProductCycleSchemaSet);
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i);
                ServiceProductCycleOrderItem serviceProductCycleOrderItem = courseElectiveMap.get(cours.get(i));
                serviceProductCycleOrderItem.setAssignedCarousel(carousel);
            }
        });
        return carouselList;
    }

    public static void initialiseAndPersistCarousels(Session session, ServiceProductCategory yearGroupProductCategory) {



        List<ServiceProductCycleOrder> serviceProductCycleOrders = ElectiveService.getElectiveRankings(session, yearGroupProductCategory);
        int activeElectiveCount = serviceProductCycleOrders.get(0).getListOfActiveElectives().size();
        LeanCarouselOptionMatrix<ServiceProductCycleSchema> courseLeanCarouselOptionMatrix = convertElectiveRankingsToMatrix(serviceProductCycleOrders, activeElectiveCount);
        List<Carousel> carousels;


        carousels = assignElectivesToCarousel(courseLeanCarouselOptionMatrix, serviceProductCycleOrders, yearGroupProductCategory);

        persistEntityList(session, carousels);

    }


}
