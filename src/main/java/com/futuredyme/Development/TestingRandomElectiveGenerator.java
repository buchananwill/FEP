package com.futuredyme.Development;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Data.Scheduling.Models.Cycle;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.futuredyme.Sandbox.Utils.generateStudents;

public class TestingRandomElectiveGenerator {
    public static void main(String[] args) {
        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year groups.
        YearGroup yearGroup = YearGroup.YEAR_12;
        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();
        // Loop length control.
        int numberOfStudentsPerYear = 240;
        // Judd Sandbox Data.
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        // Random Year 12 Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
        int sum = 0;
        int sampleSize = 1;
        int numberOfElectivesAvailable = juddCourses.getOptionalCourses(juddCourses.getAcademicLevel(yearGroup)).size();

        for (int i = 0; i < sampleSize; i++) {
        List<Student> studentsList = generateStudents(numberOfStudentsPerYear, randomNameGenerator);

        List<Set<Course>> yearGroupElectives = Utils.randomiseElectives(studentsList, randomElectiveSubjects, yearGroup, 4);


//        System.out.println("Electives available: " + numberOfElectivesAvailable);

//        studentsList.forEach(student -> System.out.println(student.getElectives()));

        Set<Set<Course>> sets = new HashSet<>(yearGroupElectives);

        sum += sets.size();

        }

        int average = sum / sampleSize;

        System.out.println("Number available: " + numberOfElectivesAvailable);

        System.out.println("Average Number of different combinations chosen: " + average);

    }
}
