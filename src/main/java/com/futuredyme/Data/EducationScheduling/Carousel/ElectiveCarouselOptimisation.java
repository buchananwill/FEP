package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.ElectiveService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;

public class ElectiveCarouselOptimisation {
    public static LeanElectiveCarouselMatrix<ServiceProductCycleSchema> convertElectiveRankingsToMatrix(List<ServiceProductCycleOrder> serviceProductCycleOrderList, Integer electiveCarouselLength) {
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

        return new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electiveCarouselLength, carouselElementSetList);
    }

    private static List<ServiceProductCycleSchema> convertElectiveRankingToCourseList(ServiceProductCycleOrder serviceProductCycleOrder) {
        return serviceProductCycleOrder.getElectives().stream()
                .filter(ServiceProductCycleOrderItem::isActive)
                .map(ServiceProductCycleOrderItem::getserviceProductCycleSchema).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> matrix, List<ServiceProductCycleOrder> serviceProductCycleOrderList, ServiceProductCategory serviceProductGroup) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel();
                    carousel.getCarouselCourses().addAll(list);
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

    @SchedulingLogic.Assumption("Vertical stacking preferred over horizontal spreading. I.e. if a subject isn't already needed in a Carousel, don't activate it, because that introduces a new subject resource constrainment for the entire carousel.")
    public static List<Carousel> assignElectivesToCarouselOptimised(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> matrix, List<ServiceProductCycleOrder> serviceProductCycleOrderList) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel();
                    carousel.getCarouselCourses().addAll(list);
                    return carousel;
                })
                .toList();
        Map<ServiceProductCycleSchema, Set<Carousel>> courseCarouselMap = new HashMap<>();
        for (int i = 0; i < carouselList.size(); i++) {
            Carousel carousel1 = carouselList.get(i);
            carousel1.setCarouselOrdinal(i);
            carousel1.getCarouselCourses().forEach(course ->
                    courseCarouselMap.computeIfAbsent(course, k -> new HashSet<>()).add(carousel1));
        }

        Map<ServiceProductCycleOrder, List<ServiceProductCycleOrderItem>> electiveRankingElectiveListMap = new HashMap<>();

        serviceProductCycleOrderList.forEach(electiveRanking -> {
                    List<ServiceProductCycleOrderItem> listOfUnassignedActiveServiceProductCycleOrderItems = new ArrayList<>(electiveRanking.getListOfActiveElectives());
                    electiveRankingElectiveListMap.put(electiveRanking, listOfUnassignedActiveServiceProductCycleOrderItems);
                }
        );

        boolean uniquenessAssignment = true;
        while (!electiveRankingElectiveListMap.isEmpty()) {

            // Tie-breaker check on the basis of avoiding the busiest carousel.
            if (!uniquenessAssignment) {
                List<ServiceProductCycleOrder> serviceProductCycleOrders = new ArrayList<>(electiveRankingElectiveListMap.keySet());
                for (ServiceProductCycleOrder serviceProductCycleOrder : serviceProductCycleOrders) {
                    List<ServiceProductCycleOrderItem> serviceProductCycleOrderItemListToModify = electiveRankingElectiveListMap.get(serviceProductCycleOrder);
                    List<ServiceProductCycleOrderItem> serviceProductCycleOrderItemListToIterate = new ArrayList<>(serviceProductCycleOrderItemListToModify);
                    // Variable to hold tie-breaking elective
                    ServiceProductCycleOrderItem tieBreakerServiceProductCycleOrderItem = null;
                    int optionCountForTiebreaker = 0;
                    // Number of subscribers to the least busy carousel for the tie-breaking elective.
                    int minSubscriberCount = 0;
                    for (ServiceProductCycleOrderItem serviceProductCycleOrderItem : serviceProductCycleOrderItemListToIterate) {
                        ServiceProductCycleSchema serviceProductCycleSchema = serviceProductCycleOrderItem.getserviceProductCycleSchema();
                        // Fetch a safe-to-modify copy of the carousels featuring this course.
                        List<Carousel> carousels = new ArrayList<>(courseCarouselMap.get(serviceProductCycleSchema));
                        // Filter the list down to carousels that this elective ranking isn't already subscribed to.
                        carousels.removeIf(carousel -> serviceProductCycleOrder.getSubscribedCarousels().contains(carousel));
                        int optionCount = carousels.size();
                        for (Carousel carousel : carousels) {
                            int subscribersCountPerCarouselCourse = carousel.getSubscribersPerCourse(serviceProductCycleSchema).size();
                            // We're looking for the least busy carousel, so swap if it's the first pass or if the option count is <= and we find a new min.
                            if (tieBreakerServiceProductCycleOrderItem == null ||
                                    optionCount < optionCountForTiebreaker ||
                                    (subscribersCountPerCarouselCourse < minSubscriberCount && optionCount == optionCountForTiebreaker)) {
                                tieBreakerServiceProductCycleOrderItem = serviceProductCycleOrderItem;
                                minSubscriberCount = subscribersCountPerCarouselCourse;
                                optionCountForTiebreaker = optionCount;
                            }
                        }
                    }
                    // TODO fix this bug!!! Why does it sometimes throw this error?
                    if (tieBreakerServiceProductCycleOrderItem == null)
                        throw new AssertionError(); // How could this be null? There would have to be no unsubscribed carousels, or no unassigned electives.
                    ServiceProductCycleSchema tieBreakingServiceProductCycleSchema = tieBreakerServiceProductCycleOrderItem.getserviceProductCycleSchema();
                    Set<Carousel> carousels = new HashSet<>(courseCarouselMap.get(tieBreakingServiceProductCycleSchema));
                    carousels.removeIf(carousel -> serviceProductCycleOrder.getSubscribedCarousels().contains(carousel));
                    Carousel carouselWithFewestSubscribers = null;
                    int lowestSize = 0;
                    for (Carousel carousel : carousels) {
                        int size = carousel.getSubscribersPerCourse(tieBreakingServiceProductCycleSchema).size();
                        if (carouselWithFewestSubscribers == null || lowestSize == 0 || (size < lowestSize && size > 0)) {
                            carouselWithFewestSubscribers = carousel;
                            lowestSize = size;
                        }
                    }
                    tieBreakerServiceProductCycleOrderItem.setAssignedCarousel(carouselWithFewestSubscribers);
                    uniquenessAssignment = true;
                    serviceProductCycleOrderItemListToModify.remove(tieBreakerServiceProductCycleOrderItem);
                }
            }

            while (uniquenessAssignment) {
                uniquenessAssignment = false;
                List<ServiceProductCycleOrder> serviceProductCycleOrders = new ArrayList<>(electiveRankingElectiveListMap.keySet());
                for (ServiceProductCycleOrder serviceProductCycleOrder : serviceProductCycleOrders) {
                    List<ServiceProductCycleOrderItem> serviceProductCycleOrderItemListToModify = electiveRankingElectiveListMap.get(serviceProductCycleOrder);
                    List<ServiceProductCycleOrderItem> serviceProductCycleOrderItemListToIterate = new ArrayList<>(serviceProductCycleOrderItemListToModify);
                    for (ServiceProductCycleOrderItem serviceProductCycleOrderItem : serviceProductCycleOrderItemListToIterate) {
                        ServiceProductCycleSchema serviceProductCycleSchema = serviceProductCycleOrderItem.getserviceProductCycleSchema();
                        List<Carousel> carousels = new ArrayList<>(courseCarouselMap.get(serviceProductCycleSchema));
                        carousels.removeIf(carousel -> serviceProductCycleOrder.getSubscribedCarousels().contains(carousel));
                        if (carousels.size() == 1) {
                            serviceProductCycleOrderItem.setAssignedCarousel(carousels.get(0));
                            uniquenessAssignment = true;
                            serviceProductCycleOrderItemListToModify.remove(serviceProductCycleOrderItem);
                            if (serviceProductCycleOrderItemListToModify.isEmpty())
                                electiveRankingElectiveListMap.remove(serviceProductCycleOrder);
                        }
                    }
                }
            }


        }
        return carouselList;
}

    public static void initialiseAndPersistCarousels(Session session, Integer yearGroupRank) {
        ServiceProductCategory yearGroupProductCategory = AcademicDataService.getYearGroupProductCategory(session, yearGroupRank);


        List<ServiceProductCycleOrder> serviceProductCycleOrders = ElectiveService.getElectiveRankings(session, yearGroupProductCategory);
        int activeElectiveCount = serviceProductCycleOrders.get(0).getListOfActiveElectives().size();
        LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix = convertElectiveRankingsToMatrix(serviceProductCycleOrders, activeElectiveCount);
        List<Carousel> carousels;


        carousels = assignElectivesToCarousel(courseLeanElectiveCarouselMatrix, serviceProductCycleOrders, yearGroupProductCategory);

        persistEntityList(session, carousels);

    }


}
