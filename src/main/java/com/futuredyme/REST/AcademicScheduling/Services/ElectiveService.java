package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Party;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearGroup;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ElectiveService {
    public static List<List<ElectiveDTO>> getElectiveCarousel(Integer yearGroupRank) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(electiveRankings, electiveCarouselLength);

        return ElectiveService.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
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
                ElectiveDTO electiveDTO = new ElectiveDTO();
                Course mappedElement = carouselElements.get(j).getMappedElement();
                String substring = getElectiveDescription(mappedElement);
                electiveDTO.setCourseDescription(substring);
                electiveDTO.setSubscribers(subscribers);
                electiveDTOList.add(electiveDTO);
            }
        }
        return electiveUsageCountGrid;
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
        List<YearGroup> yearGroups = StudentService.getYearGroups(List.of(yearGroupRank));
        YearGroup yearGroup = yearGroups.get(0);


        Set<Integer> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());


        try (Session session = HibernateDatabaseAccess.getUpdateSessionFactory().openSession()) {
            return getPersonsInYearGroup(session, personIdSet);
        }
    }
    public static List<ElectiveRanking> getElectiveRankings(Session session, Integer yearGroupRank) {
        List<YearGroup> yearGroups = StudentService.getYearGroupsOfRanks(session, List.of(yearGroupRank));
        YearGroup yearGroup = yearGroups.get(0);

        Set<Integer> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());
        return getPersonsInYearGroup(session, personIdSet);

    }



    public static List<ElectiveRanking> getPersonsInYearGroup(Session session, Set<Integer> personIdSet) {
        return session.createSelectionQuery("from ElectiveRanking as er " +
                        "where er.consumer.party_id in :personsInYearGroup", ElectiveRanking.class)
                .setParameter("personsInYearGroup", personIdSet)
                .getResultList();
    }

    public static Integer getElectiveCarouselLength(Integer yearGroupRank) {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSessionFactory();
        Session session = updateSession.openSession();
        int electiveCarouselLength = session.createSelectionQuery("select YearGroup.electiveCarouselLength " +
                        "from YearGroup as yg " +
                        "join yg.academicLevel al " +
                        "where al.academicLevelId = :requestedYearGroupRank", Integer.class)
                .setParameter("requestedYearGroupRank", yearGroupRank)
                .uniqueResult();
        session.close();
        return electiveCarouselLength;
    }




}
