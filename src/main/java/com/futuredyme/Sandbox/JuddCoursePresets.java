package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.Party.TestPersistence;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Builder;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Curriculum;
import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Utils.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;

public class JuddCoursePresets implements CoursePresets {

    public static void main(String[] args) {
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();
        SessionFactory dropAndCreateSession = HibernateDatabaseAccess.getDropAndCreateSession();
        dropAndCreateSession.inTransaction(session -> {
        TestPersistence.persistEntitySource(session, juddCoursePresets.allCourses.stream().toList());
        session.flush();
        });
    }

    private final List<AcademicLevel> juddLevels = List.of(new AcademicLevel("KS3 (Year 7)", 7), new AcademicLevel("KS3 (Year 8)", 8), new AcademicLevel("KS3 (Year 9)", 9), new AcademicLevel("GCSE (Year 10)", 10), new AcademicLevel("GCSE (Year 11)", 11), new AcademicLevel("A-Level (Year 12)", 12), new AcademicLevel("A-Level (Year 13)", 13));
    private final Map<JuddYearGroup, AcademicLevel> levelMap = new HashMap<>();
    private final Map<AcademicLevel, JuddYearGroup> yearGroupMap = new HashMap<>();
    private final HashMap<SubjectName, AcademicSubject> subjectNameMap = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7And8CommonLessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7LessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year8LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year9LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> GCSELessonAllocations = new HashMap<>();
    private final HashMap<ALevelSubjectCategories, List<Integer>> ALevelLessonAllocations = new HashMap<>();
    private final Map<JuddYearGroup, List<Curriculum>> curriculumMap = new HashMap<>();
    private final Set<Course> allCourses = new HashSet<>();
    private final Map<SubjectName, Integer> teachersPerSubjectMap = new HashMap<>();

    private final Set<String> sciences = Set.of(SubjectName.BIOLOGY.toString(), SubjectName.CHEMISTRY.toString(), SubjectName.PHYSICS.toString());
    private Map<JuddYearGroup, Map<SubjectName, Course>> yearSubjectCourseMap = new HashMap<>();
    private Map<JuddYearGroup, Map<SubjectName, Curriculum>> yearSubjectCurriculumMap = new HashMap<>();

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
        compileTeachersPerSubjectMap();

        Arrays.stream(JuddYearGroup.values()).forEach(yearGroup -> {
            compileCurriculumMap(yearGroup);
            compileCourseMap(yearGroup);
        });


    }

    private void compileTeachersPerSubjectMap() {
        teachersPerSubjectMap.put(SubjectName.MUSIC, 3);
        teachersPerSubjectMap.put(SubjectName.GP, 2);
        teachersPerSubjectMap.put(SubjectName.COMPUTING, 3);
        teachersPerSubjectMap.put(SubjectName.LATIN, 2);
        teachersPerSubjectMap.put(SubjectName.PE, 3);
        teachersPerSubjectMap.put(SubjectName.BIOLOGY, 5);
        teachersPerSubjectMap.put(SubjectName.PHILOSOPHY, 2);
        teachersPerSubjectMap.put(SubjectName.HISTORY, 4);
        teachersPerSubjectMap.put(SubjectName.ECONOMICS, 2);
        teachersPerSubjectMap.put(SubjectName.PHYSICS, 5);
        teachersPerSubjectMap.put(SubjectName.ENGLISH, 6);
        teachersPerSubjectMap.put(SubjectName.RS, 3);
        teachersPerSubjectMap.put(SubjectName.ART, 2);
        teachersPerSubjectMap.put(SubjectName.LEARNING_DEVELOPMENT, 3);
        teachersPerSubjectMap.put(SubjectName.FRENCH, 4);
        teachersPerSubjectMap.put(SubjectName.MATHS, 10);
        teachersPerSubjectMap.put(SubjectName.GEOGRAPHY, 4);
        teachersPerSubjectMap.put(SubjectName.CLASSICAL_CIV, 2);
        teachersPerSubjectMap.put(SubjectName.CHEMISTRY, 5);
        teachersPerSubjectMap.put(SubjectName.GERMAN, 3);
        teachersPerSubjectMap.put(SubjectName.DESIGN_AND_T, 3);



    }

    @Override
    public Course getCourse(AcademicLevel academicLevel, SubjectName subjectName) {
        JuddYearGroup yearGroup = getYearGroup(academicLevel);

        return yearSubjectCourseMap.get(yearGroup).get(subjectName);

    }

    @Override
    public Set<Course> getObligatoryCourses(AcademicLevel academicLevel) {
        JuddYearGroup juddYearGroup = getYearGroup(academicLevel);

        return switch (juddYearGroup) {
            case YEAR_7, YEAR_8 -> obligatoryLowerSchoolCourses(juddYearGroup);
            case YEAR_9, YEAR_10, YEAR_11 -> obligatoryGCSECourses(juddYearGroup);
            case YEAR_12 -> obligatoryYear12Courses();
            case YEAR_13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + juddYearGroup);
        };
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
    }    private Set<Course> obligatoryLowerSchoolCourses(JuddYearGroup juddYearGroup) {
        Set<Course> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(juddYearGroup).values());
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().equals(subjectNameMap.get(SubjectName.GAMES)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().equals(subjectNameMap.get(SubjectName.REGISTRATION)));
        return obligatoryCourses;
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
    }    private Set<Course> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(JuddYearGroup.YEAR_13).get(SubjectName.FORM_PERIOD));
    }

    private void compileSubjectMap() {
        Arrays.stream(SubjectName.values()).forEach(subjectName -> {
            subjectNameMap.put(subjectName, new AcademicSubject(subjectName.toString()));
        });
    }

    private void compileLevelMap() {
        juddLevels.forEach(level -> {
            levelMap.put(JuddYearGroup.values()[level.getAcademicLevelId() - 1], level);
            yearGroupMap.put(level, JuddYearGroup.values()[level.getAcademicLevelId() - 1]);
        });
    }

    private void compileCurriculumMap(JuddYearGroup juddYearGroup) {
        yearSubjectCurriculumMap.put(juddYearGroup, new HashMap<>());
        Map<SubjectName, Curriculum> subjectNameCurriculumMap = yearSubjectCurriculumMap.get(juddYearGroup);
        AcademicLevel level = levelMap.get(juddYearGroup);
        if (level == null) return;
        Arrays.stream(SubjectName.values()).forEach(subjectName -> {
            AcademicSubject subject = getAcademicSubject(subjectName);
            Curriculum curriculum = new Curriculum(subject, level);
            subjectNameCurriculumMap.put(subjectName, curriculum);
        });

    }

    private void compileCourseMap(JuddYearGroup juddYearGroup) {
        Map<SubjectName, Curriculum> subjectNameCurriculumMap = yearSubjectCurriculumMap.get(juddYearGroup);
        Map<SubjectName, Course> subjectNameCourseMap = new HashMap<>();
        yearSubjectCourseMap.put(juddYearGroup, subjectNameCourseMap);

        subjectNameCurriculumMap.keySet().forEach(subjectName -> {
            Curriculum curriculum = subjectNameCurriculumMap.get(subjectName);
            Builder builder = new Builder(curriculum);
            if (specificLessonAllocation(builder)) {
                this.setLessonBandwidth(builder);
                Course createdCourse = builder.build();
                // TODO insert a line here that checks for A-Level maths, and sets the Further Maths Courses to be in the subject maths, while leaving the description intact.
                this.swapFurtherMathsToBeAMathsSubject(createdCourse);
                subjectNameCourseMap.put(subjectName, createdCourse);
            }
        });
        allCourses.addAll(subjectNameCourseMap.values());
    }

    private void swapFurtherMathsToBeAMathsSubject(Course createdCourse) {
        String subjectName = createdCourse.getCurriculum().getAcademicSubject().subjectName();
        if (subjectName.equals(SubjectName.FURTHER_MATHS_1.toString()) || subjectName.equals(SubjectName.FURTHER_MATHS_2.toString())) {
            AcademicLevel academicLevel = createdCourse.getCurriculum().getAcademicLevel();
            JuddYearGroup juddYearGroup = getYearGroup(academicLevel);
            Map<SubjectName, Curriculum> subjectNameCurriculumMap = this.yearSubjectCurriculumMap.get(juddYearGroup);
            Curriculum curriculum = subjectNameCurriculumMap.get(SubjectName.MATHS);
            createdCourse.setCurriculum(curriculum);
        }

    }

    private boolean specificLessonAllocation(Builder builder) {
        Curriculum curriculum = builder.getCurriculum();
        int level = curriculum.academicLevel().getAcademicLevelId();
        SubjectName name = SubjectName.valueOf(curriculum.getAcademicSubject().toString());
        List<Integer> totalAllocation;


        switch (level) {
            case 7 -> {
                totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ? year7And8CommonLessonAllocations.get(name) : year7LessonAllocations.get(name);
            }
            case 8 ->
                    totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ? year7And8CommonLessonAllocations.get(name) : year8LessonAllocations.get(name);
            case 9 -> totalAllocation = getYear9Allocation(name);
            case 10, 11 -> totalAllocation = getGCSEAllocation(name);
            case 12, 13 -> totalAllocation = getALevelAllocation(name);
            default -> throw new IllegalStateException("Unexpected value: " + level);
        }


        if (totalAllocation == null) return false;
        else builder.setLessonTokens(totalAllocation);

        setAllocationType(builder, level, name);

        return true;
    }    private Set<Course> obligatoryYear12Courses() {
        return null;
    }

    private void setLessonBandwidth(Builder builder) {
        Curriculum curriculum = builder.getCurriculum();
        ;
        int rank = curriculum.academicLevel().getAcademicLevelId();
        String academicSubject = curriculum.getAcademicSubject().subjectName();
        if (academicSubject.equals(SubjectName.MATHS.toString()) && (rank >= 7 && rank <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(SubjectName.DESIGN_AND_T.toString()) && (rank == 7 || rank == 8)) {
            builder.setLessonBandwidth(2);
        } else builder.setLessonBandwidth(1);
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

    private void setAllocationType(Builder builder, int level, SubjectName name) {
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
    }    private Set<Course> obligatoryGCSECourses(JuddYearGroup juddYearGroup) {
        Set<Course> obligatoryCourses = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCourses.add(yearSubjectCourseMap.get(juddYearGroup).get(subjectName)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().equals(subjectNameMap.get(SubjectName.GAMES)));
        obligatoryCourses.removeIf(course -> course.getCurriculum().getAcademicSubject().equals(subjectNameMap.get(SubjectName.REGISTRATION)));
        return obligatoryCourses;
    }

    public Course getCourse(JuddYearGroup juddYearGroup, SubjectName subjectName) {
        return yearSubjectCourseMap.get(juddYearGroup).get(subjectName);
    }

    public Set<Course> getAllCourses() {
        return Set.copyOf(allCourses);
    }

    public AcademicLevel getAcademicLevel(JuddYearGroup juddYearGroup) {
        return levelMap.get(juddYearGroup);
    }

    public AcademicSubject getAcademicSubject(SubjectName subjectName) {
        return subjectNameMap.get(subjectName);
    }

    public int getTeachersPerSubject(AcademicSubject subject) {
        Optional<Integer> number = Optional.ofNullable(teachersPerSubjectMap.get(SubjectName.valueOf(subject.subjectName())));
        return number.orElse(0);
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }    @Override
    public Set<Course> getOptionalCourses(AcademicLevel academicLevel) {
        JuddYearGroup juddYearGroup = getYearGroup(academicLevel);

        HashSet<Course> optionalCourses = new HashSet<>(yearSubjectCourseMap.get(juddYearGroup).values());
        Set<Course> obligatoryCourses = getObligatoryCourses(academicLevel);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<AcademicSubject> neverOptional = Set.of(subjectNameMap.get(SubjectName.GAMES), subjectNameMap.get(SubjectName.REGISTRATION), subjectNameMap.get(SubjectName.LEARNING_DEVELOPMENT), subjectNameMap.get(SubjectName.FORM_PERIOD));
        optionalCourses.removeIf(course -> neverOptional.contains(course.getCurriculum().getAcademicSubject()));
        return optionalCourses;
    }







    JuddYearGroup getYearGroup(AcademicLevel academicLevel) {
        return yearGroupMap.get(academicLevel);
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
        JuddYearGroup juddYearGroup = getYearGroup(academicLevel);

        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return juddYearGroup == JuddYearGroup.YEAR_9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(AcademicLevel academicLevel) {
        JuddYearGroup juddYearGroup = getYearGroup(academicLevel);

        return switch (juddYearGroup) {
            case YEAR_9 -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_10, YEAR_11 -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_12, YEAR_13 -> ALevelLessonAllocations.get(ALevelSubjectCategories.FLEXIBLE_CAROUSEL);
            default -> List.of();
        };
    }

    // TODO find better heuristics to arrived within these constraints.
    @Override
    public int getBandwdithLimit(AcademicSubject subject) {
        if (subject == CarouselFactory.CAROUSEL) return 30;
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
                return 10;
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

    @Override
    public AcademicLevel getAcademicLevel(int academicLevelValue) {
        return yearGroupMap.keySet().stream().filter(academicLevel -> academicLevel.getAcademicLevelId()==academicLevelValue).findFirst().orElse(new AcademicLevel("Year " + academicLevelValue, academicLevelValue));
    }
}
