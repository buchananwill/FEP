package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.DomainData.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.DomainData.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.DomainData.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE;

public class EnrollStudentsHandler {

    private final CycleBoxCache cycleBoxRegistryReadOnly;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final ServiceProductCycleCache serviceProductCycleCache;
    private final Map<UserPartyRole, List<ServiceProductSeriesSchema>> personToElectivesMap;

    public EnrollStudentsHandler(CycleBoxCache cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCycleCache serviceProductCycleCache, Map<UserPartyRole, List<ServiceProductSeriesSchema>> personToElectivesMap) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;
        this.serviceProductCycleCache = serviceProductCycleCache;
        this.personToElectivesMap = personToElectivesMap;
    }

    public void enrollPerson(UserPartyRole userPartyRole) {
        SingleLayerCycleBox personSingleLayerCycleBox = cycleBoxRegistryReadOnly.getPersonBox(userPartyRole);
        if (personSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + userPartyRole + " in " + cycleBoxRegistryReadOnly);
        List<AbstractCycleBox> cycleBoxHierarchy = new ArrayList<>();
        cycleBoxHierarchy.add(personSingleLayerCycleBox);
        AbstractCycleBox nextParent = personSingleLayerCycleBox.getParent();
        while (nextParent != null) {
            cycleBoxHierarchy.add(nextParent);
            nextParent = nextParent.getParent();
        }
        Set<? extends CycleFactory> collect = new HashSet<>(cycleBoxHierarchy.stream().map(cycleFactoryRegistryReadOnly::getFactories).flatMap(List::stream).toList());
        personSingleLayerCycleBox.getContentsIncludingParents().stream().map(cycleFactoryCanTessellate -> (ServiceProductSeries) cycleFactoryCanTessellate).forEach(lessonCycle -> serviceProductCycleCache.enrollPersonInCycle(userPartyRole, lessonCycle));
        Map<Boolean, List<ServiceProductSeries>> isCarouselCycleMap = collect.stream().map(CycleFactory::build).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getServiceProductCycleSchema().getServiceProductType().getServiceCategory().getName().equals(CAROUSEL_SERVICE_PRODUCT_TYPE)));
        List<ServiceProductSeries> serviceProductSeries = isCarouselCycleMap.get(false);
        List<ServiceProductSeries> carouselCycles = isCarouselCycleMap.get(true);

        if (serviceProductSeries != null) {
            for (ServiceProductSeries serviceProductSeries : serviceProductSeries) {
                serviceProductCycleCache.enrollPersonInCycle(userPartyRole, serviceProductSeries);
            }
        }
        if (carouselCycles != null) {
            enrollPersonInCarouselCycles(isCarouselCycleMap.get(true), userPartyRole);
        }
    }

    // TODO Move this data call to the registry, not the builder.
    private void enrollPersonInCarouselCycles(List<ServiceProductSeries> serviceProductSeriesList, UserPartyRole userRole) {
        if (serviceProductSeriesList == null || serviceProductSeriesList.isEmpty())
            return;
        Set<ServiceProductSeriesSchema> electiveServiceProductSeriesSchemaSet = new HashSet<>(personToElectivesMap.get(userRole));
        if (electiveServiceProductSeriesSchemaSet.isEmpty()) return;
        KnowledgeLevel currentServiceProductGroup = userRole.getServiceRequirements().stream().map(ServiceRequirement::getKnowledgeLevel).max(Comparator.comparing(KnowledgeLevel::getLevelOrdinal)).orElseThrow();
        List<ServiceProductSeries> cyclesFromCarousel = cycleFactoryRegistryReadOnly.getCyclesFromCarousel(currentServiceProductGroup, electiveServiceProductSeriesSchemaSet);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasEnrolledUser(userRole))
                serviceProductCycleCache.enrollPersonInCycle(userRole, lessonCycleFromCarousel);

        });
        SingleLayerCycleBox personSingleLayerCycleBox = cycleBoxRegistryReadOnly.getPersonBox(userRole);
        if (personSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + userRole + " in " + cycleBoxRegistryReadOnly);

        cyclesFromCarousel.forEach(personSingleLayerCycleBox::add);
    }
}
