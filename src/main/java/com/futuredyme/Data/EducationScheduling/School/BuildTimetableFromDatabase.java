package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.SpanAllocation;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.graph.GraphSemantic;
import org.hibernate.graph.RootGraph;
import org.hibernate.query.criteria.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;
import static com.futuredyme.Sandbox.CoreTypes.AcademicTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;
import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

@Component
@Profile("build")
public class BuildTimetableFromDatabase {

    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    private final SessionFactory sessionFactory;

    public BuildTimetableFromDatabase(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */




    private void printDataOnConsole(CycleSubspanJoin cycleSubspanJoin) {
        System.out.println(cycleSubspanJoin.toString() + cycleSubspanJoin.getCycleSubspan() + cycleSubspanJoin.getCycleSubspanGroup());
    }

    @PostConstruct
    public void buildTimetableFromDatabase() {
        Session openSession = sessionFactory.openSession();
        HibernateCriteriaBuilder criteriaBuilder = sessionFactory.getCriteriaBuilder();
        Transaction tx = null;
        try {
            tx = openSession.beginTransaction();


            RootGraph<CycleSubspan> cycleSubspanRootGraph = openSession.createEntityGraph(CycleSubspan.class, EntityGraphNames.CYCLE_SUBSPANS_AND_TIME_SPANS_AND_PARENT_CYCLE);
            RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH);
            RootGraph<CycleSubspanGroup> cycleSubspanGroup = openSession.createEntityGraph(CycleSubspanGroup.class, "cycleSubspanGroup");

            List<CycleSubspan> fromCycleSubspan = openSession.createSelectionQuery("from CycleSubspan ", CycleSubspan.class).setEntityGraph(cycleSubspanRootGraph, GraphSemantic.FETCH).getResultList();
            List<CycleSubspanJoin> fromCycleSubspanJoin = openSession.createSelectionQuery("from CycleSubspanJoin ", CycleSubspanJoin.class).setEntityGraph(cycleSubspanJoinsGraph, GraphSemantic.FETCH).getResultList();
            List<CycleSubspanGroup> fromCycleSubspanGroup = openSession.createSelectionQuery("from CycleSubspanGroup ", CycleSubspanGroup.class).setEntityGraph(cycleSubspanGroup, GraphSemantic.FETCH).getResultList();

            if (fromCycleSubspan.isEmpty()) throw new IllegalStateException("No subspans found!");
            Cycle juddCycle = fromCycleSubspan.get(0).getParentCycle();


            List<ServiceProductCycleSchema> serviceProductCycleSchemaList = getFromServiceProductCycleSchema(openSession);
            List<UserPartyRole> studentRoleList = getStudentRoles(openSession);

            List<Carousel> carouselList = openSession.createSelectionQuery("from Carousel ", Carousel.class).getResultList();

            PersonCache personCache = new PersonCache(studentRoleList);

            // Judd Sandbox Data.
//            TimetableQuery timetableQuery = new TimetableQuery(juddCycle);
            TimetableQuery timetableQuery = new TimetableQuery(fromCycleSubspanJoin);

            CourseCache courseCache = new JuddCourseCacheFromDatabase(serviceProductCycleSchemaList); // constructor overloading allows specifying a single subject.
            ServiceProductCycleCache cycleRegistry = new ServiceProductCycleCache();
            CycleBoxCache cycleBoxCache = new CycleBoxCache();

            JuddFixedCycles juddFixedCycles = new JuddFixedCycles(courseCache, timetableQuery, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);
            juddBoxBuilder.setPersonRegistryReadOnly(personCache);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(timetableQuery, cycleRegistry, courseCache, juddFixedCycles, cycleBoxCache);
            juddCycleFactoryBuilder.setDefaultConstraintSetting(true);


            Groundworks groundworks = new GroundworksByAcademicLevelOnly.Builder()
                    .setCycleBoxBuilder(juddBoxBuilder)
                    .setCycleFactoryBuilder(juddCycleFactoryBuilder)
                    .setUserList(studentRoleList)
                    .setCarouselList(carouselList)
                    .build();
            Set<Integer> integers = Set.of(7, 8, 9, 10, 11, 12, 13);


            Map<UserPartyRole, List<ServiceProductCycleSchema>> allElectives = new HashMap<>();

            /*
             * Here we can switch on and off different year groups from the allocation process.
             **/
            TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());
            for (int i = 7; i < 14; i++) {
                ServiceProductCategory yearGroupProductCategory = courseCache.getYearGroupProductCategory(i);
                groundworks.initializeAcademicLevel(yearGroupProductCategory);
                taskQueueBuilder.addAcademicLevel(yearGroupProductCategory);
            }


            printMetricsToConsole(courseCache, juddCycleFactoryBuilder);

            PreComputedQueueSchoolBuilder preComputedQueueSchoolBuilder = new PreComputedQueueSchoolBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry(), cycleRegistry, personCache, taskQueueBuilder);

            AllocationAuction.AuctionState auctionState = preComputedQueueSchoolBuilder.processTaskBatchQueue();

            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                personCache.getAcademicLevelYearGroupSet()
                        .stream()
                        .filter(serviceProductGroup -> integers.contains(getYearGroupInt(serviceProductGroup)))
                        .forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);
//                personCache.getAllEntries().stream().filter(person -> integers.contains(getYearGroupInt(personCache.getCurrentAcademicLevel(person)))).forEach(preComputedQueueSchoolBuilder::enrollPerson);
            }


            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycle), cycleRegistry);
                Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
            }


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

    private static List<UserPartyRole> getStudentRoles(Session openSession) {
        RootGraph<UserPartyRole> userPartyRoleGraph = openSession.createEntityGraph(UserPartyRole.class, "userPartyRole");
        return openSession.createSelectionQuery("from UserPartyRole upr " +
                        "where upr.roleName = :studentRoleName", UserPartyRole.class)
                .setParameter("studentRoleName", PartyTypes.STUDENT_USER_ROLE_NAME)
                .setEntityGraph(userPartyRoleGraph, GraphSemantic.FETCH)
                .getResultList();
    }

    private static List<ServiceProductCycleSchema> getFromServiceProductCycleSchema(Session openSession) {
        RootGraph<ServiceProductTypeClosure> closureGraph = openSession.createEntityGraph(ServiceProductTypeClosure.class, EntityGraphNames.SERVICE_PRODUCT_TYPE_CLOSURE);
        RootGraph<ServiceProductType> productTypeRootGraph = openSession.createEntityGraph(ServiceProductType.class, EntityGraphNames.SERVICE_PRODUCT_TYPE);
        RootGraph<SpanAllocation> spanAllocationRootGraph = openSession.createEntityGraph(SpanAllocation.class, EntityGraphNames.SPAN_ALLOCATION);
        RootGraph<ServiceProductCycleSchema> cycleSchemaRootGraph = openSession.createEntityGraph(ServiceProductCycleSchema.class, EntityGraphNames.SERVICE_PRODUCT_CYCLE_SCHEMA);

        List<ServiceProductTypeClosure> fromServiceProductTypeClosure = openSession.createSelectionQuery("from ServiceProductTypeClosure", ServiceProductTypeClosure.class).setEntityGraph(closureGraph, GraphSemantic.FETCH).getResultList();
        List<ServiceProductType> fromServiceProductType = openSession.createSelectionQuery("from ServiceProductType ", ServiceProductType.class).setEntityGraph(productTypeRootGraph, GraphSemantic.FETCH).getResultList();
        List<SpanAllocation> spanAllocationList = openSession.createSelectionQuery("from SpanAllocation ", SpanAllocation.class).setEntityGraph(spanAllocationRootGraph, GraphSemantic.FETCH).getResultList();


        return openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).setEntityGraph(cycleSchemaRootGraph, GraphSemantic.FETCH).getResultList();
    }

    private static Cycle getCycle(Session openSession) {
        RootGraph<CycleSubspan> cycleSubspanRootGraph = openSession.createEntityGraph(CycleSubspan.class, EntityGraphNames.CYCLE_SUBSPANS_AND_TIME_SPANS_AND_PARENT_CYCLE);
        RootGraph<CycleSubspanJoin> cycleSubspanJoinsGraph = openSession.createEntityGraph(CycleSubspanJoin.class, EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH);
        RootGraph<CycleSubspanGroup> cycleSubspanGroup = openSession.createEntityGraph(CycleSubspanGroup.class, "cycleSubspanGroup");

        List<CycleSubspan> fromCycleSubspan = openSession.createSelectionQuery("from CycleSubspan ", CycleSubspan.class).setEntityGraph(cycleSubspanRootGraph, GraphSemantic.FETCH).getResultList();
        List<CycleSubspanJoin> fromCycleSubspanJoin = openSession.createSelectionQuery("from CycleSubspanJoin ", CycleSubspanJoin.class).setEntityGraph(cycleSubspanJoinsGraph, GraphSemantic.FETCH).getResultList();
        List<CycleSubspanGroup> fromCycleSubspanGroup = openSession.createSelectionQuery("from CycleSubspanGroup ", CycleSubspanGroup.class).setEntityGraph(cycleSubspanGroup, GraphSemantic.FETCH).getResultList();

        if (fromCycleSubspan.isEmpty()) throw new IllegalStateException("No subspans found!");
        return fromCycleSubspan.get(0).getParentCycle();
    }

    private static void printMetricsToConsole(CourseCache courseCache, CycleFactoryBuilder juddCycleFactoryBuilder) {
        Set<ServiceProductCategory> allSubjects = courseCache.getAllSubjects();

        int grandTotal = 0;

        for (Map.Entry<ServiceProductCategory, Integer> entry : allSubjects.stream().collect(Collectors.toMap(
                Function.identity(),
                subject -> ResourceMetrics.countSubjectPeriodRequirements(juddCycleFactoryBuilder.getCycleFactoryRegistry(), subject)
        )).entrySet()) {
            ServiceProductCategory key = entry.getKey();
            if (!key.getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) {
                Integer value = entry.getValue();
                grandTotal += value;
                System.out.println(key.getName() + " -- " + value + " -- requirements for venue period consumption.");
            }
        }

        System.out.println("\n\nGrand total of period requirements over the two-week cycle: " + grandTotal + "\n\n");
    }

    private static List<Carousel> getCarousels(ServiceProductCategory academicLevelAsSpg, Session openSession) {
        return  ElectiveService.getCarouselsForScheduling(openSession, academicLevelAsSpg);

    }




}
