package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxBuilder;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.Builders.PreComputedQueueSchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.Builders.GroundworksByAcademicLevelOnly;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.EducationScheduling.School.ResourceMetrics;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder.ServiceProductCycleOrder;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PersonCache;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.REST.AcademicScheduling.Services.ElectiveService;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Data.HibernateDatabaseAccess;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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

        UISetup.initLAF();

        Session openSession = HibernateDatabaseAccess.getUpdateSessionFactory().openSession();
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
            ServiceProductCategory singleSubject = coursePresets.getAllSubjects().stream().filter(academicSubject -> academicSubject.getName().equalsIgnoreCase("maths")).distinct().findFirst().orElseThrow(() -> new IllegalArgumentException("Subject not found"));

            JuddFixedCycles juddFixedCycles = new JuddFixedCycles(coursePresets, juddCycleSchema, cycleRegistry); // TODO handle fixed courses differently to avoid null exceptions when building only a single subject.

            // Generalised Workflow instantiation.
            CycleBoxBuilder juddBoxBuilder = new CycleBoxBuilder(timetableQuery, cycleBoxCache);
            juddBoxBuilder.setPersonRegistryReadOnly(personCache);
            CycleFactoryBuilder juddCycleFactoryBuilder = new CycleFactoryBuilder(juddCycleSchema, cycleRegistry, coursePresets, juddFixedCycles, cycleBoxCache);
            juddCycleFactoryBuilder.setDefaultConstraintSetting(true);
//            juddCycleFactoryBuilder.setSubjectConstraintsActive("maths", true);

            Groundworks groundworks = new GroundworksByAcademicLevelOnly(juddBoxBuilder, juddCycleFactoryBuilder);
            Set<Integer> integers = Set.of(7, 8, 9, 10, 11, 12, 13);

            Map<Integer, ServiceProductGroup> integerToAcademicLevelSpgMap = integers.stream().collect(Collectors.toMap(
                    Function.identity(),
                    integer -> personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(spg -> spg.getGroupName().contains(integer.toString())).findFirst().orElseThrow(IllegalArgumentException::new))
            );

            Map<Person, List<ServiceProductCycleSchema>> electiveChoices13 = getElectiveChoices(integerToAcademicLevelSpgMap.get(13), openSession);
            Map<Person, List<ServiceProductCycleSchema>> electiveChoices12 = getElectiveChoices(integerToAcademicLevelSpgMap.get(12), openSession);
            Map<Person, List<ServiceProductCycleSchema>> electiveChoices11 = getElectiveChoices(integerToAcademicLevelSpgMap.get(11), openSession);
            Map<Person, List<ServiceProductCycleSchema>> electiveChoices10 = getElectiveChoices(integerToAcademicLevelSpgMap.get(10), openSession);
            Map<Person, List<ServiceProductCycleSchema>> electiveChoices9 = getElectiveChoices(integerToAcademicLevelSpgMap.get(9), openSession);

            Map<Person, List<ServiceProductCycleSchema>> allElectives = new HashMap<>();
            allElectives.putAll(electiveChoices13);
            allElectives.putAll(electiveChoices12);
            allElectives.putAll(electiveChoices11);
            allElectives.putAll(electiveChoices10);
            allElectives.putAll(electiveChoices9);

            /*
             * Here we can switch on and off different year groups from the allocation process.
             **/
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(13), coursePresets.getServiceProductGroup(13), electiveChoices13.values().stream().toList(), 20);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(12), coursePresets.getServiceProductGroup(12), electiveChoices12.values().stream().toList(), 20);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(11), coursePresets.getServiceProductGroup(11), electiveChoices11.values().stream().toList(), 30);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(10), coursePresets.getServiceProductGroup(10), electiveChoices10.values().stream().toList(), 30);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(9), coursePresets.getServiceProductGroup(9), electiveChoices9.values().stream().toList(), 30);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(8), coursePresets.getServiceProductGroup(8), new ArrayList<>(), 30);
            groundworks.initializeAcademicLevel(personCache.getPersonsInYear(7), coursePresets.getServiceProductGroup(7), new ArrayList<>(), 30);

            TaskQueueBuilder taskQueueBuilder = new TaskQueueBuilder(cycleBoxCache, juddCycleFactoryBuilder.getCycleFactoryRegistry());
            taskQueueBuilder.addFocusSubject(singleSubject);


            personCache.getAcademicLevelYearGroupMap().keySet().stream().filter(serviceProductGroup -> integers.contains(getYearGroupInt(serviceProductGroup))).forEach(taskQueueBuilder::addAcademicLevel);

            Set<ServiceProductCategory> allSubjects = coursePresets.getAllSubjects();

            int grandTotal = 0;

            for (Map.Entry<ServiceProductCategory, Integer> entry : allSubjects.stream().collect(Collectors.toMap(
                    Function.identity(),
                    subject -> ResourceMetrics.countVenuePeriodRequirements(juddCycleFactoryBuilder.getCycleFactoryRegistry(), subject)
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
                personCache.getAllEntries().stream().filter(person -> integers.contains(getYearGroupInt(personCache.getCurrentAcademicLevel(person)))).forEach(preComputedQueueSchoolBuilder::enrollPerson);
            }

            List<SingleLayerCycleBox> singleLayerCycleBoxList = cycleBoxCache.getPersonBoxesMap().values().stream().toList();

//            GUITest GUITestFrame = new GUITest(juddCycleSchema, singleLayerCycleBoxList, cycleRegistry);


            if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                Benchmark.benchmarkFacultySizeEfficiency(new TimetableQuery(juddCycleSchema), cycleRegistry);
                Benchmark.peakConcurrencyPerDepartment(cycleRegistry.getRegistrySnapshot(), timetableQuery);
            }


//        persistEntitySource(openSession, new ArrayList<>(cycleRegistry.getAllLessonCycles()));
//        openSession.flush();


            openSession.close();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            openSession.close();
        }

    }

    @NotNull
    private static Map<Person, List<ServiceProductCycleSchema>> getElectiveChoices(ServiceProductGroup academicLevelAsSpg, Session openSession) {
        HashMap<Person, List<ServiceProductCycleSchema>> personToElectiveCourses = new HashMap<>();
        List<ServiceProductCycleOrder> serviceProductCycleOrders = ElectiveService.getElectiveRankings(openSession, academicLevelAsSpg);
        serviceProductCycleOrders.forEach(electiveRanking -> personToElectiveCourses.put(
                electiveRanking.getConsumer(),
                electiveRanking.getListOfActiveElectives().stream().map(ServiceProductCycleOrderItem::getCourse).toList()));
        return personToElectiveCourses;

    }


}
