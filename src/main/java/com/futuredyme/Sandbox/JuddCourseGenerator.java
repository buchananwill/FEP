package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.Generic.Services.*;
import com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.Builder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.ServiceConstants;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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
    private InteractionBasedValidation attendanceValidationType;

    public JuddCourseGenerator(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;


    }

    public void run() {

        sessionFactory.inTransaction(session -> {

            // Category Types
            this.secondaryEducationService = AcademicDataService.getUniquelyNamedEntityByName(session, AcademicConstants.SECONDARY, ServiceCategory.class);

            this.attendanceValidationType = AcademicDataService.getUniquelyNamedEntityByName(session, ServiceConstants.ATTENDANCE, InteractionBasedValidation.class);

            compileAllocationMaps();
            compileLevelMap(session);
            compileSubjectAsCategoryMap(session);

            compileTeachersPerSubjectMap(this.teachersPerSubjectMap);
            integerServiceProductTypeMap.values().forEach(this::compileServiceProductTypeToSetMap);


            for (ServiceProductType serviceProductType : serviceProductTypeSetHashMap.keySet()) {
                compileCourseMap(serviceProductType);
            }

            Set<ServiceProductType> serviceProductTypeSet = serviceProductTypeSetHashMap.entrySet().stream().map((entry) -> {
                        HashSet<ServiceProductType> serviceProductTypes = new HashSet<>(entry.getValue());
                        serviceProductTypes.add(entry.getKey());
                        return serviceProductTypes;
                    })
                    .flatMap(Set::stream)
                    .collect(Collectors.toSet());

            for (ServiceProductType serviceProductType : serviceProductTypeSet) {
                try {
                    session.persist(serviceProductType);
                } catch (Exception e) {
                    System.out.println(serviceProductType);
                    System.out.println("cause error: " + e.getMessage());
                }
            }

            for (ServiceProductCycleSchema course : this.allCourses) {
                try {
                session.persist(course);
                } catch (Exception e) {
                    System.out.println(course);
                    System.out.println("Caused error: " + e.getMessage());
                }

            }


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
        year7And8CommonLessonAllocations.put(AcademicConstants.ART, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.COMPUTING, List.of(1));
        year7And8CommonLessonAllocations.put(AcademicConstants.DESIGN_AND_T, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.ENGLISH, List.of(1, 1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.FRENCH, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.GAMES, List.of(2, 2));
        year7And8CommonLessonAllocations.put(AcademicConstants.GEOGRAPHY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.GERMAN, List.of(1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.HISTORY, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.LATIN, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.MUSIC, List.of(1, 1, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.RS, List.of(1, 1, 1));
    }

    private void inputYear7Allocations() {
        year7LessonAllocations.put(AcademicConstants.BIOLOGY, List.of(1, 1));
        year7LessonAllocations.put(AcademicConstants.CHEMISTRY, List.of(1, 1));
        year7LessonAllocations.put(AcademicConstants.LEARNING_DEVELOPMENT, List.of(1));
        year7LessonAllocations.put(AcademicConstants.PE, List.of(1, 1, 1, 1));
        year7LessonAllocations.put(AcademicConstants.PHYSICS, List.of(1, 1));
    }

    private void inputYear8Allocations() {
        year8LessonAllocations.put(AcademicConstants.BIOLOGY, List.of(1, 1, 1));
        year8LessonAllocations.put(AcademicConstants.CHEMISTRY, List.of(1, 1, 1));
        year8LessonAllocations.put(AcademicConstants.PE, List.of(1, 1));
        year8LessonAllocations.put(AcademicConstants.PHYSICS, List.of(1, 1, 1));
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
        year7LessonAllocations.put(AcademicConstants.REGISTRATION, List.of(1, 1));
        year8LessonAllocations.put(AcademicConstants.REGISTRATION, List.of(1, 1));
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
                    integerToAcademicYearMap.put(knowledgeLevel.getLevelOrdinal(), knowledgeLevel);
                });
        integerToAcademicYearMap.values().stream()
                .map(KnowledgeLevel::getServiceProductTypes)
                .flatMap(Set::stream)
                .filter(type -> type.getKnowledgeDomain().getName().equals(AcademicConstants.GENERAL))
                .distinct()
                .forEach(spt -> integerServiceProductTypeMap.put(spt.getKnowledgeLevel().getLevelOrdinal(), spt));

    }

    private void compileTeachersPerSubjectMap(Map<String, Integer> teachersPerSubjectMap) {
        teachersPerSubjectMap.put(AcademicConstants.MUSIC, 3);
        teachersPerSubjectMap.put(AcademicConstants.GP, 2);
        teachersPerSubjectMap.put(AcademicConstants.COMPUTING, 3);
        teachersPerSubjectMap.put(AcademicConstants.LATIN, 2);
        teachersPerSubjectMap.put(AcademicConstants.PE, 3);
        teachersPerSubjectMap.put(AcademicConstants.BIOLOGY, 5);
        teachersPerSubjectMap.put(AcademicConstants.PHILOSOPHY, 2);
        teachersPerSubjectMap.put(AcademicConstants.HISTORY, 4);
        teachersPerSubjectMap.put(AcademicConstants.ECONOMICS, 2);
        teachersPerSubjectMap.put(AcademicConstants.PHYSICS, 5);
        teachersPerSubjectMap.put(AcademicConstants.ENGLISH, 6);
        teachersPerSubjectMap.put(AcademicConstants.RS, 3);
        teachersPerSubjectMap.put(AcademicConstants.ART, 2);
        teachersPerSubjectMap.put(AcademicConstants.LEARNING_DEVELOPMENT, 3);
        teachersPerSubjectMap.put(AcademicConstants.FRENCH, 4);
        teachersPerSubjectMap.put(AcademicConstants.MATHS, 10);
        teachersPerSubjectMap.put(AcademicConstants.GEOGRAPHY, 4);
        teachersPerSubjectMap.put(AcademicConstants.CLASSICAL_CIV, 2);
        teachersPerSubjectMap.put(AcademicConstants.CHEMISTRY, 5);
        teachersPerSubjectMap.put(AcademicConstants.GERMAN, 3);
        teachersPerSubjectMap.put(AcademicConstants.DESIGN_AND_T, 3);
    }

    private void compileServiceProductTypeToSetMap(ServiceProductType parentType) {
        Set<ServiceProductType> yearGroupProductTypeSet = this.serviceProductTypeSetHashMap.computeIfAbsent(parentType, k -> new HashSet<>());

        for (KnowledgeDomain subject : this.nameToSubjectMap.values()) {
            if (subject.getName().equals(AcademicConstants.GENERAL)) continue;
            ServiceProductType serviceProductType = new ServiceProductType.Builder()
                    .setKnowledgeDomain(subject)
                    .setParentType(parentType)
                    .setName(parentType.getName() + ": " + subject.getName())
                    .build();
            yearGroupProductTypeSet.add(serviceProductType);
            if (subject.getName().equalsIgnoreCase(AcademicConstants.MATHS) && (parentType.getName().contains(AcademicConstants.YEAR_12.toString()) || parentType.getName().contains(AcademicConstants.YEAR_13.toString()))) {
                ServiceProductType fMaths1 = new ServiceProductType.Builder()
                        .setKnowledgeDomain(nameToSubjectMap.get(AcademicConstants.MATHS))
                        .setParentType(serviceProductType)
                        .setName(parentType.getName() + ": " + AcademicConstants.FURTHER_MATHS_1)
                        .build();

                ServiceProductType fMaths2 = new ServiceProductType.Builder()
                        .setKnowledgeDomain(nameToSubjectMap.get(AcademicConstants.MATHS))
                        .setParentType(serviceProductType)
                        .setName(parentType.getName() + ": " + AcademicConstants.FURTHER_MATHS_2)
                        .build();
                yearGroupProductTypeSet.add(fMaths1);
                yearGroupProductTypeSet.add(fMaths2);
            }
        }

        ServiceProductType carouselServiceProductType = new ServiceProductType.Builder()
                .setParentType(parentType)
                .setName(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)
                .build();

        yearGroupProductTypeSet.add(carouselServiceProductType);

    }

    private void compileCourseMap(ServiceProductType yearGroupProductType) {
        Set<ServiceProductType> serviceProductTypes = serviceProductTypeSetHashMap.get(yearGroupProductType);
        Map<String, ServiceProductCycleSchema> subjectNameCourseMap = new HashMap<>();
        for (ServiceProductType subjectServiceProductType : serviceProductTypes) {
            if (subjectServiceProductType.getKnowledgeDomain().getName().equals(AcademicConstants.GENERAL)) continue;

            if (subjectServiceProductType.getName().equals(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)) {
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

        }

        yearSubjectCourseMap.put(yearGroupProductType.getKnowledgeLevel().getLevelOrdinal(), subjectNameCourseMap);

        Collection<ServiceProductCycleSchema> values = subjectNameCourseMap.values();
        List<ServiceProductCycleSchema> objects = new ArrayList<>();
        for (ServiceProductCycleSchema value : values) {
            if (value == null)
                System.out.println("It's a null!");
            else objects.add(value);

        }

        allCourses.addAll(objects);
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

    public KnowledgeDomain getKnowledgeDomain(String subjectName) {
        return nameToSubjectMap.get(subjectName);
    }

    private boolean specificLessonAllocation(Builder builder) {
        ServiceProductType serviceProductType = builder.getServiceProductType();


        String name = serviceProductType.getKnowledgeDomain().getName();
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
        if (academicSubject.equals(AcademicConstants.MATHS) && (level >= 7 && level <= 11)) {
            builder.setLessonBandwidth(6);
        } else if (academicSubject.equals(AcademicConstants.DESIGN_AND_T) && (level == 7 || level == 8)) {
            builder.setLessonBandwidth(2);
        } else builder.setLessonBandwidth(1);
    }


    EnglishSchoolSystemYearGroups getYearGroup(KnowledgeDomain knowledgeDomain) {
        int yearGroupInt = getLevel(knowledgeDomain);
        return EnglishSchoolSystemYearGroups.values()[yearGroupInt];
    }

    private List<Integer> getYear9Allocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> year9LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicConstants.ENGLISH -> year9LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicConstants.MATHS -> year9LessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicConstants.GAMES -> year9LessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicConstants.PE -> year9LessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicConstants.RS -> year9LessonAllocations.get(GcseSubjectCategories.RS);
            case AcademicConstants.PHYSICS, AcademicConstants.CHEMISTRY, AcademicConstants.BIOLOGY ->
                    year9LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicConstants.FURTHER_MATHS_1, AcademicConstants.FURTHER_MATHS_2, AcademicConstants.LEARNING_DEVELOPMENT, AcademicConstants.PHILOSOPHY, AcademicConstants.ECONOMICS, AcademicConstants.FORM_PERIOD, AcademicConstants.GP, AcademicConstants.CLASSICAL_CIV ->
                    null;
            default -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getGCSEAllocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> GCSELessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicConstants.ENGLISH -> GCSELessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicConstants.MATHS -> GCSELessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicConstants.GAMES -> GCSELessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicConstants.PE -> GCSELessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicConstants.RS -> GCSELessonAllocations.get(GcseSubjectCategories.RS);
            case AcademicConstants.PHYSICS, AcademicConstants.CHEMISTRY, AcademicConstants.BIOLOGY ->
                    GCSELessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicConstants.FURTHER_MATHS_1, AcademicConstants.FURTHER_MATHS_2, AcademicConstants.LEARNING_DEVELOPMENT, AcademicConstants.PHILOSOPHY, AcademicConstants.ECONOMICS, AcademicConstants.FORM_PERIOD, AcademicConstants.GP, AcademicConstants.CLASSICAL_CIV ->
                    null;
            default -> GCSELessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getALevelAllocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> ALevelLessonAllocations.get(ALevelSubjectCategories.REGISTRATION);
            case AcademicConstants.DESIGN_AND_T, AcademicConstants.ART ->
                    ALevelLessonAllocations.get(ALevelSubjectCategories.DT_AND_ART);
            case AcademicConstants.FORM_PERIOD -> ALevelLessonAllocations.get(ALevelSubjectCategories.FORM_PERIOD);
            case AcademicConstants.GAMES -> ALevelLessonAllocations.get(ALevelSubjectCategories.GAMES);
            default -> ALevelLessonAllocations.get(ALevelSubjectCategories.STANDARD_OPTION);
        };
    }

    private void setAllocationType(Builder builder, int level, String name) {
        switch (name) {
            case AcademicConstants.MATHS -> {
                switch (level) {
                    case 12, 13 -> builder.setAllocationType(AllocationType.INDEPENDENT);
                    default -> builder.setAllocationType(AllocationType.YEAR_GROUP);
                }
            }
            case AcademicConstants.GAMES, AcademicConstants.REGISTRATION ->
                    builder.setAllocationType(AllocationType.YEAR_GROUP);
            case AcademicConstants.DESIGN_AND_T -> {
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
        Set<KnowledgeDomain> neverOptional = Set.of(nameToSubjectMap.get(AcademicConstants.GAMES), nameToSubjectMap.get(AcademicConstants.REGISTRATION), nameToSubjectMap.get(AcademicConstants.LEARNING_DEVELOPMENT), nameToSubjectMap.get(AcademicConstants.FORM_PERIOD));
        optionalCours.removeIf(course -> neverOptional.contains(course.getServiceProductType().getKnowledgeDomain()));
        return optionalCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryLowerSchoolCourses(Integer levelOrdinal) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(levelOrdinal).values());
        obligatoryCours.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryGCSECourses(Integer levelOrdinal) {
        Set<ServiceProductCycleSchema> obligatoryCours = new HashSet<>();
        List<String> subjectNames = List.of(AcademicConstants.ENGLISH, AcademicConstants.MATHS, AcademicConstants.PE, AcademicConstants.RS, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS);
        subjectNames.forEach(subjectName -> obligatoryCours.add(yearSubjectCourseMap.get(levelOrdinal).get(subjectName)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicConstants.GAMES)));
        obligatoryCours.removeIf(course -> course.getServiceProductType().getServiceCategory().equals(nameToSubjectMap.get(AcademicConstants.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear12Courses() {
        return null;
    }

    private Set<ServiceProductCycleSchema> obligatoryYear13Courses() {

        return Set.of(yearSubjectCourseMap.get(EnglishSchoolSystemYearGroups.YEAR_13.ordinal()).get(AcademicConstants.FORM_PERIOD));
    }

    @Override
    public int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory) {
        return AcademicConstants.LOWER_SCHOOL_TUTOR_GROUP_SIZE;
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
            case AcademicConstants.LATIN, AcademicConstants.CLASSICAL_CIV, AcademicConstants.MUSIC -> {
                return 2;
            }
            case AcademicConstants.ART, AcademicConstants.COMPUTING, AcademicConstants.DESIGN_AND_T, AcademicConstants.ECONOMICS, AcademicConstants.GP, AcademicConstants.PHILOSOPHY, AcademicConstants.RS, AcademicConstants.FRENCH, AcademicConstants.GERMAN -> {
                return 3;
            }
            case AcademicConstants.GEOGRAPHY, AcademicConstants.HISTORY -> {
                return 4;
            }
            case AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS, AcademicConstants.ENGLISH -> {
                return 5;
            }
            case AcademicConstants.MATHS -> {
                return 10;
            }
            case AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE -> {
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
