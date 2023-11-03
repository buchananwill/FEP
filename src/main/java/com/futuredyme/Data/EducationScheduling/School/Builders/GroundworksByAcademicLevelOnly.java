package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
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
    public void initializeAcademicLevel(List<Person> personsToAllocate, ServiceProductGroup serviceProductGroup, List<List<ServiceProductCycleSchema>> electiveChoices, int formGroupSize) {

        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + serviceProductGroup.toString());

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(serviceProductGroup, personsToAllocate, formGroupSize);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox academicLevelCycleBox = generateYearGroupBox(serviceProductGroup);
        formGroupBoxes.forEach(academicLevelCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, serviceProductGroup);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(serviceProductGroup, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(serviceProductGroup);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the academicLevel cycles.
        initYearGroupFactories(serviceProductGroup, electiveChoices);
        timerLogger.log("Initialise the academicLevel cycle factories last.");

//        timerLogger.printLog();

     }
    private void initIntersectingFactories(ServiceProductGroup serviceProductGroup) {
        List<MultiLayerCycleBox> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(serviceProductGroup);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(serviceProductGroup, intersectingCycleBoxList);
    }

    @NotNull
    private MultiLayerCycleBox generateYearGroupBox(ServiceProductGroup serviceProductGroup) {
        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(serviceProductGroup);
        if (academicLevelBox == null) {
            academicLevelBox = cycleBoxBuilder.createYearGroupBox(serviceProductGroup);
        }
        return academicLevelBox;
    }

    private void initYearGroupFactories(ServiceProductGroup serviceProductGroup, List<List<ServiceProductCycleSchema>> electiveChoices) {
        MultiLayerCycleBox academicLevelCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(serviceProductGroup);
        cycleFactoryBuilder.inputFixedCycles(serviceProductGroup, academicLevelCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(serviceProductGroup, academicLevelCycleBox, AllocationType.YEAR_GROUP);
        if (!electiveChoices.isEmpty()) {
            cycleFactoryBuilder.initCarouselFactories(serviceProductGroup, electiveChoices);
        }


    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox> formGroupBoxes, ServiceProductGroup serviceProductGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(serviceProductGroup, formGroupBoxes);
        cycleBoxBuilder.createIntersectingCyclesBoxes(serviceProductGroup, numberOfIntersectingBoxes);
    }

    private void initFormGroupCycleFactories(ServiceProductGroup serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(serviceProductGroup, formGroupBox, AllocationType.INDEPENDENT);
        }

    }


}

