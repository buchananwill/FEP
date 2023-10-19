package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.Specific.Education.Curriculum;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class JuddCoursePresetsFromDatabase implements CoursePresets {


    private final Map<AcademicLevel, Map<String, Course>> yearSubjectCourseMap;

    public JuddCoursePresetsFromDatabase(Session openSession) {
        List<Course> courseList = openSession.createSelectionQuery("from Course ", Course.class).getResultList();


        yearSubjectCourseMap = getAcademicLevelMapMap(courseList);


    }

    @NotNull
    private Map<AcademicLevel, Map<String, Course>> getAcademicLevelMapMap(List<Course> courseList) {
        final Map<AcademicLevel, Map<String, Course>> yearSubjectCourseMap;
        Map<AcademicLevel, List<Course>> collect = courseList.stream().collect(Collectors.groupingBy(course -> course.getCurriculum().academicLevel()));
        yearSubjectCourseMap = collect.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, academicLevelListEntry -> academicLevelListEntry.getValue().stream().filter(course -> !course.getCourseDescription().toLowerCase().contains("carousel")).collect(Collectors.toMap(course -> {
            String subjectName = course.getCurriculum().getAcademicSubject().getSubjectName();
            if (!subjectName.equals(SubjectName.MATHS.toString())) return subjectName;
            else if (course.getCourseDescription().contains(SubjectName.FURTHER_MATHS_1.toString()))
                return SubjectName.FURTHER_MATHS_1.toString();
            else if (course.getCourseDescription().contains(SubjectName.FURTHER_MATHS_2.toString()))
                return SubjectName.FURTHER_MATHS_2.toString();
            else return SubjectName.MATHS.toString();
        }, course -> course))));
        return yearSubjectCourseMap;
    }

    public JuddCoursePresetsFromDatabase(Session openSession, String subject) {
        List<Course> courseList = openSession.createSelectionQuery("from Course " +
                "where curriculum.academicSubject.subjectName = :subjectName", Course.class)
                .setParameter("subjectName", subject.toUpperCase())
                .getResultList();

        yearSubjectCourseMap = getAcademicLevelMapMap(courseList);

    }

    @Override
    public Course getCourse(AcademicLevel academicLevel, SubjectName subjectName) {
        return yearSubjectCourseMap.get(academicLevel).get(subjectName.toString());
    }    @Override
    public Set<Course> getObligatoryCourses(AcademicLevel academicLevel) {
        return switch (academicLevel.getAcademicLevelId()) {
            case 7, 8 -> obligatoryLowerSchoolCourses(academicLevel);
            case 9, 10, 11 -> obligatoryGCSECourses(academicLevel);
            case 12 -> obligatoryYear12Courses(academicLevel);
            case 13 -> obligatoryYear13Courses(academicLevel);
            default ->
                    throw new IllegalArgumentException("No courses for year group " + academicLevel.getAcademicLevelId());
        };
    }

    private Set<Course> obligatoryLowerSchoolCourses(AcademicLevel academicLevel) {
        Set<Course> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(academicLevel).values());
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().getSubjectName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().getSubjectName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }

    private Set<Course> obligatoryYear13Courses(AcademicLevel academicLevel) {
        Course course = yearSubjectCourseMap.get(academicLevel).get(SubjectName.FORM_PERIOD.toString());
        if (course == null) return new HashSet<>();
        return Set.of(course);
    }

    private Set<Course> obligatoryYear12Courses(AcademicLevel academicLevel) {
        return null;
    }

    private Set<Course> obligatoryGCSECourses(AcademicLevel academicLevel) {
        Set<Course> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(academicLevel).get(subjectName.toString())));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().getSubjectName().equals(SubjectName.GAMES.toString()));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().getSubjectName().equals(SubjectName.REGISTRATION.toString()));
        return obligatoryCourses;
    }




    @Override
    public Set<Course> getOptionalCourses(AcademicLevel academicLevel) {

        HashSet<Course> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(academicLevel).values());
        Set<Course> obligatoryCourses = getObligatoryCourses(academicLevel);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<String> neverOptional = Set.of(SubjectName.GAMES.toString(), SubjectName.REGISTRATION.toString(), SubjectName.LEARNING_DEVELOPMENT.toString(), SubjectName.FORM_PERIOD.toString());
        optionalCourses.removeIf(course -> neverOptional.contains(course.getCurriculum().getAcademicSubject().getSubjectName()));
        return optionalCourses;
    }


    @Override
    public int getIndependentTutorGroupSize(AcademicLevel academicLevel) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(AcademicLevel academicLevel) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(AcademicLevel academicLevel) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return academicLevel.getAcademicLevelId() == 9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(AcademicLevel academicLevel) {
        throw new IllegalArgumentException("Operation not yet supported.");
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwdithLimit(AcademicSubject subject) {
        if (subject == CarouselCycleFactory.CAROUSEL) return 30;
        SubjectName subjectName = SubjectName.valueOf(subject.subjectName());
        switch (subjectName) {
            case LATIN, CLASSICAL_CIV, MUSIC -> {
                return 2;
            }
            case ART, COMPUTING, DESIGN_AND_T, ECONOMICS, GP, PHILOSOPHY, RS, FRENCH, GERMAN -> {
                return 3;
            }
            case GEOGRAPHY, HISTORY -> {
                return 4;
            }
            case BIOLOGY, CHEMISTRY, PHYSICS, ENGLISH -> {
                return 5;
            }
            case MATHS -> {
                return 12;
            }
            default -> {
                return 8;
            }
        }
    }

    @Override
    public Set<AcademicSubject> getAllSubjects() {
        return yearSubjectCourseMap.values()
                .stream()
                .flatMap(stringCourseMap -> stringCourseMap.values().stream())
                .map(Course::getCurriculum)
                .map(Curriculum::getAcademicSubject)
                .collect(Collectors.toSet());
    }

    @Override
    public AcademicLevel getAcademicLevel(int academicLevelValue) {
        return yearSubjectCourseMap.keySet().stream().filter(academicLevel -> academicLevel.getAcademicLevelId()==academicLevelValue).findFirst().orElseGet(() -> {
            AcademicLevel academicLevel = new AcademicLevel("Year " + academicLevelValue, academicLevelValue);
            yearSubjectCourseMap.put(academicLevel, new HashMap<>());
            return academicLevel;
        });
    }

    @Override
    public Set<Course> getAllCourses() {
        return yearSubjectCourseMap.values().stream().map(Map::values).flatMap(Collection::stream).collect(Collectors.toSet());
    }
}
