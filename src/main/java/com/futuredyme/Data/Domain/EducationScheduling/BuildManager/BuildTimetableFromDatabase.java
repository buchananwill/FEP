package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.OrgToCycleBoxAssigner;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.OrganizationToBoxAssigner;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.*;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.*;
import com.futuredyme.Data.Domain.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.Data.Domain.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselGroup;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOption;
import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.ProviderRoleRepository;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Roles.UserRoleRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDeliveryRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoin;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoinRepository;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.ServiceLayers.Database.Repositories.*;
import com.futuredyme.ServiceLayers.Dto.Academic.AllSubjectsContactTimeDTO;
import com.futuredyme.ServiceLayers.Dto.Academic.SubjectContactTimeDTO;
import com.futuredyme.ServiceLayers.Dto.Generic.NamedNumberRecord;
import com.futuredyme.ServiceLayers.Services.Academic.AcademicDataService;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Domain.EducationScheduling.DataAnalysis.ResourceMetrics.extractMapFromKnowledgeLevel;
import static com.futuredyme.Data.Domain.EducationScheduling.DataAnalysis.ResourceMetrics.getStringIntegerMap;

@Component
@Scope("prototype")
public class BuildTimetableFromDatabase {

    private static final Logger logger = LoggerFactory.getLogger(BuildTimetableFromDatabase.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);

    private Schedule schedule;

    private CycleBoxCache cycleBoxCache;
    private CycleFactoryRegistryReadOnly cycleFactoryRegistry;
    private ServiceProductCycleCache cycleRegistry;

    private Set<KnowledgeLevel> knowledgeLevelSet;
    private TaskQueueBuilder<CycleFactory, CycleWorkerGrouping> taskQueueBuilder;
    private TimetableQuery timetableQuery;
    private CourseCache courseCache;
    private BuildMetric buildMetric;
    private Map<Carousel, List<CarouselOrderItem>> carouselListMap;

    private Map<UserRole, CarouselGroup> userPartyRoleCarouselGroupMap;

    private Map<CarouselGroup, List<Carousel>> carouselGroupListMap;
    private final QueueTreeNodeRepository queueTreeNodeRepository;
    private final BuildMetricRepository buildMetricRepository;
    private final WorkProjectSeriesRepository workProjectSeriesRepository;
    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final UserRoleRepository userRoleRepository;
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final WorkSeriesBundleDeliveryRepository workSeriesBundleDeliveryRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final ProviderRoleRepository providerRoleRepository;
    private final WorkProjectSeriesNodeLinkRepository workProjectSeriesNodeLinkRepository;

    public BuildTimetableFromDatabase(QueueTreeNodeRepository queueTreeNodeRepository,
                                      BuildMetricRepository buildMetricRepository,
                                      WorkProjectSeriesRepository workProjectSeriesRepository,
                                      CycleSubspanJoinRepository cycleSubspanJoinRepository,
                                      KnowledgeLevelRepository knowledgeLevelRepository,
                                      ServiceCategoryRepository serviceCategoryRepository,
                                      WorkTaskTypeRepository workTaskTypeRepository,
                                      UserRoleRepository userRoleRepository,
                                      CarouselOrderItemRepository carouselOrderItemRepository,
                                      WorkSeriesBundleDeliveryRepository workSeriesBundleDeliveryRepository,
                                      OrganizationRepository organizationRepository,
                                      WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
                                      ProviderRoleRepository providerRoleRepository,
                                      WorkProjectSeriesNodeLinkRepository workProjectSeriesNodeLinkRepository) {

        this.queueTreeNodeRepository = queueTreeNodeRepository;
        this.buildMetricRepository = buildMetricRepository;
        this.workProjectSeriesRepository = workProjectSeriesRepository;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.userRoleRepository = userRoleRepository;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.workSeriesBundleDeliveryRepository = workSeriesBundleDeliveryRepository;
        this.organizationRepository = organizationRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.providerRoleRepository = providerRoleRepository;
        this.workProjectSeriesNodeLinkRepository = workProjectSeriesNodeLinkRepository;
    }



    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @Transactional
    public void buildTimetableFromDatabase() {

        logger.info("Starting buildTimetableFromDatabase");
        try {


            prepareBuild();

            boolean successfulBuild = doBuild();




            if (successfulBuild) {
                enrollStudents();
                manuallyCheckProductEnrollments();
                workProjectSeriesRepository.saveAllAndFlush(cycleRegistry.getAllLessonCycles());
            }

//            List<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks = buildMetric.getQueueTreeNodes().stream()
//                    .map(QueueTreeNode::getServiceProductCycleNodeLinks)
//                    .flatMap(Set::stream)
//                    .toList();

//            workProjectSeriesNodeLinkRepository.saveAll(workProjectSeriesNodeLinks);

//            queueTreeNodeRepository.saveAll(buildMetric.getQueueTreeNodes());

//            buildMetricRepository.saveAndFlush(buildMetric);

        } catch (Exception e) {
            logger.error(e.getMessage());
            e.printStackTrace();
        } finally {;
        }
    }

    private void manuallyCheckProductEnrollments() {
        Map<Party, List<WorkTaskSeriesUnitEnrollment>> collect = cycleRegistry.getAllLessonCycles().stream()
                .map(WorkProjectSeries::getServiceProductCycleEnrollments)
                .flatMap(List::stream)
                .map(WorkProjectSeriesEnrollment::getServiceProductEnrollments)
                .flatMap(Set::stream)
                .filter(serviceProductEnrollment -> serviceProductEnrollment.getSchedule().equals(this.schedule))
                .collect(Collectors.groupingBy(WorkTaskSeriesUnitEnrollment::getParty));
        for (List<WorkTaskSeriesUnitEnrollment> value : collect.values()) {
            Map<CycleSubspan, List<WorkTaskSeriesUnitEnrollment>> cycleSubspanListMap = value.stream().collect(Collectors.groupingBy(WorkTaskSeriesUnitEnrollment::getCycleSubspan));
            List<List<WorkTaskSeriesUnitEnrollment>> listOfViolations = cycleSubspanListMap.values().stream().filter(list -> list.size() > 1).toList();
            if (!listOfViolations.isEmpty())
                throw new IllegalStateException("Here it is!");
        }
    }

    private void enrollStudents() {
        Map<CarouselOption, CycleFactory> carouselOptionCycleFactoryMap = cycleFactoryRegistry.getCarouselOptionCycleFactoryMap();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelSet) {
            List<MultiLayerCycleBox> formGroupBoxes = cycleBoxCache.getAllBoxes().stream().filter(box -> box.getOwner().getName().contains(knowledgeLevel.getLevelOrdinal().toString())).toList();
            for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
                Set<AbstractCycleBox> childBoxes = formGroupBox.getChildBoxes();
                for (AbstractCycleBox childBox : childBoxes) {
                    Party owner = childBox.getOwner();
                    Optional<UserRole> first = userPartyRoleCarouselGroupMap.keySet().stream().filter(role -> role.getParty().equals(owner)).findFirst();
                    if (first.isEmpty()) continue;
                    UserRole userRole = first.get();
                    Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contentsIncludingParents = childBox.getCompletedCanTessellatesIncludingParents();

                    for (CanTessellate<CycleFactory, CycleWorkerGrouping> canTessellate : contentsIncludingParents) {
                        if (canTessellate instanceof CycleTessellatable cycleTessellatable) {
                            WorkProjectSeries workProjectSeries = cycleTessellatable.getServiceProductSeries();
                            WorkTaskType workTaskType = workProjectSeries.getServiceProductCycleSchema().getWorkTaskType();
                            if (workTaskType.getName().equals(AcademicConstants.CAROUSEL_WORK_TASK_TYPE)) {
                                CarouselCycleFactory carouselFactory = cycleFactoryRegistry.getFactories().stream().filter(cycleFactory -> cycleFactory.getServiceProductCycleSchema().getWorkTaskType().equals(workTaskType)).map(cycleFactory -> {
                                    if (cycleFactory instanceof CarouselCycleFactory carouselCycleFactory) return carouselCycleFactory;
                                    else throw new IllegalStateException("Should be a carousel factory...");
                                }).filter(carouselCycleFactory -> carouselCycleFactory.build().equals(workProjectSeries)).findFirst().orElseThrow();
                                Carousel carousel = carouselFactory.getCarousel();
                                Optional<CarouselOrderItem> orderOptional = carouselListMap.get(carousel).stream().filter(serviceProductSeriesOrderItem -> serviceProductSeriesOrderItem.getCarouselOrder().getUserPartyRole().equals(userRole)).findFirst();
                                if (orderOptional.isPresent()){
                                    CarouselOrderItem orderMatchedToUser = orderOptional.get();
                                    CarouselOption carouselOption = orderMatchedToUser.getCarouselOption();
                                    CycleFactory cycleFactory = carouselOptionCycleFactoryMap.get(carouselOption);
                                    WorkProjectSeries productCycle = cycleFactory.build();
                                    productCycle.addServiceUser(userRole);
                                }
                            } else {
                                workProjectSeries.addServiceUser(userRole);
                            }
                        }
                    }
                }
            }
        }
    }

    private void prepareBuild() {



        this.schedule = new Schedule(LocalDateTime.now());


//        List<CycleSubspanJoin> fromCycleSubspanJoin = Find.findAllCycleSubspanJoins(openSession);
        List<CycleSubspanJoin> fromCycleSubspanJoin = cycleSubspanJoinRepository.findAllWithGraph();


        // Fetch Academic Year Knowledge Level list.
//        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = Find.findKnowledgeLevelByServiceCategoryName(openSession, AcademicConstants.SECONDARY);
        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = knowledgeLevelRepository.findByServiceCategory_Name(AcademicConstants.SECONDARY);

        this.knowledgeLevelSet = new HashSet<>(knowledgeLevelByServiceCategoryName);
        // For each year group, fetch and map the Level to the Set of ProductTypes
//        Map<KnowledgeLevel, Set<WorkTaskType>> knowledgeLevelToWorkTaskTypesMap = Find.findWorkTaskTypesByKnowledgeLevel(openSession, new HashSet<>(knowledgeLevelByServiceCategoryName));
        Map<KnowledgeLevel, List<WorkTaskType>> knowledgeLevelToWorkTaskTypesMap = workTaskTypeRepository.findByKnowledgeLevelIn(knowledgeLevelByServiceCategoryName).stream().collect(Collectors.groupingBy(WorkTaskType::getKnowledgeLevel));

        Set<WorkTaskType> workTaskTypeSet = knowledgeLevelToWorkTaskTypesMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());

//        Map<WorkTaskType, Set<WorkProjectSeriesSchema>> workProjectSchemasByWorkTaskType = Find.findWorkProjectSchemasByWorkTaskType(openSession, workTaskTypeSet);
        Map<WorkTaskType, List<WorkProjectSeriesSchema>> workProjectSchemasByWorkTaskType = workProjectSeriesSchemaRepository.findByWorkTaskTypeIn(workTaskTypeSet).stream().collect(Collectors.groupingBy(WorkProjectSeriesSchema::getWorkTaskType));

//        List<UserRole> studentRoleList = Find.findStudentRoles(openSession);
        List<UserRole> studentRoleList = userRoleRepository.findByName(PartyAndRoleTypes.STUDENT_USER_ROLE_NAME);

        Set<UserRole> userRoles = new HashSet<>(studentRoleList);
        Set<Long> userRoleIds = userRoles.stream().map(UserRole::getId).collect(Collectors.toSet());

//        List<CarouselOrderItem> carouselOrderItemsFromUserRoleIds = Find.findServiceProductOrderItemsFromUserRoleIds(openSession, userRoleIds).stream().filter(CarouselOrderItem::isActive).toList();
        List<CarouselOrderItem> carouselOrderItemsFromUserRoleIds = carouselOrderItemRepository.findByCarouselOrder_ServiceUser_IdIn(userRoleIds);

        userPartyRoleCarouselGroupMap = new HashMap<>();
        Set<Carousel> carouselSet = new HashSet<>();
        for (CarouselOrderItem carouselOrderItemFromUserRoleId : carouselOrderItemsFromUserRoleIds) {
            CarouselOption carouselOption = carouselOrderItemFromUserRoleId.getCarouselOption();
            if (carouselOption == null) continue;
            Carousel carousel = carouselOption.getCarousel();
            carouselSet.add(carousel);
            userPartyRoleCarouselGroupMap.putIfAbsent(carouselOrderItemFromUserRoleId.getCarouselOrder().getUserPartyRole(), carousel.getCarouselGroup());
        }

//        List<Carousel> carouselList = openSession.createSelectionQuery("from Carousel ", Carousel.class).getResultList();
        List<Carousel> carouselList = carouselSet.stream().toList();

        carouselListMap = carouselOrderItemsFromUserRoleIds.stream().filter(CarouselOrderItem::isActive).filter(CarouselOrderItem::hasAssignedCarousel).collect(Collectors.groupingBy(CarouselOrderItem::getAssignedCarousel));

        this.carouselGroupListMap = carouselListMap.keySet().stream().collect(Collectors.groupingBy(Carousel::getCarouselGroup));


        timetableQuery = new TimetableQuery(fromCycleSubspanJoin);

        // constructor overloading allows specifying a single subject.
        courseCache = new JuddCourseCacheFromDatabase(knowledgeLevelToWorkTaskTypesMap, workProjectSchemasByWorkTaskType);
        cycleRegistry = new ServiceProductCycleCache();
        cycleBoxCache = new CycleBoxCache();


        // Generalised Workflow instantiation.
        CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(timetableQuery, cycleRegistry, courseCache, cycleBoxCache);
        juddCycleFactoryBuilder.setDefaultConstraintSetting(false);


        Groundworks groundworks = getGroundworks(carouselList, juddCycleFactoryBuilder);

        List<MultiLayerCycleBox> allBoxes = cycleBoxCache.getAllBoxes();


        /*
         * Here we can switch on and off different year groups from the allocation process.
         **/
        OrganizationHierarchyTaskQueueBuilder organizationHierarchyTaskQueueBuilder = new OrganizationHierarchyTaskQueueBuilder(
                cycleBoxCache,
                juddCycleFactoryBuilder.getCycleFactoryRegistry(),
                allBoxes
        );
        taskQueueBuilder = organizationHierarchyTaskQueueBuilder;
        for (KnowledgeLevel knowledgeLevel : this.knowledgeLevelSet) {
            groundworks.initializeAcademicLevel(knowledgeLevel);
            organizationHierarchyTaskQueueBuilder.addAcademicLevel(knowledgeLevel);
        }



        logMetrics(courseCache, juddCycleFactoryBuilder);


        cycleFactoryRegistry = juddCycleFactoryBuilder.getCycleFactoryRegistry();
    }

    @NotNull
    private Groundworks getGroundworks(List<Carousel> carouselList, CycleFactoryBuilder juddCycleFactoryBuilder) {
//        List<WorkSeriesBundleDelivery> bundleDeliveries = Find.workSeriesBundleDeliveries(openSession);
        List<WorkSeriesBundleDelivery> bundleDeliveries = workSeriesBundleDeliveryRepository.findAll();
        Map<Long, WorkSeriesBundleDelivery> collect = bundleDeliveries.stream().collect(Collectors.toMap(
                delivery -> delivery.getParty().getId(),
                Function.identity()
        ));
//        List<Organization> organizations = Find.organizationsById(openSession, collect.keySet());
        List<Organization> organizations = organizationRepository.findAllById(collect.keySet());

        Map<Long, Organization> longOrganizationMap = organizations.stream().collect(Collectors.toMap(
                Party::getId,
                Function.identity()
        ));
        Map<Organization, WorkSeriesBundleDelivery> organizationWorkSeriesBundleDeliveryMap = organizations.stream().collect(Collectors.toMap(
                Function.identity(),
                organization -> collect.get(organization.getId())
        ));
        Map<KnowledgeLevel, List<Organization>> knowledgeLevelListMap = new HashMap<>();
        knowledgeLevelSet.forEach(kl -> {
                    List<Organization> list = bundleDeliveries.stream()
                            .filter(delivery ->
                                    delivery.getSeriesSchemaBundle().getWorkSeriesBundleItems().stream()
                                            .anyMatch(item -> item.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeLevel().equals(kl)))
                            .map(WorkSeriesBundleDelivery::getParty)
                            .map(Party::getId)
                            .map(longOrganizationMap::get)
                            .toList();
                    knowledgeLevelListMap.put(kl, list);
                }
        );
        Map<WorkProjectSeriesSchema, Carousel> seriesSchemaCarouselMap = carouselList.stream().collect(Collectors.toMap(
                Carousel::getWorkProjectSeriesSchema,
                Function.identity()
        ));



//        WorkTaskType workTaskTypeIsCarousel = Find.findWorkTaskTypeByName(openSession, AcademicConstants.CAROUSEL_WORK_TASK_TYPE);
        WorkTaskType workTaskTypeIsCarousel = workTaskTypeRepository.findByName(AcademicConstants.CAROUSEL_WORK_TASK_TYPE);

        OrganizationToBoxAssigner organizationToBoxAssigner = new OrgToCycleBoxAssigner(timetableQuery, cycleBoxCache);

        return new GroundworksFromHierarchy(
                organizationWorkSeriesBundleDeliveryMap,
                organizationToBoxAssigner,
                juddCycleFactoryBuilder,
                knowledgeLevelListMap,
                seriesSchemaCarouselMap,
                workTaskTypeIsCarousel
        );
    }

    private boolean doBuild() {
        CycleBuildMetricExtractor cycleBuildMetricExtractor = new CycleBuildMetricExtractor();
        PreComputedQueueProcessor<CycleFactory, CycleWorkerGrouping, BuildMetric> preComputedQueueProcessor = new PreComputedQueueProcessor<>(taskQueueBuilder, cycleBuildMetricExtractor);

        Auction.AuctionState auctionState = preComputedQueueProcessor.processTaskBatchQueue(5, 600_000);

        buildMetric = preComputedQueueProcessor.getBuildMetric();

        buildMetric.setSchedule(schedule);

        List<WorkProjectSeries> allSeries = new ArrayList<>();

        if (auctionState == Auction.AuctionState.SUCCESS) {
            CompletedQueueBuilder completedQueueBuilder = new CompletedQueueBuilder(cycleBoxCache, cycleFactoryRegistry);
            List<WorkProjectSeries> list = this.knowledgeLevelSet
                    .stream()
                    .filter(knowledgeLevel -> INCLUDE_THESE_YEAR_GROUPS.contains(knowledgeLevel.getLevelOrdinal()))
                    .map(completedQueueBuilder::buildCompletedCyclesFromHierarchy)
                    .flatMap(List::stream)
                    .toList();
            allSeries.addAll(list);

            cycleRegistry.getAllLessonCycles().forEach(workProjectSeries -> workProjectSeries.setScheduleAllProducts(this.schedule));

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

    @Transactional
    public AllSubjectsContactTimeDTO getFullSchoolSummary() {
        try {

            prepareBuild();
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
                if (!key.getName().equals(AcademicConstants.CAROUSEL_WORK_TASK_TYPE)) {
                    long teachers = countProviderRolesForCategory(key);
                    Integer periods = entry.getValue();
                    double perTeacher = (double) periods / teachers;
                    responseList.add(new SubjectContactTimeDTO(key.getName(), periods, teachers, perTeacher));
                }
            }

            return new AllSubjectsContactTimeDTO(responseList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private long countProviderRolesForCategory(KnowledgeDomain key) {
        return providerRoleRepository.countByKnowledgeDomain(key);
//        return AcademicDataService.getPersonProvidersForCategory(openSession, key).size();
    }

    public NamedNumberRecord getSingleSubjectByYearGroupBreakdown(String knowledgeDomainName) {
        Map<KnowledgeLevel, List<CycleFactory>> yearGroupServiceCategoryListMap = cycleFactoryRegistry.getFactories()
                .stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getWorkTaskType().getKnowledgeDomain().getName().equalsIgnoreCase(knowledgeDomainName))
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
        try {
            prepareBuild();

            this.getAllSubjectCategories().forEach(
                    serviceProductCategory -> {
                        if (serviceProductCategory != null)
                            responseObject.add(getSingleSubjectByYearGroupBreakdown(serviceProductCategory.getName()));
                    });
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new RuntimeException(e);
        }

        return responseObject;
    }
}
