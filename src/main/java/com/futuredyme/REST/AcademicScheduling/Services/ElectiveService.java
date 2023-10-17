package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearPartyGroup;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Data.EducationScheduling.Carousel.LeanElectiveCarouselMatrix;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import com.futuredyme.Utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ElectiveService {
    public static List<List<ElectiveDTO>> getElectiveCarouselStoredMappings(Integer yearGroupRank) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(electiveRankings, electiveCarouselLength);
//        return ElectiveService.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }
    public static List<List<ElectiveDTO>> getElectiveCarouselDefaultMappings(Integer yearGroupRank) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(electiveRankings, electiveCarouselLength);
        return ElectiveService.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
//        return ElectiveService.extractElectiveDTOs(electiveRankings);
    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix) {
        List<List<CarouselElement<Course>>> fullGroupingsList = courseLeanElectiveCarouselMatrix.getFullGroupingsList();
        int[][] usageEachElement = courseLeanElectiveCarouselMatrix.countUsageEachElement();
        List<List<ElectiveDTO>> electiveUsageCountGrid = new ArrayList<>();

        for (int i = 0; i < fullGroupingsList.size(); i++) {
            List<CarouselElement<Course>> carouselElements = fullGroupingsList.get(i);
            for (int j = 0; j < carouselElements.size(); j++) {
                if (electiveUsageCountGrid.size() < carouselElements.size()) {
                    electiveUsageCountGrid.add(new ArrayList<>());
                }
                int subscribers = usageEachElement[j][i];
                List<ElectiveDTO> electiveDTOList = electiveUsageCountGrid.get(j);
                Course mappedElement = carouselElements.get(j).getMappedElement();
                ElectiveDTO electiveDTO = getElectiveDTO(mappedElement);
                electiveDTO.setSubscribers(subscribers);
                electiveDTOList.add(electiveDTO);
            }
        }
        return electiveUsageCountGrid;
    }

    @NotNull
    private static ElectiveDTO getElectiveDTO(Course mappedElement) {
        ElectiveDTO electiveDTO = new ElectiveDTO();
        String substring = getElectiveDescription(mappedElement);
        electiveDTO.setCourseDescription(substring);
        return electiveDTO;
    }

    private static List<List<ElectiveDTO>> extractElectiveDTOs(List<ElectiveRanking> electiveRankingsList) {
        Map<Carousel, Map<Course, ElectiveDTO>> carouselListMap = new HashMap<>();
        for (ElectiveRanking electiveRanking : electiveRankingsList) {
            List<Elective> listOfActiveElectives = electiveRanking.getListOfActiveElectives();
            for (Elective elective : listOfActiveElectives) {
                Carousel assignedCarousel = elective.getAssignedCarousel();
                Map<Course, ElectiveDTO> courseElectiveDTOMap = carouselListMap.computeIfAbsent(assignedCarousel, k -> {
                     Map<Course, ElectiveDTO> mappedMap = new HashMap<>();
                    assignedCarousel.getCarouselCourses().forEach(course -> mappedMap.put(course, getElectiveDTO(course)));
                    return mappedMap;
                });
                ElectiveDTO electiveDTO = courseElectiveDTOMap.get(elective.getCourse());
                electiveDTO.addSubscriber(electiveRanking.getConsumer().getParty_id());
            }
        }

        List<List<ElectiveDTO>> pivotedList = new ArrayList<>();
        for (Map<Course, ElectiveDTO> value : carouselListMap.values()) {
            int counter = 0;
            List<ElectiveDTO> electiveDTOsortedList = value.values().stream().sorted((dto1, dto2) -> dto2.getSubscribers() - dto1.getSubscribers()).toList();
            for (ElectiveDTO electiveDTO : electiveDTOsortedList) {
                if (pivotedList.size() <= counter) pivotedList.add(new ArrayList<>());
                List<ElectiveDTO> electiveDTOList = pivotedList.get(counter);
                electiveDTOList.add(electiveDTO);
                counter++;
            }
        }
        return pivotedList;
    }

    @NotNull
    private static String getElectiveDescription(Course mappedElement) {
        String substring = mappedElement.getCourseDescription().substring(18);
        int indexOf = substring.indexOf(" ");
        String substring2 = substring.substring(0, indexOf).replace("_", " ");
        if(substring2.equals("RS") || substring2.equals("GP")) return substring2;
        return StringUtils.toTitleCase(substring2);
    }

    public static List<ElectiveRanking> getElectiveRankings(Integer yearGroupRank) {
        List<YearPartyGroup> yearGroups = StudentService.getYearGroups(List.of(yearGroupRank));
        YearPartyGroup yearGroup = yearGroups.get(0);


        Set<Long> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());


        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            return getPersonsInYearGroup(session, personIdSet);
        }
    }
    public static List<ElectiveRanking> getElectiveRankings(Session session, Integer yearGroupRank) {
        List<YearPartyGroup> yearGroups = StudentService.getYearGroupsOfRanks(session, List.of(yearGroupRank));
        YearPartyGroup yearGroup = yearGroups.get(0);

        Set<Long> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());
        return getPersonsInYearGroup(session, personIdSet);

    }



    public static List<ElectiveRanking> getPersonsInYearGroup(Session session, Set<Long> personIdSet) {
        return session.createSelectionQuery("from ElectiveRanking as er " +
                        "where er.consumer.party_id in :personsInYearGroup", ElectiveRanking.class)
                .setParameter("personsInYearGroup", personIdSet)
                .getResultList();
    }

    public static Integer getElectiveCarouselLength(Integer yearGroupRank) {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSessionFactory();
        Session session = updateSession.openSession();
        int electiveCarouselLength = session.createSelectionQuery("select YearPartyGroup.electiveCarouselLength " +
                        "from YearPartyGroup as yg " +
                        "join yg.academicLevel al " +
                        "where al.academicLevelId = :requestedYearGroupRank", Integer.class)
                .setParameter("requestedYearGroupRank", yearGroupRank)
                .uniqueResult();
        session.close();
        return electiveCarouselLength;
    }




}
