package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Development.TimerLogger;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class GroundworksByAcademicLevelOnly implements Groundworks {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;

    public GroundworksByAcademicLevelOnly(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
    }

    /**
     * 1. Build boxes for all the persons, forms, intersecting subjects and year group subjects.
     * 2. Initialise all the cycle factories. <br/>
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */
    
    @Override
    public void initializeAcademicLevel(List<Person> personsToAllocate, AcademicLevel academicLevel, List<List<Course>> electiveChoices, int formGroupSize) {

        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + academicLevel.toString());

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(academicLevel, personsToAllocate, formGroupSize);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox academicLevelCycleBox = generateYearGroupBox(academicLevel);
        formGroupBoxes.forEach(academicLevelCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, academicLevel);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(academicLevel, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(academicLevel);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the academicLevel cycles.
        initYearGroupFactories(academicLevel, electiveChoices);
        timerLogger.log("Initialise the academicLevel cycle factories last.");

//        timerLogger.printLog();

     }
    private void initIntersectingFactories(AcademicLevel academicLevel) {
        List<MultiLayerCycleBox> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(academicLevel);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(academicLevel, intersectingCycleBoxList);
    }

    @NotNull
    private MultiLayerCycleBox generateYearGroupBox(AcademicLevel academicLevel) {
        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(academicLevel);
        if (academicLevelBox == null) {
            academicLevelBox = cycleBoxBuilder.createYearGroupBox(academicLevel);
        }
        return academicLevelBox;
    }

    private void initYearGroupFactories(AcademicLevel academicLevel, List<List<Course>> electiveChoices) {
        MultiLayerCycleBox academicLevelCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(academicLevel);
        cycleFactoryBuilder.inputFixedCycles(academicLevel, academicLevelCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(academicLevel, academicLevelCycleBox, AllocationType.YEAR_GROUP);
        if (!electiveChoices.isEmpty()) {
            cycleFactoryBuilder.initCarouselFactories(academicLevel, electiveChoices);
        }


    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox> formGroupBoxes, AcademicLevel academicLevel) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(academicLevel, formGroupBoxes);
        cycleBoxBuilder.createIntersectingCyclesBoxes(academicLevel, numberOfIntersectingBoxes);
    }

    private void initFormGroupCycleFactories(AcademicLevel academicLevel, List<MultiLayerCycleBox> formGroupBoxes) {
        for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(academicLevel, formGroupBox, AllocationType.INDEPENDENT);
        }

    }


}

