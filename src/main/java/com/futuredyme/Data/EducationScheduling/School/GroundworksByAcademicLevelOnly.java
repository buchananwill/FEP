package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryBuilder;
import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class GroundworksByAcademicLevelOnly implements Groundworks {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;
    private final List<UserPartyRole> userPartyRoleList;
    private final List<Carousel> carouselList;

    private final Set<ServiceRequirement> serviceRequirements;

    private GroundworksByAcademicLevelOnly(Builder builder) {
        this.cycleFactoryBuilder = builder.getCycleFactoryBuilder();
        this.cycleBoxBuilder = builder.getCycleBoxBuilder();
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
        this.userPartyRoleList = builder.getUserPartyRoleList();
        this.carouselList = builder.getCarouselList();
        this.serviceRequirements = builder.getServiceRequirements();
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
    public void initializeAcademicLevel(KnowledgeLevel knowledgeLevel) {
        List<UserPartyRole> usersToAllocate = new ArrayList<>();

        serviceRequirements.stream().filter(serviceRequirement -> serviceRequirement.getKnowledgeLevel().equals(knowledgeLevel)).distinct().map(ServiceRequirement::getUserPartyRole).forEach(usersToAllocate::add);

//        for (UserPartyRole userPartyRole : userPartyRoleList) {
//            if (userPartyRole.getServiceRequirements().stream().anyMatch(serviceRequirement -> serviceRequirement.getKnowledgeLevel().equals(knowledgeLevel)))
//                usersToAllocate.add(userPartyRole);
//        }
        List<Carousel> carousels = carouselList.stream().filter(carousel -> carousel.getKnowledgeLevel().equals(knowledgeLevel)).sorted().toList();

        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + knowledgeLevel.toString());

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(knowledgeLevel, usersToAllocate, AcademicConstants.LOWER_SCHOOL_TUTOR_GROUP_SIZE);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox academicLevelCycleBox = generateYearGroupBox(knowledgeLevel);
        formGroupBoxes.forEach(academicLevelCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, knowledgeLevel);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(knowledgeLevel, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(knowledgeLevel);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the academicLevel cycles.
        initYearGroupFactories(knowledgeLevel, carousels);
        timerLogger.log("Initialise the academicLevel cycle factories last.");

//        timerLogger.printLog();

     }

    @NotNull
    private MultiLayerCycleBox generateYearGroupBox(KnowledgeLevel knowledgeLevel) {
        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel);
        if (academicLevelBox == null) {
            academicLevelBox = cycleBoxBuilder.createYearGroupBox(knowledgeLevel);
        }
        return academicLevelBox;
    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox> formGroupBoxes, KnowledgeLevel knowledgeLevel) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(knowledgeLevel, formGroupBoxes);
        cycleBoxBuilder.createIntersectingCyclesBoxes(knowledgeLevel, numberOfIntersectingBoxes);
    }

    private void initFormGroupCycleFactories(KnowledgeLevel yearGroupProductCategory, List<MultiLayerCycleBox> formGroupBoxes) {
        for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroupProductCategory, formGroupBox, AllocationType.INDEPENDENT);
        }

    }

    private void initIntersectingFactories(KnowledgeLevel knowledgeLevel) {
        List<MultiLayerCycleBox> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(knowledgeLevel);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(knowledgeLevel, intersectingCycleBoxList);
    }

    private void initYearGroupFactories(KnowledgeLevel knowledgeLevel, List<Carousel> electiveChoices) {
        MultiLayerCycleBox academicLevelCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel);
        cycleFactoryBuilder.inputFixedCycles(knowledgeLevel, academicLevelCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(knowledgeLevel, academicLevelCycleBox, AllocationType.YEAR_GROUP);
        if (!electiveChoices.isEmpty()) {
            cycleFactoryBuilder.initCarouselFactories(electiveChoices);
        }


    }

    public static class Builder {

        private Set<ServiceRequirement> serviceRequirements = null;
        private List<UserPartyRole> userPartyRoleList;
        private List<Carousel> carouselList;
        private CycleBoxBuilder cycleBoxBuilder = null;
        private CycleFactoryBuilder cycleFactoryBuilder = null;

        public Builder() {

        }

        private List<UserPartyRole> getUserPartyRoleList() {
            return userPartyRoleList;
        }

        private List<Carousel> getCarouselList() {
            return carouselList;
        }

        public Builder setCarouselList(List<Carousel> carouselList) {
            this.carouselList = carouselList;
            return this;
        }

        private CycleBoxBuilder getCycleBoxBuilder() {
            return cycleBoxBuilder;
        }

        public Builder setCycleBoxBuilder(CycleBoxBuilder cycleBoxBuilder) {
            this.cycleBoxBuilder = cycleBoxBuilder;
            return this;
        }

        private CycleFactoryBuilder getCycleFactoryBuilder() {
            return cycleFactoryBuilder;
        }

        public Builder setCycleFactoryBuilder(CycleFactoryBuilder cycleFactoryBuilder) {
            this.cycleFactoryBuilder = cycleFactoryBuilder;
            return this;
        }

        private Set<ServiceRequirement> getServiceRequirements() {
            return serviceRequirements;
        }

        public Builder setServiceRequirements(Set<ServiceRequirement> serviceRequirements) {
            this.serviceRequirements = serviceRequirements;
            return this;
        }

        public GroundworksByAcademicLevelOnly build() {
            return new GroundworksByAcademicLevelOnly(this);
        }

        public Builder setUserList(List<UserPartyRole> personCache) {
            this.userPartyRoleList = personCache;
            return this;
        }

        public Builder setSchedule(Schedule schedule) {
            return this;
        }
    }


}

