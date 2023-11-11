package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.Benchmark;
import com.futuredyme.Data.EducationScheduling.DataAnalysis.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.ServiceLayers.HibernateDatabaseAccess;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase;
import com.futuredyme.Sandbox.JuddFixedCycles;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.PhysicalEntities.TestPersistence.persistEntityList;
import static com.futuredyme.Sandbox.CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;
import static com.futuredyme.Sandbox.JuddCoursePresetsFromDatabase.getYearGroupInt;

public class Main {

    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */

    public static void main(String[] args) {


        try (SessionFactory updateSessionFactory = HibernateDatabaseAccess.getUpdateSessionFactory(); Session openSession = updateSessionFactory.openSession()) {
            buildTimetableFromDatabase(openSession);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private static void buildTimetableFromDatabase(Session openSession) {
        Transaction tx = null;
        try {
            tx = openSession.beginTransaction();

            PersonCache personCache = new PersonCache(openSession);

            // Judd Sandbox Data.
            Cycle juddCycleSchema = openSession.createSelectionQuery("from Cycle", Cycle.class).getSingleResult();
            TimetableQuery timetableQuery = new TimetableQuery(juddCycleSchema);
            CoursePresets coursePresets = new JuddCoursePresetsFromDatabase(openSession); // constructor overloading allows specifying a single subject.
            ServiceProductCycleCache cycleRegistry = new ServiceProductCycleCache();
            CycleBoxCache cycleBoxCache = new CycleBoxCache();

            JuddFixedCycles juddFixedCycles = new JuddFixedCycles(coursePresets, juddCycleSchema, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);
            juddBoxBuilder.setPersonRegistryReadOnly(personCache);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleSchema, cycleRegistry, coursePresets, juddFixedCycles, cycleBoxCache);
            juddCycleFactoryBuilder.setDefaultConstraintSetting(true);


            Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);
            Set<Integer> integers = Set.of(7, 8, 9, 10, 11, 12, 13);

            Map<Integer, ServiceProductCategory> integerYearGroupProductCategoryMap = integers.stream().collect(Collectors.toMap(
                    Function.identity(),
                    integer -> personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(spg -> spg.getName().contains(integer.toString())).findFirst().orElseThrow(IllegalArgumentException::new))
            );

            List<Carousel> electiveChoices13 = getCarousels(integerYearGroupProductCategoryMap.get(13), openSession);
            List<Carousel> electiveChoices12 = getCarousels(integerYearGroupProductCategoryMap.get(12), openSession);
            List<Carousel> electiveChoices11 = getCarousels(integerYearGroupProductCategoryMap.get(11), openSession);
            List<Carousel> electiveChoices10 = getCarousels(integerYearGroupProductCategoryMap.get(10), openSession);
            List<Carousel> electiveChoices9 = getCarousels(integerYearGroupProductCategoryMap.get(9), openSession);

            Map<UserPartyRole, List<ServiceProductCycleSchema>> allElectives = new HashMap<>();

            /*
             * Here we can switch on and off different year groups from the allocation process.
             **/
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(13), coursePresets.getYearGroupProductCategory(13), electiveChoices13, 20);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(12), coursePresets.getYearGroupProductCategory(12), electiveChoices12, 20);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(11), coursePresets.getYearGroupProductCategory(11), electiveChoices11, 30);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(10), coursePresets.getYearGroupProductCategory(10), electiveChoices10, 30);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(9), coursePresets.getYearGroupProductCategory(9), electiveChoices9, 30);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(8), coursePresets.getYearGroupProductCategory(8), new ArrayList<>(), 30);
            groundworks.initializeAcademicLevel(personCache.serviceUserRolesInYear(7), coursePresets.getYearGroupProductCategory(7), new ArrayList<>(), 30);

            TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());


            personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(serviceProductGroup -> integers.contains(getYearGroupInt(serviceProductGroup))).forEach(taskQueueBuilder::addAcademicLevel);

            Set<ServiceProductCategory> allSubjects = coursePresets.getAllSubjects();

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

            PreComputedQueueSchoolBuilder preComputedQueueSchoolBuilder = new PreComputedQueueSchoolBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry(), cycleRegistry, personCache, taskQueueBuilder);
            preComputedQueueSchoolBuilder.setPersonToElectivesMap(allElectives);

            AllocationAuction.AuctionState auctionState = preComputedQueueSchoolBuilder.processTaskBatchQueue();

            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                personCache.getAcademicLevelYearGroupMap().keySet()
                        .stream()
                        .filter(serviceProductGroup -> integers.contains(getYearGroupInt(serviceProductGroup)))
                        .forEach(preComputedQueueSchoolBuilder::buildCompletedCycles);
//                personCache.getAllEntries().stream().filter(person -> integers.contains(getYearGroupInt(personCache.getCurrentAcademicLevel(person)))).forEach(preComputedQueueSchoolBuilder::enrollPerson);
            }


            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleSchema), cycleRegistry);
                Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
            }


        persistEntityList(openSession, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
        openSession.flush();


            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        }
    }

    private static List<Carousel> getCarousels(ServiceProductCategory academicLevelAsSpg, Session openSession) {
        return  ElectiveService.getCarouselsForScheduling(openSession, academicLevelAsSpg);

    }




}
