package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.Carousel.LeanElectiveCarouselMatrix;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectivePreferenceDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.StudentDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.YearGroupWithElectivesDTO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

@Service
public class ElectiveService {
    public static List<List<ElectiveDTO>> getElectiveCarouselStoredMappings(Integer yearGroupInt) {
        List<ServiceProductCycleOrder> serviceProductCycleOrders = getElectiveRankings(yearGroupInt);

        return ElectiveService.extractElectiveDTOs(serviceProductCycleOrders);
    }
    public static List<List<ElectiveDTO>> getElectiveCarouselDefaultMappings(Integer yearGroupRank) {
        List<ServiceProductCycleOrder> serviceProductCycleOrders = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(serviceProductCycleOrders, electiveCarouselLength);
        return ElectiveService.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
//        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix) {
        List<List<CarouselElement<ServiceProductCycleSchema>>> fullGroupingsList = courseLeanElectiveCarouselMatrix.getFullGroupingsList();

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
                        .setCarouselId((long) i);
                electiveDTOList.add(electiveDTO);
            }
        }
        return electiveUsageCountGrid;
    }

    @NotNull
    private static ElectiveDTO getElectiveDTO(ServiceProductCycleSchema mappedElement) {
        ElectiveDTO electiveDTO = new ElectiveDTO();
        String substring = ElectiveDTO.getElectiveDescription(mappedElement).trim();
        return electiveDTO.setName(substring).setUuid(mappedElement.getServiceProductCycleSchemaId().toString());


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

    public static List<ServiceProductCycleOrder> getElectiveRankings(Integer yearGroupRank) {
        List<PartyGroup> yearGroups = StudentService.getYearGroups(List.of(yearGroupRank));
        PartyGroup yearGroup = yearGroups.get(0);

        Set<Long> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());


        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            return getElectiveRankingsFromPartyIds(session, personIdSet);
        }
    }
    public static List<ServiceProductCycleOrder> getElectiveRankings(Session session, ServiceProductGroup academicLevel) {

        return session.createSelectionQuery("from ServiceProductCycleOrder er " +
                "join ServiceProductCycleOrderItem spcoi on spcoi.serviceProductCycleOrder = er " +
                "join ServiceProductCycleSchema spcs on spcoi.serviceProductCycleSchema = spcs " +
                "where spcs.serviceProductGroup = :yearGroup", ServiceProductCycleOrder.class)
                .setParameter("yearGroup", academicLevel)
                .getResultList();

    }



    public static List<ServiceProductCycleOrder> getElectiveRankingsFromPartyIds(Session session, Collection<Long> personIdSet) {
        return session.createSelectionQuery("from ServiceProductCycleOrder as spco " +
                        "where spco.serviceUser.partyAssignedToRole.party_id in :personsInYearGroup", ServiceProductCycleOrder.class)
                .setParameter("personsInYearGroup", personIdSet)
                .getResultList();
    }


    public static List<ElectivePreferenceDTO> getElectivePreferencesByPartyIds(Session session, List<Long> partyIds) {
            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = null;
        try (session) {
            electiveRankingsFromPartyIds = getElectiveRankingsFromPartyIds(session, partyIds);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (electiveRankingsFromPartyIds!=null){
               return getElectivePreferenceDTOList(electiveRankingsFromPartyIds);
        }
        return null;
    }

    @NotNull
    private static List<ElectivePreferenceDTO> getElectivePreferenceDTOList(List<ServiceProductCycleOrder> electiveRankingsFromPartyIds) {
        return electiveRankingsFromPartyIds.stream()
                .flatMap(electiveRanking -> electiveRanking.getElectives().stream().map(ElectivePreferenceDTO::extract))
                .sorted(Comparator
                        .comparing(ElectivePreferenceDTO::partyId)
                        .thenComparing(ElectivePreferenceDTO::preferencePosition))
                .toList();
    }

    public static YearGroupWithElectivesDTO getYearGroupWithElectives(Integer yearGroupIntRank) {
        YearGroupWithElectivesDTO responseDTO = null;
        Transaction tx = null;
        SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory();
        Session session = updateSessionFactory.openSession();
        try {
            tx = session.beginTransaction();
            PartyGroup yearGroup = StudentService.getSingleYearGroup(session, yearGroupIntRank);
            List<StudentDTO> studentDTOList = yearGroup.getMembersOfGroup().stream().map(StudentService.convertPartyToPersonOrNull()).map(party -> StudentDTO.extractFromPerson(party, yearGroupIntRank)).toList();
            List<Long> studentIdList = studentDTOList.stream().map(StudentDTO::id).toList();
            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = getElectiveRankingsFromPartyIds(session, studentIdList);
            List<ElectiveDTO> electiveDTOS = extractElectiveDTOFlatList(electiveRankingsFromPartyIds);
            List<ElectivePreferenceDTO> electivePreferenceDTOList = getElectivePreferenceDTOList(electiveRankingsFromPartyIds);
            List<Integer> rowsAndColumns = getCarouselRowsAndColumns(session, yearGroupIntRank);

            responseDTO = new YearGroupWithElectivesDTO(getYearGroupInt(yearGroup), rowsAndColumns.get(0), rowsAndColumns.get(1), studentDTOList, electiveDTOS, electivePreferenceDTOList);
            tx.commit();
        } catch (Exception e) {
            e.printStackTrace();
            if (tx != null) session.close();
        } finally {
            session.close();
            updateSessionFactory.close();
        }
        return responseDTO;
    }

    private static List<Integer> getCarouselRowsAndColumns(Session session, Integer yearGroupIntRank) {
        List<Carousel> carouselList = session.createSelectionQuery("from Carousel car " +
                        "join ServiceProductGroup spg on spg = car.serviceProductGroup " +
                        "where spg.groupName like :yearGroupIntRank", Carousel.class)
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
        toSort.sort(Comparator.comparing(Carousel::getCarouselId));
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
                        mappedMap.put(course, getElectiveDTO(course).setCarouselId(assignedCarousel.getCarouselId()));
                    }
                    return mappedMap;
                });
                ElectiveDTO electiveDTO = courseElectiveDTOMap.get(serviceProductCycleOrderItem.getserviceProductCycleSchema());
                electiveDTO.addSubscriber(serviceProductCycleOrder.getServiceUser().getPartyAssignedToRole().getParty_id());
            }
        }
        return carouselListMap;
    }

    public static Map<Long, List<ElectivePreferenceDTO>> putCarouselAssignments(Map<Long, List<ElectivePreferenceDTO>> updatedCarouselAssignments) {
        SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory();
                updateSessionFactory.inTransaction(session -> {
            List<ServiceProductCycleOrder> updatedRankings = new ArrayList<>();

            List<ServiceProductCycleOrder> electiveRankingsFromPartyIds = getElectiveRankingsFromPartyIds(session, updatedCarouselAssignments.keySet());


            Map<ServiceProductCycleOrder, Map<String, ServiceProductCycleOrderItem>> uuidToCourseMap = electiveRankingsFromPartyIds.stream().collect(Collectors.toMap(
                    Function.identity(),
                    electiveRanking -> electiveRanking.getElectives().stream().collect(Collectors.toMap(
                            spcoi -> spcoi.getserviceProductCycleSchema().getServiceProductCycleSchemaId().toString(),
                            Function.identity()
                    ))
            ));

            Set<Long> carouselIds = updatedCarouselAssignments.values().stream().flatMap(List::stream).map(ElectivePreferenceDTO::assignedCarouselId).collect(Collectors.toSet());

            Map<Long, Carousel> carouselIdMap = session.createSelectionQuery("from Carousel c " +
                            "where c.carouselId in :carouselIdSet", Carousel.class)
                    .setParameter("carouselIdSet", carouselIds)
                    .getResultList().stream().collect(Collectors.toMap(
                            Carousel::getCarouselId,
                            Function.identity()
                    ));


            carouselIdMap.keySet().forEach(System.out::println);

            for (ServiceProductCycleOrder electiveRankingsFromPartyId : electiveRankingsFromPartyIds) {
                List<ElectivePreferenceDTO> electivePreferenceDTOS = updatedCarouselAssignments.get(electiveRankingsFromPartyId.getServiceUser().getPartyAssignedToRole().getParty_id());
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
                updateSessionFactory.close();
        return updatedCarouselAssignments;
    }

    public static List<Carousel> getCarouselsForScheduling(Session openSession, ServiceProductGroup academicLevelAsSpg) {
        return openSession.createSelectionQuery("from Carousel c " +
                "where c.serviceProductGroup = :serviceProductGroup", Carousel.class)
                .setParameter("serviceProductGroup", academicLevelAsSpg)
                .getResultList();
    }
}
