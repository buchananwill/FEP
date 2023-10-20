package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.REST.AcademicScheduling.Services.ElectiveService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.Party.TestPersistence.persistEntitySource;

public class ElectiveCarouselOptimisation {
    public static LeanElectiveCarouselMatrix<ServiceProductCycleSchema> convertElectiveRankingsToMatrix(List<ElectiveRanking> electiveRankingList, Integer electiveCarouselLength) {
        List<List<ServiceProductCycleSchema>> courseElectiveList = electiveRankingList.stream()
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

    private static List<ServiceProductCycleSchema> convertElectiveRankingToCourseList(ElectiveRanking electiveRanking) {
        return electiveRanking.getElectives().stream()
                .filter(Elective::isActive)
                .map(Elective::getCourse).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> matrix, List<ElectiveRanking> electiveRankingList) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel();
                    carousel.getCarouselCourses().addAll(list);
                    return carousel;
                })
                .toList();
        Map<Set<ServiceProductCycleSchema>, List<ServiceProductCycleSchema>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        electiveRankingList.forEach(electiveRanking -> {
            Set<ServiceProductCycleSchema> serviceProductCycleSchemaSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<Elective> listOfActiveElectives = electiveRanking.getListOfActiveElectives();
            Map<ServiceProductCycleSchema, Elective> courseElectiveMap = new HashMap<>();
            listOfActiveElectives.forEach(elective -> courseElectiveMap.put(elective.getCourse(), elective));
            List<ServiceProductCycleSchema> cours = carouselElementSequenceMap.get(serviceProductCycleSchemaSet);
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i);
                Elective elective = courseElectiveMap.get(cours.get(i));
                elective.setAssignedCarousel(carousel);
            }
        });
        return carouselList;
    }

    @SchedulingLogic.Assumption("Vertical stacking preferred over horizontal spreading. I.e. if a subject isn't already needed in a Carousel, don't activate it, because that introduces a new subject resource constrainment for the entire carousel.")
    public static List<Carousel> assignElectivesToCarouselOptimised(LeanElectiveCarouselMatrix<ServiceProductCycleSchema> matrix, List<ElectiveRanking> electiveRankingList) {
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

        Map<ElectiveRanking, List<Elective>> electiveRankingElectiveListMap = new HashMap<>();

        electiveRankingList.forEach(electiveRanking -> {
                    List<Elective> listOfUnassignedActiveElectives = new ArrayList<>(electiveRanking.getListOfActiveElectives());
                    electiveRankingElectiveListMap.put(electiveRanking, listOfUnassignedActiveElectives);
                }
        );

        boolean uniquenessAssignment = true;
        while (!electiveRankingElectiveListMap.isEmpty()) {

            // Tie-breaker check on the basis of avoiding the busiest carousel.
            if (!uniquenessAssignment) {
                List<ElectiveRanking> electiveRankings = new ArrayList<>(electiveRankingElectiveListMap.keySet());
                for (ElectiveRanking electiveRanking : electiveRankings) {
                    List<Elective> electiveListToModify = electiveRankingElectiveListMap.get(electiveRanking);
                    List<Elective> electiveListToIterate = new ArrayList<>(electiveListToModify);
                    // Variable to hold tie-breaking elective
                    Elective tieBreakerElective = null;
                    int optionCountForTiebreaker = 0;
                    // Number of subscribers to the least busy carousel for the tie-breaking elective.
                    int minSubscriberCount = 0;
                    for (Elective elective : electiveListToIterate) {
                        ServiceProductCycleSchema serviceProductCycleSchema = elective.getCourse();
                        // Fetch a safe-to-modify copy of the carousels featuring this course.
                        List<Carousel> carousels = new ArrayList<>(courseCarouselMap.get(serviceProductCycleSchema));
                        // Filter the list down to carousels that this elective ranking isn't already subscribed to.
                        carousels.removeIf(carousel -> electiveRanking.getSubscribedCarousels().contains(carousel));
                        int optionCount = carousels.size();
                        for (Carousel carousel : carousels) {
                            int subscribersCountPerCarouselCourse = carousel.getSubscribersPerCourse(serviceProductCycleSchema).size();
                            // We're looking for the least busy carousel, so swap if it's the first pass or if the option count is <= and we find a new min.
                            if (tieBreakerElective == null ||
                                    optionCount < optionCountForTiebreaker ||
                                    (subscribersCountPerCarouselCourse < minSubscriberCount && optionCount == optionCountForTiebreaker)) {
                                tieBreakerElective = elective;
                                minSubscriberCount = subscribersCountPerCarouselCourse;
                                optionCountForTiebreaker = optionCount;
                            }
                        }
                    }
                    // TODO fix this bug!!! Why does it sometimes throw this error?
                    if (tieBreakerElective == null)
                        throw new AssertionError(); // How could this be null? There would have to be no unsubscribed carousels, or no unassigned electives.
                    ServiceProductCycleSchema tieBreakingServiceProductCycleSchema = tieBreakerElective.getCourse();
                    Set<Carousel> carousels = new HashSet<>(courseCarouselMap.get(tieBreakingServiceProductCycleSchema));
                    carousels.removeIf(carousel -> electiveRanking.getSubscribedCarousels().contains(carousel));
                    Carousel carouselWithFewestSubscribers = null;
                    int lowestSize = 0;
                    for (Carousel carousel : carousels) {
                        int size = carousel.getSubscribersPerCourse(tieBreakingServiceProductCycleSchema).size();
                        if (carouselWithFewestSubscribers == null || lowestSize == 0 || (size < lowestSize && size > 0)) {
                            carouselWithFewestSubscribers = carousel;
                            lowestSize = size;
                        }
                    }
                    tieBreakerElective.setAssignedCarousel(carouselWithFewestSubscribers);
                    uniquenessAssignment = true;
                    electiveListToModify.remove(tieBreakerElective);
                }
            }

            while (uniquenessAssignment) {
                uniquenessAssignment = false;
                List<ElectiveRanking> electiveRankings = new ArrayList<>(electiveRankingElectiveListMap.keySet());
                for (ElectiveRanking electiveRanking : electiveRankings) {
                    List<Elective> electiveListToModify = electiveRankingElectiveListMap.get(electiveRanking);
                    List<Elective> electiveListToIterate = new ArrayList<>(electiveListToModify);
                    for (Elective elective : electiveListToIterate) {
                        ServiceProductCycleSchema serviceProductCycleSchema = elective.getCourse();
                        List<Carousel> carousels = new ArrayList<>(courseCarouselMap.get(serviceProductCycleSchema));
                        carousels.removeIf(carousel -> electiveRanking.getSubscribedCarousels().contains(carousel));
                        if (carousels.size() == 1) {
                            elective.setAssignedCarousel(carousels.get(0));
                            uniquenessAssignment = true;
                            electiveListToModify.remove(elective);
                            if (electiveListToModify.isEmpty())
                                electiveRankingElectiveListMap.remove(electiveRanking);
                        }
                    }
                }
            }


        }
        return carouselList;
}

    public static void initialiseAndPersistCarousels(Session session, Integer yearGroup) {
        List<ElectiveRanking> electiveRankings = ElectiveService.getElectiveRankings(session, yearGroup);
        int activeElectiveCount = electiveRankings.get(0).getListOfActiveElectives().size();
        LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseLeanElectiveCarouselMatrix = convertElectiveRankingsToMatrix(electiveRankings, activeElectiveCount);
        List<Carousel> carousels;
        try {
        carousels = assignElectivesToCarouselOptimised(courseLeanElectiveCarouselMatrix, electiveRankings);
        } catch (AssertionError error) {
            System.out.println(Arrays.toString(error.getStackTrace()));
            carousels = assignElectivesToCarousel(courseLeanElectiveCarouselMatrix, electiveRankings);
        }

        persistEntitySource(session, carousels);

    }


}
