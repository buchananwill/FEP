package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix.CarouselElement;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix.CarouselMatrix;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix.GraphAffinityCarouselMatrix;
import com.futuredyme.Data.Generic.CarouselScheduling.*;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskTypeClosure;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import com.futuredyme.ServiceLayers.Services.Academic.StudentService;
import org.hibernate.Session;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Hibernate.Create.persistEntityList;

public class ElectiveCarouselOptimisation {
    public static CarouselMatrix<WorkProjectSeriesSchema> convertElectiveRankingsToMatrix(List<CarouselOrder> carouselOrderList, Integer electiveCarouselLength) {
        List<List<WorkProjectSeriesSchema>> courseElectiveList = carouselOrderList.stream()
                .map(ElectiveCarouselOptimisation::convertElectiveRankingToCourseList)
                .toList();

        Map<WorkProjectSeriesSchema, CarouselElement<WorkProjectSeriesSchema>> courseCarouselElementMap = new HashMap<>();
        Set<WorkProjectSeriesSchema> uniqueValues = new HashSet<>();
        for (List<WorkProjectSeriesSchema> workProjectSeriesSchemas : courseElectiveList) {
            for (WorkProjectSeriesSchema course : workProjectSeriesSchemas) {
                if (course == null) {
                    System.out.println("Null again!");
                }
                if (uniqueValues.add(course)) {
                    if (courseCarouselElementMap.put(course, new CarouselElement<>(course)) != null) {
                        throw new IllegalStateException("Duplicate key");
                    }
                }
            }
        }


        List<LinkedHashSet<CarouselElement<WorkProjectSeriesSchema>>> carouselElementSetList = courseElectiveList.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toCollection(LinkedHashSet::new))).toList();

        HashSet<CarouselElement<WorkProjectSeriesSchema>> carouselElements = new HashSet<>(courseCarouselElementMap.values());
        Map<CarouselElement<WorkProjectSeriesSchema>, Integer> carouselElementIntegerMap = carouselElements.stream().collect(Collectors.toMap(
                Function.identity(),
                cElement -> Math.round(cElement.getMappedElement().getUserToProviderRatio())
        ));


        return new GraphAffinityCarouselMatrix<>(carouselElements, electiveCarouselLength, carouselElementSetList, carouselElementIntegerMap);

//        return new GraphAffinityCarouselMatrix<>(carouselElements, electiveCarouselLength, carouselElementSetList, carouselElementIntegerMap);
    }

    private static List<WorkProjectSeriesSchema> convertElectiveRankingToCourseList(CarouselOrder carouselOrder) {
        return carouselOrder.getOrderItems().stream()
                .filter(CarouselOrderItem::isActive)
                .map(CarouselOrderItem::getWorkProjectSeriesSchema).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(CarouselMatrix<WorkProjectSeriesSchema> matrix, List<CarouselOrder> carouselOrderList, KnowledgeLevel knowledgeLevel) {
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
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i+1);
                CarouselOrderItem carouselOrderItem = courseElectiveMap.get(course.get(i));
                carouselOrderItem.setAssignedCarousel(carousel);
            }
        });
        return carouselList;
    }

    public static void initialiseAndPersistCarousels(Session session, Integer yearGroupCohortInt, int knowledgeLevelOrdinal) {
        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = Find.findKnowledgeLevelByServiceCategoryName(session, AcademicConstants.SECONDARY);

        Optional<KnowledgeLevel> first = knowledgeLevelByServiceCategoryName.stream().filter(kl -> kl.getLevelOrdinal().equals(knowledgeLevelOrdinal)).findFirst();
        if (first.isEmpty()) return;
        KnowledgeLevel knowledgeLevel = first.get();

        List<UserRole> yearGroupsByServiceProductTypeSet = StudentService.getUserRolesByYearGroupCohort(session, yearGroupCohortInt);

        Set<Long> idSet = yearGroupsByServiceProductTypeSet.stream().map(UserRole::getId).collect(Collectors.toSet());

        List<CarouselOrder> carouselOrders = Find.findCarouselOrdersFromUserRoleIds(session, idSet);
        int activeElectiveCount = carouselOrders.stream()
                .mapToInt(order -> order.getListOfActiveElectives().size())
                .max()
                .orElse(0);
        CarouselMatrix<WorkProjectSeriesSchema> carouselMatrix = convertElectiveRankingsToMatrix(carouselOrders, activeElectiveCount);
        List<Carousel> carousels;


        WorkTaskType workTaskTypeByName = Find.findWorkTaskTypeByName(session, AcademicConstants.CAROUSEL_WORK_TASK_TYPE);

        List<WorkProjectSeriesSchema> schemaList = workTaskTypeByName.getClosuresAsParent().stream().map(WorkTaskTypeClosure::getChild).filter(wtt -> wtt.getKnowledgeLevel() != null && wtt.getKnowledgeLevel().equals(knowledgeLevel))
                .findFirst()
                .map(WorkTaskType::getWorkProjectSeriesSchemas)
                .stream().flatMap(Collection::stream)
                .toList();


        carousels = assignElectivesToCarousel(carouselMatrix, carouselOrders, knowledgeLevel);
        if (carousels.size() > schemaList.size()) {
            throw new IllegalArgumentException("Not enough schemas for carousels!");
        };

        for (int i = 0; i < carousels.size(); i++) {
            Carousel carousel = carousels.get(i);
            WorkProjectSeriesSchema schema = schemaList.get(i);
            carousel.setWorkProjectSeriesSchema(schema);
        }

        persistEntityList(session, schemaList);



        // Taken out because A-Levels are no longer choosing an extra subject to bump up the Option Block number.
//        if (knowledgeLevel.getLevelOrdinal() > 11) {
//            carouselOrders.forEach(serviceProductSeriesOrder -> {
//                List<CarouselOrderItem> listOfActiveElectives = serviceProductSeriesOrder.getListOfActiveElectives();
//                listOfActiveElectives.get(listOfActiveElectives.size()-1).setActive(false);
//            });
//        }

        persistEntityList(session, carousels);

        List<CarouselOrderItem> activeItems = carouselOrders.stream().map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();

        Map<CarouselOption, List<CarouselOrderItem>> activeItemsGroupedByCarouselOption = activeItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getCarouselOption));

        Map<WorkProjectSeriesSchema, List<CarouselOrderItem>> activeItemsGroupedBySchema = activeItems.stream().collect(Collectors.groupingBy(CarouselOrderItem::getWorkProjectSeriesSchema));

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

//        if (knowledgeLevel.getLevelOrdinal() == 9) {
//            carouselManipulation.splitCarousels(session, 2);
//        } else {
            carouselManipulation.balanceCarousels();
//        }

    }


}
