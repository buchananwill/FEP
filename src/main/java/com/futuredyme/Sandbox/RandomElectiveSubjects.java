package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;

import java.util.*;

public class RandomElectiveSubjects {
    private final CoursePresets coursePresets;

    private final static Map<String, Integer> GCSEpools = Map.of(
            SubjectName.RS.toString(), 174,
            SubjectName.GEOGRAPHY.toString(), 127,
            SubjectName.GERMAN.toString(), 99,
            SubjectName.HISTORY.toString(), 128,
            SubjectName.FRENCH.toString(), 72,
            SubjectName.COMPUTING.toString(), 70,
            SubjectName.DESIGN_AND_T.toString(), 53,
            SubjectName.MUSIC.toString(), 48,
            SubjectName.ART.toString(), 26,
            SubjectName.LATIN.toString(), 26
    );

    private final static Map<String, Integer> ALevelPools1 = Map.of(
            SubjectName.CHEMISTRY.toString(), 134,
            SubjectName.PHYSICS.toString(), 128,
            SubjectName.BIOLOGY.toString(), 127,
            SubjectName.ECONOMICS.toString(), 101,
            SubjectName.MATHS.toString(), 400,
            SubjectName.FURTHER_MATHS_1.toString(), 80,
            SubjectName.FURTHER_MATHS_2.toString(), 80,
            SubjectName.COMPUTING.toString(), 46,
            SubjectName.GEOGRAPHY.toString(), 40,
            SubjectName.GP.toString(), 38
    );

    private final static Map<String, Integer> ALevelPools2 = Map.of(
            SubjectName.HISTORY.toString(), 35,
            SubjectName.PHILOSOPHY.toString(), 32,
            SubjectName.ENGLISH.toString(), 31,
            SubjectName.MUSIC.toString(), 19,
            SubjectName.CLASSICAL_CIV.toString(), 18,
            SubjectName.DESIGN_AND_T.toString(), 18,
            SubjectName.GERMAN.toString(), 18,
            SubjectName.FRENCH.toString(), 18,
            SubjectName.PE.toString(), 11,
            SubjectName.RS.toString(), 10
    );

    private final static Map<String, Integer> ALevelPools3 = Map.of(
            SubjectName.LATIN.toString(), 10,
            SubjectName.ART.toString(), 10
    );

    public RandomElectiveSubjects(CoursePresets coursePresets) {
        this.coursePresets = coursePresets;

    }

    public ElectiveRanking getControlledRandomElectives(int howMany, AcademicLevel academicLevel) {

        ElectiveRanking electiveRanking = new ElectiveRanking();
        List<Elective> electives = electiveRanking.getElectives();

        Set<Course> optionalCourses = coursePresets.getOptionalCourses(academicLevel);
        switch (academicLevel.getAcademicLevelId()) {
            case 9, 10, 11 -> {
                List<Course> courseList = new ArrayList<>();
                optionalCourses.forEach(course -> {
                            String subjectName = course.getCurriculum().getAcademicSubject().subjectName();
                            if (!GCSEpools.containsKey(subjectName))
                                throw new IllegalArgumentException("Subject weighting not found: " + subjectName);
                            for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                                courseList.add(course);
                            }
                        }
                );
                Set<Course> coursesToReturn = new HashSet<>();
                Collections.shuffle(courseList);
                while (coursesToReturn.size() < optionalCourses.size() && !courseList.isEmpty()) {
                    Course nextCourse = courseList.remove(0);
                    if (!coursesToReturn.contains(nextCourse)) {
                        coursesToReturn.add(nextCourse);
                        addToElectivesList(howMany, electives, nextCourse);
                    }
                }

                return electiveRanking;
            }
            case 12, 13 -> {
                // Build a weighted list of every course;
                List<Course> courseList = new ArrayList<>();
                optionalCourses.forEach(course -> {
                            Map<String, Integer> mapContainingCourse = null;
                            String subjectName = course.getCurriculum().getAcademicSubject().subjectName();
                            if (ALevelPools1.containsKey(subjectName)) mapContainingCourse = ALevelPools1;
                            else if (ALevelPools2.containsKey(subjectName)) mapContainingCourse = ALevelPools2;
                            else if (ALevelPools3.containsKey(subjectName)) mapContainingCourse = ALevelPools3;
                            if (mapContainingCourse != null) {
                                if (subjectName.equalsIgnoreCase("maths")) subjectName = checkWhichKindOfMaths(course);
                                for (int i = 0; i < mapContainingCourse.get(subjectName); i++) {
                                    courseList.add(course);
                                }
                            }
                        }
                );

                // Churn through the list until we get enough courses in our set.
                Set<Course> coursesToReturn = new HashSet<>();
                Collections.shuffle(courseList);
                while (coursesToReturn.size() < optionalCourses.size() && !courseList.isEmpty()) {
                    Course nextCourse = courseList.remove(0);
                    if (coursesToReturn.contains(nextCourse)) continue;
                    coursesToReturn.add(nextCourse);
                    addToElectivesList(howMany, electives, nextCourse);
                    String courseAlreadyChosen = nextCourse.getCourseDescription();
                    if (courseAlreadyChosen.contains(" " + SubjectName.MATHS)) {
                        courseList.removeIf(course -> {
                            String courseDescription = course.getCourseDescription();
                            return courseDescription.contains(SubjectName.FURTHER_MATHS_2.toString()) ||
                                    courseDescription.contains(SubjectName.FURTHER_MATHS_1.toString());
                        });
                    } else if (courseAlreadyChosen.contains(SubjectName.FURTHER_MATHS_1.toString())) {
                        courseList.removeIf(course -> {
                            String courseDescription = course.getCourseDescription();
                            return courseDescription.contains(" " + SubjectName.MATHS);
                        });
                        Course fMaths2 = courseList.stream().filter(course ->
                                        course.getCourseDescription().contains(SubjectName.FURTHER_MATHS_2.toString()))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, electives, coursesToReturn, fMaths2);
                    } else if (courseAlreadyChosen.contains(SubjectName.FURTHER_MATHS_2.toString())) {
                        courseList.removeIf(course -> {
                            String courseName = course.getCourseDescription();
                            return courseName.contains(" " + SubjectName.MATHS);
                        });
                        Course fMaths1 = courseList.stream().filter(course ->
                                        course.getCourseDescription().contains(SubjectName.FURTHER_MATHS_1.toString()))
                                .findFirst().orElseThrow();
                        replaceNonFMathsSubject(howMany, electives, coursesToReturn, fMaths1);
                    }
                }
                // Make sure we have only one of: Maths, both Further Maths options, or neither.

                return electiveRanking;
            }
            default -> throw new IllegalArgumentException("Year group not supported for electives.");
        }
    }

    private String checkWhichKindOfMaths(Course course) {
        if (course.getCourseDescription().toLowerCase().contains("further_maths_1"))
            return SubjectName.FURTHER_MATHS_1.toString();
        if (course.getCourseDescription().toLowerCase().contains("further_maths_2"))
            return SubjectName.FURTHER_MATHS_2.toString();
        else return SubjectName.MATHS.toString();
    }

    private void replaceNonFMathsSubject(int howMany, List<Elective> electives, Set<Course> coursesToReturn, Course fMaths2) {
        if (coursesToReturn.size() <= howMany) {
            Optional<Course> courseNotMaths = coursesToReturn.stream().filter(course -> {
                String courseDescription = course.getCourseDescription();
                return !courseDescription.contains(SubjectName.FURTHER_MATHS_1.toString()) && !courseDescription.contains(SubjectName.FURTHER_MATHS_2.toString());
            }).findFirst();
            if (courseNotMaths.isPresent()) {
                coursesToReturn.remove(courseNotMaths.get());
                removeFromElectivesList(courseNotMaths.get(), electives);
            }
        }
        coursesToReturn.add(fMaths2);
        addToElectivesList(howMany, electives, fMaths2);
    }

    private void removeFromElectivesList(Course courseNotMaths, List<Elective> electives) {
        Elective elective1 = electives.stream().filter(elective -> elective.getCourse().equals(courseNotMaths)).findFirst().orElseThrow();
        electives.remove(elective1);
    }

    private static void addToElectivesList(int howMany, List<Elective> electives, Course nextCourse) {
        electives.add(new Elective(nextCourse));
        if (electives.size() > howMany) {
            electives.get(electives.size() - 1).setActive(false);
        }
    }


}
