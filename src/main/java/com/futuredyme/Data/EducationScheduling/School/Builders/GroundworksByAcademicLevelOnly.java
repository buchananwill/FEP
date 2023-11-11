package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.Groundworks;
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
    public void initializeAcademicLevel(List<UserPartyRole> usersToAllocate, ServiceProductCategory yearGroupProductCategory, List<Carousel> carousels, int formGroupSize) {

        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroupProductCategory.toString());

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroupProductCategory, usersToAllocate, formGroupSize);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox academicLevelCycleBox = generateYearGroupBox(yearGroupProductCategory);
        formGroupBoxes.forEach(academicLevelCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, yearGroupProductCategory);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(yearGroupProductCategory, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(yearGroupProductCategory);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the academicLevel cycles.
        initYearGroupFactories(yearGroupProductCategory, carousels);
        timerLogger.log("Initialise the academicLevel cycle factories last.");

//        timerLogger.printLog();

     }
    private void initIntersectingFactories(ServiceProductCategory yearGroupProductCategory) {
        List<MultiLayerCycleBox> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroupProductCategory);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(yearGroupProductCategory, intersectingCycleBoxList);
    }

    @NotNull
    private MultiLayerCycleBox generateYearGroupBox(ServiceProductCategory yearGroupProductCategory) {
        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroupProductCategory);
        if (academicLevelBox == null) {
            academicLevelBox = cycleBoxBuilder.createYearGroupBox(yearGroupProductCategory);
        }
        return academicLevelBox;
    }

    private void initYearGroupFactories(ServiceProductCategory yearGroupProductCategory, List<Carousel> electiveChoices) {
        MultiLayerCycleBox academicLevelCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroupProductCategory);
        cycleFactoryBuilder.inputFixedCycles(yearGroupProductCategory, academicLevelCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(yearGroupProductCategory, academicLevelCycleBox, AllocationType.YEAR_GROUP);
        if (!electiveChoices.isEmpty()) {
            cycleFactoryBuilder.initCarouselFactories(electiveChoices);
        }


    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox> formGroupBoxes, ServiceProductCategory yearGroupProductCategory) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroupProductCategory, formGroupBoxes);
        cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroupProductCategory, numberOfIntersectingBoxes);
    }

    private void initFormGroupCycleFactories(ServiceProductCategory yearGroupProductCategory, List<MultiLayerCycleBox> formGroupBoxes) {
        for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroupProductCategory, formGroupBox, AllocationType.INDEPENDENT);
        }

    }


}

