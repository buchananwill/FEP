package com.futuredyme.Development;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.Sandbox.Utils.generateStudents;

public class UnitTest3 {
    public static void main(String[] args) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;

        // Loop length control.
        int numberOfStudentsPerYear = 180;
        List<Student> year7Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);

        Set<Student> studentSet = year7Students.stream().limit(5).collect(Collectors.toSet());

        ExhuastiveIterativeCombinatorial<Student> studentCombinatorial = new ExhuastiveIterativeCombinatorial<>(studentSet);

        while(studentCombinatorial.hasNextCombination()) {
            System.out.println("Next set: \n |-|-|-|-| \n" );
            System.out.println(studentCombinatorial.getNextCombination());
            System.out.println("\n |-|-|-|-| \n" );
        }


    }
}
