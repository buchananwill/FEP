package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriodDomainFactory;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Sandbox.YearGroup;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class CycleBoxBuilder {

    private final TimetablePeriodDomainFactory domainFactory;
    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);
    private RaisePriorityAllocation<CycleFactory> raisePriorityAllocation;
    private final CycleBoxRegistry cycleBoxRegistry;

    public CycleBoxBuilder(TimetableQuery timetableQuery, CycleBoxRegistry cycleBoxRegistry) {
        domainFactory = new TimetablePeriodDomainFactory(timetableQuery);
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    public List<MultiLayerCycleBox<Student>> createFormGroupCycleBoxes(YearGroup yearGroup, List<Student> students, int formGroupSize) {
        int numberOfIndependentBoxes = computeNumberOfBoxesNeeded(formGroupSize, students);
        List<SingleLayerCycleBox<Student>> list = students.stream()
                .map(this::createStudentBox)
                .toList();
        Deque<SingleLayerCycleBox<Student>> studentBoxDeque = new ArrayDeque<>(list);
        list.forEach(cycleBoxRegistry::putStudentBox);

        List<MultiLayerCycleBox<Student>> formGroupBoxes = new ArrayList<>();
        for (long count = numberOfIndependentBoxes; count > 0; count--) {
            MultiLayerCycleBox<Student> formGroupBox = new MultiLayerCycleBox<>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE), raisePriorityAllocation);
            formGroupBoxes.add(formGroupBox);
            for (int studentCounter = 0; studentCounter < formGroupSize; studentCounter++) {
                if (studentBoxDeque.isEmpty()) break;
                formGroupBox.alignBox(studentBoxDeque.poll());
            }
        }

        // Log them with the registry.
        cycleBoxRegistry.putFormGroupBoxes(yearGroup, formGroupBoxes);

        return formGroupBoxes;
    }

    private int computeNumberOfBoxesNeeded(int boxCapacity, Collection<Student> students) {
        int numberOfStudents = students.size();
        int integerDivision = numberOfStudents / boxCapacity;
        return numberOfStudents % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    public List<MultiLayerCycleBox<Student>> createIntersectingCyclesBoxes(YearGroup yearGroup, int numberOfIntersectingBoxes) {
        if (numberOfIntersectingBoxes==0) return new ArrayList<>();
        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistry.getYearGroupBox(yearGroup);
        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistry.getFormGroupBoxes(yearGroup);


        if (formGroupBoxes.isEmpty() || yearGroupBox==null) throw new IllegalArgumentException("Cannot make intersecting boxes without formGroupBoxes: " + yearGroup);

        LinkedList<MultiLayerCycleBox<Student>> formGroupBoxesLinkedList = new LinkedList<>(formGroupBoxes);
        int formGroupsPerSection = formGroupBoxes.size() / numberOfIntersectingBoxes;
        List<MultiLayerCycleBox<Student>> intersectedCycleBoxList = new ArrayList<>();

        // Divide the form group boxes amongst the intersecting ones.
        for (int i = 0; i < numberOfIntersectingBoxes; i++) {
            MultiLayerCycleBox<Student> intersectingCycleBox = new MultiLayerCycleBox<>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE), raisePriorityAllocation);
            yearGroupBox.alignBox(intersectingCycleBox);
            for (int j = 0; j < formGroupsPerSection; j++) {
                if (formGroupBoxesLinkedList.isEmpty()) break;
                intersectingCycleBox.alignBox(formGroupBoxesLinkedList.poll());
            }
            intersectedCycleBoxList.add(intersectingCycleBox);
        }
        cycleBoxRegistry.putIntersectingBoxes(yearGroup, intersectedCycleBoxList);
        return intersectedCycleBoxList;

    }

    private SingleLayerCycleBox<Student> initSingleLayerCycleBox(){
        return new SingleLayerCycleBox<>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE), raisePriorityAllocation);
    }

    public MultiLayerCycleBox<Student> createYearGroupBox(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupBox = new MultiLayerCycleBox<>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE), raisePriorityAllocation);
        cycleBoxRegistry.putYearGroupBox(yearGroup, yearGroupBox);
        return yearGroupBox;
    }

    public CycleBoxRegistryReadOnly getCycleBoxReadQueries() {
        return this.cycleBoxRegistry;
    }

    private SingleLayerCycleBox<Student> createStudentBox(Student student) {
        return initSingleLayerCycleBox().setOwner(student);

    }

    public void setRaisePriorityAllocation(RaisePriorityAllocation<CycleFactory> raisePriorityAllocation) {
        this.raisePriorityAllocation = raisePriorityAllocation;
    }
}
