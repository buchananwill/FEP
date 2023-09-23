package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class GroundworksByYearGroupOnly implements Groundworks {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;

    public GroundworksByYearGroupOnly(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
    }

    /**
     * 1. Build boxes for all the students, forms, intersecting subjects and year group subjects.
     * 2. Initialise all the cycle factories. <br/>
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */
    
    @Override
    public void initializeYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {

        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, yearGroup);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(yearGroup);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the yearGroup cycles.
        initYearGroupFactories(yearGroup, electiveChoices);
        timerLogger.log("Initialise the yearGroup cycle factories last.");

//        timerLogger.printLog();

     }
    private void initIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(yearGroup, intersectingCycleBoxList);
    }

    @NotNull
    private MultiLayerCycleBox<Student> generateYearGroupBox(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        if (yearGroupBox == null) {
            yearGroupBox = cycleBoxBuilder.createYearGroupBox(yearGroup);
        }
        return yearGroupBox;
    }

    private void initYearGroupFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        cycleFactoryBuilder.inputFixedCycles(yearGroup, yearGroupCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP);
        if (!electiveChoices.isEmpty()) {
            cycleFactoryBuilder.initCarouselFactories(yearGroup, electiveChoices);
        }


    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
        cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
    }

    private void initFormGroupCycleFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);
        }

    }


}

