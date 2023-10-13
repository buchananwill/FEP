package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Builder;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Curriculum;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;

import java.util.*;

public class RandomCourses {

    private final Random random = new Random();
    private static final List<String> subjects = Arrays.asList(
            "Mathematics", "Physics", "Chemistry", "Biology", "History", "Geography",
            "English Literature", "English Language", "Spanish", "French", "Computer Science",
            "Art & Design", "Physical Education", "Music", "Drama", "Economics", "Sociology", "Psychology"
    );

    private static final List<String> levels = Arrays.asList(
            "no qualification", "KS1", "KS2", "KS3", "GCSE", "A-Level"
    );

    private final Map<Integer, List<Curriculum>> allCurriculums = new HashMap<>();

    private final Map<Curriculum, Course> allCourses = new HashMap<>();
    public RandomCourses() {
        for (int level = 0; level < levels.size(); level++) {

            allCurriculums.put(level, new ArrayList<>());

            AcademicLevel courseAcademicLevel = AcademicDataService.getLevel(level);
            subjects.stream()
                    .map(AcademicSubject::new)
                    .map(subject -> new Curriculum(subject, courseAcademicLevel))
                    .map(curriculum -> {
                        allCurriculums.get(curriculum.academicLevel().getAcademicLevelId()).add(curriculum);
                        return new Builder(curriculum);
                    })
                    .forEach(builder -> {
                        randomLessonAllocation(builder);
                        Course createdCourse = builder.build();
                        allCourses.put(createdCourse.getCurriculum(), createdCourse);
                    });
        }
    }

    public List<Course> getRandomCourses(int level, int periodLimit) {

        List<Course> randomCourses = new ArrayList<>();
        List<Curriculum> curriculumList = new LinkedList<>(allCurriculums.get(level));
        while (curriculumList.size() > 0) {
            int periodsRemaining = periodLimit - randomCourses.stream().map(Course::getSpanAllocationsPerCycle).mapToInt(Integer::intValue).sum();
            Curriculum randomCurriculum = curriculumList.remove(random.nextInt(curriculumList.size()));
            Course randomCourse = allCourses.get(randomCurriculum);
            if (randomCourse.getSpanAllocationsPerCycle() < periodsRemaining) randomCourses.add(randomCourse);
        }

        return randomCourses;
    }

    private void randomLessonAllocation(Builder builder) {
        int singleLessonCount = random.nextInt(0,7);
        List<Integer> totalAllocation = randomSpreadAllocation();
        for (int i = 0; i < singleLessonCount; i++) {
            totalAllocation.add(1);
        }
        if (totalAllocation.size()==0) totalAllocation.add(1);
        builder.setLessonTokens(totalAllocation);
    }

    private List<Integer> randomSpreadAllocation() {
        int spreadCount = random.nextInt(0,5);
        List<Integer> spreadAllocation = new ArrayList<>();
        for (int spread = 0; spread < spreadCount; spread++) {
            spreadAllocation.add(2);
        }
        return spreadAllocation;
    }
}
