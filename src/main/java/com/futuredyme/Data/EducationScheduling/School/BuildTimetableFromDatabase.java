package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.NamedNumberRecord;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.SubjectContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.criteria.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics.extractMapFromKnowledgeLevel;
import static com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics.getStringIntegerMap;
import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE;
import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

@Component
@Profile("build")
public class BuildTimetableFromDatabase {

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    private final SessionFactory sessionFactory;

    private Schedule scheduleVersion;

    private Integer scheduleVersionId;
    private CycleBoxCache cycleBoxCache;
    private CycleFactoryRegistryReadOnly cycleFactoryRegistry;
    private ServiceProductCycleCache cycleRegistry;

    private Set<KnowledgeLevel> knowledgeLevelSet;
    private TaskQueueBuilder taskQueueBuilder;
    private TimetableQuery timetableQuery;
    private CourseCache courseCache;
    public BuildTimetableFromDatabase(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;

    }



    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @PostConstruct
    public void buildTimetableFromDatabase() {
        Session openSession = sessionFactory.openSession();
        HibernateCriteriaBuilder criteriaBuilder = sessionFactory.getCriteriaBuilder();
        Transaction tx = null;
        try {
            tx = openSession.beginTransaction();

            prepareBuild(openSession);

            doBuild();
//        persistEntityList(openSession, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
            openSession.flush();

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            openSession.close();
        }
    }

    private void prepareBuild(Session openSession) {


        if (scheduleVersionId == null) {
            this.scheduleVersion = new Schedule(LocalDateTime.now());
        }

        RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH);



        List<CycleSubspanJoin> fromCycleSubspanJoin = openSession
                .createSelectionQuery("from CycleSubspanJoin csj " +
                        "join fetch CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
                        "join fetch CycleSubspan cs on csj.cycleSubspan = cs", CycleSubspanJoin.class)
                .setEntityGraph(cycleSubspanJoinsGraph, GraphSemantic.LOAD)
                .getResultList();

        Set<Integer> csgIds = fromCycleSubspanJoin.stream().map(CycleSubspanJoin::getCycleSubspanGroup).map(CycleSubspanGroup::getId).collect(Collectors.toSet());

        // Caching the CycleSubspanGroups, because Hibernate is a dumb-ass.
        RootGraph<CycleSubspanGroup> entityGraph = openSession.createEntityGraph(CycleSubspanGroup.class, EntityGraphNames.CYCLE_SUBSPAN_GROUP);
        openSession.createSelectionQuery("from CycleSubspanGroup csg " +
                "where csg.id in :cycleSubspanGroups", CycleSubspanGroup.class)
                .setEntityGraph(entityGraph, GraphSemantic.FETCH)
                .setParameter("cycleSubspanGroups", csgIds)
                .getResultList();


        // Fetch Academic Year Knowledge Level list.
        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = HibernateQuery.findKnowledgeLevelByServiceCategoryName(openSession, AcademicConstants.SECONDARY);

        this.knowledgeLevelSet = new HashSet<>(knowledgeLevelByServiceCategoryName);
        // For each year group, fetch and map the Level to the Set of ProductTypes
        Map<KnowledgeLevel, Set<ServiceProductType>> serviceProductTypesByYearGroupProductType = HibernateQuery.findServiceProductTypesByKnowledgeLevel(openSession, new HashSet<>(knowledgeLevelByServiceCategoryName));

        Set<ServiceProductType> subjectProductTypeSet = serviceProductTypesByYearGroupProductType.values().stream().flatMap(Set::stream).collect(Collectors.toSet());

        Map<ServiceProductType, Set<ServiceProductCycleSchema>> serviceProductSchemasByServiceProductType = HibernateQuery.findServiceProductSchemasByServiceProductType(openSession, subjectProductTypeSet);

        List<UserPartyRole> studentRoleList = HibernateQuery.getStudentRoles(openSession);

        Set<UserPartyRole> userPartyRoles = new HashSet<>(studentRoleList);

        Set<ServiceRequirement> serviceRequirements = HibernateQuery.findServiceRequirements(openSession, userPartyRoles, knowledgeLevelSet);

        List<Carousel> carouselList = openSession.createSelectionQuery("from Carousel ", Carousel.class).getResultList();

        timetableQuery = new TimetableQuery(fromCycleSubspanJoin);

        // constructor overloading allows specifying a single subject.
        courseCache = new JuddCourseCacheFromDatabase(serviceProductTypesByYearGroupProductType, serviceProductSchemasByServiceProductType);
        cycleRegistry = new ServiceProductCycleCache();
        cycleBoxCache = new CycleBoxCache();

        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(courseCache, timetableQuery, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

        // Generalised Workflow instantiation.
        CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);

        CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(timetableQuery, cycleRegistry, courseCache, juddFixedCycles, cycleBoxCache);
        juddCycleFactoryBuilder.setDefaultConstraintSetting(true);


        Groundworks groundworks = new GroundworksByAcademicLevelOnly.Builder()
                .setServiceRequirements(serviceRequirements)
                .setCycleBoxBuilder(juddBoxBuilder)
                .setCycleFactoryBuilder(juddCycleFactoryBuilder)
                .setUserList(studentRoleList)
                .setCarouselList(carouselList)
                .build();


        /*
         * Here we can switch on and off different year groups from the allocation process.
         **/
        taskQueueBuilder = new TaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());
        for (KnowledgeLevel knowledgeLevel : this.knowledgeLevelSet) {
            groundworks.initializeAcademicLevel(knowledgeLevel);
            taskQueueBuilder.addAcademicLevel(knowledgeLevel);
        }



        printMetricsToConsole(courseCache, juddCycleFactoryBuilder);


        cycleFactoryRegistry = juddCycleFactoryBuilder.getCycleFactoryRegistry();
    }

    private void doBuild() {
        PreComputedQueueSchoolBuilder preComputedQueueSchoolBuilder = new PreComputedQueueSchoolBuilder(cycleBoxCache, cycleFactoryRegistry, taskQueueBuilder);

        AllocationAuction.AuctionState auctionState = preComputedQueueSchoolBuilder.processTaskBatchQueue();

        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            this.knowledgeLevelSet
                    .stream()
                    .filter(knowledgeLevel -> INCLUDE_THESE_YEAR_GROUPS.contains(knowledgeLevel.getLevelOrdinal()))
                    .forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);

            cycleRegistry.getAllLessonCycles().forEach(serviceProductCycle -> serviceProductCycle.setScheduleVersion(this.scheduleVersion));
        }


        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            Benchmark.benchmarkFacultySizeEfficiency(timetableQuery, cycleRegistry);
            Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
        }
    }

    private static void printMetricsToConsole(CourseCache courseCache, CycleFactoryBuilder juddCycleFactoryBuilder) {
        Set<KnowledgeDomain> allSubjects = courseCache.getAllSubjects();
        Map<KnowledgeDomainBandwidthToken, List<CycleFactory>> bandwidthTokenToFactoryListMap = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().collect(Collectors.groupingBy(CycleFactory::getCategoryBandwidthToken));
        Map<KnowledgeDomain, List<KnowledgeDomainBandwidthToken>> tokensByKnowledgeDomain = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().map(CycleFactory::getCategoryBandwidthToken).collect(Collectors.groupingBy(KnowledgeDomainBandwidthToken::getKnowledgeDomain));

        int grandTotal = 0;

        Map<KnowledgeDomainBandwidthToken, Integer> tokenToIntegerMap = new HashMap<>();



        for (KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken : bandwidthTokenToFactoryListMap.keySet()) {
            List<CycleFactory> cycleFactories = bandwidthTokenToFactoryListMap.get(knowledgeDomainBandwidthToken);
            if (!cycleFactories.isEmpty()) {
                CycleFactory cycleFactory = cycleFactories.get(0);
                List<SpanAllocation> spanAllocations = cycleFactory.getServiceProductCycleSchema().getSpanAllocations();
                int sum = spanAllocations.stream().mapToInt(spanAllocation -> spanAllocation.getCount() * spanAllocation.getSize()).sum();
                tokenToIntegerMap.put(knowledgeDomainBandwidthToken, sum);
            }
        }


        for (KnowledgeDomain knowledgeDomain : allSubjects) {
            List<KnowledgeDomainBandwidthToken> knowledgeDomainBandwidthTokens = tokensByKnowledgeDomain.get(knowledgeDomain);
            if (knowledgeDomainBandwidthTokens == null || knowledgeDomainBandwidthTokens.isEmpty()) continue;
            int totalThisDomain = 0;
            for (KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken : knowledgeDomainBandwidthTokens) {
                totalThisDomain += tokenToIntegerMap.get(knowledgeDomainBandwidthToken);
            }
            System.out.println(knowledgeDomain.getName() + " -- " + totalThisDomain + " -- requirements for venue period consumption.");
            grandTotal += totalThisDomain;
        }

        System.out.println("\n\nGrand total of period requirements over the two-week cycle: " + grandTotal + "\n\n");

    }

    public AllSubjectsContactTimeDTO getFullSchoolSummary() {
        try (Session session = sessionFactory.openSession()) {
            prepareBuild(session);
            Set<KnowledgeDomain> allSubjects = courseCache.getAllSubjects();

            List<SubjectContactTimeDTO> responseList = new ArrayList<>();

            Map<KnowledgeDomain, Integer> serviceProductCategoryIntegerMap = allSubjects.stream().collect(Collectors.toMap(
                    Function.identity(),
                    subject -> {
                        Set<CycleFactory> factories = cycleFactoryRegistry.getFactories(subject);
                        Map<KnowledgeDomainBandwidthToken, Integer> tokenIntegerMap = new HashMap<>();
                        ResourceMetrics.compileBandwidthTokenIntegerMap(factories.stream().toList(), tokenIntegerMap);
                        return ResourceMetrics.getSummedProducts(tokenIntegerMap.entrySet());
                    }
            ));

            for (Map.Entry<KnowledgeDomain, Integer> entry : serviceProductCategoryIntegerMap.entrySet()) {
                KnowledgeDomain key = entry.getKey();
                if (!key.getName().equals(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)) {
                    int teachers = countProviderRolesForCategory(session, key);
                    Integer periods = entry.getValue();
                    double perTeacher = (double) periods / teachers;
                    responseList.add(new SubjectContactTimeDTO(key.getName(), periods, teachers, perTeacher));
                }
            }

            return new AllSubjectsContactTimeDTO(responseList);
        }
    }

    private static int countProviderRolesForCategory(Session openSession, KnowledgeDomain key) {
        return AcademicDataService.getPersonProvidersForCategory(openSession, key).size();
    }

    public NamedNumberRecord getSingleSubjectByYearGroupBreakdown(String knowledgeDomainName) {
        Map<KnowledgeLevel, List<CycleFactory>> yearGroupServiceCategoryListMap = cycleFactoryRegistry.getFactories()
                .stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getServiceProductType().getKnowledgeDomain().getName().equalsIgnoreCase(knowledgeDomainName))
                .collect(Collectors.groupingBy(cycleFactory -> cycleFactory.getServiceProductCycleSchema().getKnowledgeLevel()));

        Map<String, Map<KnowledgeDomainBandwidthToken, Integer>> yearGroupProductCategoryBandwidthTokenIntegerMap = new HashMap<>();
        extractMapFromKnowledgeLevel(yearGroupServiceCategoryListMap, yearGroupProductCategoryBandwidthTokenIntegerMap);
        Map<String, Integer> yearGroupNameToTotalContactTimeMap = getStringIntegerMap(yearGroupProductCategoryBandwidthTokenIntegerMap);

        // Name = service product category name, record = year group to contact time total.
        return new NamedNumberRecord(knowledgeDomainName, yearGroupNameToTotalContactTimeMap);
    }


    private Set<KnowledgeDomain> getAllSubjectCategories() {
        return courseCache.getAllSubjects();
    }

    public List<NamedNumberRecord> getAllYearGroupBreakdowns() {
        List<NamedNumberRecord> responseObject = new ArrayList<>();
        try (Session session = sessionFactory.openSession()) {
            prepareBuild(session);

            this.getAllSubjectCategories().forEach(
                    serviceProductCategory -> {
                        if (serviceProductCategory != null)
                            responseObject.add(getSingleSubjectByYearGroupBreakdown(serviceProductCategory.getName()));
                    });
        }

        return responseObject;
    }
}
