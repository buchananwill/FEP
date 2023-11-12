package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;

public class EnrollStudentsHandler {

    private final CycleBoxCache cycleBoxRegistryReadOnly;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final ServiceProductCycleCache serviceProductCycleCache;
    private final Map<UserPartyRole, List<ServiceProductCycleSchema>> personToElectivesMap;

    public EnrollStudentsHandler(CycleBoxCache cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCycleCache serviceProductCycleCache, Map<UserPartyRole, List<ServiceProductCycleSchema>> personToElectivesMap) {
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
        personSingleLayerCycleBox.getContentsIncludingParents().stream().map(cycleFactoryCanTessellate -> (ServiceProductCycle) cycleFactoryCanTessellate).forEach(lessonCycle -> serviceProductCycleCache.enrollPersonInCycle(userPartyRole, lessonCycle));
        Map<Boolean, List<ServiceProductCycle>> isCarouselCycleMap = collect.stream().map(CycleFactory::build).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getCourse().getServiceProductType().getProductCategory().getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)));
        List<ServiceProductCycle> serviceProductCycles = isCarouselCycleMap.get(false);
        List<ServiceProductCycle> carouselCycles = isCarouselCycleMap.get(true);

        if (serviceProductCycles != null) {
            for (ServiceProductCycle serviceProductCycle : serviceProductCycles) {
                serviceProductCycleCache.enrollPersonInCycle(userPartyRole, serviceProductCycle);
            }
        }
        if (carouselCycles != null) {
            enrollPersonInCarouselCycles(isCarouselCycleMap.get(true), userPartyRole);
        }
    }

    // TODO Move this data call to the registry, not the builder.
    private void enrollPersonInCarouselCycles(List<ServiceProductCycle> serviceProductCycleList, UserPartyRole person) {
        if (serviceProductCycleList == null || serviceProductCycleList.isEmpty())
            return;
        Set<ServiceProductCycleSchema> electiveServiceProductCycleSchemaSet = new HashSet<>(personToElectivesMap.get(person));
        if (electiveServiceProductCycleSchemaSet.isEmpty()) return;
        ServiceProductCategory currentServiceProductGroup = person.getPartyRoleType().getServiceProductCategory();
        List<ServiceProductCycle> cyclesFromCarousel = cycleFactoryRegistryReadOnly.getCyclesFromCarousel(currentServiceProductGroup, electiveServiceProductCycleSchemaSet);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasEnrolledUser(person))
                serviceProductCycleCache.enrollPersonInCycle(person, lessonCycleFromCarousel);

        });
        SingleLayerCycleBox personSingleLayerCycleBox = cycleBoxRegistryReadOnly.getPersonBox(person);
        if (personSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + person + " in " + cycleBoxRegistryReadOnly);

        cyclesFromCarousel.forEach(personSingleLayerCycleBox::add);
    }
}
