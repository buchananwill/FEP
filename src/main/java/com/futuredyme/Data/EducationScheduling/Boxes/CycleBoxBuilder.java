package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleDomainFactory;
import com.futuredyme.Data.Generic.PersonRegistryReadOnly;

import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class CycleBoxBuilder {

    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);
    private final CycleDomainFactory domainFactory;
    private final CycleBoxCache cycleBoxCache;
    private PersonRegistryReadOnly personRegistryReadOnly;

    public CycleBoxBuilder(TimetableQuery timetableQuery, CycleBoxCache cycleBoxCache) {
        domainFactory = new CycleDomainFactory(timetableQuery);
        this.cycleBoxCache = cycleBoxCache;
    }

    public PersonRegistryReadOnly getPersonRegistryReadOnly() {
        return personRegistryReadOnly;
    }

    public void setPersonRegistryReadOnly(PersonRegistryReadOnly personRegistryReadOnly) {
        this.personRegistryReadOnly = personRegistryReadOnly;
    }

    public List<MultiLayerCycleBox> createFormGroupCycleBoxes(ServiceProductCategory yearGroupProductCategory, List<UserPartyRole> persons, int formGroupSize) {
        int numberOfIndependentBoxes = computeNumberOfBoxesNeeded(formGroupSize, persons);
        List<SingleLayerCycleBox> list = persons.stream()
                .map(this::createPersonBox)
                .toList();
        Deque<SingleLayerCycleBox> personBoxDeque = new ArrayDeque<>(list);
        list.forEach(cycleBoxCache::putPersonBox);

        List<MultiLayerCycleBox> formGroupBoxes = new ArrayList<>();
        for (long count = numberOfIndependentBoxes; count > 0; count--) {
            MultiLayerCycleBox formGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
            formGroupBoxes.add(formGroupBox);
            for (int personCounter = 0; personCounter < formGroupSize; personCounter++) {
                if (personBoxDeque.isEmpty()) break;
                formGroupBox.alignBox(personBoxDeque.poll());
            }
        }

        // Log them with the registry.
        cycleBoxCache.putFormGroupBoxes(yearGroupProductCategory, formGroupBoxes);

        return formGroupBoxes;
    }

    private int computeNumberOfBoxesNeeded(int boxCapacity, List<UserPartyRole> persons) {
        int numberOfPersons = persons.size();
        int integerDivision = numberOfPersons / boxCapacity;
        return numberOfPersons % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    private SingleLayerCycleBox createPersonBox(UserPartyRole studentUser) {
        return (SingleLayerCycleBox) initSingleLayerCycleBox().setOwner(studentUser).setDescription(studentUser + " " + studentUser.getPartyRoleType().getServiceProductCategory().toString());
    }

    private SingleLayerCycleBox initSingleLayerCycleBox(){
        return new SingleLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
    }

    public List<MultiLayerCycleBox> createIntersectingCyclesBoxes(ServiceProductCategory serviceProductGroup, int numberOfIntersectingBoxes) {
        if (numberOfIntersectingBoxes==0) return new ArrayList<>();
        MultiLayerCycleBox yearGroupBox = cycleBoxCache.getYearGroupBox(serviceProductGroup);
        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxCache.getFormGroupBoxes(serviceProductGroup);


        if (formGroupBoxes.isEmpty() || yearGroupBox==null) throw new IllegalArgumentException("Cannot make intersecting boxes without formGroupBoxes: " + serviceProductGroup);

        LinkedList<MultiLayerCycleBox> formGroupBoxesLinkedList = new LinkedList<>(formGroupBoxes);
        int formGroupsPerSection = formGroupBoxes.size() / numberOfIntersectingBoxes;
        List<MultiLayerCycleBox> intersectedCycleBoxList = new ArrayList<>();

        // Divide the form group boxes amongst the intersecting ones.
        for (int i = 0; i < numberOfIntersectingBoxes; i++) {
            MultiLayerCycleBox intersectingCycleBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
            yearGroupBox.alignBox(intersectingCycleBox);
            for (int j = 0; j < formGroupsPerSection; j++) {
                if (formGroupBoxesLinkedList.isEmpty()) break;
                intersectingCycleBox.alignBox(formGroupBoxesLinkedList.poll());
            }
            intersectedCycleBoxList.add(intersectingCycleBox);
        }
        cycleBoxCache.putIntersectingBoxes(serviceProductGroup, intersectedCycleBoxList);
        return intersectedCycleBoxList;

    }

    public MultiLayerCycleBox createYearGroupBox(ServiceProductCategory serviceProductGroup) {
        MultiLayerCycleBox yearGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
        cycleBoxCache.putYearGroupBox(serviceProductGroup, yearGroupBox);
        return yearGroupBox;
    }

    public CycleBoxRegistryReadOnly getCycleBoxReadQueries() {
        return this.cycleBoxCache;
    }

}
