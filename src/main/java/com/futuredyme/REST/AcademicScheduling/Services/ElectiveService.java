package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.Carousel.LeanElectiveCarouselMatrix;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.Data.Specific.Education.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectivePreferenceDTO;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ElectiveService {
    public static List<List<ElectiveDTO>> getElectiveCarouselStoredMappings(Integer yearGroupInt) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupInt);

        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }
    public static List<List<ElectiveDTO>> getElectiveCarouselDefaultMappings(Integer yearGroupRank) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(electiveRankings, electiveCarouselLength);
        return ElectiveService.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
//        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix) {
        List<List<CarouselElement<ServiceProductCycleSchema>>> fullGroupingsList = courseLeanElectiveCarouselMatrix.getFullGroupingsList();
        int[][] usageEachElement = courseLeanElectiveCarouselMatrix.countUsageEachElement();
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
                        .setCourseId(j)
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
        return electiveDTO.setCourseDescription(substring);


    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(List<ElectiveRanking> electiveRankingsList) {
        Map<Carousel, Map<ServiceProductCycleSchema, ElectiveDTO>> carouselListMap = new HashMap<>();
        for (ElectiveRanking electiveRanking : electiveRankingsList) {
            List<ServiceProductCycleOrderItem> listOfActiveServiceProductCycleOrderItems = electiveRanking.getListOfActiveElectives();
            for (ServiceProductCycleOrderItem serviceProductCycleOrderItem : listOfActiveServiceProductCycleOrderItems) {
                Carousel assignedCarousel = serviceProductCycleOrderItem.getAssignedCarousel();
                Map<ServiceProductCycleSchema, ElectiveDTO> courseElectiveDTOMap = carouselListMap.computeIfAbsent(assignedCarousel, k -> {
                     Map<ServiceProductCycleSchema, ElectiveDTO> mappedMap = new HashMap<>();
                    for (ServiceProductCycleSchema course : assignedCarousel.getCarouselCourses()) {
                        mappedMap.put(course, getElectiveDTO(course).setCarouselId(assignedCarousel.getCarouselOrdinal()));
                    }
                    return mappedMap;
                });
                ElectiveDTO electiveDTO = courseElectiveDTOMap.get(serviceProductCycleOrderItem.getCourse());
                electiveDTO.addSubscriber(electiveRanking.getConsumer().getParty_id());
            }
        }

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
                electiveDTO.setCourseId(counter);
                counter++;
            }
        }

        return pivotedList;
    }

    public static List<ElectiveRanking> getElectiveRankings(Integer yearGroupRank) {
        List<PartyGroup> yearGroups = StudentService.getYearGroups(List.of(yearGroupRank));
        PartyGroup yearGroup = yearGroups.get(0);


        Set<Long> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());


        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            return getElectiveRankingsFromPartyIds(session, personIdSet);
        }
    }
    public static List<ElectiveRanking> getElectiveRankings(Session session, ServiceProductGroup yearGroup) {

        return session.createSelectionQuery("from ElectiveRanking er " +
                "join ServiceProductCycleOrderItem spcoi on spcoi.electiveRanking = er " +
                "join ServiceProductCycleSchema spcs on spcoi.serviceProductCycleSchema = spcs " +
                "where spcs.serviceProductGroup = :yearGroup", ElectiveRanking.class)
                .setParameter("yearGroup", yearGroup)
                .getResultList();

    }



    public static List<ElectiveRanking> getElectiveRankingsFromPartyIds(Session session, Collection<Long> personIdSet) {
        return session.createSelectionQuery("from ElectiveRanking as er " +
                        "where er.consumer.party_id in :personsInYearGroup", ElectiveRanking.class)
                .setParameter("personsInYearGroup", personIdSet)
                .getResultList();
    }


    public static List<ElectivePreferenceDTO> getElectivePreferencesByPartyIds(List<Long> partyIds) {
            List<ElectiveRanking> electiveRankingsFromPartyIds = null;
        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            electiveRankingsFromPartyIds = getElectiveRankingsFromPartyIds(session, partyIds);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (electiveRankingsFromPartyIds!=null){
               return electiveRankingsFromPartyIds.stream()
                       .flatMap(electiveRanking -> electiveRanking.getElectives().stream().map(ElectivePreferenceDTO::extract))
                       .sorted(Comparator
                               .comparing(ElectivePreferenceDTO::partyId)
                               .thenComparing(ElectivePreferenceDTO::preferencePosition))
                       .toList();
        }
        return null;
    }
}
