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
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.*;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Sandbox.CoreTypes.PartyTypes;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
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



    @PostConstruct
    public void buildTimetableFromDatabase() {
        Session openSession = sessionFactory.openSession();
        HibernateCriteriaBuilder criteriaBuilder = sessionFactory.getCriteriaBuilder();
        Transaction tx = null;
        try {
            tx = openSession.beginTransaction();

            // Data Fetching
//            Cycle juddCycleQuery = openSession.createSelectionQuery("from Cycle c " +
//                    "join CycleSubspan css on css.parentCycle = c " +
//                    "join CycleSubspanJoin csj on csj.cycleSubspan = css " +
//                    "join CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
//                    "join TimeSpan ts on css.timeSpan = ts " +
//                    "join TimeDivision tde on ts.endTime = tde " +
//                    "join TimeDivision tds on ts.startTime = tds "
//                    , Cycle.class).getSingleResult();

//            RootGraph<Cycle> entityGraph = openSession.createEntityGraph(Cycle.class, "completeCycleModel");
//            Cycle juddCycleQuery = openSession.byId(Cycle.class).withLoadGraph(entityGraph).load(1);

//            Cycle juddCycleQuery = openSession.createQuery("select c from Cycle c " +
//                            "join fetch CycleSubspan css on css.parentCycle = c " +
//                            "join fetch CycleSubspanJoin csj on csj.cycleSubspan = css " +
//                            "join fetch CycleSubspanGroup csg on csj.cycleSubspanGroup = csg " +
//                            "join fetch TimeSpan ts on css.timeSpan = ts " +
//                            "join fetch TimeDivision tds on ts.startTimeDivision = tds " +
//                            "join fetch TimeDivision tde on ts.endTimeDivision = tde "
//                            , Cycle.class)
//                    .uniqueResult();

            JpaCriteriaQuery<Cycle> cycleQuery = criteriaBuilder.createQuery(Cycle.class);
            JpaRoot<Cycle> cycleJpaRoot = cycleQuery.from(Cycle.class);
            JpaFetch<Object, Object> cycleSubspans = cycleJpaRoot.fetch("cycleSubspans", JoinType.LEFT);
            JpaFetch<Object, Object> cycleSubspanJoins = cycleSubspans.fetch("cycleSubspanJoins", JoinType.LEFT);
            JpaFetch<Object, Object> cycleSubspanGroup = cycleSubspanJoins.fetch("cycleSubspanGroup", JoinType.LEFT);
            JpaFetch<Object, Object> joinStart = cycleSubspans.fetch("timeSpan", JoinType.LEFT).fetch("startTimeDivision", JoinType.LEFT);
            JpaFetch<Object, Object> joinEnd = cycleSubspans.fetch("timeSpan", JoinType.LEFT).fetch("endTimeDivision", JoinType.LEFT);

            cycleQuery.select(cycleJpaRoot);
//                    cycleSubspans.get("timeSpan"),
//                    cycleSubspans.get("cycleSubspanJoins"),
//                    cycleSubspanJoins.get("cycleSubspanGroup"),
//                    cycleSubspanGroup.get("cycleSubspanJoins"),
//                    joinStart.get("instant"),
//                    joinEnd.get("instant")
//                    ));

            Cycle juddCycleQuery = openSession.createSelectionQuery(cycleQuery).getSingleResult();


            List<ServiceProductCycleSchema> serviceProductCycleSchemaList = openSession.createSelectionQuery("from ServiceProductCycleSchema ", ServiceProductCycleSchema.class).getResultList();
            List<UserPartyRole> studentRoleList = openSession.createSelectionQuery("from UserPartyRole upr " +
                            "where upr.roleName = :studentRoleName", UserPartyRole.class)
                    .setParameter("studentRoleName", PartyTypes.STUDENT_USER_ROLE_NAME)
                    .getResultList();
            List<Carousel> carouselList = openSession.createSelectionQuery("from Carousel ", Carousel.class).getResultList();

            PersonCache personCache = new PersonCache(studentRoleList);

            // Judd Sandbox Data.
            TimetableQuery timetableQuery = new TimetableQuery(juddCycleQuery);

            CourseCache courseCache = new JuddCourseCacheFromDatabase(serviceProductCycleSchemaList); // constructor overloading allows specifying a single subject.
            ServiceProductCycleCache cycleRegistry = new ServiceProductCycleCache();
            CycleBoxCache cycleBoxCache = new CycleBoxCache();

            JuddFixedCycles juddFixedCycles = new JuddFixedCycles(courseCache, juddCycleQuery, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);
            juddBoxBuilder.setPersonRegistryReadOnly(personCache);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleQuery, cycleRegistry, courseCache, juddFixedCycles, cycleBoxCache);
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
            for (int i = 13; i > 6; i--) {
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
                Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleQuery), cycleRegistry);
                Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
            }


        persistEntityList(openSession, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
        openSession.flush();


            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            openSession.close();
        }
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
