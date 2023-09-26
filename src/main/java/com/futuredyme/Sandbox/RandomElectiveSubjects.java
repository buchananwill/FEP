package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;

import java.util.*;
import java.util.stream.Stream;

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
            SubjectName.MATHS.toString(), 150,
            SubjectName.CHEMISTRY.toString(), 134,
            SubjectName.PHYSICS.toString(), 128,
            SubjectName.BIOLOGY.toString(), 127,
            SubjectName.ECONOMICS.toString(), 101,
            SubjectName.FURTHER_MATHS_1.toString(), 79,
            SubjectName.FURTHER_MATHS_2.toString(), 79,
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
            SubjectName.GERMAN.toString(), 13,
            SubjectName.FRENCH.toString(), 11,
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

    public List<Course> getControlledRandomElectives(int howMany, YearGroup yearGroup) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        switch (yearGroup) {
            case YEAR_9, YEAR_10, YEAR_11 -> {
                List<Course> courseList = new ArrayList<>();
                optionalCourses.forEach(course -> {
                    String subjectName = course.getCurriculum().academicSubject().subjectName();
                    if (!GCSEpools.containsKey(subjectName))
                        throw new IllegalArgumentException("Subject weighting not found: " + subjectName);
                    for (int i = 0; i < GCSEpools.get(subjectName); i++) {
                        courseList.add(course);
                            }
                        }
                );
                Set<Course> coursesToReturn = new HashSet<>();
                while (coursesToReturn.size() < howMany) {
                    Collections.shuffle(courseList);
                    Course nextCourse = courseList.remove(0);
                    coursesToReturn.add(nextCourse);
                }
                if (coursesToReturn.size()!= howMany)
                    throw new IllegalStateException("Not enough courses!");
                return new ArrayList<>(coursesToReturn);
            }
            case YEAR_12, YEAR_13 -> {
                // Build a weighted list of every course;
                List<Course> courseList = new ArrayList<>();
                optionalCourses.forEach(course -> {
                    Map<String, Integer> mapContainingCourse = null;
                    String subjectName = course.getCurriculum().academicSubject().subjectName();
                    if (ALevelPools1.containsKey(subjectName)) mapContainingCourse = ALevelPools1;
                    else if (ALevelPools2.containsKey(subjectName)) mapContainingCourse = ALevelPools2;
                    else if (ALevelPools3.containsKey(subjectName)) mapContainingCourse = ALevelPools3;
                    if (mapContainingCourse!=null)
                            for (int i = 0; i < mapContainingCourse.get(subjectName); i++) {
                                courseList.add(course);
                            }
                        }
                );

                // Churn through the list until we get enough courses in our set.
                Set<Course> coursesToReturn = new HashSet<>();
                while (coursesToReturn.size() < howMany) {
                    Collections.shuffle(courseList);
                    Course nextCourse = courseList.remove(0);
                    coursesToReturn.add(nextCourse);
                    String subjectAlreadyChosen = nextCourse.getCurriculum().academicSubject().subjectName();
                    if (subjectAlreadyChosen.equals(SubjectName.MATHS.toString())) {
                        courseList.removeIf(course -> {
                            String subjectName = course.getCurriculum().academicSubject().subjectName();
                            return subjectName.equals(SubjectName.FURTHER_MATHS_2.toString()) ||
                                    subjectName.equals(SubjectName.FURTHER_MATHS_1.toString());
                        });
                    } else if (subjectAlreadyChosen.equals(SubjectName.FURTHER_MATHS_1.toString())) {
                        courseList.removeIf(course -> {
                            String subjectName = course.getCurriculum().academicSubject().subjectName();
                            return subjectName.equals(SubjectName.MATHS.toString());
                        });
                        Course fMaths2 = courseList.stream().filter(course ->
                                        course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString()))
                                .findFirst().orElseThrow();
                        if (coursesToReturn.size() == howMany) {
                            Course courseNotMaths = coursesToReturn.stream().filter(course -> {
                                String subjectName = course.getCurriculum().academicSubject().subjectName();
                                return !subjectName.equals(SubjectName.FURTHER_MATHS_1.toString()) && !subjectName.equals(SubjectName.FURTHER_MATHS_2.toString());
                            }).findFirst().orElseThrow();
                            coursesToReturn.remove(courseNotMaths);
                        }
                        coursesToReturn.add(fMaths2);
                    } else if (subjectAlreadyChosen.equals(SubjectName.FURTHER_MATHS_2.toString())) {
                        courseList.removeIf(course -> {
                            String subjectName = course.getCurriculum().academicSubject().subjectName();
                            return subjectName.equals(SubjectName.MATHS.toString());
                        });
                        Course fMaths1 = courseList.stream().filter(course ->
                                        course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString()))
                                .findFirst().orElseThrow();
                        if (coursesToReturn.size() == howMany) {
                            Course courseNotMaths = coursesToReturn.stream().filter(course -> {
                                String subjectName = course.getCurriculum().academicSubject().subjectName();
                                return !subjectName.equals(SubjectName.FURTHER_MATHS_1.toString()) && !subjectName.equals(SubjectName.FURTHER_MATHS_2.toString());
                            }).findFirst().orElseThrow();
                            coursesToReturn.remove(courseNotMaths);
                        }
                        coursesToReturn.add(fMaths1);
                    }
                }
                List<Course> courseListToReturn = new ArrayList<>(coursesToReturn);
                // Make sure we have only one of: Maths, both Further Maths options, or neither.

                if (coursesToReturn.size()!= howMany)
                    throw new IllegalStateException("Not enough courses!");
                return courseListToReturn;
            }
            default -> throw new IllegalArgumentException("Year group not supported for electives.");
        }
    }

    public List<Course> getRandomElectives(int howMany, YearGroup yearGroup) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        LinkedList<Course> courseLinkedList = new LinkedList<>(optionalCourses);
        Collections.shuffle(courseLinkedList);
        if (howMany > optionalCourses.size()) throw new IllegalArgumentException("Not enough electives");
        List<Course> list = new ArrayList<>(Stream.generate(() -> courseLinkedList.remove(0)).limit(howMany).toList());
        checkForMaths(list, courseLinkedList);
        return list;
    }

    private static void checkForMaths(List<Course> coursesChosenList, List<Course> coursesUnchosenList) {
        int startingSize = coursesChosenList.size();
        boolean fMaths1 = coursesChosenList.stream().anyMatch(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString()));
        boolean fMaths2 = coursesChosenList.stream().anyMatch(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString()));
        if ((fMaths1 && !fMaths2)) {
            Course course1 = coursesChosenList.stream().filter(course -> !(course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString())))
                    .findFirst().orElseThrow();
            coursesChosenList.remove(course1);
            coursesChosenList.add(coursesUnchosenList.stream().filter(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString())).findFirst().orElseThrow());
        } else if ((fMaths2 && !fMaths1)) {
            Course course1 = coursesChosenList.stream().filter(course -> !(course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString())))
                    .findFirst().orElseThrow();
            coursesChosenList.remove(course1);
            coursesChosenList.add(coursesUnchosenList.stream().filter(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString())).findFirst().orElseThrow());
        }
        if (fMaths1 || fMaths2) {
            boolean removedMaths = coursesChosenList.removeIf(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.MATHS.toString()));
            if (removedMaths) {
                coursesUnchosenList.removeIf(course -> {
                            String subjectName = course.getCurriculum().academicSubject().subjectName();
                            return subjectName.equals(SubjectName.FURTHER_MATHS_1.toString()) || subjectName.equals(SubjectName.FURTHER_MATHS_2.toString());
                        }
                );
                Course otherCourse = coursesUnchosenList.remove(0);
                coursesChosenList.add(otherCourse);
            }
        }
        int endingSize = coursesChosenList.size();
        if (startingSize!=endingSize)
            throw new IllegalStateException("List size reduced!");
    }


}
