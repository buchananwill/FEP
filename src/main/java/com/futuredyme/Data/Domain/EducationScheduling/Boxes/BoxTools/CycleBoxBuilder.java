package com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleDomainFactory;

import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class CycleBoxBuilder {

    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);
    private final CycleDomainFactory domainFactory;
    private final CycleBoxCache cycleBoxCache;

    public CycleBoxBuilder(TimetableQuery timetableQuery, CycleBoxCache cycleBoxCache) {
        domainFactory = new CycleDomainFactory(timetableQuery);
        this.cycleBoxCache = cycleBoxCache;
    }

    public List<MultiLayerCycleBox> createFormGroupCycleBoxes(KnowledgeLevel yearGroupProductCategory, List<UserRole> persons, int formGroupSize) {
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

    private int computeNumberOfBoxesNeeded(int boxCapacity, List<UserRole> persons) {
        int numberOfPersons = persons.size();
        int integerDivision = numberOfPersons / boxCapacity;
        return numberOfPersons % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    private SingleLayerCycleBox createPersonBox(UserRole studentUser) {
        return (SingleLayerCycleBox) initSingleLayerCycleBox().setOwner(studentUser).setDescription(studentUser.getName() + " - " + studentUser.getServiceCategory().getName());
    }

    private SingleLayerCycleBox initSingleLayerCycleBox(){
        return new SingleLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
    }

    public MultiLayerCycleBox createIntersectingCyclesBox(KnowledgeLevel knowledgeLevel, List<MultiLayerCycleBox> formGroupBoxes) {
        MultiLayerCycleBox yearGroupBox = cycleBoxCache.getYearGroupBox(knowledgeLevel);



        if (formGroupBoxes.isEmpty() || yearGroupBox==null) throw new IllegalArgumentException("Cannot make intersecting boxes without formGroupBoxes: " + knowledgeLevel);

        LinkedList<MultiLayerCycleBox> formGroupBoxesLinkedList = new LinkedList<>(formGroupBoxes);



        // Divide the form group boxes amongst the intersecting ones.

            MultiLayerCycleBox intersectingCycleBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
            yearGroupBox.alignBox(intersectingCycleBox);
        for (MultiLayerCycleBox multiLayerCycleBox : formGroupBoxesLinkedList) {
                intersectingCycleBox.alignBox(multiLayerCycleBox);

        }
        cycleBoxCache.putIntersectingBox(knowledgeLevel, intersectingCycleBox);
        return intersectingCycleBox;

    }


    public MultiLayerCycleBox createYearGroupBox(KnowledgeLevel knowledgeLevel) {
        MultiLayerCycleBox yearGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
        cycleBoxCache.putYearGroupBox(knowledgeLevel, yearGroupBox);
        return yearGroupBox;
    }

    public CycleBoxRegistryReadOnly getCycleBoxReadQueries() {
        return this.cycleBoxCache;
    }

}
