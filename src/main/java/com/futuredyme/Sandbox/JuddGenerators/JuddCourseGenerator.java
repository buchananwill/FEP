package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Poi.Xssf.CourseSummaryXlsxWriter;
import com.futuredyme.Poi.Xssf.ShortCodeParser;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.JuddPartyConstants;
import com.futuredyme.ServiceLayers.Hibernate.Create;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;


@Component
@Profile("init-judd")
public class JuddCourseGenerator {

    public static final String OPTIONS_SHORT_CODE_CONVERTOR = System.getenv("OPTIONS_SHORT_CODE_CONVERTOR");

    private final SessionFactory sessionFactory;
    private final Map<Integer, KnowledgeLevel> integerToAcademicYearMap = new HashMap<>();

    private final HashMap<String, KnowledgeDomain> nameToSubjectMap = new HashMap<>();
    private final HashMap<String, List<Integer>> year7And8CommonLessonAllocations = new HashMap<>();
    private final HashMap<String, List<Integer>> year7LessonAllocations = new HashMap<>();
    private final HashMap<String, List<Integer>> year8LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year9LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year10LessonAllocations = new HashMap<>();
    private final HashMap<GcseSubjectCategories, List<Integer>> year11LessonAllocations = new HashMap<>();
    private final HashMap<ALevelSubjectCategories, List<Integer>> ALevelLessonAllocations = new HashMap<>();
    private final Set<WorkProjectSeriesSchema> allCourses = new HashSet<>();
    private final Map<String, Integer> teachersPerSubjectMap = new HashMap<>();
    private final Map<Integer, Map<String, WorkProjectSeriesSchema>> yearSubjectCourseMap = new HashMap<>();
    private Map<Integer, List<WorkTaskType>> workTaskTypeListHashMap = new HashMap<>();
    private final List<WorkProjectSeriesSchema> carouselMap = new ArrayList<>();
    private final AddGamesStaticAllocationHelper addGamesStaticAllocationHelper;

    private ServiceCategory secondaryEducationService;


    public JuddCourseGenerator(SessionFactory sessionFactory, AddGamesStaticAllocationHelper addGamesStaticAllocationHelper) {
        this.sessionFactory = sessionFactory;


        this.addGamesStaticAllocationHelper = addGamesStaticAllocationHelper;
    }

    public void run() {
        List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos = new ArrayList<>();

        try (Session session = sessionFactory.openSession()) {      // Category Types
            Transaction tx = null;
            tx = session.beginTransaction();
            try {
                this.secondaryEducationService = Find.findUniquelyNamedEntityByName(session, AcademicConstants.SECONDARY, ServiceCategory.class);

                compileAllocationMaps();
                compileLevelMap(session);
                compileSubjectAsCategoryMap(session);

                JuddPartyConstants.compileTeachersPerSubjectMap(this.teachersPerSubjectMap);


                List<WorkTaskType> allWorkTaskTypes = Find.findAllWorkTaskTypes(session);
                workTaskTypeListHashMap = allWorkTaskTypes.stream().filter(workTaskType -> workTaskType.getKnowledgeLevel()!=null).collect(Collectors.groupingBy(wtt -> wtt.getKnowledgeLevel().getLevelOrdinal()));


                for (Integer workTaskType : workTaskTypeListHashMap.keySet()) {
                    compileCourseMap(workTaskType);
                }




                for (Integer knowledgeLevelOrdinal : integerToAcademicYearMap.keySet()) {
                    if (knowledgeLevelOrdinal > 9) {
                        for (WorkProjectSeriesSchema optionalCourse : getOptionalCourses(integerToAcademicYearMap.get(knowledgeLevelOrdinal))) {
                            optionalCourse.setUserToProviderRatio(AcademicConstants.ELECTIVES_TUTOR_GROUP_SIZE);
                        }
                    }
                }
                Optional<ShortCodeParser> shortCodeParser = ShortCodeParser.getInstance(OPTIONS_SHORT_CODE_CONVERTOR);

                if (shortCodeParser.isPresent()) {
                    Map<String, String> shortCodeMap = shortCodeParser.get().getShortCodeMap();
                    for (WorkProjectSeriesSchema schema : allCourses) {
                        String foundName = schema.getWorkTaskType().getName();
                        for (String workTaskTypeName : shortCodeMap.keySet()) {
                            if (foundName.contains(workTaskTypeName)) {
                                if (foundName.contains("Maths")) {
                                    if (!(workTaskTypeName.contains(FURTHER_MATHS_1) == foundName.contains(FURTHER_MATHS_1)))
                                        continue;
                                    if (!(workTaskTypeName.contains(FURTHER_MATHS_2) == foundName.contains(FURTHER_MATHS_2)))
                                        continue;
                                } else if (workTaskTypeName.contains("PE")) {
                                    if (!(workTaskTypeName.contains(PE_AS_AN_OPTION) == foundName.contains(PE_AS_AN_OPTION)))
                                        continue;
                                }
//                                Integer levelOrdinal = schema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal();
                                String shortCode = shortCodeMap.get(workTaskTypeName);
//                                String withSuffix = getShortCodeWithSuffix(levelOrdinal, shortCode);
                                schema.getWorkTaskType().setShortCode(shortCode);
                            }
                        }
                    }
                }

                for (WorkProjectSeriesSchema course : this.allCourses) {
                    try {
                        session.persist(course);
                    } catch (Exception e) {
                        System.out.println(course);
                        System.out.println("Caused error: " + e.getMessage());
                    }

                }


                Create.persistEntityList(session, this.carouselMap);

                session.flush();
                this.allCourses.stream()
                                .map(WorkProjectSeriesSchema::convertToDto)
                                        .forEach(workProjectSeriesSchemaDtos::add);
                tx.commit();
            } catch (HibernateException e) {
                if (tx.isActive()) {
                    tx.rollback();
                    throw new RuntimeException(String.format("Hibernate exception: %s", e.getMessage()));
                }
            }
        }

        addGamesStaticAllocationHelper.addGamesStaticAllocations(workProjectSeriesSchemaDtos);

        try {
            XssfReadWrite xssfReadWrite = XssfReadWrite.openWorkBook(HierarchyTestGenerator.workbookPath);
            List<WorkProjectSeriesSchema> actuallyAllCourses = new ArrayList<>(allCourses);
            actuallyAllCourses.addAll(carouselMap);
            Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> collect = actuallyAllCourses.stream().collect(Collectors.groupingBy(WorkProjectSeriesSchema::getKnowledgeLevel));
            CourseSummaryXlsxWriter courseSummaryXlsxWriter = new CourseSummaryXlsxWriter(collect, xssfReadWrite);
            courseSummaryXlsxWriter.write();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public static String getShortCodeWithSuffix(Integer levelOrdinal, String shortCode) {
        return levelOrdinal < 10 ? String.format("%s0%s", shortCode, levelOrdinal) : String.format("%s%s", shortCode, levelOrdinal);
    }

    private void compileAllocationMaps() {
        inputYear7and8CommonAllocations();
        inputYear7Allocations();
        inputYear8Allocations();
        inputYear9Allocations();
        inputYear10Allocations();
        inputYear11Allocations();
        inputALevelAllocations();
        inputRegistrationAllocation();
    }

    private void inputYear7and8CommonAllocations() {
        year7And8CommonLessonAllocations.put(AcademicConstants.ART, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.COMPUTING, List.of(1));
        year7And8CommonLessonAllocations.put(AcademicConstants.DESIGN_AND_T, List.of(2, 1));
        year7And8CommonLessonAllocations.put(AcademicConstants.DRAMA, List.of(1));
        year7And8CommonLessonAllocations.put(AcademicConstants.ENGLISH, List.of(1, 1, 1, 1, 1, 1));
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
        year9LessonAllocations.put(GcseSubjectCategories.ENGLISH, List.of(1, 1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.GAMES, List.of(2, 2));
        year9LessonAllocations.put(GcseSubjectCategories.MATHS, List.of(1, 1, 1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.OPTION, List.of(1, 1, 1, 1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.PE, List.of(1, 1));
        year9LessonAllocations.put(GcseSubjectCategories.SCIENCE, List.of(1, 1, 1, 1));
    }

    private void inputYear10Allocations() {
        year10LessonAllocations.put(GcseSubjectCategories.ENGLISH, List.of(2, 1, 1, 1, 1, 1, 1));
        year10LessonAllocations.put(GcseSubjectCategories.GAMES, List.of(2));
        year10LessonAllocations.put(GcseSubjectCategories.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year10LessonAllocations.put(GcseSubjectCategories.OPTION, List.of(1, 1, 1, 1, 1));
        year10LessonAllocations.put(GcseSubjectCategories.PE, List.of(1, 1));
        year10LessonAllocations.put(GcseSubjectCategories.SCIENCE, List.of(1, 1, 1, 1, 1));
    }
    private void inputYear11Allocations() {
        year11LessonAllocations.put(GcseSubjectCategories.ENGLISH, List.of(2, 1, 1, 1, 1, 1, 1));
        year11LessonAllocations.put(GcseSubjectCategories.GAMES, List.of(2));
        year11LessonAllocations.put(GcseSubjectCategories.MATHS, List.of(1, 1, 1, 1, 1, 1));
        year11LessonAllocations.put(GcseSubjectCategories.OPTION, List.of(1, 1, 1, 1, 1));
        year11LessonAllocations.put(GcseSubjectCategories.PE, List.of(1, 1));
        year11LessonAllocations.put(GcseSubjectCategories.PRIVATE_STUDY, List.of(1));
        year11LessonAllocations.put(GcseSubjectCategories.RS, List.of(1, 1, 1, 1));
        year11LessonAllocations.put(GcseSubjectCategories.SCIENCE, List.of(1, 1, 1, 1, 1));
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
        year10LessonAllocations.put(GcseSubjectCategories.REGISTRATION, List.of(1, 1));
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


    }

    private void compileCourseMap(Integer knowledgeLevelOrdinal) {
        List<WorkTaskType> workTaskTypes = workTaskTypeListHashMap.get(knowledgeLevelOrdinal);
        Map<String, WorkProjectSeriesSchema> subjectNameCourseMap = new HashMap<>();
        for (WorkTaskType subjectWorkTaskType : workTaskTypes) {
            if (subjectWorkTaskType.getKnowledgeDomain().getServiceCategory().getName().equals(UK_EDUCATION_SYSTEM)) continue; // Ignoring the "UK Education System" service category
            if (!subjectWorkTaskType.getKnowledgeDomain().getName().equals(AcademicConstants.GENERAL)) {
                WorkProjectSeriesSchema workProjectSeriesSchema = new WorkProjectSeriesSchema(subjectWorkTaskType);
                if (specificLessonAllocation(workProjectSeriesSchema)) {
                    this.setLessonBandwidth(workProjectSeriesSchema);
                    workProjectSeriesSchema.constructSchemaName();
                    subjectNameCourseMap.put(
                            subjectWorkTaskType.getName(),
                            workProjectSeriesSchema
                    );
                }
            }

        }


        yearSubjectCourseMap.put(knowledgeLevelOrdinal, subjectNameCourseMap);

        Collection<WorkProjectSeriesSchema> values = subjectNameCourseMap.values();
        List<WorkProjectSeriesSchema> workProjectSeriesSchemaList = new ArrayList<>();
        for (WorkProjectSeriesSchema value : values) {
            if (value == null)
                System.out.println("It's a null!");
            else workProjectSeriesSchemaList.add(value);

        }

        allCourses.addAll(workProjectSeriesSchemaList);
    }

    public KnowledgeDomain getKnowledgeDomain(String subjectName) {
        return nameToSubjectMap.get(subjectName);
    }

    private boolean specificLessonAllocation(WorkProjectSeriesSchema builder) {
        WorkTaskType workTaskType = builder.getWorkTaskType();


        String name = workTaskType.getKnowledgeDomain().getName();
        int level = workTaskType.getKnowledgeLevel().getLevelOrdinal();

        List<Integer> totalAllocation;


        switch (level) {
            case 7 -> {
                totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ? year7And8CommonLessonAllocations.get(name) : year7LessonAllocations.get(name);
            }
            case 8 ->
                    totalAllocation = year7And8CommonLessonAllocations.containsKey(name) ? year7And8CommonLessonAllocations.get(name) : year8LessonAllocations.get(name);
            case 9 -> totalAllocation = getYear9Allocation(name);
            case 10 -> totalAllocation = getYear10Allocation(name);
            case 11 -> totalAllocation = getYear11Allocation(name);
            case 12, 13 -> totalAllocation = getALevelAllocation(name);
            default -> throw new IllegalStateException("Unexpected value: " + level);
        }


        if (totalAllocation == null) return false;
        else builder.addDeliveryAllocations(totalAllocation);

        return true;
    }

    private void setLessonBandwidth(WorkProjectSeriesSchema builder) {
        WorkTaskType workTaskType = builder.getWorkTaskType();
        int level = workTaskType.getKnowledgeLevel().getLevelOrdinal();

        String academicSubject = workTaskType.getName();
        if (academicSubject.equals(AcademicConstants.MATHS) && (level >= 7 && level <= 11)) {
            builder.setWorkProjectBandwidth(6);
        } else if (academicSubject.equals(AcademicConstants.DESIGN_AND_T) && (level == 7 || level == 8)) {
            builder.setWorkProjectBandwidth(2);
        } else builder.setWorkProjectBandwidth(1);
    }


    private List<Integer> getYear9Allocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> year9LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicConstants.ENGLISH -> year9LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicConstants.MATHS -> year9LessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicConstants.GAMES -> year9LessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicConstants.PE -> year9LessonAllocations.get(GcseSubjectCategories.PE);
            case PRIVATE_STUDY -> year9LessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicConstants.PHYSICS, AcademicConstants.CHEMISTRY, AcademicConstants.BIOLOGY ->
                    year9LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicConstants.FURTHER_MATHS_1, AcademicConstants.FURTHER_MATHS_2, AcademicConstants.PHILOSOPHY, AcademicConstants.ECONOMICS, AcademicConstants.FORM_PERIOD, AcademicConstants.GP, AcademicConstants.CLASSICAL_CIV ->
                    null;
            default -> year9LessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }

    private List<Integer> getYear10Allocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> year10LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicConstants.ENGLISH -> year10LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicConstants.MATHS -> year10LessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicConstants.GAMES -> year10LessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicConstants.PE -> year10LessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicConstants.PHYSICS, AcademicConstants.CHEMISTRY, AcademicConstants.BIOLOGY ->
                    year10LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicConstants.FURTHER_MATHS_1, AcademicConstants.FURTHER_MATHS_2, AcademicConstants.PHILOSOPHY, AcademicConstants.ECONOMICS, AcademicConstants.FORM_PERIOD, AcademicConstants.GP, AcademicConstants.CLASSICAL_CIV, AcademicConstants.PRIVATE_STUDY ->
                    null;
            default -> year10LessonAllocations.get(GcseSubjectCategories.OPTION);
        };
    }
    private List<Integer> getYear11Allocation(String name) {
        return switch (name) {
            case AcademicConstants.REGISTRATION -> year11LessonAllocations.get(GcseSubjectCategories.REGISTRATION);
            case AcademicConstants.ENGLISH -> year11LessonAllocations.get(GcseSubjectCategories.ENGLISH);
            case AcademicConstants.MATHS -> year11LessonAllocations.get(GcseSubjectCategories.MATHS);
            case AcademicConstants.GAMES -> year11LessonAllocations.get(GcseSubjectCategories.GAMES);
            case AcademicConstants.PE -> year11LessonAllocations.get(GcseSubjectCategories.PE);
            case AcademicConstants.RS -> year11LessonAllocations.get(GcseSubjectCategories.RS);
            case AcademicConstants.PRIVATE_STUDY -> year11LessonAllocations.get(GcseSubjectCategories.PRIVATE_STUDY);
            case AcademicConstants.PHYSICS, AcademicConstants.CHEMISTRY, AcademicConstants.BIOLOGY ->
                    year11LessonAllocations.get(GcseSubjectCategories.SCIENCE);
            case AcademicConstants.FURTHER_MATHS_1, AcademicConstants.FURTHER_MATHS_2, AcademicConstants.PHILOSOPHY, AcademicConstants.ECONOMICS, AcademicConstants.FORM_PERIOD, AcademicConstants.GP, AcademicConstants.CLASSICAL_CIV ->
                    null;
            default -> year11LessonAllocations.get(GcseSubjectCategories.OPTION);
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


    public WorkProjectSeriesSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();

        return yearSubjectCourseMap.get(levelOrdinal).get(subjectName);

    }


    public Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();

        return switch (levelOrdinal) {
            case 7, 8 -> obligatoryLowerSchoolCourses(levelOrdinal);
            case 9, 10, 11 -> obligatoryGCSECourses(levelOrdinal);
            case 12 -> obligatoryYear12Courses();
            case 13 -> obligatoryYear13Courses();
            default -> throw new IllegalArgumentException("No courses for year group " + levelOrdinal);
        };
    }


    public Set<WorkProjectSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();
        Map<String, WorkProjectSeriesSchema> stringWorkProjectSeriesSchemaMap = yearSubjectCourseMap.get(levelOrdinal);


        HashSet<WorkProjectSeriesSchema> optionalCourses = stringWorkProjectSeriesSchemaMap == null ? new HashSet<>() : new HashSet<>(stringWorkProjectSeriesSchemaMap.values());
        Set<WorkProjectSeriesSchema> obligatoryCourses = getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses != null) optionalCourses.removeAll(obligatoryCourses);
        Set<KnowledgeDomain> neverOptional = Set.of(nameToSubjectMap.get(AcademicConstants.GAMES), nameToSubjectMap.get(AcademicConstants.REGISTRATION), nameToSubjectMap.get(AcademicConstants.FORM_PERIOD), nameToSubjectMap.get(AcademicConstants.PE), nameToSubjectMap.get(AcademicConstants.PRIVATE_STUDY));
        optionalCourses.removeIf(course -> neverOptional.contains(course.getWorkTaskType().getKnowledgeDomain()));
        return optionalCourses;
    }

    private Set<WorkProjectSeriesSchema> obligatoryLowerSchoolCourses(Integer levelOrdinal) {
        Set<WorkProjectSeriesSchema> obligatoryCours = new HashSet<>(yearSubjectCourseMap.get(levelOrdinal).values());
        obligatoryCours.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.GAMES)));
        obligatoryCours.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.REGISTRATION)));
        return obligatoryCours;
    }

    private Set<WorkProjectSeriesSchema> obligatoryGCSECourses(Integer levelOrdinal) {
        List<String> subjectNames = List.of(AcademicConstants.ENGLISH, AcademicConstants.MATHS, AcademicConstants.PE, AcademicConstants.RS, AcademicConstants.BIOLOGY, AcademicConstants.CHEMISTRY, AcademicConstants.PHYSICS);
        Set<WorkProjectSeriesSchema> obligatoryCourses = new HashSet<>(yearSubjectCourseMap.get(levelOrdinal).values().stream().filter(serviceProductSeriesSchema -> subjectNames.stream().anyMatch(name -> serviceProductSeriesSchema.getName().contains(name))).toList());
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.GAMES)));
        obligatoryCourses.removeIf(course -> course.getWorkTaskType().getKnowledgeDomain().equals(nameToSubjectMap.get(AcademicConstants.REGISTRATION)));
        return obligatoryCourses;
    }

    private Set<WorkProjectSeriesSchema> obligatoryYear12Courses() {
        return null;
    }

    private Set<WorkProjectSeriesSchema> obligatoryYear13Courses() {

        return yearSubjectCourseMap.get(AcademicConstants.YEAR_13).values().stream().filter(serviceProductSeriesSchema -> serviceProductSeriesSchema.getName().contains(AcademicConstants.FORM_PERIOD)).collect(Collectors.toSet());
    }


    public KnowledgeLevel getKnowledgeLevel(int academicLevelValue) {
        return integerToAcademicYearMap.get(academicLevelValue);
    }

    private enum GcseSubjectCategories {
        ENGLISH, GAMES, MATHS, OPTION, PE, RS, SCIENCE, REGISTRATION, PRIVATE_STUDY

    }

    private enum ALevelSubjectCategories {
        FORM_PERIOD, GAMES, STANDARD_OPTION, DT_AND_ART, FURTHER_MATHS, FLEXIBLE_CAROUSEL, REGISTRATION
    }
}
