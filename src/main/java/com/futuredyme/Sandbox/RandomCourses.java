package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Education.Level;
import com.futuredyme.Data.Education.AcademicSubject;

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

            Level courseLevel = new Level(levels.get(level), level);
            subjects.stream()
                    .map(AcademicSubject::new)
                    .map(subject -> new Curriculum(subject, courseLevel))
                    .map(curriculum -> {
                        allCurriculums.get(curriculum.level().rank()).add(curriculum);
                        return new Course.Builder(curriculum);
                    })
                    .map(this::randomLessonAllocation)
                    .map(Course.Builder::build)
                    .forEach(course -> allCourses.put(course.getCurriculum(), course));
        }
    }

    public List<Course> getRandomCourses(int level, int periodLimit) {

        List<Course> randomCourses = new ArrayList<>();
        List<Curriculum> curriculumList = new LinkedList<>(allCurriculums.get(level));
        while (curriculumList.size() > 0) {
            int periodsRemaining = periodLimit - randomCourses.stream().map(Course::getPeriodsPerCycle).mapToInt(Integer::intValue).sum();
            Curriculum randomCurriculum = curriculumList.remove(random.nextInt(curriculumList.size()));
            Course randomCourse = allCourses.get(randomCurriculum);
            if (randomCourse.getPeriodsPerCycle() < periodsRemaining) randomCourses.add(randomCourse);
        }

        return randomCourses;
    }

    private Course.Builder randomLessonAllocation(Course.Builder builder) {
        int singleLessonCount = random.nextInt(0,7);
        List<Integer> spreadAllocation = randomSpreadAllocation();
        int totalPeriods = singleLessonCount + spreadAllocation.stream().mapToInt(Integer::intValue).sum();
        if (totalPeriods == 0) totalPeriods = 1;
        builder.setTotalPeriods(totalPeriods);
        builder.setSpreadLessons(spreadAllocation);
        return builder;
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
