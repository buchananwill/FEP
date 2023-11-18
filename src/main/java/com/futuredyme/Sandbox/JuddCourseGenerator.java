package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Sandbox.CoreTypes.AcademicTypes;
import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.InitializeTypes.*;


@Component
public class JuddCourseGenerator implements CourseCache {

    private final SessionFactory sessionFactory;
    private final Map<Integer, ServiceCategory> integerToAcademicYearMap = new HashMap<Integer, ServiceCategory>();
    private final Map<Integer, ServiceProductType> integerServiceProductTypeMap = new HashMap<>();
    private final HashMap<String, ServiceCategory> nameToSubjectMap = new HashMap<>();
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
    private ServiceProductType secondaryTeachingServiceProductType;
    private ServiceProductType carousel;
    //    private ServiceProductType carouselProductType;
    private ServiceCategoryType academicYear;
    private ServiceCategoryType academicSubject;
    private ServiceRoleType teachingServiceRoleType;

    public JuddCourseGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    public void run() {

        sessionFactory.inTransaction(session -> {

            // Category Types
            this.academicYear = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.ACADEMIC_YEAR_NAME, ServiceCategoryType.class);
            this.academicSubject = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.ACADEMIC_SUBJECT_TYPE_NAME, ServiceCategoryType.class);

            // Product Types
            this.carousel = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE, ServiceProductType.class);

            this.teachingServiceRoleType = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.TEACHING, ServiceRoleType.class);
            this.secondaryTeachingServiceProductType = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.SECONDARY_SCHOOL_TEACHING, ServiceProductType.class);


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
        year7And8CommonLessonAllocations.put(AcademicTypes.ART, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.COMPUTING, List.of(1));
        year7And8CommonLessonAllocations.put(AcademicTypes.DESIGN_AND_T, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.ENGLISH, List.of(1, 1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.FRENCH, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.GAMES, List.of(2, 2));
        year7And8CommonLessonAllocations.put(AcademicTypes.GEOGRAPHY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.GERMAN, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.HISTORY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.LATIN, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.MUSIC, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicTypes.RS, List.of(1, 1, 1));
    }

    private void inputYear7Allocations() {
        year7LessonAllocations.put(AcademicTypes.BIOLOGY, List.of(1, 1));
        year7LessonAllocations.put(AcademicTypes.CHEMISTRY, List.of(1, 1));
        year7LessonAllocations.put(AcademicTypes.LEARNING_DEVELOPMENT, List.of(1));
        year7LessonAllocations.put(AcademicTypes.PE, List.of(1, 1, 1, 1));
        year7LessonAllocations.put(AcademicTypes.PHYSICS, List.of(1, 1));
    }

    private void inputYear8Allocations() {
        year8LessonAllocations.put(AcademicTypes.BIOLOGY, List.of(1, 1, 1));
        year8LessonAllocations.put(AcademicTypes.CHEMISTRY, List.of(1, 1, 1));
        year8LessonAllocations.put(AcademicTypes.PE, List.of(1, 1));
        year8LessonAllocations.put(AcademicTypes.PHYSICS, List.of(1, 1, 1));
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
        year7LessonAllocations.put(AcademicTypes.REGISTRATION, List.of(1, 1));
        year8LessonAllocations.put(AcademicTypes.REGISTRATION, List.of(1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        GCSELessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
        ALevelLessonAllocations.put(ALevelSubjectCategories.REGISTRATION, List.of(1, 1));
    }

    private void compileSubjectAsCategoryMap(Session session) {
        session.createSelectionQuery("from ServiceCategory spc " +
                        "where spc.serviceCategoryType = :subject", ServiceCategory.class)
                .setParameter("subject", this.academicSubject)
                .getResultList()
                .forEach(subject -> {
                    nameToSubjectMap.put(subject.getName(), subject);
                });
    }

    private void compileLevelMap(Session session) {
        session.createSelectionQuery("from ServiceCategory spc " +
                        "where spc.serviceCategoryType = :academicYear", ServiceCategory.class)
                .setParameter("academicYear", this.academicYear)
                .getResultList()
                .forEach(serviceProductCategory -> {
                    createYearGroupProductTypes(session, serviceProductCategory);
                    createYearGroupServiceRoleType(session, serviceProductCategory);
                });

    }

    private void createYearGroupServiceRoleType(Session session, ServiceCategory serviceCategory) {
        ServiceProductType serviceProductType = integerServiceProductTypeMap.get(getLevel(serviceCategory));
        ServiceRoleType serviceRoleType = new ServiceRoleType.Builder(serviceProductType)
                .build();
        session.persist(serviceRoleType);
    }

    private void createYearGroupProductTypes(Session session, ServiceCategory serviceCategory) {
        String name = serviceCategory.getName();
        int colonPosition = name.indexOf(":");
        Integer level = getLevel(serviceCategory);
        integerToAcademicYearMap.put(level, serviceCategory);
        ServiceProductType serviceProductType = new ServiceProductType.Builder(session)
                .setServiceProductCategory(serviceCategory)
                .setName(AcademicTypes.TEACHING + " Year " + level)
                .setParentType(secondaryTeachingServiceProductType)
                .build();
        integerServiceProductTypeMap.put(level, serviceProductType);
        compileServiceProductTypeToSetMap(session, serviceProductType);
    }

    private void compileTeachersPerSubjectMap(Map<String, Integer> teachersPerSubjectMap) {
        teachersPerSubjectMap.put(AcademicTypes.MUSIC, 3);
        teachersPerSubjectMap.put(AcademicTypes.GP, 2);
        teachersPerSubjectMap.put(AcademicTypes.COMPUTING, 3);
        teachersPerSubjectMap.put(AcademicTypes.LATIN, 2);
        teachersPerSubjectMap.put(AcademicTypes.PE, 3);
        teachersPerSubjectMap.put(AcademicTypes.BIOLOGY, 5);
        teachersPerSubjectMap.put(AcademicTypes.PHILOSOPHY, 2);
        teachersPerSubjectMap.put(AcademicTypes.HISTORY, 4);
        teachersPerSubjectMap.put(AcademicTypes.ECONOMICS, 2);
        teachersPerSubjectMap.put(AcademicTypes.PHYSICS, 5);
        teachersPerSubjectMap.put(AcademicTypes.ENGLISH, 6);
        teachersPerSubjectMap.put(AcademicTypes.RS, 3);
        teachersPerSubjectMap.put(AcademicTypes.ART, 2);
        teachersPerSubjectMap.put(AcademicTypes.LEARNING_DEVELOPMENT, 3);
        teachersPerSubjectMap.put(AcademicTypes.FRENCH, 4);
        teachersPerSubjectMap.put(AcademicTypes.MATHS, 10);
        teachersPerSubjectMap.put(AcademicTypes.GEOGRAPHY, 4);
        teachersPerSubjectMap.put(AcademicTypes.CLASSICAL_CIV, 2);
        teachersPerSubjectMap.put(AcademicTypes.CHEMISTRY, 5);
        teachersPerSubjectMap.put(AcademicTypes.GERMAN, 3);
        teachersPerSubjectMap.put(AcademicTypes.DESIGN_AND_T, 3);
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
                    if (subject.getName().equalsIgnoreCase(AcademicTypes.MATHS) && (parentType.getName().contains(AcademicTypes.YEAR_12.toString()) || parentType.getName().contains(AcademicTypes.YEAR_13.toString()))) {
                        ServiceProductType fMaths1 = new ServiceProductType.Builder(session)
                                .setServiceProductCategory(nameToSubjectMap.get(AcademicTypes.MATHS))
                                .setParentType(parentType)
                                .setName(parentType.getName() + ": " + AcademicTypes.FURTHER_MATHS_1)
                                .build();

                        ServiceProductType fMaths2 = new ServiceProductType.Builder(session)
                                .setServiceProductCategory(nameToSubjectMap.get(AcademicTypes.MATHS))
                                .setParentType(parentType)
                                .setName(parentType.getName() + ": " + AcademicTypes.FURTHER_MATHS_2)
                                .build();
                        yearGroupProductTypeSet.add(fMaths1);
                        yearGroupProductTypeSet.add(fMaths2);
                    }
                });

        ServiceProductType carouselServiceProductType = new ServiceProductType.Builder(session)
                .setParentType(parentType)
                .setName(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE)
                .build();

        yearGroupProductTypeSet.add(carouselServiceProductType);

    }

    private void compileCourseMap(ServiceProductType yearGroupProductType) {
        Set<ServiceProductType> serviceProductTypes = serviceProductTypeSetHashMap.get(yearGroupProductType);
        Map<String, ServiceProductCycleSchema> subjectNameCourseMap = new HashMap<>();
        serviceProductTypes.forEach(subjectServiceProductType -> {
            if (subjectServiceProductType.getServiceCategory().equals(carousel)) {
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

        yearSubjectCourseMap.put(getLevel(yearGroupProductType.getServiceCategory()), subjectNameCourseMap);


        allCourses.addAll(subjectNameCourseMap.values());
    }

    private void createCarouselCourse(ServiceProductType carouselServiceProductType) {
        ServiceCategory yearGroupProductCategory = carouselServiceProductType.getParentType().getServiceCategory();
        List<Integer> carouselLessonAllocation = this.getCarouselLessonAllocation(yearGroupProductCategory);
        if (!carouselLessonAllocation.isEmpty()) {
            ServiceProductCycleSchema carouselCourse = new CarouselCourseBuilder(carouselServiceProductType)
                    .setStudentTeacherRatio(this.getIndependentTutorGroupSize(yearGroupProductCategory))
                    .setLessonTokens(carouselLessonAllocation)
                    .getCourse();
            carouselMap.add(carouselCourse);
        }
    }

    public ServiceCategory getConceptualAsset(String subjectName) {
        return nameToSubjectMap.get(subjectName);
    }

    private boolean specificLessonAllocation(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();

        String fullName = serviceProductType.getName();
        String name = parseServiceProductTypeForAllocationName(fullName);
        int level = getLevel(serviceProductType.getParentType().getServiceCategory());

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
     */
    @NotNull
    private static String parseServiceProductTypeForAllocationName(String fullName) {
        return fullName.substring((fullName.indexOf(":") + 2)).trim();
    }

    private void setLessonBandwidth(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();
        int level = getLevel(serviceProductType.getParentType().getServiceCategory());

        String academicSubject = serviceProductType.getName();
        if (academicSubject.equals(AcademicTypes.MATHS) && (level >= 7 && level <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(AcademicTypes.DESIGN_AND_T) && (level == 7 || level == 8)) {
            builder.setLessonBandwidth(2);
        } else builder.setLessonBandwidth(1);
    }


    EnglishSchoolSystemYearGroups getYearGroup(ServiceCategory serviceCategory) {
        int yearGroupInt = getLevel(serviceCategory);
        return EnglishSchoolSystemYearGroups.values()[yearGroupInt];
    }

    private List<Integer> getYear9Allocation(String name) {
        return switch (name) {
            case AcademicTypes.REGISTRATION -> year9LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicTypes.ENGLISH -> year9LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicTypes.MATHS -> year9LessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicTypes.GAMES -> year9LessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicTypes.PE -> year9LessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicTypes.RS -> year9LessonAllocations.get(GcseSubjectCategories.RS);
            case AcademicTypes.PHYSICS, AcademicTypes.CHEMISTRY, AcademicTypes.BIOLOGY ->
                    year9LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicTypes.FURTHER_MATHS_1, AcademicTypes.FURTHER_MATHS_2, AcademicTypes.LEARNING_DEVELOPMENT, AcademicTypes.PHILOSOPHY, AcademicTypes.ECONOMICS, AcademicTypes.FORM_PERIOD, AcademicTypes.GP, AcademicTypes.CLASSICAL_CIV ->
                    null;
            default -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getGCSEAllocation(String name) {
        return switch (name) {
            case AcademicTypes.REGISTRATION -> GCSELessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicTypes.ENGLISH -> GCSELessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicTypes.MATHS -> GCSELessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicTypes.GAMES -> GCSELessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicTypes.PE -> GCSELessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicTypes.RS -> GCSELessonAllocations.get(GcseSubjectCategories.RS);
            case AcademicTypes.PHYSICS, AcademicTypes.CHEMISTRY, AcademicTypes.BIOLOGY ->
                    GCSELessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicTypes.FURTHER_MATHS_1, AcademicTypes.FURTHER_MATHS_2, AcademicTypes.LEARNING_DEVELOPMENT, AcademicTypes.PHILOSOPHY, AcademicTypes.ECONOMICS, AcademicTypes.FORM_PERIOD, AcademicTypes.GP, AcademicTypes.CLASSICAL_CIV ->
                    null;
            default -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getALevelAllocation(String name) {
        return switch (name) {
            case AcademicTypes.REGISTRATION -> ALevelLessonAllocations.get(ALevelSubjectCategories.REGISTRATION);
            case AcademicTypes.DESIGN_AND_T, AcademicTypes.ART ->
                    ALevelLessonAllocations.get(ALevelSubjectCategories.DT_AND_ART);
            case AcademicTypes.FORM_PERIOD -> ALevelLessonAllocations.get(ALevelSubjectCategories.FORM_PERIOD);
            case AcademicTypes.GAMES -> ALevelLessonAllocations.get(ALevelSubjectCategories.GAMES);
            default -> ALevelLessonAllocations.get(ALevelSubjectCategories.STANDARD_OPTION);
        };
    }

    private void setAllocationType(Builder builder, int level, String name) {
        switch (name) {
            case AcademicTypes.MATHS -> {
                switch (level) {
                    case 12, 13 -> builder.setAllocationType(AllocationType.INDEPENDENT);
                    default -> builder.setAllocationType(AllocationType.YEAR_GROUP);
                }
            }
            case AcademicTypes.GAMES, AcademicTypes.REGISTRATION ->
                    builder.setAllocationType(AllocationType.YEAR_GROUP);
            case AcademicTypes.DESIGN_AND_T -> {
                switch (level) {
                    case 7, 8 -> builder.setAllocationType(AllocationType.INTERSECTING_COURSES);
                    default -> builder.setAllocationType(AllocationType.INDEPENDENT);
                }
            }
            default -> builder.setAllocationType(AllocationType.INDEPENDENT);
        }
    }

    @Override
    public ServiceProductCycleSchema getCourse(ServiceCategory yearGroupProductCategory, String subjectName) {
        EnglishSchoolSystemYearGroups yearGroup = getYearGroup(yearGroupProductCategory);

        return yearSubjectCourseMap.get(yearGroup).get(subjectName);

    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceCategory yearGroupProductCategory) {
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
    public int getTeachersPerSubject(ServiceCategory subject) {
        Optional<Integer> number = Optional.ofNullable(teachersPerSubjectMap.get(subject.getName()));
        return number.orElse(0);
    }

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(ServiceCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(yearGroupProductCategory);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<ServiceCategory> neverOptional = Set.of(nameToSubjectMap.get(AcademicTypes.GAMES), nameToSubjectMap.get(AcademicTypes.REGISTRATION), nameToSubjectMap.get(AcademicTypes.LEARNING_DEVELOPMENT), nameToSubjectMap.get(AcademicTypes.FORM_PERIOD));
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getServiceCategory()));
        return optionalCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicTypes.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicTypes.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>();
        List<String> subjectNames = List.of(AcademicTypes.ENGLISH, AcademicTypes.MATHS, AcademicTypes.PE, AcademicTypes.RS, AcademicTypes.BIOLOGY, AcademicTypes.CHEMISTRY, AcademicTypes.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCours.add(yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).get(subjectName)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicTypes.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicTypes.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses() {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(EnglishSchoolSystemYearGroups.YEAR_13.ordinal()).get(AcademicTypes.FORM_PERIOD));
    }

    @Override
    public int getIndependentTutorGroupSize(ServiceCategory yearGroupProductCategory) {
        return InitializeTypes.LOWER_SCHOOL_TUTOR_GROUP_SIZE;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(ServiceCategory serviceCategory) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(ServiceCategory yearGroupProductCategory) {
        EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups = getYearGroup(yearGroupProductCategory);

        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return englishSchoolSystemYearGroups == EnglishSchoolSystemYearGroups.YEAR_9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(ServiceCategory yearGroupProductCategory) {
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
    public int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema) {
        String subjectName = serviceProductCycleSchema.getSubjectProductCategory().getName();
        switch (subjectName) {
            case AcademicTypes.LATIN, AcademicTypes.CLASSICAL_CIV, AcademicTypes.MUSIC -> {
                return 2;
            }
            case AcademicTypes.ART, AcademicTypes.COMPUTING, AcademicTypes.DESIGN_AND_T, AcademicTypes.ECONOMICS, AcademicTypes.GP, AcademicTypes.PHILOSOPHY, AcademicTypes.RS, AcademicTypes.FRENCH, AcademicTypes.GERMAN -> {
                return 3;
            }
            case AcademicTypes.GEOGRAPHY, AcademicTypes.HISTORY -> {
                return 4;
            }
            case AcademicTypes.BIOLOGY, AcademicTypes.CHEMISTRY, AcademicTypes.PHYSICS, AcademicTypes.ENGLISH -> {
                return 5;
            }
            case AcademicTypes.MATHS -> {
                return 10;
            }
            case AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE -> {
                return 30;
            }
            default -> {
                return 8;
            }
        }
    }

    @Override
    public Set<ServiceCategory> getAllSubjects() {
        return new HashSet<>(nameToSubjectMap.values());
    }

    @Override
    public ServiceCategory getYearGroupServiceCategory(int academicLevelValue) {
        return integerToAcademicYearMap.get(academicLevelValue);
    }

    public Set<ServiceProductCycleSchema> getAllCourses() {
        return Set.copyOf(allCourses);
    }

    public ServiceProductCycleSchema getCourse(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups, String subjectName) {
        return yearSubjectCourseMap.get(englishSchoolSystemYearGroups.ordinal()).get(subjectName);
    }

    public ServiceCategory getAcademicLevel(EnglishSchoolSystemYearGroups englishSchoolSystemYearGroups) {
        return integerToAcademicYearMap.get(englishSchoolSystemYearGroups.ordinal());
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }
}
