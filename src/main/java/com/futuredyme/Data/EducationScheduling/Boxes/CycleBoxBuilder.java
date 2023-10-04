package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleDomainFactory;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class CycleBoxBuilder {

    private final CycleDomainFactory domainFactory;
    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);
    private final CycleBoxRegistry cycleBoxRegistry;

    public CycleBoxBuilder(TimetableQuery timetableQuery, CycleBoxRegistry cycleBoxRegistry) {
        domainFactory = new CycleDomainFactory(timetableQuery);
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    public List<MultiLayerCycleBox> createFormGroupCycleBoxes(AcademicLevel academicLevel, List<Student> students, int formGroupSize) {
        int numberOfIndependentBoxes = computeNumberOfBoxesNeeded(formGroupSize, students);
        List<SingleLayerCycleBox> list = students.stream()
                .map(this::createStudentBox)
                .toList();
        Deque<SingleLayerCycleBox> studentBoxDeque = new ArrayDeque<>(list);
        list.forEach(cycleBoxRegistry::putStudentBox);

        List<MultiLayerCycleBox> formGroupBoxes = new ArrayList<>();
        for (long count = numberOfIndependentBoxes; count > 0; count--) {
            MultiLayerCycleBox formGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
            formGroupBoxes.add(formGroupBox);
            for (int studentCounter = 0; studentCounter < formGroupSize; studentCounter++) {
                if (studentBoxDeque.isEmpty()) break;
                formGroupBox.alignBox(studentBoxDeque.poll());
            }
        }

        // Log them with the registry.
        cycleBoxRegistry.putFormGroupBoxes(academicLevel, formGroupBoxes);

        return formGroupBoxes;
    }

    private int computeNumberOfBoxesNeeded(int boxCapacity, Collection<Student> students) {
        int numberOfStudents = students.size();
        int integerDivision = numberOfStudents / boxCapacity;
        return numberOfStudents % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    public List<MultiLayerCycleBox> createIntersectingCyclesBoxes(AcademicLevel academicLevel, int numberOfIntersectingBoxes) {
        if (numberOfIntersectingBoxes==0) return new ArrayList<>();
        MultiLayerCycleBox yearGroupBox = cycleBoxRegistry.getYearGroupBox(academicLevel);
        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxRegistry.getFormGroupBoxes(academicLevel);


        if (formGroupBoxes.isEmpty() || yearGroupBox==null) throw new IllegalArgumentException("Cannot make intersecting boxes without formGroupBoxes: " + academicLevel);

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
        cycleBoxRegistry.putIntersectingBoxes(academicLevel, intersectedCycleBoxList);
        return intersectedCycleBoxList;

    }

    private SingleLayerCycleBox initSingleLayerCycleBox(){
        return new SingleLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
    }

    public MultiLayerCycleBox createYearGroupBox(AcademicLevel academicLevel) {
        MultiLayerCycleBox yearGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
        cycleBoxRegistry.putYearGroupBox(academicLevel, yearGroupBox);
        return yearGroupBox;
    }

    public CycleBoxRegistryReadOnly getCycleBoxReadQueries() {
        return this.cycleBoxRegistry;
    }

    private SingleLayerCycleBox createStudentBox(Student student) {
        return initSingleLayerCycleBox().setOwner(student);

    }

}
