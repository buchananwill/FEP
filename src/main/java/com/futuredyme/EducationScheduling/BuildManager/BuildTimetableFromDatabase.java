package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.EducationScheduling.Boxes.BoxTools.OrgToCycleBoxAssigner;
import com.futuredyme.EducationScheduling.Boxes.BoxTools.OrganizationToBoxAssigner;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Carousel.CarouselWorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.*;
import com.futuredyme.Entities.Metrics.*;
import com.futuredyme.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.ServiceLayers.Repositories.WorkSeriesBundleAssignmentRepository;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesRepository;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.Dto.Bespoke.AllSubjectsContactTimeDTO;
import com.futuredyme.Dto.Bespoke.SubjectContactTimeDTO;
import com.futuredyme.Dto.Generic.Utility.NamedNumberRecord;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.EducationScheduling.DataAnalysis.ResourceMetrics.extractMapFromKnowledgeLevel;
import static com.futuredyme.EducationScheduling.DataAnalysis.ResourceMetrics.getStringIntegerMap;

@Component
@Scope("prototype")
public class BuildTimetableFromDatabase {

    private static final Logger logger = LoggerFactory.getLogger(BuildTimetableFromDatabase.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    public static final int TIME_OUT_IN_MS_DEFAULT = 30_000;

    private Schedule schedule;

    private CycleBoxCache cycleBoxCache;
    private CycleFactoryRegistryReadOnly cycleFactoryRegistry;
    private WorkProjectSeriesCache cycleRegistry;

    private Set<KnowledgeLevel> knowledgeLevelSet;
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private TimetableQuery timetableQuery;
    private CourseCache courseCache;
    private BuildMetric buildMetric;
    private Map<Carousel, List<CarouselOrderItem>> carouselListMap;

    private Map<UserRole, CarouselGroup> userPartyCarouselGroupMap;

    private final WorkProjectSeriesRepository workProjectSeriesRepository;
    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final WorkTaskTypeRepository workTaskTypeRepository;
    private final UserRoleRepository userRoleRepository;
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final ProviderRoleRepository providerRoleRepository;
    private final BuildMetricRepository buildMetricRepository;
    private final ScheduleRepository scheduleRepository;

    private WorkProjectSeriesSchemaBandwidthLimitSource workProjectSeriesSchemaBandwidthLimitSource = null;

    public BuildTimetableFromDatabase(WorkProjectSeriesRepository workProjectSeriesRepository,
                                      CycleSubspanJoinRepository cycleSubspanJoinRepository,
                                      KnowledgeLevelRepository knowledgeLevelRepository,
                                      WorkTaskTypeRepository workTaskTypeRepository,
                                      UserRoleRepository userRoleRepository,
                                      CarouselOrderItemRepository carouselOrderItemRepository,
                                      WorkSeriesBundleAssignmentRepository workSeriesBundleAssignmentRepository,
                                      OrganizationRepository organizationRepository,
                                      WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
                                      ProviderRoleRepository providerRoleRepository,
                                      BuildMetricRepository buildMetricRepository,
                                      ScheduleRepository scheduleRepository) {

        this.workProjectSeriesRepository = workProjectSeriesRepository;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.workTaskTypeRepository = workTaskTypeRepository;
        this.userRoleRepository = userRoleRepository;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.workSeriesBundleAssignmentRepository = workSeriesBundleAssignmentRepository;
        this.organizationRepository = organizationRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.providerRoleRepository = providerRoleRepository;
        this.buildMetricRepository = buildMetricRepository;
        this.scheduleRepository = scheduleRepository;
    }



    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @Transactional(timeout = 1200)
    public Boolean buildTimetableFromDatabase() {
        boolean result = false;
        logger.info("Starting buildTimetableFromDatabase");
        try {
            prepareBuild();

            BuildMetric buildMetric = doBuild();

            if (buildMetric.getFinalState().equals(Auction.AuctionState.SUCCESS)) {
                enrollStudents();
                manuallyCheckProductEnrollments();
                workProjectSeriesRepository.saveAll(cycleRegistry.getWorkProjectSeriesSet());
                result = true;
            }

            buildMetricRepository.saveAndFlush(buildMetric);


        } catch (Exception e) {
            logger.error(e.getMessage());
            e.printStackTrace();
        } finally {;
        }
            return result;
    }

    private void manuallyCheckProductEnrollments() {
        Map<Party, List<WorkTaskSeriesUnitEnrollment>> collect = cycleRegistry.getWorkProjectSeriesSet().stream()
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
        Map<CarouselOption, WorkProjectSeriesFactory> carouselOptionCycleFactoryMap = cycleFactoryRegistry.getCarouselOptionCycleFactoryMap();

        for (KnowledgeLevel knowledgeLevel : knowledgeLevelSet) {
            List<NoOverlapDomainBox> formGroupBoxes = cycleBoxCache.getAllBoxes().stream().filter(box -> box.getOwner().getName().contains(knowledgeLevel.getLevelOrdinal().toString())).toList();
            for (NoOverlapDomainBox formGroupBox : formGroupBoxes) {
                Set<NoOverlapDomainBox> childBoxes = formGroupBox.getChildBoxes();
                for (NoOverlapDomainBox childBox : childBoxes) {
                    Party owner = childBox.getOwner();
                    Optional<UserRole> first = userPartyCarouselGroupMap.keySet().stream().filter(role -> role.getParty().equals(owner)).findFirst();
                    if (first.isEmpty()) continue;
                    UserRole userRole = first.get();
                    Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> contentsIncludingParents = childBox.getCompletedCanTessellatesIncludingParents();

                    for (CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate : contentsIncludingParents) {
                        if (canTessellate instanceof CycleTessellatable cycleTessellatable) {
                            WorkProjectSeries workProjectSeries = cycleTessellatable.getServiceProductSeries();
                            WorkTaskType workTaskType = workProjectSeries.getServiceProductCycleSchema().getWorkTaskType();
                            if (workTaskType.getName().equals(AcademicConstants.CAROUSEL_WORK_TASK_TYPE)) {
                                CarouselWorkProjectSeriesFactory carouselFactory = cycleFactoryRegistry.getFactories().stream().filter(cycleFactory -> cycleFactory.getWorkProjectSeriesSchema().getWorkTaskType().equals(workTaskType)).map(cycleFactory -> {
                                    if (cycleFactory instanceof CarouselWorkProjectSeriesFactory carouselCycleFactory) return carouselCycleFactory;
                                    else throw new IllegalStateException("Should be a carousel factory...");
                                }).filter(carouselCycleFactory -> carouselCycleFactory.build().equals(workProjectSeries)).findFirst().orElseThrow();
                                Carousel carousel = carouselFactory.getCarousel();
                                Optional<CarouselOrderItem> orderOptional = carouselListMap.get(carousel).stream().filter(serviceProductSeriesOrderItem -> serviceProductSeriesOrderItem.getCarouselOrder().getUserRole().equals(userRole)).findFirst();
                                if (orderOptional.isPresent()){
                                    CarouselOrderItem orderMatchedToUser = orderOptional.get();
                                    CarouselOption carouselOption = orderMatchedToUser.getCarouselOption();
                                    WorkProjectSeriesFactory workProjectSeriesFactory = carouselOptionCycleFactoryMap.get(carouselOption);
                                    WorkProjectSeries productCycle = workProjectSeriesFactory.build();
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

        scheduleRepository.save(schedule);

        List<CycleSubspanJoin> fromCycleSubspanJoin = cycleSubspanJoinRepository.findAllWithGraph();


        // Fetch Academic Year Knowledge Level list.

        List<KnowledgeLevel> knowledgeLevelByServiceCategoryName = knowledgeLevelRepository.findByServiceCategory_Name(AcademicConstants.SECONDARY);

        this.knowledgeLevelSet = new HashSet<>(knowledgeLevelByServiceCategoryName);
        // For each year group, fetch and map the Level to the Set of ProductTypes

        Map<KnowledgeLevel, List<WorkTaskType>> knowledgeLevelToWorkTaskTypesMap = workTaskTypeRepository.findByKnowledgeLevelIn(knowledgeLevelByServiceCategoryName).stream().collect(Collectors.groupingBy(WorkTaskType::getKnowledgeLevel));

        Set<WorkTaskType> workTaskTypeSet = knowledgeLevelToWorkTaskTypesMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());


        Map<WorkTaskType, List<WorkProjectSeriesSchema>> workProjectSchemasByWorkTaskType = workProjectSeriesSchemaRepository.findByWorkTaskTypeIn(workTaskTypeSet).stream().collect(Collectors.groupingBy(WorkProjectSeriesSchema::getWorkTaskType));


        List<UserRole> studentRoleList = userRoleRepository.findByName(PartyAndRoleTypes.STUDENT_USER_ROLE_TYPE_NAME);

        Set<UserRole> userRoles = new HashSet<>(studentRoleList);
        Set<Long> userRoleIds = userRoles.stream().map(UserRole::getId).collect(Collectors.toSet());


        List<CarouselOrderItem> carouselOrderItemsFromUserRoleIds = carouselOrderItemRepository.findByCarouselOrder_UserRole_IdIn(userRoleIds);

        userPartyCarouselGroupMap = new HashMap<>();
        Set<Carousel> carouselSet = new HashSet<>();
        for (CarouselOrderItem carouselOrderItemFromUserRoleId : carouselOrderItemsFromUserRoleIds) {
            CarouselOption carouselOption = carouselOrderItemFromUserRoleId.getCarouselOption();
            if (carouselOption == null) continue;
            Carousel carousel = carouselOption.getCarousel();
            carouselSet.add(carousel);
            userPartyCarouselGroupMap.putIfAbsent(carouselOrderItemFromUserRoleId.getCarouselOrder().getUserRole(), carousel.getCarouselGroup());
        }


        List<Carousel> carouselList = carouselSet.stream().toList();

        carouselListMap = carouselOrderItemsFromUserRoleIds.stream().filter(CarouselOrderItem::isActive).filter(CarouselOrderItem::hasAssignedCarousel).collect(Collectors.groupingBy(CarouselOrderItem::getAssignedCarousel));


        timetableQuery = new TimetableQuery(fromCycleSubspanJoin);

        // constructor overloading allows specifying a single subject.
        courseCache = new JuddCourseCacheFromDatabase(knowledgeLevelToWorkTaskTypesMap, workProjectSchemasByWorkTaskType);
        cycleRegistry = new WorkProjectSeriesCache();
        cycleBoxCache = new CycleBoxCache();


        // Generalised Workflow instantiation.
        CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(timetableQuery, cycleRegistry, courseCache, schedule, workProjectSeriesSchemaBandwidthLimitSource);
        juddCycleFactoryBuilder.setDefaultConstraintSetting(true); // Putting back to constraints to see if it can build a timetable still.


        Groundworks groundworks = getGroundworks(carouselList, juddCycleFactoryBuilder);

        List<NoOverlapDomainBox> allBoxes = cycleBoxCache.getAllBoxes();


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

        juddCycleFactoryBuilder.saveCycles(workProjectSeriesRepository);

        cycleFactoryRegistry = juddCycleFactoryBuilder.getCycleFactoryRegistry();
    }

    @NotNull
    private Groundworks getGroundworks(List<Carousel> carouselList, CycleFactoryBuilder juddCycleFactoryBuilder) {

        List<WorkSeriesBundleAssignment> bundleDeliveries = workSeriesBundleAssignmentRepository.findAll();
        Map<Long, WorkSeriesBundleAssignment> collect = bundleDeliveries.stream().collect(Collectors.toMap(
                delivery -> delivery.getOrganization().getId(),
                Function.identity()
        ));

        List<Organization> organizations = organizationRepository.findAllById(collect.keySet());

        Map<Long, Organization> longOrganizationMap = organizations.stream().collect(Collectors.toMap(
                Party::getId,
                Function.identity()
        ));
        Map<Organization, WorkSeriesBundleAssignment> organizationWorkSeriesBundleDeliveryMap = organizations.stream().collect(Collectors.toMap(
                Function.identity(),
                organization -> collect.get(organization.getId())
        ));
        Map<KnowledgeLevel, List<Organization>> knowledgeLevelListMap = new HashMap<>();
        knowledgeLevelSet.forEach(kl -> {
                    List<Organization> list = bundleDeliveries.stream()
                            .filter(delivery ->
                                    delivery.getSeriesSchemaBundle().getWorkSeriesBundleItems().stream()
                                            .anyMatch(item -> item.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeLevel().equals(kl)))
                            .map(WorkSeriesBundleAssignment::getOrganization)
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

    private BuildMetric doBuild() {
        CycleBuildMetricExtractor cycleBuildMetricExtractor = new CycleBuildMetricExtractor();
        PreComputedQueueProcessor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> preComputedQueueProcessor = new PreComputedQueueProcessor<>(taskQueueBuilder, cycleBuildMetricExtractor);
        buildMetric = preComputedQueueProcessor.getBuildMetric();
        buildMetric.setSchedule(schedule);

        Auction.AuctionState auctionState = preComputedQueueProcessor.processTaskBatchQueue(5, TIME_OUT_IN_MS_DEFAULT);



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



            Benchmark.benchmarkFacultySizeEfficiency(timetableQuery, cycleRegistry);
            Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);


        }

        return buildMetric;

    }

    private static void logMetrics(CourseCache courseCache, CycleFactoryBuilder juddCycleFactoryBuilder) {
        Set<KnowledgeDomain> allSubjects = courseCache.getAllSubjects();
        Map<WorkTaskTypeBandwidthToken, List<WorkProjectSeriesFactory>> bandwidthTokenToFactoryListMap = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().collect(Collectors.groupingBy(WorkProjectSeriesFactory::getCategoryBandwidthToken));
        Map<KnowledgeDomain, List<WorkTaskTypeBandwidthToken>> tokensByKnowledgeDomain = juddCycleFactoryBuilder.getCycleFactoryRegistry().getFactories().stream().map(WorkProjectSeriesFactory::getCategoryBandwidthToken).collect(Collectors.groupingBy(WorkTaskTypeBandwidthToken::getKnowledgeDomain));

        int grandTotal = 0;

        Map<WorkTaskTypeBandwidthToken, Integer> tokenToIntegerMap = new HashMap<>();



        for (WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken : bandwidthTokenToFactoryListMap.keySet()) {
            List<WorkProjectSeriesFactory> cycleFactories = bandwidthTokenToFactoryListMap.get(workTaskTypeBandwidthToken);
            if (!cycleFactories.isEmpty()) {
                WorkProjectSeriesFactory workProjectSeriesFactory = cycleFactories.get(0);
                List<DeliveryAllocation> deliveryAllocations = workProjectSeriesFactory.getWorkProjectSeriesSchema().getDeliveryAllocations();
                int sum = deliveryAllocations.stream().mapToInt(deliveryAllocation -> deliveryAllocation.getCount() * deliveryAllocation.getSize()).sum();
                tokenToIntegerMap.put(workTaskTypeBandwidthToken, sum);
            }
        }


        for (KnowledgeDomain knowledgeDomain : allSubjects) {
            List<WorkTaskTypeBandwidthToken> workTaskTypeBandwidthTokens = tokensByKnowledgeDomain.get(knowledgeDomain);
            if (workTaskTypeBandwidthTokens == null || workTaskTypeBandwidthTokens.isEmpty()) continue;
            int totalThisDomain = 0;
            for (WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken : workTaskTypeBandwidthTokens) {
                totalThisDomain += tokenToIntegerMap.get(workTaskTypeBandwidthToken);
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
                        Set<WorkProjectSeriesFactory> factories = cycleFactoryRegistry.getFactories(subject);
                        Map<WorkTaskTypeBandwidthToken, Integer> tokenIntegerMap = new HashMap<>();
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
        Map<KnowledgeLevel, List<WorkProjectSeriesFactory>> yearGroupServiceCategoryListMap = cycleFactoryRegistry.getFactories()
                .stream()
                .filter(cycleFactory -> cycleFactory.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain().getName().equalsIgnoreCase(knowledgeDomainName))
                .collect(Collectors.groupingBy(cycleFactory -> cycleFactory.getWorkProjectSeriesSchema().getKnowledgeLevel()));

        Map<String, Map<WorkTaskTypeBandwidthToken, Integer>> yearGroupProductCategoryBandwidthTokenIntegerMap = new HashMap<>();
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

    public void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkProjectSeriesSchemaBandwidthLimitSource workProjectSeriesSchemaBandwidthLimitSource) {
        this.workProjectSeriesSchemaBandwidthLimitSource = workProjectSeriesSchemaBandwidthLimitSource;
    }
}
