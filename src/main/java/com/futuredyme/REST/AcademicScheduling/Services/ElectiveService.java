package com.futuredyme.REST.AcademicScheduling.Services;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Party;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Data.Specific.Groups.YearGroup;
import com.futuredyme.Functions.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Functions.EducationScheduling.Carousel.ElectiveCarouselOptimisation;
import com.futuredyme.Functions.EducationScheduling.Carousel.LeanElectiveCarouselMatrix;
import com.futuredyme.REST.AcademicScheduling.DTO.ElectiveDTO;
import com.futuredyme.REST.AcademicScheduling.DTO.Student;
import com.futuredyme.Sandbox.Utils;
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
    public List<List<ElectiveDTO>> getElectiveCarousel(Integer yearGroupRank) {
        List<ElectiveRanking> electiveRankings = getElectiveRankings(yearGroupRank);

//        Integer electiveCarouselLength = getElectiveCarouselLength(yearGroupRank);

        int electiveCarouselLength = 4;

        LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(electiveRankings, electiveCarouselLength);

        return this.extractElectiveDTOs(courseLeanElectiveCarouselMatrix);
    }

    private List<List<ElectiveDTO>> extractElectiveDTOs(LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix) {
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
//                if (subscribers == 0) continue;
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

    public List<ElectiveRanking> getElectiveRankings(Integer yearGroupRank) {
        List<YearGroup> yearGroups = StudentService.getYearGroups(List.of(yearGroupRank));
        YearGroup yearGroup = yearGroups.get(0);


        Set<Integer> personIdSet = yearGroup.getMembersOfGroup().stream().filter(party -> party instanceof Person).map(Party::getParty_id).collect(Collectors.toSet());


        try (Session session = HibernateDatabaseAccess.getUpdateSession().openSession()) {
            return session.createSelectionQuery("from ElectiveRanking as er " +
                            "where er.consumer.party_id in :personsInYearGroup", ElectiveRanking.class)
                    .setParameter("personsInYearGroup", personIdSet)
                    .getResultList();
        }
    }

    public Integer getElectiveCarouselLength(Integer yearGroupRank) {
        SessionFactory updateSession = HibernateDatabaseAccess.getUpdateSession();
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
