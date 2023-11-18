package com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.LeanCarouselOptionMatrix;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.ElectivePreferenceDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.YearGroupWithElectivesDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

@Service
public class ElectiveService {

    private final SessionFactory sessionFactory;

    public ElectiveService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<List<ElectiveDTO>> getElectiveCarouselStoredMappings(StudentService studentService, Integer yearGroupInt) {
        List<ServiceProductCycleOrder> serviceProductCycleOrders = getElectiveRankings(studentService, yearGroupInt);

        return ElectiveService.extractElectiveDTOs(serviceProductCycleOrders);
    }
    public List<List<ElectiveDTO>> getElectiveCarouselDefaultMappings(StudentService studentService, Integer yearGroupRank) {
        List<ServiceProductCycleOrder> serviceProductCycleOrders = getElectiveRankings(studentService, yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanCarouselOptionMatrix<ServiceProductCycleSchema> courseLeanCarouselOptionMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(serviceProductCycleOrders, electiveCarouselLength);
        return ElectiveService.extractElectiveDTOs(courseLeanCarouselOptionMatrix);
//        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(LeanCarouselOptionMatrix<ServiceProductCycleSchema> courseLeanCarouselOptionMatrix) {
        List<List<CarouselElement<ServiceProductCycleSchema>>> fullGroupingsList = courseLeanCarouselOptionMatrix.getFullGroupingsList();

        List<List<ElectiveDTO>> electiveUsageCountGrid = new ArrayList<>();

        int maxLength = fullGroupingsList.stream()
                .mapToInt(List::size)
                .max().orElse(0);

        for (int i = 0; i < fullGroupingsList.size(); i++) {
            List<CarouselElement<ServiceProductCycleSchema>> carouselElements = fullGroupingsList.get(i);
            for (int j = 0; j < maxLength; j++) {
                if (electiveUsageCountGrid.size() < carouselElements.size()) {
                    electiveUsageCountGrid.add(new ArrayList<>());
                }
                List<ElectiveDTO> electiveDTOList = electiveUsageCountGrid.get(j);
                ServiceProductCycleSchema mappedElement = carouselElements.get(j).getMappedElement();
                ElectiveDTO electiveDTO = getElectiveDTO(mappedElement)
                        .setCourseCarouselId(j)
                        .setCarouselId(i);
                electiveDTOList.add(electiveDTO);
            }
        }
        return electiveUsageCountGrid;
    }

    @NotNull
    private static ElectiveDTO getElectiveDTO(ServiceProductCycleSchema mappedElement) {
        ElectiveDTO electiveDTO = new ElectiveDTO();
        String substring = ElectiveDTO.getElectiveDescription(mappedElement).trim();
        return electiveDTO.setName(substring).setUuid(mappedElement.getId().toString());


    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(List<ServiceProductCycleOrder> electiveRankingsList) {
        Map<Carousel, Map<ServiceProductCycleSchema, ElectiveDTO>> carouselListMap = getCarouselMapMap(electiveRankingsList);

        List<List<ElectiveDTO>> pivotedList = new ArrayList<>();
        List<Carousel> toSort = new ArrayList<>(carouselListMap.keySet());
        toSort.sort(Comparator.comparing(Carousel::getCarouselOrdinal));
        for (Carousel carousel : toSort) {
            Map<ServiceProductCycleSchema, ElectiveDTO> value = carouselListMap.get(carousel);
//        }
//        for (Map<ServiceProductCycleSchema, ElectiveDTO> value : carouselListMap.values()) {
            int counter = 0;
            List<ElectiveDTO> electiveDTOsortedList = value.values().stream().sorted((dto1, dto2) -> dto2.getSubscriberPartyIDs().size() - dto1.getSubscriberPartyIDs().size()).toList();
            for (ElectiveDTO electiveDTO : electiveDTOsortedList) {
                if (pivotedList.size() <= counter) pivotedList.add(new ArrayList<>());
                List<ElectiveDTO> electiveDTOList = pivotedList.get(counter);
                electiveDTOList.add(electiveDTO);
                electiveDTO.setCourseCarouselId(counter);
                counter++;
            }
        }

        return pivotedList;
    }

    public List<ServiceProductCycleOrder> getElectiveRankings(StudentService studentService, Integer yearGroupRank) {
        List<PartyGroup> yearGroups = studentService.getYearGroups(List.of(yearGroupRank));
        PartyGroup yearGroup = yearGroups.get(0);

        Set<Integer> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getId).collect(Collectors.toSet());


        try (Session session = sessionFactory.openSession()) {
            return getElectiveRankingsFromUserRoleIds(session, personIdSet);
        }
    }
    public static List<ServiceProductCycleOrder> getElectiveRankings(Session session, ServiceCategory academicLevel) {

        return session.createSelectionQuery("from ServiceProductCycleOrder er " +
                "join UserPartyRole upr on upr = er.serviceUser " +
                "join ServiceCategory sc on sc = upr.userRoleType.serviceProductType.serviceCategory " +
                "where sc = :yearGroup", ServiceProductCycleOrder.class)
                .setParameter("yearGroup", academicLevel)
                .getResultList();

    }



    public static List<ServiceProductCycleOrder> getElectiveRankingsFromUserRoleIds(Session session, Set<Integer> userRoleIdSet) {
        return session.createSelectionQuery("from ServiceProductCycleOrder as spco " +
                        "join fetch ServiceProductCycleOrderItem spcoi on spco = spcoi.serviceProductCycleOrder " +
                        "join fetch ServiceProductCycleSchema spcs on spcs = spcoi.serviceProductCycleSchema " +
                        "join fetch CarouselOption co on co = spcoi.assignedCarouselOption " +
                        "join fetch Carousel car on car = co.carousel " +
                        "where spco.serviceUser.id in :userRoleIdSet ", ServiceProductCycleOrder.class)
                .setParameter("userRoleIdSet", userRoleIdSet)
                .getResultList();
    }


    public static List<? extends ElectivePreferenceDTO> getElectivePreferencesByPartyIds(Session session, Set<Integer> partyIds) {
            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = null;
        try (session) {
            electiveRankingsFromPartyIds = getElectiveRankingsFromUserRoleIds(session, partyIds);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (electiveRankingsFromPartyIds!=null){
               return getElectivePreferenceDTOList(electiveRankingsFromPartyIds);
        }
        return null;
    }

    private static List<ElectivePreferenceDTO> getElectivePreferenceDTOList(List<ServiceProductCycleOrder> electiveRankingsFromPartyIds) {
        return electiveRankingsFromPartyIds.stream()
                .flatMap(electiveRanking -> electiveRanking.getElectives().stream().map(ElectivePreferenceDTO::extract))
                .sorted(Comparator
                        .comparing(ElectivePreferenceDTO::partyId)
                        .thenComparing(ElectivePreferenceDTO::preferencePosition))
                .toList();
    }

    public YearGroupWithElectivesDTO getYearGroupWithElectives(Integer yearGroupIntRank) {
        YearGroupWithElectivesDTO responseDTO = null;
        Transaction tx = null;

        Session session = sessionFactory.openSession();
        try {
            tx = session.beginTransaction();
            List<UserPartyRole> yearGroup = StudentService.getSingleYearGroup(session, yearGroupIntRank);
            List<StudentDTO> studentDTOList = StudentService.getStudentDTOs(yearGroup, session);

            Set<Integer> studentIdList = studentDTOList.stream().map(StudentDTO::id).collect(Collectors.toSet());
            List<ServiceProductCycleOrder> electiveRankingsFromUserRoleIds = getElectiveRankingsFromUserRoleIds(session, studentIdList);
            List<ElectiveDTO> electiveDTOS = extractElectiveDTOFlatList(electiveRankingsFromUserRoleIds);
            List<ElectivePreferenceDTO> electivePreferenceDTOList = getElectivePreferenceDTOList(electiveRankingsFromUserRoleIds);
            List<Integer> rowsAndColumns = getCarouselRowsAndColumns(session, yearGroupIntRank);

            responseDTO = new YearGroupWithElectivesDTO(yearGroupIntRank, rowsAndColumns.get(0), rowsAndColumns.get(1), studentDTOList, electiveDTOS, electivePreferenceDTOList);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) session.close();
        } finally {
            session.close();
        }
        return responseDTO;
    }

    private static List<Integer> getCarouselRowsAndColumns(Session session, Integer yearGroupIntRank) {
        List<Carousel> carouselList = session.createSelectionQuery("from Carousel car " +
                        "join ServiceCategory sc on sc = car.yearGroupProductCategory " +
                        "where sc.name like :yearGroupIntRank", Carousel.class)
                .setParameter("yearGroupIntRank", "%" + yearGroupIntRank + "%")
                .getResultList();
        Integer rows = carouselList.stream().map(Carousel::getCarouselCourses).max(Comparator.comparing(Set::size)).map(Set::size).orElse(0);
        int columns = carouselList.isEmpty() ? 0 : carouselList.size();
        return List.of(rows, columns);
    }

    private static List<ElectiveDTO> extractElectiveDTOFlatList(List<ServiceProductCycleOrder> electiveRankingsList) {
        Map<Carousel, Map<ServiceProductCycleSchema, ElectiveDTO>> carouselListMap = getCarouselMapMap(electiveRankingsList);

        List<ElectiveDTO> flatList = new ArrayList<>();
        List<Carousel> toSort = new ArrayList<>(carouselListMap.keySet());
        toSort.sort(Comparator.comparing(Carousel::getId));
        for (Carousel carousel : toSort) {
            Map<ServiceProductCycleSchema, ElectiveDTO> value = carouselListMap.get(carousel);
            int counter = 0;
            List<ElectiveDTO> electiveDTOsortedList = value.values().stream().sorted((dto1, dto2) -> dto2.getSubscriberPartyIDs().size() - dto1.getSubscriberPartyIDs().size()).toList();
            for (ElectiveDTO electiveDTO : electiveDTOsortedList) {
                flatList.add(electiveDTO);
                electiveDTO.setCourseCarouselId(counter);
                counter++;
            }
        }

        return flatList;
    }

    @NotNull
    private static Map<Carousel, Map<ServiceProductCycleSchema, ElectiveDTO>> getCarouselMapMap(List<ServiceProductCycleOrder> electiveRankingsList) {
        Map<Carousel, Map<ServiceProductCycleSchema, ElectiveDTO>> carouselListMap = new HashMap<>();
        for (ServiceProductCycleOrder serviceProductCycleOrder : electiveRankingsList) {
            List<ServiceProductCycleOrderItem> listOfActiveServiceProductCycleOrderItems = serviceProductCycleOrder.getListOfActiveElectives();
            for (ServiceProductCycleOrderItem serviceProductCycleOrderItem : listOfActiveServiceProductCycleOrderItems) {
                Carousel assignedCarousel = serviceProductCycleOrderItem.getAssignedCarousel();
                Map<ServiceProductCycleSchema, ElectiveDTO> courseElectiveDTOMap = carouselListMap.computeIfAbsent(assignedCarousel, k -> {
                    Map<ServiceProductCycleSchema, ElectiveDTO> mappedMap = new HashMap<>();
                    for (ServiceProductCycleSchema course : assignedCarousel.getCarouselCourses()) {
                        mappedMap.put(course, getElectiveDTO(course).setCarouselId(assignedCarousel.getId()));
                    }
                    return mappedMap;
                });
                ElectiveDTO electiveDTO = courseElectiveDTOMap.get(serviceProductCycleOrderItem.getserviceProductCycleSchema());
                electiveDTO.addSubscriber(serviceProductCycleOrder.getServiceUser().getPartyAssignedToRole().getId());
            }
        }
        return carouselListMap;
    }

    public Map<Integer, List<ElectivePreferenceDTO>> putCarouselAssignments(Map<Integer, List<ElectivePreferenceDTO>> updatedCarouselAssignments) {

                sessionFactory.inTransaction(session -> {
            List<ServiceProductCycleOrder> updatedRankings = new ArrayList<>();

            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = getElectiveRankingsFromUserRoleIds(session, updatedCarouselAssignments.keySet());


            Map<ServiceProductCycleOrder, Map<String, ServiceProductCycleOrderItem>> uuidToCourseMap = electiveRankingsFromPartyIds.stream().collect(Collectors.toMap(
                    Function.identity(),
                    electiveRanking -> electiveRanking.getElectives().stream().collect(Collectors.toMap(
                            spcoi -> spcoi.getserviceProductCycleSchema().getId().toString(),
                            Function.identity()
                    ))
            ));

            Set<Integer> carouselIds = updatedCarouselAssignments.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::assignedCarouselId).collect(Collectors.toSet());

            Map<Integer, Carousel> carouselIdMap = session.createSelectionQuery("from Carousel c " +
                            "where c.id in :carouselIdSet", Carousel.class)
                    .setParameter("carouselIdSet", carouselIds)
                    .getResultList().stream().collect(Collectors.toMap(
                            Carousel::getId,
                            Function.identity()
                    ));


            carouselIdMap.keySet().forEach(System.out::println);

            for (ServiceProductCycleOrder electiveRankingsFromPartyId : electiveRankingsFromPartyIds) {
                List<ElectivePreferenceDTO> electivePreferenceDTOS = updatedCarouselAssignments.get(electiveRankingsFromPartyId.getServiceUser().getPartyAssignedToRole().getId());
                Map<String, ServiceProductCycleOrderItem> stringServiceProductCycleOrderItemMap = uuidToCourseMap.get(electiveRankingsFromPartyId);
                for (ElectivePreferenceDTO electivePreferenceDTO : electivePreferenceDTOS) {
                    ServiceProductCycleOrderItem serviceProductCycleOrderItem = stringServiceProductCycleOrderItemMap.get(electivePreferenceDTO.uuid());
                    Carousel carousel = carouselIdMap.get(electivePreferenceDTO.assignedCarouselId());
                    if (carousel == null) {
                        continue;
//                        System.out.println("Null carousel: " + electivePreferenceDTO.assignedCarouselId());
                    } else {
                    serviceProductCycleOrderItem.setAssignedCarousel(carousel);
//                        System.out.println("Assigned carousel: " + carousel.getCarouselId());
                    }
                    serviceProductCycleOrderItem.setActive(electivePreferenceDTO.isActive());
                }
            }



            electiveRankingsFromPartyIds.forEach(session::persist);
            session.flush();
        });
        return updatedCarouselAssignments;
    }

    public static List<Carousel> getCarouselsForScheduling(Session openSession, ServiceCategory yearGroupProductCategory) {
        return openSession.createSelectionQuery("from Carousel c " +
                "where c.yearGroupProductCategory = :yearGroupProductCategory", Carousel.class)
                .setParameter("yearGroupProductCategory", yearGroupProductCategory)
                .getResultList();
    }
}
