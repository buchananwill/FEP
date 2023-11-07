package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.HibernateDatabaseAccess;
import com.futuredyme.REST.AcademicScheduling.Services.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.*;

public class JuddCoursePresets implements CoursePresets {


    private final ServiceProductCategory secondarySchoolTeaching;
    private final ServiceProductCategory carousel;
    private final ServiceProductCategoryType teaching;
    private final ServiceProductType carouselProductType;
    private final ServiceProductGroupType academicLevel;
    private final ServiceProductType lesson;


    public static void main(String[] args) {
        SessionFactory dropAndCreateSession = HibernateDatabaseAccess.getUpdateSessionFactory();
        dropAndCreateSession.inTransaction(session -> {
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets(session);
        TestPersistence.persistEntityList(session, juddCoursePresets.allCourses.stream().toList());
        TestPersistence.persistEntityList(session, juddCoursePresets.carouselMap);
        session.flush();
        });
        dropAndCreateSession.close();
    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, String subjectName) {
        EnglishSchoolSystemYearGroups yearGroup = getYearGroup(serviceProductGroup);
        return yearSubjectCourseMap.get(yearGroup).get(SubjectName.valueOf(subjectName));
    }

    private final List<ServiceProductGroup> juddLevels = List.of(new ServiceProductGroup("KS3 (Year 7)"), new ServiceProductGroup("KS3 (Year 8)"), new ServiceProductGroup("KS3 (Year 9)"), new ServiceProductGroup("GCSE (Year 10)"), new ServiceProductGroup("GCSE (Year 11)"), new ServiceProductGroup("A-Level (Year 12)"), new ServiceProductGroup("A-Level (Year 13)"));
    private final Map<EnglishSchoolSystemYearGroups, ServiceProductGroup> levelMap = new HashMap<>();
    private final HashMap<SubjectName, ServiceProductCategory> subjectNameConceptualAssetMap = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7And8CommonLessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year7LessonAllocations = new HashMap<>();
    private final HashMap<SubjectName, List<Integer>> year8LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year9LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> GCSELessonAllocations = new HashMap<>();
    private final HashMap<ALevelSubjectCategories, List<Integer>> ALevelLessonAllocations = new HashMap<>();
    private final Set<ServiceProductCycleSchema> allCourses = new HashSet<>();
    private final Map<SubjectName, Integer> teachersPerSubjectMap = new HashMap<>();

    private final Map<EnglishSchoolSystemYearGroups, Map<SubjectName, ServiceProductCycleSchema>> yearSubjectCourseMap = new HashMap<>();
    private final Map<SubjectName, ServiceProductType> subjectNameServiceProductTypeHashMap = new HashMap<>();
    private final List<ServiceProductCycleSchema> carouselMap = new ArrayList<>();

    public JuddCoursePresets(Session session) {
        this.carousel = AcademicDataService.getServiceProductCategory(session, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME);
        this.lesson = AcademicDataService.getServiceProductType(session, CoreTypes.LESSON_SERVICE_PRODUCT_TYPE_NAME);
        this.academicLevel = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.ACADEMIC_LEVEL_NAME, ServiceProductGroupType.class);
        this.teaching = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.TEACHING_NAME, ServiceProductCategoryType.class);
        this.carouselProductType = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME, ServiceProductType.class);
        this.secondarySchoolTeaching = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.SECONDARY_SCHOOL_SERVICE_PRODUCT_CATEGORY_NAME, ServiceProductCategory.class);

        inputYear7and8CommonAllocations();
        inputYear7Allocations();
        inputYear8Allocations();
        inputYear9Allocations();
        inputGCSEAllocations();
        inputALevelAllocations();
        inputRegistrationAllocation();
        compileConceptualAssetMap();
        compileLevelMap();
        compileTeachersPerSubjectMap(this.teachersPerSubjectMap);
                compileCurriculumMap();

        for (EnglishSchoolSystemYearGroups yearGroup : EnglishSchoolSystemYearGroups.values()) {
            if (levelMap.containsKey(yearGroup)) {
                compileCourseMap(yearGroup);
            }
        }


    }

    private void compileTeachersPerSubjectMap(Map<SubjectName, Integer> teachersPerSubjectMap) {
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
    public ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, SubjectName subjectName) {
        EnglishSchoolSystemYearGroups yearGroup = getYearGroup(serviceProductGroup);

        return yearSubjectCourseMap.get(yearGroup).get(subjectName);

    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductGroup serviceProductGroup) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(serviceProductGroup);

        return switch (englishSchoolSystemYearGroups) {
            case YEAR_7, YEAR_8 -> obligatoryLowerSchoolCourses(englishSchoolSystemYearGroups);
            case YEAR_9, YEAR_10, YEAR_11 -> obligatoryGCSECourses(englishSchoolSystemYearGroups);
            case YEAR_12 -> obligatoryYear12Courses();
            case YEAR_13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + englishSchoolSystemYearGroups);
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
    }    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(subjectNameConceptualAssetMap.get(SubjectName.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(subjectNameConceptualAssetMap.get(SubjectName.REGISTRATION)));
        return obligatoryCours;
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
    }    private Set<ServiceProductCycleSchema> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(EnglishSchoolSystemYearGroups.YEAR_13).get(SubjectName.FORM_PERIOD));
    }

    private void compileConceptualAssetMap() {
        Arrays.stream(SubjectName.values()).forEach(subjectName -> {
            subjectNameConceptualAssetMap.put(subjectName, new ServiceProductCategory(subjectName.toString(), this.teaching));
        });
    }

    private void compileLevelMap() {
        int counter = 7;
        for (ServiceProductGroup level : juddLevels) {
            level.setServiceProductGroupType(this.academicLevel);
            level.setServiceProductType(this.lesson);
            levelMap.put(EnglishSchoolSystemYearGroups.values()[counter], level);
            counter++;
        }
    }

    private void compileCurriculumMap() {
        // TODO For Further Maths 1 and 2, use Maths as the Conceptual Asset but Further Maths (1 or 2) as the ServiceProductName
        Arrays.stream(SubjectName.values()).forEach(subjectName -> {
            ServiceProductCategory serviceProductCategory = getConceptualAsset(subjectName);
            ServiceProductType serviceProductType = new ServiceProductType(serviceProductCategory);
            serviceProductType.setName(serviceProductCategory.getServiceProductCategoryType().getName() + " " + serviceProductCategory.getName());
            this.subjectNameServiceProductTypeHashMap.put(subjectName, serviceProductType);
        });
    }

    private void compileCourseMap(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Map<SubjectName, ServiceProductType> subjectNameCurriculumMap = this.subjectNameServiceProductTypeHashMap;
        Map<SubjectName, ServiceProductCycleSchema> subjectNameCourseMap = new HashMap<>();
        yearSubjectCourseMap.put(englishSchoolSystemYearGroups, subjectNameCourseMap);
        ServiceProductGroup serviceProductGroup = levelMap.get(englishSchoolSystemYearGroups);

        List<Integer> carouselLessonAllocation = this.getCarouselLessonAllocation(serviceProductGroup);
        if (!carouselLessonAllocation.isEmpty()) {
            ServiceProductCycleSchema carouselCourse = new CarouselCourseBuilder(serviceProductGroup, this.carouselProductType)
                    .setStudentTeacherRatio(this.getIndependentTutorGroupSize(serviceProductGroup))
                    .setLessonTokens(carouselLessonAllocation)
                    .getCourse();
            carouselMap.add(carouselCourse);
        }



        subjectNameCurriculumMap.keySet().forEach(subjectName -> {
            ServiceProductType serviceProductType = subjectNameCurriculumMap.get(subjectName);
            Builder builder = new Builder(serviceProductType);
            builder.setServiceProductGroup(serviceProductGroup);
            if (specificLessonAllocation(builder)) {
                this.setLessonBandwidth(builder);
                ServiceProductCycleSchema createdServiceProductCycleSchema = builder.build();
                // TODO insert a line here that checks for A-Level maths, and sets the Further Maths Courses to be in the subject maths, while leaving the description intact.
                this.swapFurtherMathsToBeAMathsSubject(createdServiceProductCycleSchema);
                subjectNameCourseMap.put(subjectName, createdServiceProductCycleSchema);
            }
        });
        allCourses.addAll(subjectNameCourseMap.values());
    }

    private void swapFurtherMathsToBeAMathsSubject(ServiceProductCycleSchema createdServiceProductCycleSchema) {
        String serviceProductBasisName = createdServiceProductCycleSchema.getServiceProductType().getProductCategory().getName();
        if (serviceProductBasisName.equals(SubjectName.FURTHER_MATHS_1.toString()) || serviceProductBasisName.equals(SubjectName.FURTHER_MATHS_2.toString())) {
            ServiceProductCategory serviceProductCategory = this.subjectNameServiceProductTypeHashMap.get(SubjectName.MATHS).getProductCategory();
            createdServiceProductCycleSchema.getServiceProductType().setProductCategory(serviceProductCategory);
        }

    }

    private boolean specificLessonAllocation(Builder builder) {
        ServiceProductType serviceProductType = builder.getCurriculum();
        int level = JuddCoursePresetsFromDatabase.getYearGroupInt(builder.getServiceProductGroup());
        SubjectName name = SubjectName.valueOf(serviceProductType.getProductCategory().getName());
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
    }    private Set<ServiceProductCycleSchema> obligatoryYear12Courses() {
        return null;
    }

    private void setLessonBandwidth(Builder builder) {
        ServiceProductType serviceProductType = builder.getCurriculum();
        ;
        int rank = JuddCoursePresetsFromDatabase.getYearGroupInt(builder.getServiceProductGroup());
        String academicSubject = serviceProductType.getProductCategory().getName();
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
    }    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>();
        List<SubjectName> subjectNames = List.of(SubjectName.ENGLISH, SubjectName.MATHS, SubjectName.PE, SubjectName.RS, SubjectName.BIOLOGY, SubjectName.CHEMISTRY, SubjectName.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCours.add(yearSubjectCourseMap.get(englishSchoolSystemYearGroups).get(subjectName)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(subjectNameConceptualAssetMap.get(SubjectName.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(subjectNameConceptualAssetMap.get(SubjectName.REGISTRATION)));
        return obligatoryCours;
    }

    public ServiceProductCycleSchema getCourse(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups, SubjectName subjectName) {
        return yearSubjectCourseMap.get(englishSchoolSystemYearGroups).get(subjectName);
    }

    public Set<ServiceProductCycleSchema> getAllCourses() {
        return Set.copyOf(allCourses);
    }

    public ServiceProductGroup getAcademicLevel(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        return levelMap.get(englishSchoolSystemYearGroups);
    }

    public ServiceProductCategory getConceptualAsset(SubjectName subjectName) {
        return subjectNameConceptualAssetMap.get(subjectName);
    }

    @Override
    public int getTeachersPerSubject(ServiceProductCategory subject) {
        Optional<Integer> number = Optional.ofNullable(teachersPerSubjectMap.get(SubjectName.valueOf(subject.getName())));
        return number.orElse(0);
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductGroup serviceProductGroup) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(serviceProductGroup);

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(serviceProductGroup);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<ServiceProductCategory> neverOptional = Set.of(subjectNameConceptualAssetMap.get(SubjectName.GAMES), subjectNameConceptualAssetMap.get(SubjectName.REGISTRATION), subjectNameConceptualAssetMap.get(SubjectName.LEARNING_DEVELOPMENT), subjectNameConceptualAssetMap.get(SubjectName.FORM_PERIOD));
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getProductCategory()));
        return optionalCours;
    }







    EnglishSchoolSystemYearGroups getYearGroup(ServiceProductGroup serviceProductGroup) {
        int yearGroupInt = JuddCoursePresetsFromDatabase.getYearGroupInt(serviceProductGroup);
        return EnglishSchoolSystemYearGroups.values()[yearGroupInt];
    }








    @Override
    public int getIndependentTutorGroupSize(ServiceProductGroup serviceProductGroup) {
        return CoreTypes.LOWER_SCHOOL_TUTOR_GROUP_SIZE;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceProductGroup serviceProductGroup) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceProductGroup serviceProductGroup) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(serviceProductGroup);

        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return englishSchoolSystemYearGroups == EnglishSchoolSystemYearGroups.YEAR_9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceProductGroup serviceProductGroup) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(serviceProductGroup);

        return switch (englishSchoolSystemYearGroups) {
            case YEAR_9 -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_10, YEAR_11 -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_12, YEAR_13 -> ALevelLessonAllocations.get(ALevelSubjectCategories.FLEXIBLE_CAROUSEL);
            default -> List.of();
        };
    }

    // TODO find better heuristics to arrive within these constraints.
    @Override
    public int getBandwdithLimit(ServiceProductCategory subject) {
        if (subject == this.carousel) return 30;
        SubjectName subjectName = SubjectName.valueOf(subject.getName());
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
    public Set<ServiceProductCategory> getAllSubjects() {
        return new HashSet<>(subjectNameConceptualAssetMap.values());
    }

    @Override
    public ServiceProductGroup getServiceProductGroup(int academicLevelValue) {
        return levelMap.get(EnglishSchoolSystemYearGroups.values()[academicLevelValue-1]);
    }

    @Override
    public ServiceProductCategory getSecondarySchoolTeaching() {
        return this.secondarySchoolTeaching;
    }
}
