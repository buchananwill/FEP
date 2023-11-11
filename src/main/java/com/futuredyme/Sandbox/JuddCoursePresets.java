package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.*;


@Component
public class JuddCoursePresets implements CoursePresets {

    private final SessionFactory sessionFactory;
    private final Map<Integer, ServiceProductCategory> integerToAcademicYearMap = new HashMap<>();
    private final Map<Integer, ServiceProductType> integerServiceProductTypeMap = new HashMap<>();
    private final HashMap<String, ServiceProductCategory> nameToSubjectMap = new HashMap<>();
    private final HashMap<String, List<Integer>> year7And8CommonLessonAllocations = new HashMap<>();
    private final HashMap<String, List<Integer>> year7LessonAllocations = new HashMap<>();
    private final HashMap<String, List<Integer>> year8LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year9LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> GCSELessonAllocations = new HashMap<>();
    private final HashMap<ALevelSubjectCategories, List<Integer>> ALevelLessonAllocations = new HashMap<>();
    private final Set<ServiceProductCycleSchema> allCourses = new HashSet<>();
    private final Map<String, Integer> teachersPerSubjectMap = new HashMap<>();
    private final Map<Integer, Map<String, ServiceProductCycleSchema>> yearSubjectCourseMap = new HashMap<>();
    private final Map<ServiceProductType, Set<ServiceProductType>> serviceProductTypeSetHashMap = new HashMap<>();
    private final List<ServiceProductCycleSchema> carouselMap = new ArrayList<>();
    private ServiceProductType secondarySchoolTeaching;
    private ServiceProductCategory carousel;
    //    private ServiceProductType carouselProductType;
    private ServiceProductCategoryType academicYear;
    private ServiceProductCategoryType academicSubject;
    private ServiceRoleType educationServiceRoleType;

    public JuddCoursePresets(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    public void run() {

        sessionFactory.inTransaction(session -> {

            this.carousel = AcademicDataService.getServiceProductCategory(session, CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME);
            this.academicYear = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.ACADEMIC_YEAR_NAME, ServiceProductCategoryType.class);
            this.academicSubject = AcademicDataService.getUniquelyNamedEntityByName(session, ACADEMIC_SUBJECT_TYPE_NAME, ServiceProductCategoryType.class);
            this.educationServiceRoleType = AcademicDataService.getUniquelyNamedEntityByName(session, EDUCATION_TYPE_NAME, ServiceRoleType.class);
            this.secondarySchoolTeaching = AcademicDataService.getUniquelyNamedEntityByName(session, CoreTypes.SECONDARY_SCHOOL_SERVICE_PRODUCT_TYPE_NAME, ServiceProductType.class);


            inputYear7and8CommonAllocations();
            inputYear7Allocations();
            inputYear8Allocations();
            inputYear9Allocations();
            inputGCSEAllocations();
            inputALevelAllocations();
            inputRegistrationAllocation();
            compileSubjectAsCategoryMap(session);
            compileLevelMap(session);
            compileTeachersPerSubjectMap(this.teachersPerSubjectMap);


            for (ServiceProductType serviceProductType : serviceProductTypeSetHashMap.keySet()) {
                compileCourseMap(serviceProductType);
            }


            TestPersistence.persistEntityList(session, this.allCourses.stream().toList());
            TestPersistence.persistEntityList(session, this.carouselMap);
            session.flush();
        });

    }

    private void inputYear7and8CommonAllocations() {
        year7And8CommonLessonAllocations.put(ART, List.of(2, 1));
        year7And8CommonLessonAllocations.put(COMPUTING, List.of(1));
        year7And8CommonLessonAllocations.put(DESIGN_AND_T, List.of(2, 1));
        year7And8CommonLessonAllocations.put(ENGLISH, List.of(1, 1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(FRENCH, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(GAMES, List.of(2, 2));
        year7And8CommonLessonAllocations.put(GEOGRAPHY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(GERMAN, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(HISTORY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(LATIN, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(MATHS, List.of(1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(MUSIC, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(RS, List.of(1, 1, 1));
    }

    private void inputYear7Allocations() {
        year7LessonAllocations.put(BIOLOGY, List.of(1, 1));
        year7LessonAllocations.put(CHEMISTRY, List.of(1, 1));
        year7LessonAllocations.put(LEARNING_DEVELOPMENT, List.of(1));
        year7LessonAllocations.put(PE, List.of(1, 1, 1, 1));
        year7LessonAllocations.put(PHYSICS, List.of(1, 1));
    }

    private void inputYear8Allocations() {
        year8LessonAllocations.put(BIOLOGY, List.of(1, 1, 1));
        year8LessonAllocations.put(CHEMISTRY, List.of(1, 1, 1));
        year8LessonAllocations.put(PE, List.of(1, 1));
        year8LessonAllocations.put(PHYSICS, List.of(1, 1, 1));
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
        year7LessonAllocations.put(REGISTRATION, List.of(1, 1));
        year8LessonAllocations.put(REGISTRATION, List.of(1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.REGISTRATION, List.of(1, 1));
    }

    private void compileSubjectAsCategoryMap(Session session) {
        session.createSelectionQuery("from ServiceProductCategory spc " +
                        "where spc.serviceProductCategoryType = :subject", ServiceProductCategory.class)
                .setParameter("subject", this.academicSubject)
                .getResultList()
                .forEach(subject -> {
                    nameToSubjectMap.put(subject.getName(), subject);
                });
    }

    private void compileLevelMap(Session session) {
        session.createSelectionQuery("from ServiceProductCategory spc " +
                        "where spc.serviceProductCategoryType = :academicYear", ServiceProductCategory.class)
                .setParameter("academicYear", this.academicYear)
                .getResultList()
                .forEach(serviceProductCategory -> {
                    createYearGroupProductTypes(session, serviceProductCategory);
                    createYearGroupServiceRoleType(session, serviceProductCategory);
                });

    }

    private void createYearGroupServiceRoleType(Session session, ServiceProductCategory serviceProductCategory) {
        session.persist(new ServiceRoleType(serviceProductCategory.getName(), serviceProductCategory).setParentType(educationServiceRoleType));
    }

    private void createYearGroupProductTypes(Session session, ServiceProductCategory serviceProductCategory) {
        String name = serviceProductCategory.getName();
        int colonPosition = name.indexOf(":");
        Integer level = getLevel(serviceProductCategory);
        integerToAcademicYearMap.put(level, serviceProductCategory);
        ServiceProductType serviceProductType = new ServiceProductType.Builder(session)
                .setServiceProductCategory(serviceProductCategory)
                .setName(TEACHING_NAME + " Year " + level)
                .setParentType(secondarySchoolTeaching)
                .build();
        integerServiceProductTypeMap.put(level, serviceProductType);
        compileServiceProductTypeToSetMap(session, serviceProductType);
    }

    private void compileTeachersPerSubjectMap(Map<String, Integer> teachersPerSubjectMap) {
        teachersPerSubjectMap.put(MUSIC, 3);
        teachersPerSubjectMap.put(GP, 2);
        teachersPerSubjectMap.put(COMPUTING, 3);
        teachersPerSubjectMap.put(LATIN, 2);
        teachersPerSubjectMap.put(PE, 3);
        teachersPerSubjectMap.put(BIOLOGY, 5);
        teachersPerSubjectMap.put(PHILOSOPHY, 2);
        teachersPerSubjectMap.put(HISTORY, 4);
        teachersPerSubjectMap.put(ECONOMICS, 2);
        teachersPerSubjectMap.put(PHYSICS, 5);
        teachersPerSubjectMap.put(ENGLISH, 6);
        teachersPerSubjectMap.put(RS, 3);
        teachersPerSubjectMap.put(ART, 2);
        teachersPerSubjectMap.put(LEARNING_DEVELOPMENT, 3);
        teachersPerSubjectMap.put(FRENCH, 4);
        teachersPerSubjectMap.put(MATHS, 10);
        teachersPerSubjectMap.put(GEOGRAPHY, 4);
        teachersPerSubjectMap.put(CLASSICAL_CIV, 2);
        teachersPerSubjectMap.put(CHEMISTRY, 5);
        teachersPerSubjectMap.put(GERMAN, 3);
        teachersPerSubjectMap.put(DESIGN_AND_T, 3);
    }

    private void compileServiceProductTypeToSetMap(Session session, ServiceProductType parentType) {
        Set<ServiceProductType> yearGroupProductTypeSet = this.serviceProductTypeSetHashMap.computeIfAbsent(parentType, k -> new HashSet<>());

        this.nameToSubjectMap.values()
                .forEach(subject -> {
                    ServiceProductType serviceProductType = new ServiceProductType.Builder(session)
                            .setServiceProductCategory(subject)
                            .setParentType(parentType)
                            .setName(parentType.getName() + ": " + subject.getName())
                            .build();
                    yearGroupProductTypeSet.add(serviceProductType);
                    if (subject.getName().equalsIgnoreCase(MATHS) && (parentType.getName().contains(YEAR_12.toString()) || parentType.getName().contains(YEAR_13.toString()))) {
                        ServiceProductType fMaths1 = new ServiceProductType.Builder(session)
                                .setServiceProductCategory(nameToSubjectMap.get(MATHS))
                                .setParentType(parentType)
                                .setName(parentType.getName() + " " + FURTHER_MATHS_1)
                                .build();

                        ServiceProductType fMaths2 = new ServiceProductType.Builder(session)
                                .setServiceProductCategory(nameToSubjectMap.get(MATHS))
                                .setParentType(parentType)
                                .setName(parentType.getName() + " " + FURTHER_MATHS_2)
                                .build();
                        yearGroupProductTypeSet.add(fMaths1);
                        yearGroupProductTypeSet.add(fMaths2);
                    }
                });

        ServiceProductType carouselServiceProductType = new ServiceProductType.Builder(session)
                .setParentType(parentType)
                .setName(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME + " " + parentType.getName())
                .setServiceProductCategory(carousel)
                .build();

        yearGroupProductTypeSet.add(carouselServiceProductType);

    }

    private void compileCourseMap(ServiceProductType yearGroupProductType) {
        Set<ServiceProductType> serviceProductTypes = serviceProductTypeSetHashMap.get(yearGroupProductType);
        Map<String, ServiceProductCycleSchema> subjectNameCourseMap = new HashMap<>();
        serviceProductTypes.forEach(subjectServiceProductType -> {
            if (subjectServiceProductType.getProductCategory().equals(carousel)) {
                createCarouselCourse(subjectServiceProductType);
            } else {
                Builder builder = new Builder(subjectServiceProductType);
                if (specificLessonAllocation(builder)) {
                    this.setLessonBandwidth(builder);
                    ServiceProductCycleSchema createdServiceProductCycleSchema = builder.build();
                    subjectNameCourseMap.put(
                            subjectServiceProductType.getName(),
                            createdServiceProductCycleSchema
                    );
                }
            }

        });

        yearSubjectCourseMap.put(getLevel(yearGroupProductType.getProductCategory()), subjectNameCourseMap);


        allCourses.addAll(subjectNameCourseMap.values());
    }

    private void createCarouselCourse(ServiceProductType carouselServiceProductType) {
        ServiceProductCategory yearGroupProductCategory = carouselServiceProductType.getParentType().getProductCategory();
        List<Integer> carouselLessonAllocation = this.getCarouselLessonAllocation(yearGroupProductCategory);
        if (!carouselLessonAllocation.isEmpty()) {
            ServiceProductCycleSchema carouselCourse = new CarouselCourseBuilder(carouselServiceProductType)
                    .setStudentTeacherRatio(this.getIndependentTutorGroupSize(yearGroupProductCategory))
                    .setLessonTokens(carouselLessonAllocation)
                    .getCourse();
            carouselMap.add(carouselCourse);
        }
    }

    public ServiceProductCategory getConceptualAsset(String subjectName) {
        return nameToSubjectMap.get(subjectName);
    }

    private boolean specificLessonAllocation(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();

        String fullName = serviceProductType.getName();
        String name = parseServiceProductTypeForAllocationName(fullName);
        int level = getLevel(serviceProductType.getParentType().getProductCategory());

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
    }

    /**
     * Hack to separate the name in the map without the year group specifier.
     * */
    @NotNull
    private static String parseServiceProductTypeForAllocationName(String fullName) {
        return fullName.substring((fullName.indexOf(":") + 2)).trim();
    }

    private void setLessonBandwidth(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();
        int level = getLevel(serviceProductType.getParentType().getProductCategory());

        String academicSubject = serviceProductType.getName();
        if (academicSubject.equals(MATHS) && (level >= 7 && level <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(DESIGN_AND_T) && (level == 7 || level == 8)) {
            builder.setLessonBandwidth(2);
        } else builder.setLessonBandwidth(1);
    }


    EnglishSchoolSystemYearGroups getYearGroup(ServiceProductCategory serviceProductCategory) {
        int yearGroupInt = getLevel(serviceProductCategory);
        return EnglishSchoolSystemYearGroups.values()[yearGroupInt];
    }

    private List<Integer> getYear9Allocation(String name) {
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

    private List<Integer> getGCSEAllocation(String name) {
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

    private List<Integer> getALevelAllocation(String name) {
        return switch (name) {
            case REGISTRATION -> ALevelLessonAllocations.get(ALevelSubjectCategories.REGISTRATION);
            case DESIGN_AND_T, ART -> ALevelLessonAllocations.get(ALevelSubjectCategories.DT_AND_ART);
            case FORM_PERIOD -> ALevelLessonAllocations.get(ALevelSubjectCategories.FORM_PERIOD);
            case GAMES -> ALevelLessonAllocations.get(ALevelSubjectCategories.GAMES);
            default -> ALevelLessonAllocations.get(ALevelSubjectCategories.STANDARD_OPTION);
        };
    }

    private void setAllocationType(Builder builder, int level, String name) {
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

    @Override
    public ServiceProductCycleSchema getCourse(ServiceProductCategory yearGroupProductCategory, String subjectName) {
        EnglishSchoolSystemYearGroups yearGroup = getYearGroup(yearGroupProductCategory);

        return yearSubjectCourseMap.get(yearGroup).get(subjectName);

    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        return switch (englishSchoolSystemYearGroups) {
            case YEAR_7, YEAR_8 -> obligatoryLowerSchoolCourses(englishSchoolSystemYearGroups);
            case YEAR_9, YEAR_10, YEAR_11 -> obligatoryGCSECourses(englishSchoolSystemYearGroups);
            case YEAR_12 -> obligatoryYear12Courses();
            case YEAR_13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + englishSchoolSystemYearGroups);
        };
    }

    @Override
    public int getTeachersPerSubject(ServiceProductCategory subject) {
        Optional<Integer> number = Optional.ofNullable(teachersPerSubjectMap.get(subject.getName()));
        return number.orElse(0);
    }

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(yearGroupProductCategory);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<ServiceProductCategory> neverOptional = Set.of(nameToSubjectMap.get(GAMES), nameToSubjectMap.get(REGISTRATION), nameToSubjectMap.get(LEARNING_DEVELOPMENT), nameToSubjectMap.get(FORM_PERIOD));
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getProductCategory()));
        return optionalCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(nameToSubjectMap.get(GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(nameToSubjectMap.get(REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>();
        List<String> subjectNames = List.of(ENGLISH, MATHS, PE, RS, BIOLOGY, CHEMISTRY, PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCours.add(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).get(subjectName)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(nameToSubjectMap.get(GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getProductCategory().equals(nameToSubjectMap.get(REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses() {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(EnglishSchoolSystemYearGroups.YEAR_13.ordinal()).get(FORM_PERIOD));
    }

    @Override
    public int getIndependentTutorGroupSize(ServiceProductCategory yearGroupProductCategory) {
        return CoreTypes.LOWER_SCHOOL_TUTOR_GROUP_SIZE;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceProductCategory serviceProductCategory) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceProductCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return englishSchoolSystemYearGroups == EnglishSchoolSystemYearGroups.YEAR_9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceProductCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        return switch (englishSchoolSystemYearGroups) {
            case YEAR_9 -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_10, YEAR_11 -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
            case YEAR_12, YEAR_13 -> ALevelLessonAllocations.get(ALevelSubjectCategories.FLEXIBLE_CAROUSEL);
            default -> List.of();
        };
    }

    // TODO find better heuristics to arrive within these constraints.
    @Override
    public int getBandwidthLimit(ServiceProductCategory subject) {
        if (subject == this.carousel) return 30;
        String subjectName = subject.getName();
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
        return new HashSet<>(nameToSubjectMap.values());
    }

    @Override
    public ServiceProductCategory getYearGroupProductCategory(int academicLevelValue) {
        return integerToAcademicYearMap.get(academicLevelValue);
    }

    public Set<ServiceProductCycleSchema> getAllCourses() {
        return Set.copyOf(allCourses);
    }

    @Override
    public ServiceProductType getSecondarySchoolTeaching() {
        return this.secondarySchoolTeaching;
    }

    public ServiceProductCycleSchema getCourse(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups, String subjectName) {
        return yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).get(subjectName);
    }

    public ServiceProductCategory getAcademicLevel(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        return integerToAcademicYearMap.get(englishSchoolSystemYearGroups.ordinal());
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }
}
