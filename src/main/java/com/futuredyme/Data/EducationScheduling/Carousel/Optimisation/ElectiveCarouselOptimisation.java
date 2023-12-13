package com.futuredyme.Data.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.ElectiveService;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;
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

        List<LinkedHashSet<CarouselElement<ServiceProductCycleSchema>>> carouselElementSetList = courseElectiveList.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toCollection(LinkedHashSet::new))).toList();

        return new LeanCarouselOptionMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electiveCarouselLength, carouselElementSetList);
    }

    private static List<ServiceProductCycleSchema> convertElectiveRankingToCourseList(ServiceProductCycleOrder serviceProductCycleOrder) {
        return serviceProductCycleOrder.getOrderItems().stream()
                .filter(ServiceProductCycleOrderItem::isActive)
                .map(ServiceProductCycleOrderItem::getserviceProductCycleSchema).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanCarouselOptionMatrix<ServiceProductCycleSchema> matrix, List<ServiceProductCycleOrder> serviceProductCycleOrderList, KnowledgeLevel knowledgeLevel) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel(knowledgeLevel);
                    carousel.addAll(list);
                    return carousel;
                })
                .toList();
        Map<Set<ServiceProductCycleSchema>, List<ServiceProductCycleSchema>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        serviceProductCycleOrderList.forEach(electiveRanking -> {
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<ServiceProductCycleOrderItem> listOfActiveServiceProductCycleOrderItems = electiveRanking.getListOfActiveElectives();
            Map<ServiceProductCycleSchema, ServiceProductCycleOrderItem> courseElectiveMap = new HashMap<>();
            listOfActiveServiceProductCycleOrderItems.forEach(elective -> courseElectiveMap.put(elective.getserviceProductCycleSchema(), elective));
            List<ServiceProductCycleSchema> course = carouselElementSequenceMap.get(serviceProductCycleSchemaSet);
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i+1);
                ServiceProductCycleOrderItem serviceProductCycleOrderItem = courseElectiveMap.get(course.get(i));
                serviceProductCycleOrderItem.setAssignedCarousel(carousel);
            }
        });
        return carouselList;
    }

    public static void initialiseAndPersistCarousels(Session session, KnowledgeLevel knowledgeLevel) {

        List<UserPartyRole> yearGroupsByServiceProductTypeSet = StudentService.getUserPartyRolesByKnowledgeLevel(session, knowledgeLevel);

        Set<Integer> idSet = yearGroupsByServiceProductTypeSet.stream().map(UserPartyRole::getId).collect(Collectors.toSet());

        List<ServiceProductCycleOrder> serviceProductCycleOrders = ElectiveService.getServiceProductOrdersFromUserRoleIds(session, idSet);
        int activeElectiveCount = serviceProductCycleOrders.stream()
                .mapToInt(order -> order.getListOfActiveElectives().size())
                .max()
                .orElse(0);
        LeanCarouselOptionMatrix<ServiceProductCycleSchema> courseLeanCarouselOptionMatrix = convertElectiveRankingsToMatrix(serviceProductCycleOrders, activeElectiveCount);
        List<Carousel> carousels;




        carousels = assignElectivesToCarousel(courseLeanCarouselOptionMatrix, serviceProductCycleOrders, knowledgeLevel);

        if (knowledgeLevel.getLevelOrdinal() > 11) {
            serviceProductCycleOrders.forEach(serviceProductCycleOrder -> {
                List<ServiceProductCycleOrderItem> listOfActiveElectives = serviceProductCycleOrder.getListOfActiveElectives();
                listOfActiveElectives.get(listOfActiveElectives.size()-1).setActive(false);
            });
        }

        persistEntityList(session, carousels);
        session.flush();

        List<ServiceProductCycleOrderItem> activeItems = serviceProductCycleOrders.stream().map(ServiceProductCycleOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(ServiceProductCycleOrderItem::isActive)
                .toList();

        Map<CarouselOption, List<ServiceProductCycleOrderItem>> activeItemsGroupedByCarouselOption = activeItems.stream().collect(Collectors.groupingBy(ServiceProductCycleOrderItem::getCarouselOption));

        Map<ServiceProductCycleSchema, List<ServiceProductCycleOrderItem>> activeItemsGroupedBySchema = activeItems.stream().collect(Collectors.groupingBy(ServiceProductCycleOrderItem::getserviceProductCycleSchema));

        // TODO Turn this hack into a user-triggered choice. We need Art and DT to be on the same Carousel for the Judd schema to work.
        if (knowledgeLevel.getLevelOrdinal() >= 12) {
            Map<Carousel, List<CarouselOption>> carouselListMap = activeItemsGroupedByCarouselOption.keySet().stream().collect(Collectors.groupingBy(CarouselOption::getCarousel));
            Set<Map.Entry<Carousel, List<CarouselOption>>> carouselsWithArt = carouselListMap.entrySet().stream().filter(carouselListEntry -> carouselListEntry.getValue().stream().anyMatch(carouselOption -> carouselOption.getServiceProductCycleSchema().getKnowledgeDomain().getName().equals(AcademicConstants.ART))).collect(Collectors.toSet());
            if (carouselsWithArt.stream().noneMatch(entry -> entry.getValue().stream().anyMatch(carouselOption -> carouselOption.getServiceProductCycleSchema().getKnowledgeDomain().getName().equals(AcademicConstants.DESIGN_AND_T)))) {
                List<CarouselOption> sortedOptionsBySubscriberCount = activeItemsGroupedByCarouselOption.keySet().stream().sorted(Comparator.comparingInt(option -> activeItemsGroupedBySchema.get(option.getServiceProductCycleSchema()).size())).toList();
                CarouselOption carouselOption1 = sortedOptionsBySubscriberCount.get(0);
                CarouselOption carouselOption2 = sortedOptionsBySubscriberCount.get(1);
                Carousel carousel1 = carouselOption1.getCarousel();
                Carousel carousel2 = carouselOption2.getCarousel();
                carouselOption1.setCarousel(carousel2);
                carouselOption2.setCarousel(carousel1);
            }
        }


        new CarouselBalancing(new ArrayList<>(activeItemsGroupedByCarouselOption.keySet()), activeItems);

    }


}
