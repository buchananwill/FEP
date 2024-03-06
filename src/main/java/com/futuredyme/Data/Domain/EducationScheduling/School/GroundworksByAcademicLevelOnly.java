package com.futuredyme.Data.Domain.EducationScheduling.School;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxBuilder;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.Generic.CarouselScheduling.*;
import com.futuredyme.Data.Generic.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.*;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class GroundworksByAcademicLevelOnly implements Groundworks {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;
    private final List<UserRole> userRoleList;
    private final List<Carousel> carouselList;

    private final Set<ServiceRequirement> serviceRequirements;

    private GroundworksByAcademicLevelOnly(Builder builder) {
        this.cycleFactoryBuilder = builder.getCycleFactoryBuilder();
        this.cycleBoxBuilder = builder.getCycleBoxBuilder();
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
        this.userRoleList = builder.getUserPartyRoleList();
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
        List<UserRole> usersToAllocate = new ArrayList<>();

        serviceRequirements.stream().filter(serviceRequirement -> serviceRequirement.getKnowledgeLevel().equals(knowledgeLevel)).distinct().map(ServiceRequirement::getUserPartyRole).forEach(usersToAllocate::add);
            MultiLayerCycleBox yearGroupBox = generateYearGroupBox(knowledgeLevel);

        Map<CarouselGroup, List<Carousel>> carousels = carouselList.stream().filter(carousel -> carousel.getKnowledgeLevel().equals(knowledgeLevel)).collect(Collectors.groupingBy(Carousel::getCarouselGroup));

        List<MultiLayerCycleBox> formGroupBoxes = new ArrayList<>();
        if (!carousels.isEmpty()) {
            Map<CarouselGroup, Set<UserRole>> carouselGroupUserSetMap = carousels.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getValue().stream()
                            .map(Carousel::getOptions)
                            .flatMap(Collection::stream)
                            .map(CarouselOption::getSubscribers)
                            .flatMap(Collection::stream)
                            .map(CarouselOrderItem::getCarouselOrder)
                            .map(CarouselOrder::getUserPartyRole)
                            .collect(Collectors.toSet()))
            );

            carouselGroupUserSetMap.forEach((key, value) -> {
                if (carouselGroupUserSetMap.keySet().size() > 1) {
                    List<MultiLayerCycleBox> lambdaFormGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(knowledgeLevel, value.stream().toList(), AcademicConstants.LOWER_SCHOOL_TUTOR_GROUP_SIZE +2);
                    // Generate intersecting boxes. Inserts into hierarchy between form and year.
                    MultiLayerCycleBox intersectingCyclesBox = cycleBoxBuilder.createIntersectingCyclesBox(knowledgeLevel, lambdaFormGroupBoxes);
                    cycleFactoryBuilder.initCarouselFactories(carousels.get(key), intersectingCyclesBox);
                    formGroupBoxes.addAll(lambdaFormGroupBoxes);
                } else {
                    List<MultiLayerCycleBox> lambdaFormGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(knowledgeLevel, value.stream().toList(), AcademicConstants.LOWER_SCHOOL_TUTOR_GROUP_SIZE);
                    lambdaFormGroupBoxes.forEach(yearGroupBox::alignBox);
                    cycleFactoryBuilder.initCarouselFactories(carousels.get(key), yearGroupBox);
                    formGroupBoxes.addAll(lambdaFormGroupBoxes);
            }

            });
        } else {
            List<MultiLayerCycleBox> formGroupCycleBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(knowledgeLevel, usersToAllocate, AcademicConstants.LOWER_SCHOOL_TUTOR_GROUP_SIZE);
            formGroupBoxes.addAll(formGroupCycleBoxes);
            formGroupBoxes.forEach(yearGroupBox::alignBox);
        }

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(knowledgeLevel, formGroupBoxes);


        // Initialise the year group cycles.
        initYearGroupFactories(knowledgeLevel);


     }

    @NotNull
    private MultiLayerCycleBox generateYearGroupBox(KnowledgeLevel knowledgeLevel) {
        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel);
        if (academicLevelBox == null) {
            academicLevelBox = cycleBoxBuilder.createYearGroupBox(knowledgeLevel);
        }
        return academicLevelBox;
    }

    private void initFormGroupCycleFactories(KnowledgeLevel yearGroupProductCategory, List<MultiLayerCycleBox> formGroupBoxes) {
        for (MultiLayerCycleBox formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroupProductCategory, formGroupBox, AllocationType.INDEPENDENT);
        }

    }

    private void initYearGroupFactories(KnowledgeLevel knowledgeLevel) {
        MultiLayerCycleBox academicLevelCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel);
        if (academicLevelCycleBox == null) return;
        cycleFactoryBuilder.inputFixedCycles(knowledgeLevel, academicLevelCycleBox);
        cycleFactoryBuilder.initObligatoryFactories(knowledgeLevel, academicLevelCycleBox, AllocationType.YEAR_GROUP);
        academicLevelCycleBox.notifyFullStack();


    }

    public static class Builder {

        private Set<ServiceRequirement> serviceRequirements = null;
        private List<UserRole> userRoleList;
        private List<Carousel> carouselList;
        private CycleBoxBuilder cycleBoxBuilder = null;
        private CycleFactoryBuilder cycleFactoryBuilder = null;

        public Builder() {

        }

        private List<UserRole> getUserPartyRoleList() {
            return userRoleList;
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

        public Builder setUserList(List<UserRole> personCache) {
            this.userRoleList = personCache;
            return this;
        }

        public Builder setSchedule(Schedule schedule) {
            return this;
        }
    }


}

