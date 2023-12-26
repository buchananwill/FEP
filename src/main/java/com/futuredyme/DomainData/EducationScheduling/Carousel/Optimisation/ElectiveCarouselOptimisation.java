package com.futuredyme.DomainData.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.GenericData.CarouselScheduling.*;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.GenericData.PhysicalEntities.TestPersistence.persistEntityList;

public class ElectiveCarouselOptimisation {
    public static LeanCarouselOptionMatrix<ServiceProductCycleSchema> convertElectiveRankingsToMatrix(List<CarouselOrder> carouselOrderList, Integer electiveCarouselLength) {
        List<List<ServiceProductCycleSchema>> courseElectiveList = carouselOrderList.stream()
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

    private static List<ServiceProductCycleSchema> convertElectiveRankingToCourseList(CarouselOrder carouselOrder) {
        return carouselOrder.getOrderItems().stream()
                .filter(CarouselOrderItem::isActive)
                .map(CarouselOrderItem::getserviceProductCycleSchema).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanCarouselOptionMatrix<ServiceProductCycleSchema> matrix, List<CarouselOrder> carouselOrderList, KnowledgeLevel knowledgeLevel) {
        CarouselGroup carouselGroup = new CarouselGroup(UUID.randomUUID());
        carouselGroup.setName("Year " + knowledgeLevel.getLevelOrdinal());
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel(knowledgeLevel);
                    carousel.addAll(list);
                    carousel.setCarouselGroup(carouselGroup);
                    return carousel;
                })
                .toList();

        Map<Set<ServiceProductCycleSchema>, List<ServiceProductCycleSchema>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        carouselOrderList.forEach(electiveRanking -> {
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<CarouselOrderItem> listOfActiveCarouselOrderItems = electiveRanking.getListOfActiveElectives();
            Map<ServiceProductCycleSchema, CarouselOrderItem> courseElectiveMap = new HashMap<>();
            listOfActiveCarouselOrderItems.forEach(elective -> courseElectiveMap.put(elective.getserviceProductCycleSchema(), elective));
            List<ServiceProductCycleSchema> course = carouselElementSequenceMap.get(serviceProductCycleSchemaSet);
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i+1);
                CarouselOrderItem carouselOrderItem = courseElectiveMap.get(course.get(i));
                carouselOrderItem.setAssignedCarousel(carousel);
            }
        });
        return carouselList;
    }

    public static void initialiseAndPersistCarousels(Session session, KnowledgeLevel knowledgeLevel) {

        List<UserPartyRole> yearGroupsByServiceProductTypeSet = StudentService.getUserPartyRolesByKnowledgeLevel(session, knowledgeLevel);

        Set<Integer> idSet = yearGroupsByServiceProductTypeSet.stream().map(UserPartyRole::getId).collect(Collectors.toSet());

        List<CarouselOrder> carouselOrders = HibernateQuery.findServiceProductOrdersFromUserRoleIds(session, idSet);
        int activeElectiveCount = carouselOrders.stream()
                .mapToInt(order -> order.getListOfActiveElectives().size())
                .max()
                .orElse(0);
        LeanCarouselOptionMatrix<ServiceProductCycleSchema> courseLeanCarouselOptionMatrix = convertElectiveRankingsToMatrix(carouselOrders, activeElectiveCount);
        List<Carousel> carousels;




        carousels = assignElectivesToCarousel(courseLeanCarouselOptionMatrix, carouselOrders, knowledgeLevel);

        if (knowledgeLevel.getLevelOrdinal() > 11) {
            carouselOrders.forEach(serviceProductCycleOrder -> {
                List<CarouselOrderItem> listOfActiveElectives = serviceProductCycleOrder.getListOfActiveElectives();
                listOfActiveElectives.get(listOfActiveElectives.size()-1).setActive(false);
            });
        }

        persistEntityList(session, carousels);
        session.flush();

        List<CarouselOrderItem> activeItems = carouselOrders.stream().map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();

        Map<CarouselOption, List<CarouselOrderItem>> activeItemsGroupedByCarouselOption = activeItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOption));

        Map<ServiceProductCycleSchema, List<CarouselOrderItem>> activeItemsGroupedBySchema = activeItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getserviceProductCycleSchema));

        // TODO Turn this hack into a user-triggered choice. We need Art and DT to be on the same Carousel for the Judd schema to work.
//        if (knowledgeLevel.getLevelOrdinal() >= 12) {
//            Map<Carousel, List<CarouselOption>> carouselListMap = activeItemsGroupedByCarouselOption.keySet().stream().collect(Collectors.groupingBy(CarouselOption::getCarousel));
//            Set<Map.Entry<Carousel, List<CarouselOption>>> carouselsWithArt = carouselListMap.entrySet().stream().filter(carouselListEntry -> carouselListEntry.getValue().stream().anyMatch(carouselOption -> carouselOption.getServiceProductCycleSchema().getKnowledgeDomain().getName().equals(AcademicConstants.ART))).collect(Collectors.toSet());
//            if (carouselsWithArt.stream().noneMatch(entry -> entry.getValue().stream().anyMatch(carouselOption -> carouselOption.getServiceProductCycleSchema().getKnowledgeDomain().getName().equals(AcademicConstants.DESIGN_AND_T)))) {
//                List<CarouselOption> sortedOptionsBySubscriberCount = activeItemsGroupedByCarouselOption.keySet().stream().sorted(Comparator.comparingInt(option -> activeItemsGroupedBySchema.get(option.getServiceProductCycleSchema()).size())).toList();
//                CarouselOption carouselOption1 = sortedOptionsBySubscriberCount.get(0);
//                CarouselOption carouselOption2 = sortedOptionsBySubscriberCount.get(1);
//                Carousel carousel1 = carouselOption1.getCarousel();
//                Carousel carousel2 = carouselOption2.getCarousel();
//                carouselOption1.setCarousel(carousel2);
//                carouselOption2.setCarousel(carousel1);
//            }
//        }


        CarouselManipulation carouselManipulation = new CarouselManipulation(new ArrayList<>(activeItemsGroupedByCarouselOption.keySet()), activeItems);

        if (knowledgeLevel.getLevelOrdinal() == 9) {
            carouselManipulation.splitCarousels(session, 2);
        } else {
            carouselManipulation.balanceCarousels();
        }

    }


}
