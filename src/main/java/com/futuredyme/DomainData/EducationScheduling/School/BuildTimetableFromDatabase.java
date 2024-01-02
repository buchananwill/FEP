package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.DomainData.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.DomainData.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.DomainData.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.GenericData.CarouselScheduling.Carousel;
import com.futuredyme.DomainData.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.GenericData.CarouselScheduling.CarouselGroup;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOption;
import com.futuredyme.DomainData.EducationScheduling.Cycle.*;
import com.futuredyme.DomainData.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.DomainData.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.DomainData.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.GenericData.ServiceScheduling.Schedule;
import com.futuredyme.GenericData.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeriesEnrollment;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductEnrollment;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.AllSubjectsContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.NamedNumberRecord;
import com.futuredyme.ServiceLayers.AcademicScheduling.DTO.SubjectContactTimeDTO;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.AcademicDataService;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.DomainData.EducationScheduling.DataAnalysis.ResourceMetrics.extractMapFromKnowledgeLevel;
import static com.futuredyme.DomainData.EducationScheduling.DataAnalysis.ResourceMetrics.getStringIntegerMap;

@Component
@Profile("build")
public class BuildTimetableFromDatabase {

    private static final Logger logger = LoggerFactory.getLogger(BuildTimetableFromDatabase.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    private final SessionFactory sessionFactory;

    private Schedule schedule;

    private CycleBoxCache cycleBoxCache;
    private CycleFactoryRegistryReadOnly cycleFactoryRegistry;
    private ServiceProductCycleCache cycleRegistry;

    private Set<KnowledgeLevel> knowledgeLevelSet;
    private CycleTaskQueueBuilder taskQueueBuilder;
    private TimetableQuery timetableQuery;
    private CourseCache courseCache;
    private BuildMetric buildMetric;
    private Map<Carousel, List<CarouselOrderItem>> carouselListMap;

    private Map<UserPartyRole, CarouselGroup> userPartyRoleCarouselGroupMap;

    private Map<CarouselGroup, List<Carousel>> carouselGroupListMap;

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

            boolean successfulBuild = doBuild();

            buildMetric.getQueueTreeNodes().forEach(openSession::persist);

            openSession.flush();



            openSession.persist(buildMetric);

            if (successfulBuild) {
                enrollStudents();
                manuallyCheckProductEnrollments();
                cycleRegistry.getAllLessonCycles().forEach(openSession::persist);
                openSession.flush();
                tx.commit();
            }


        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            openSession.close();
        }
    }

    private void manuallyCheckProductEnrollments() {
        Map<Party, List<ServiceProductEnrollment>> collect = cycleRegistry.getAllLessonCycles().stream()
                .map(ServiceProductSeries::getServiceProductCycleEnrollments)
                .flatMap(List::stream)
                .map(ServiceProductSeriesEnrollment::getServiceProductEnrollments)
                .flatMap(Set::stream)
                .filter(serviceProductEnrollment -> serviceProductEnrollment.getSchedule().equals(this.schedule))
                .collect(Collectors.groupingBy(ServiceProductEnrollment::getParty));
        for (List<ServiceProductEnrollment> value : collect.values()) {
            Map<CycleSubspan, List<ServiceProductEnrollment>> cycleSubspanListMap = value.stream().collect(Collectors.groupingBy(ServiceProductEnrollment::getCycleSubspan));
            List<List<ServiceProductEnrollment>> listOfViolations = cycleSubspanListMap.values().stream().filter(list -> list.size() > 1).toList();
            if (!listOfViolations.isEmpty())
                throw new IllegalStateException("Here it is!");
        }
    }

    private void enrollStudents() {
        Map<CarouselOption, CycleFactory> carouselOptionCycleFactoryMap = cycleFactoryRegistry.getCarouselOptionCycleFactoryMap();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelSet) {
            List<MultiLayerCycleBox> formGroupBoxes = cycleBoxCache.getFormGroupBoxes(knowledgeLevel);
            for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
                Set<AbstractCycleBox> childBoxes = formGroupBox.getChildBoxes();
                for (AbstractCycleBox childBox : childBoxes) {
                    ServicePartyRole owner = childBox.getOwner();
                    if (owner instanceof UserPartyRole userPartyRole) {
                        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contentsIncludingParents = childBox.getCompletedCanTessellatesIncludingParents();

                        for (CanTessellate<CycleFactory, CycleWorkerGrouping> canTessellate : contentsIncludingParents) {
                            if (canTessellate instanceof CycleTessellatable cycleTessellatable) {
                                ServiceProductSeries serviceProductSeries = cycleTessellatable.getServiceProductSeries();
                                ServiceProductType serviceProductType = serviceProductSeries.getServiceProductCycleSchema().getServiceProductType();
                                if (serviceProductType.getName().equals(AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE)) {
                                    CarouselCycleFactory carouselFactory = cycleFactoryRegistry.getFactories().stream().filter(cycleFactory -> cycleFactory.getServiceProductCycleSchema().getServiceProductType().equals(serviceProductType)).map(cycleFactory -> {
                                        if (cycleFactory instanceof CarouselCycleFactory carouselCycleFactory) return carouselCycleFactory;
                                        else throw new IllegalStateException("Should be a carousel factory...");
                                    }).filter(carouselCycleFactory -> carouselCycleFactory.build().equals(serviceProductSeries)).findFirst().orElseThrow();
                                    Carousel carousel = carouselFactory.getCarousel();
                                    Optional<CarouselOrderItem> orderOptional = carouselListMap.get(carousel).stream().filter(serviceProductCycleOrderItem -> serviceProductCycleOrderItem.getCarouselOrder().getUserPartyRole().equals(userPartyRole)).findFirst();
                                    if (orderOptional.isPresent()){
                                        CarouselOrderItem orderMatchedToUser = orderOptional.get();
                                        CarouselOption carouselOption = orderMatchedToUser.getCarouselOption();
                                        CycleFactory cycleFactory = carouselOptionCycleFactoryMap.get(carouselOption);
                                        ServiceProductSeries productCycle = cycleFactory.build();
                                        productCycle.addServiceUser(userPartyRole);
                                    }
                                } else {
                                    serviceProductSeries.addServiceUser(userPartyRole);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void prepareBuild(Session openSession) {



        this.schedule = new Schedule(LocalDateTime.now());


        List<CycleSubspanJoin> fromCycleSubspanJoin = HibernateQuery.findAllCycleSubspanJoins(openSession);


        // Fetch Academic Year Knowledge Level list.
        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = HibernateQuery.findKnowledgeLevelByServiceCategoryName(openSession, AcademicConstants.SECONDARY);

        this.knowledgeLevelSet = new HashSet<>(knowledgeLevelByServiceCategoryName);
        // For each year group, fetch and map the Level to the Set of ProductTypes
        Map<KnowledgeLevel, Set<ServiceProductType>> serviceProductTypesByYearGroupProductType = HibernateQuery.findServiceProductTypesByKnowledgeLevel(openSession, new HashSet<>(knowledgeLevelByServiceCategoryName));

        Set<ServiceProductType> subjectProductTypeSet = serviceProductTypesByYearGroupProductType.values().stream().flatMap(Set::stream).collect(Collectors.toSet());

        Map<ServiceProductType, Set<ServiceProductSeriesSchema>> serviceProductSchemasByServiceProductType = HibernateQuery.findServiceProductSchemasByServiceProductType(openSession, subjectProductTypeSet);

        List<UserPartyRole> studentRoleList = HibernateQuery.getStudentRoles(openSession);

        Set<UserPartyRole> userPartyRoles = new HashSet<>(studentRoleList);

        Set<ServiceRequirement> serviceRequirements = HibernateQuery.findServiceRequirements(openSession, userPartyRoles, knowledgeLevelSet);

        List<CarouselOrderItem> carouselOrderItemsFromUserRoleIds = HibernateQuery.findServiceProductOrderItemsFromUserRoleIds(openSession, userPartyRoles.stream().map(UserPartyRole::getId).collect(Collectors.toSet())).stream().filter(CarouselOrderItem::isActive).toList();

        userPartyRoleCarouselGroupMap = new HashMap<>();

        for (CarouselOrderItem carouselOrderItemsFromUserRoleId : carouselOrderItemsFromUserRoleIds) {
            userPartyRoleCarouselGroupMap.putIfAbsent(carouselOrderItemsFromUserRoleId.getCarouselOrder().getUserPartyRole(), carouselOrderItemsFromUserRoleId.getCarouselOption().getCarousel().getCarouselGroup());
        }

        carouselListMap = carouselOrderItemsFromUserRoleIds.stream().filter(CarouselOrderItem::isActive).filter(CarouselOrderItem::hasAssignedCarousel).collect(Collectors.groupingBy(CarouselOrderItem::getAssignedCarousel));

        this.carouselGroupListMap = carouselListMap.keySet().stream().collect(Collectors.groupingBy(Carousel::getCarouselGroup));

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
        taskQueueBuilder = new CycleTaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());
        for (KnowledgeLevel knowledgeLevel : this.knowledgeLevelSet) {
            groundworks.initializeAcademicLevel(knowledgeLevel);
            taskQueueBuilder.addAcademicLevel(knowledgeLevel);
        }



        logMetrics(courseCache, juddCycleFactoryBuilder);


        cycleFactoryRegistry = juddCycleFactoryBuilder.getCycleFactoryRegistry();
    }

    private boolean doBuild() {
        CycleBuildMetricExtractor cycleBuildMetricExtractor = new CycleBuildMetricExtractor();
        PreComputedQueueProcessor<CycleFactory, CycleWorkerGrouping, BuildMetric> preComputedQueueProcessor = new PreComputedQueueProcessor<>(taskQueueBuilder, cycleBuildMetricExtractor);

        Auction.AuctionState auctionState = preComputedQueueProcessor.processTaskBatchQueue(5, 60_000);

        buildMetric = preComputedQueueProcessor.getBuildMetric();

        buildMetric.setSchedule(schedule);


        if (auctionState == Auction.AuctionState.SUCCESS) {
            CompletedQueueBuilder completedQueueBuilder = new CompletedQueueBuilder(cycleBoxCache, cycleFactoryRegistry);
            this.knowledgeLevelSet
                    .stream()
                    .filter(knowledgeLevel -> INCLUDE_THESE_YEAR_GROUPS.contains(knowledgeLevel.getLevelOrdinal()))
                    .forEach(completedQueueBuilder::buildCompletedCycles);

            cycleRegistry.getAllLessonCycles().forEach(serviceProductCycle -> serviceProductCycle.setScheduleAllProducts(this.schedule));

            Benchmark.benchmarkFacultySizeEfficiency(timetableQuery, cycleRegistry);
            Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);

            return true;
        }

        return false;

    }

    private static void logMetrics(CourseCache courseCache, CycleFactoryBuilder juddCycleFactoryBuilder) {
        Set<KnowledgeDomain> allSubjects = courseCache.getAllSubjects();
        Map<KnowledgeDomainBandwidthToken, List<CycleFactory>> bandwidthTokenToFactoryListMap = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().collect(Collectors.groupingBy(CycleFactory::getCategoryBandwidthToken));
        Map<KnowledgeDomain, List<KnowledgeDomainBandwidthToken>> tokensByKnowledgeDomain = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().map(CycleFactory::getCategoryBandwidthToken).collect(Collectors.groupingBy(KnowledgeDomainBandwidthToken::getKnowledgeDomain));

        int grandTotal = 0;

        Map<KnowledgeDomainBandwidthToken, Integer> tokenToIntegerMap = new HashMap<>();



        for (KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken : bandwidthTokenToFactoryListMap.keySet()) {
            List<CycleFactory> cycleFactories = bandwidthTokenToFactoryListMap.get(knowledgeDomainBandwidthToken);
            if (!cycleFactories.isEmpty()) {
                CycleFactory cycleFactory = cycleFactories.get(0);
                List<DeliveryAllocation> deliveryAllocations = cycleFactory.getServiceProductCycleSchema().getDeliveryAllocations();
                int sum = deliveryAllocations.stream().mapToInt(deliveryAllocation -> deliveryAllocation.getCount() * deliveryAllocation.getSize()).sum();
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
            logger.info(knowledgeDomain.getName() + " -- " + totalThisDomain + " -- requirements for venue period consumption.");
            grandTotal += totalThisDomain;
        }

        logger.info("\n\nGrand total of period requirements over the two-week cycle: " + grandTotal + "\n\n");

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
