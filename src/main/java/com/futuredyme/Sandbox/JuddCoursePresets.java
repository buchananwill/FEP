package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;

import java.util.*;
import java.util.stream.Collectors;

public class JuddCoursePresets implements CoursePresets {

    private final List<AcademicLevel> juddLevels = List.of(
            new AcademicLevel("KS3 (Year 7)", 7),
            new AcademicLevel("KS3 (Year 8)", 8),
            new AcademicLevel("KS3 (Year 9)", 9),
            new AcademicLevel("GCSE (Year 10)", 10),
            new AcademicLevel("GCSE (Year 11)", 11),
            new AcademicLevel("A-Level (Year 12)", 12),
            new AcademicLevel("A-Level (Year 13)", 13)
    );
    private final Map<YearGroup, AcademicLevel> levelMap = new HashMap<>();
    private final HashMap<SubjectName, AcademicSubject> subjectNameMap = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7And8CommonLessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7LessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year8LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year9LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> GCSELessonAllocations = new HashMap<>();
    private final HashMap<ALevelSubjectCategories, List<Integer>> ALevelLessonAllocations = new HashMap<>();

    @Override
    public Set<Course> getObligatoryCourses(YearGroup yearGroup) {
        return switch (yearGroup) {
            case YEAR_7, YEAR_8 -> obligatoryLowerSchoolCourses(yearGroup);
            case YEAR_9, YEAR_10, YEAR_11 -> obligatoryGCSECourses(yearGroup);
            case YEAR_12 -> obligatoryYear12Courses();
            case YEAR_13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + yearGroup);
        };
    }

    private final Map<YearGroup, List<Curriculum>> curriculumMap = new HashMap<>();

    private Set<Course> obligatoryLowerSchoolCourses(YearGroup yearGroup) {
        Set<Course> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(yearGroup).values());
        obligatoryCourses.removeIf(course -> course.getCurriculum().academicSubject().equals(subjectNameMap.get(SubjectName.GAMES)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().academicSubject().equals(subjectNameMap.get(SubjectName.REGISTRATION)));
        return obligatoryCourses;
    }

    private final Map<Curriculum, Course> allCourses = new HashMap<>();

    private Set<Course> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(YearGroup.YEAR_13).get(SubjectName.FORM_PERIOD));
    }

    private HashMap<AcademicLevel, Set<LessonCycle>> fixedCycles;

    private Set<Course> obligatoryYear12Courses() {
        return null;
    }

    private final Set<String> sciences = Set.of(
            SubjectName.BIOLOGY.toString(),
            SubjectName.CHEMISTRY.toString(),
            SubjectName.PHYSICS.toString()
    );

    private Set<Course> obligatoryGCSECourses(YearGroup yearGroup) {
        Set<Course> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(
                SubjectName.ENGLISH,
                SubjectName.MATHS,
                SubjectName.PE,
                SubjectName.RS,
                SubjectName.BIOLOGY,
                SubjectName.CHEMISTRY,
                SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(yearGroup).get(subjectName)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().academicSubject().equals(subjectNameMap.get(SubjectName.GAMES)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().academicSubject().equals(subjectNameMap.get(SubjectName.REGISTRATION)));
        return obligatoryCourses;
    }

    private Map<YearGroup, Map<SubjectName, Course>> yearSubjectCourseMap = new HashMap<>();

    @Override
    public Set<Course> getOptionalCourses(YearGroup yearGroup) {
        HashSet<Course> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(yearGroup).values());
        Set<Course> obligatoryCourses = getObligatoryCourses(yearGroup);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<AcademicSubject> neverOptional = Set.of(
                subjectNameMap.get(SubjectName.GAMES),
                subjectNameMap.get(SubjectName.REGISTRATION),
                subjectNameMap.get(SubjectName.LEARNING_DEVELOPMENT),
                subjectNameMap.get(SubjectName.FORM_PERIOD));
        optionalCourses.removeIf(course -> neverOptional.contains(course.getCurriculum().academicSubject()));
        return optionalCourses;
    }

    private Map<YearGroup, Map<SubjectName, Curriculum>> yearSubjectCurriculumMap = new HashMap<>();

    public JuddCoursePresets() {
        inputYear7and8CommonAllocations();
        inputYear7Allocations();
        inputYear8Allocations();
        inputYear9Allocations();
        inputGCSEAllocations();
        inputALevelAllocations();
        inputRegistrationAllocation();
        compileSubjectMap();
        compileLevelMap();

        Arrays.stream(YearGroup.values()).forEach(yearGroup -> {
                    compileCurriculumMap(yearGroup);
                    compileCourseMap(yearGroup);
                }
        );
    }

    private void inputYear7and8CommonAllocations() {
        year7And8CommonLessonAllocations.put(SubjectName.ART, List.of(2, 1));
        year7And8CommonLessonAllocations.put(SubjectName.COMPUTING, List.of(1));
        year7And8CommonLessonAllocations.put(SubjectName.DESIGN_AND_T, List.of(2, 1));
        year7And8CommonLessonAllocations.put(SubjectName.ENGLISH, List.of(1, 1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.FRENCH, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.GAMES, List.of(2, 2));
        year7And8CommonLessonAllocations.put(SubjectName.GEOGRAPHY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.GERMAN, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.HISTORY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.LATIN, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.MUSIC, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(SubjectName.RS, List.of(1, 1, 1));
    }

    private void inputYear7Allocations() {
        year7LessonAllocations.put(SubjectName.BIOLOGY, List.of(1, 1));
        year7LessonAllocations.put(SubjectName.CHEMISTRY, List.of(1, 1));
        year7LessonAllocations.put(SubjectName.LEARNING_DEVELOPMENT, List.of(1));
        year7LessonAllocations.put(SubjectName.PE, List.of(1, 1, 1, 1));
        year7LessonAllocations.put(SubjectName.PHYSICS, List.of(1, 1));
    }

    private void inputYear8Allocations() {
        year8LessonAllocations.put(SubjectName.BIOLOGY, List.of(1, 1, 1));
        year8LessonAllocations.put(SubjectName.CHEMISTRY, List.of(1, 1, 1));
        year8LessonAllocations.put(SubjectName.PE, List.of(1, 1));
        year8LessonAllocations.put(SubjectName.PHYSICS, List.of(1, 1, 1));
    }

    private void inputYear9Allocations() {
        year9LessonAllocations.put(GcseSubjectCategories.ENGLISH, List.of(1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.GAMES, List.of(2, 2));
        year9LessonAllocations.put(GcseSubjectCategories.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.OPTION, List.of(1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.PE, List.of(1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.RS, List.of(1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.SCIENCE, List.of(1, 1, 1, 1));
    }

    private void inputGCSEAllocations() {
        GCSELessonAllocations.put(GcseSubjectCategories.ENGLISH, List.of(2, 1, 1, 1, 1, 1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.GAMES, List.of(2));
        GCSELessonAllocations.put(GcseSubjectCategories.MATHS, List.of(1, 1, 1, 1, 1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.OPTION, List.of(1, 1, 1, 1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.PE, List.of(1, 1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.RS, List.of(1, 1, 1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.SCIENCE, List.of(1, 1, 1, 1, 1));
    }

    private void inputALevelAllocations() {
        ALevelLessonAllocations.put(ALevelSubjectCategories.FORM_PERIOD, List.of(1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.GAMES, List.of(2));
        ALevelLessonAllocations.put(ALevelSubjectCategories.STANDARD_OPTION, List.of(2, 2, 2, 1, 1, 1, 1, 1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.DT_AND_ART, List.of(2, 2, 2, 2, 1, 1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.FLEXIBLE_CAROUSEL, List.of(2, 2, 2, 2, 1, 1, 1, 1, 1));
    }

    private void inputRegistrationAllocation() {
        year7LessonAllocations.put(SubjectName.REGISTRATION, List.of(1, 1));
        year8LessonAllocations.put(SubjectName.REGISTRATION, List.of(1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.REGISTRATION, List.of(1, 1));
    }

    private void compileSubjectMap() {
        Arrays.stream(SubjectName.values())
                .forEach(subjectName -> {
                    subjectNameMap.put(
                            subjectName,
                            new AcademicSubject(subjectName.toString())
                    );
                });
    }

    private void compileLevelMap() {
        juddLevels.forEach(level -> {
            levelMap.put(YearGroup.values()[level.rank() - 1], level);
        });
    }

    private void compileCurriculumMap(YearGroup yearGroup) {
        yearSubjectCurriculumMap.put(yearGroup, new HashMap<>());
        Map<SubjectName, Curriculum> subjectNameCurriculumMap = yearSubjectCurriculumMap.get(yearGroup);
        AcademicLevel level = levelMap.get(yearGroup);
        if (level == null) return;
        Arrays.stream(SubjectName.values()).forEach(subjectName -> {
            AcademicSubject subject = subjectNameMap.get(subjectName);
            Curriculum curriculum = new Curriculum(subject, level);
            subjectNameCurriculumMap.put(subjectName, curriculum);
        });

    }

    private void compileCourseMap(YearGroup yearGroup) {
        Map<SubjectName, Curriculum> subjectNameCurriculumMap = yearSubjectCurriculumMap.get(yearGroup);
        Map<SubjectName, Course> subjectNameCourseMap = new HashMap<>();
        yearSubjectCourseMap.put(yearGroup, subjectNameCourseMap);

        subjectNameCurriculumMap.keySet()
                .forEach(subjectName -> {
                    Curriculum curriculum = subjectNameCurriculumMap.get(subjectName);
                    Course.Builder builder = new Course.Builder(curriculum);
                    if (specificLessonAllocation(builder)) {
                        this.setLessonBandwidth(builder);
                        Course createdCourse = builder.build();
                        subjectNameCourseMap.put(subjectName, createdCourse);
                    }
                });
    }

    private boolean specificLessonAllocation(Course.Builder builder) {
        Curriculum curriculum = builder.getCurriculum();
        int level = curriculum.academicLevel().rank();
        SubjectName name = SubjectName.valueOf(curriculum.academicSubject().toString());
        List<Integer> totalAllocation;


        switch (level) {
            case 7 -> {
                totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ?
                        year7And8CommonLessonAllocations.get(name) :
                        year7LessonAllocations.get(name);
            }
            case 8 -> totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ?
                    year7And8CommonLessonAllocations.get(name) :
                    year8LessonAllocations.get(name);
            case 9 -> totalAllocation = getYear9Allocation(name);
            case 10, 11 -> totalAllocation = getGCSEAllocation(name);
            case 12, 13 -> totalAllocation = getALevelAllocation(name);
            default -> throw new IllegalStateException("Unexpected value: " + level);
        }


        if (totalAllocation == null) return false;
        else builder.setLessonTokens(totalAllocation);

        setAllocationType(builder, level, name);

        return true;
    }

    private void setLessonBandwidth(Course.Builder builder) {
        Curriculum curriculum = builder.getCurriculum();
        ;
        int rank = curriculum.academicLevel().rank();
        String academicSubject = curriculum.academicSubject().subjectName();
        if (academicSubject.equals(SubjectName.MATHS.toString()) && (rank >= 7 && rank <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(SubjectName.DESIGN_AND_T.toString()) && (rank == 7 || rank == 8)) {
            builder.setLessonBandwidth(2);
        } else
            builder.setLessonBandwidth(1);
    }

    private List<Integer> getYear9Allocation(SubjectName name) {
        return switch (name) {
            case REGISTRATION -> year9LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case ENGLISH -> year9LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case MATHS -> year9LessonAllocations.get(GcseSubjectCategories.MATHS);
            case GAMES -> year9LessonAllocations.get(GcseSubjectCategories.GAMES);
            case PE -> year9LessonAllocations.get(GcseSubjectCategories.PE);
            case RS -> year9LessonAllocations.get(GcseSubjectCategories.RS);
            case PHYSICS, CHEMISTRY, BIOLOGY -> year9LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case FURTHER_MATHS_1, FURTHER_MATHS_2, LEARNING_DEVELOPMENT, PHILOSOPHY, ECONOMICS, FORM_PERIOD, GP, CLASSICAL_CIV ->
                    null;
            default -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getGCSEAllocation(SubjectName name) {
        return switch (name) {
            case REGISTRATION -> GCSELessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case ENGLISH -> GCSELessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case MATHS -> GCSELessonAllocations.get(GcseSubjectCategories.MATHS);
            case GAMES -> GCSELessonAllocations.get(GcseSubjectCategories.GAMES);
            case PE -> GCSELessonAllocations.get(GcseSubjectCategories.PE);
            case RS -> GCSELessonAllocations.get(GcseSubjectCategories.RS);
            case PHYSICS, CHEMISTRY, BIOLOGY -> GCSELessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case FURTHER_MATHS_1, FURTHER_MATHS_2, LEARNING_DEVELOPMENT, PHILOSOPHY, ECONOMICS, FORM_PERIOD, GP, CLASSICAL_CIV ->
                    null;
            default -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getALevelAllocation(SubjectName name) {
        return switch (name) {
            case REGISTRATION -> ALevelLessonAllocations.get(ALevelSubjectCategories.REGISTRATION);
            case DESIGN_AND_T, ART -> ALevelLessonAllocations.get(ALevelSubjectCategories.DT_AND_ART);
            case FORM_PERIOD -> ALevelLessonAllocations.get(ALevelSubjectCategories.FORM_PERIOD);
            case GAMES -> ALevelLessonAllocations.get(ALevelSubjectCategories.GAMES);
            default -> ALevelLessonAllocations.get(ALevelSubjectCategories.STANDARD_OPTION);
        };
    }

    private void setAllocationType(Course.Builder builder, int level, SubjectName name) {
        switch (name) {
            case MATHS -> {
                switch (level) {
                    case 12, 13 -> builder.setAllocationType(AllocationType.INDEPENDENT);
                    default -> builder.setAllocationType(AllocationType.YEAR_GROUP);
                }
            }
            case GAMES, REGISTRATION -> builder.setAllocationType(AllocationType.YEAR_GROUP);
            case DESIGN_AND_T -> {
                switch (level) {
                    case 7, 8 -> builder.setAllocationType(AllocationType.INTERSECTING_COURSES);
                    default -> builder.setAllocationType(AllocationType.INDEPENDENT);
                }
            }
            default -> builder.setAllocationType(AllocationType.INDEPENDENT);
        }
    }

    public Collection<LessonCycle> getFixedCycles(AcademicLevel level) {
        return fixedCycles.get(level);
    }

    public Course getCourse(YearGroup yearGroup, SubjectName subjectName) {
        return yearSubjectCourseMap.get(yearGroup).get(subjectName);
    }

    public Map<Curriculum, Course> getAllCourses() {
        return Collections.unmodifiableMap(allCourses);
    }

    private enum GcseSubjectCategories {
        ENGLISH,
        GAMES,
        MATHS,
        OPTION,
        PE,
        RS,
        SCIENCE,
        REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD,
        GAMES,
        STANDARD_OPTION,
        DT_AND_ART,
        FURTHER_MATHS,
        FLEXIBLE_CAROUSEL,
        REGISTRATION
    }


    @Override
    public AcademicLevel getAcademicLevel(YearGroup yearGroup) {
        return levelMap.get(yearGroup);
    }

    @Override
    public int getIndependentTutorGroupSize(YearGroup yearGroup) {
        return 30;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(YearGroup yearGroup) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(YearGroup yearGroup) {
        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return yearGroup == YearGroup.YEAR_9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(YearGroup yearGroup) {
        return switch (yearGroup) {
            case YEAR_9 -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_10, YEAR_11 -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_12, YEAR_13 -> ALevelLessonAllocations.get(ALevelSubjectCategories.FLEXIBLE_CAROUSEL);
            default -> List.of();
        };
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwdithLimit(AcademicSubject subject) {
        if (subject== CarouselFactory.CAROUSEL) return 30;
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
                return 7;
            }
            default -> {
                return 8;
            }
        }
    }

    @Override
    public Set<AcademicSubject> getAllSubjects() {
        return new HashSet<>(subjectNameMap.values());
    }
}
