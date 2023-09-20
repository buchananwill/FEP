package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;

import java.util.*;
import java.util.stream.Stream;

public class RandomElectiveSubjects {
    private final CoursePresets coursePresets;

    private Deque<List<String>> controlledRandomDeque = new ArrayDeque<>();

    public RandomElectiveSubjects(CoursePresets coursePresets) {
        this.coursePresets = coursePresets;
        initialiseControlledRandomElectives();
    }

    public List<Course> getControlledRandomElectives(int howMany, YearGroup yearGroup) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        LinkedList<Course> courseLinkedList = new LinkedList<>(optionalCourses);
        Collections.shuffle(courseLinkedList);
        if (howMany > optionalCourses.size()) throw new IllegalArgumentException("Not enough electives");
        List<String> poll = controlledRandomDeque.poll();
        if (poll == null) throw new IllegalArgumentException("Need a better way to deal with NULL!!");
        List<Course> list = optionalCourses.stream()
                .filter(course -> poll.contains(course.getCurriculum().academicSubject().subjectName()))
                .toList();
        ArrayList<Course> endList = new ArrayList<>(list);
        while (endList.size()>howMany) {
            Collections.shuffle(endList);
            endList.remove(0);
        }
        controlledRandomDeque.add(poll);
//        return Stream.generate(() -> courseLinkedList.remove(0)).limit(howMany).toList();
        return endList;
    }
    public List<Course> getRandomElectives(int howMany, YearGroup yearGroup) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        LinkedList<Course> courseLinkedList = new LinkedList<>(optionalCourses);
        Collections.shuffle(courseLinkedList);
        if (howMany > optionalCourses.size()) throw new IllegalArgumentException("Not enough electives");
        List<Course> list = new ArrayList<>(Stream.generate(() -> courseLinkedList.remove(0)).limit(howMany).toList());
        boolean fMaths1 = list.stream().anyMatch(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString()));
        boolean fMaths2 = list.stream().anyMatch(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString()));
        if ((fMaths1 && !fMaths2)) {
            Course course1 = list.stream().filter(course -> !(course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString())))
                    .findFirst().orElseThrow();
            list.remove(course1);
            list.add(optionalCourses.stream().filter(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString())).findFirst().orElseThrow());
        } else if ((fMaths2 && !fMaths1)) {
            Course course1 = list.stream().filter(course -> !(course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_2.toString())))
                    .findFirst().orElseThrow();
            list.remove(course1);
            list.add(optionalCourses.stream().filter(course -> course.getCurriculum().academicSubject().subjectName().equals(SubjectName.FURTHER_MATHS_1.toString())).findFirst().orElseThrow());
        }
        return list;
    }

    private void initialiseControlledRandomElectives() {
        Map<SubjectName, Integer> subjectPools = new HashMap<>();
        subjectPools.put(SubjectName.ART, 50);
        subjectPools.put(SubjectName.COMPUTING, 120);
        subjectPools.put(SubjectName.DESIGN_AND_T, 70);
        subjectPools.put(SubjectName.FRENCH, 180);
        subjectPools.put(SubjectName.GEOGRAPHY, 145);
        subjectPools.put(SubjectName.GERMAN, 100);
        subjectPools.put(SubjectName.HISTORY, 125);
        subjectPools.put(SubjectName.LATIN, 60);
        subjectPools.put(SubjectName.MUSIC, 50);

        Comparator<SubjectName> popularityRanking = (subjectName1, subjectName2) ->
                subjectPools.get(subjectName2) - subjectPools.get(subjectName1);

        PriorityQueue<SubjectName> subjectNames = new PriorityQueue<>(popularityRanking);
        subjectNames.addAll(subjectPools.keySet());

        for (int i = 0; i < 180; i++) {
            controlledRandomDeque.add(new ArrayList<>());
        }

        int dequeCounter = 0;

        while (!subjectNames.isEmpty()) {
            SubjectName pollSubjectName = subjectNames.poll();
            Integer allocationNumber = subjectPools.get(pollSubjectName);
            for (int i = 0; i < allocationNumber; i++) {
                List<String> pollList = controlledRandomDeque.poll();

                if (pollList==null) throw new IllegalStateException("WTF mate.");
                pollList.add(pollSubjectName.toString());
                dequeCounter++;
                controlledRandomDeque.add(pollList);
//                if (dequeCounter % 180 == 0) {
//                    ArrayList<List<String>> listArrayList = new ArrayList<>(controlledRandomDeque);
//                    Collections.shuffle(listArrayList);
//                    controlledRandomDeque = new ArrayDeque<>(listArrayList);
//                }
            }
        }


    }
}
