package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRoleType;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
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
    private final Map<Integer, KnowledgeLevel> integerToAcademicYearMap = new HashMap<>();
    private final Map<Integer, ServiceProductType> integerServiceProductTypeMap = new HashMap<>();
    private final HashMap<String, KnowledgeDomain> nameToSubjectMap = new HashMap<>();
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

    private ServiceCategory secondaryEducationService;
    private KnowledgeDomain secondaryEducationDomain;
    private InteractionBasedValidation attendanceValidationType;

    public JuddCourseGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    public void run() {

        sessionFactory.inTransaction(session -> {

            // Category Types
            this.secondaryEducationService = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.SECONDARY_EDUCATION, ServiceCategory.class);
            this.secondaryEducationDomain = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicTypes.SECONDARY_EDUCATION, KnowledgeDomain.class);
            this.attendanceValidationType = AcademicDataService.getUniquelyNamedEntityByName(session, ATTENDANCE, InteractionBasedValidation.class);

            compileAllocationMaps();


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

    private void compileAllocationMaps() {
        inputYear7and8CommonAllocations();
        inputYear7Allocations();
        inputYear8Allocations();
        inputYear9Allocations();
        inputGCSEAllocations();
        inputALevelAllocations();
        inputRegistrationAllocation();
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
        session.createSelectionQuery("from KnowledgeDomain kd " +
                        "where kd.serviceCategory = :secondaryEducation", KnowledgeDomain.class)
                .setParameter("secondaryEducation", this.secondaryEducationService)
                .getResultList()
                .forEach(subject -> {
                    nameToSubjectMap.put(subject.getName(), subject);
                });
    }

    private void compileLevelMap(Session session) {
        session.createSelectionQuery("from KnowledgeLevel kl " +
                        "where kl.serviceCategory = :secondaryEducation", KnowledgeLevel.class)
                .setParameter("secondaryEducation", this.secondaryEducationService)
                .getResultList()
                .forEach(knowledgeLevel -> {
                    createYearGroupParentProductTypes(session, knowledgeLevel);
                    createYearGroupServiceRoleType(session, knowledgeLevel);
                });

    }

    private void createYearGroupServiceRoleType(Session session, KnowledgeLevel knowledgeLevel) {
        ServiceProductType serviceProductType = integerServiceProductTypeMap.get(knowledgeLevel.getLevelOrdinal());
        ServiceRoleType serviceRoleType = new ServiceRoleType.Builder(serviceProductType)
                .build();
        session.persist(serviceRoleType);
    }

    private void createYearGroupParentProductTypes(Session session, KnowledgeLevel knowledgeLevel) {
        Integer level = knowledgeLevel.getLevelOrdinal();
        integerToAcademicYearMap.put(level, knowledgeLevel);
        ServiceProductType serviceProductType = new ServiceProductType.Builder(session)
                .setKnowledgeDomain(secondaryEducationDomain)
                .setName(AcademicTypes.TEACHING + " Year " + level)
                .setKnowledgeLevel(knowledgeLevel)
                .setServiceCategory(secondaryEducationService)
                .setDeliveryValidationType(attendanceValidationType)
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
                            .setKnowledgeDomain(subject)
                            .setParentType(parentType)
                            .setName(parentType.getName() + ": " + subject.getName())
                            .build();
                    yearGroupProductTypeSet.add(serviceProductType);
                    if (subject.getName().equalsIgnoreCase(AcademicTypes.MATHS) && (parentType.getName().contains(AcademicTypes.YEAR_12.toString()) || parentType.getName().contains(AcademicTypes.YEAR_13.toString()))) {
                        ServiceProductType fMaths1 = new ServiceProductType.Builder(session)
                                .setKnowledgeDomain(nameToSubjectMap.get(AcademicTypes.MATHS))
                                .setParentType(serviceProductType)
                                .setName(parentType.getName() + ": " + AcademicTypes.FURTHER_MATHS_1)
                                .build();

                        ServiceProductType fMaths2 = new ServiceProductType.Builder(session)
                                .setKnowledgeDomain(nameToSubjectMap.get(AcademicTypes.MATHS))
                                .setParentType(serviceProductType)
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
            if (subjectServiceProductType.getName().equals(AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE)) {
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

        yearSubjectCourseMap.put(yearGroupProductType.getKnowledgeLevel().getLevelOrdinal(), subjectNameCourseMap);


        allCourses.addAll(subjectNameCourseMap.values());
    }

    private void createCarouselCourse(ServiceProductType carouselServiceProductType) {
        KnowledgeLevel yearGroupProductCategory = carouselServiceProductType.getKnowledgeLevel();
        List<Integer> carouselLessonAllocation = this.getCarouselLessonAllocation(yearGroupProductCategory);
        if (!carouselLessonAllocation.isEmpty()) {
            ServiceProductCycleSchema carouselCourse = new CarouselCourseBuilder(carouselServiceProductType)
                    .setStudentTeacherRatio(this.getIndependentTutorGroupSize(yearGroupProductCategory))
                    .setLessonTokens(carouselLessonAllocation)
                    .getCourse();
            carouselMap.add(carouselCourse);
        }
    }

    public KnowledgeDomain getConceptualAsset(String subjectName) {
        return nameToSubjectMap.get(subjectName);
    }

    private boolean specificLessonAllocation(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();

        String fullName = serviceProductType.getName();
        String name = parseServiceProductTypeForAllocationName(fullName);
        int level = serviceProductType.getKnowledgeLevel().getLevelOrdinal();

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
        int level = serviceProductType.getKnowledgeLevel().getLevelOrdinal();

        String academicSubject = serviceProductType.getName();
        if (academicSubject.equals(AcademicTypes.MATHS) && (level >= 7 && level <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(AcademicTypes.DESIGN_AND_T) && (level == 7 || level == 8)) {
            builder.setLessonBandwidth(2);
        } else builder.setLessonBandwidth(1);
    }


    EnglishSchoolSystemYearGroups getYearGroup(KnowledgeDomain knowledgeDomain) {
        int yearGroupInt = getLevel(knowledgeDomain);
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
    public ServiceProductCycleSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();

        return yearSubjectCourseMap.get(levelOrdinal).get(subjectName);

    }

    @Override
    public Set<ServiceProductCycleSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();

        return switch (levelOrdinal) {
            case 7, 8 -> obligatoryLowerSchoolCourses(levelOrdinal);
            case 9, 10, 11 -> obligatoryGCSECourses(levelOrdinal);
            case 12 -> obligatoryYear12Courses();
            case 13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + levelOrdinal);
        };
    }

    @Override
    public int getTeachersPerSubject(KnowledgeDomain subject) {
        Optional<Integer> number = Optional.ofNullable(teachersPerSubjectMap.get(subject.getName()));
        return number.orElse(0);
    }

    @Override
    public Set<ServiceProductCycleSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();

        HashSet<ServiceProductCycleSchema> optionalCours = new HashSet<>(yearSubjectCourseMap.get(levelOrdinal).values());
        Set<ServiceProductCycleSchema> obligatoryCours = getObligatoryCourses(knowledgeLevel);
        if (obligatoryCours != null) optionalCours.removeAll(obligatoryCours);
        Set<KnowledgeDomain> neverOptional = Set.of(nameToSubjectMap.get(AcademicTypes.GAMES), nameToSubjectMap.get(AcademicTypes.REGISTRATION), nameToSubjectMap.get(AcademicTypes.LEARNING_DEVELOPMENT), nameToSubjectMap.get(AcademicTypes.FORM_PERIOD));
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getKnowledgeDomain()));
        return optionalCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(Integer levelOrdinal) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(levelOrdinal).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicTypes.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicTypes.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(Integer levelOrdinal) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>();
        List<String> subjectNames = List.of(AcademicTypes.ENGLISH, AcademicTypes.MATHS, AcademicTypes.PE, AcademicTypes.RS, AcademicTypes.BIOLOGY, AcademicTypes.CHEMISTRY, AcademicTypes.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCours.add(yearSubjectCourseMap.get(levelOrdinal).get(subjectName)));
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
    public int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory) {
        return InitializeTypes.LOWER_SCHOOL_TUTOR_GROUP_SIZE;
    }

    @Override
    public List<Integer> getPermittedIntersectionFactors(KnowledgeLevel knowledgeDomain) {
        return List.of(2, 3);
    }

    @Override
    public int getElectivesPerStudent(KnowledgeLevel yearGroupProductCategory) {


        int ELECTIVES_YEAR_9 = 5;
        int ELECTIVES_YEAR_10_OR_11 = 4;

        return yearGroupProductCategory.getLevelOrdinal() == 9 ? ELECTIVES_YEAR_9 : ELECTIVES_YEAR_10_OR_11;
    }

    @Override
    public List<Integer> getCarouselLessonAllocation(KnowledgeLevel yearGroupProductCategory) {


        return switch (yearGroupProductCategory.getLevelOrdinal()) {
            case 9 -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
            case 10, 11 -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
            case 12, 13 -> ALevelLessonAllocations.get(ALevelSubjectCategories.FLEXIBLE_CAROUSEL);
            default -> List.of();
        };
    }

    // TODO find better heuristics to arrive within these constraints.
    @Override
    public int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema) {
        String subjectName = serviceProductCycleSchema.getKnowledgeDomain().getName();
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
    public Set<KnowledgeDomain> getAllSubjects() {
        return new HashSet<>(nameToSubjectMap.values());
    }

    @Override
    public KnowledgeLevel getKnowledgeLevel(int academicLevelValue) {
        return integerToAcademicYearMap.get(academicLevelValue);
    }

    public Set<ServiceProductCycleSchema> getAllCourses() {
        return Set.copyOf(allCourses);
    }

    public ServiceProductCycleSchema getCourse(EnglishSchoolSystemYearGroups levelOrdinal, String subjectName) {
        return yearSubjectCourseMap.get(levelOrdinal.ordinal()).get(subjectName);
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }
}
