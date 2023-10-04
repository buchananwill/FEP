package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Party.Individual.Student;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    @NotNull
    public static List<Set<Course>> randomiseElectives(List<Student> studentList, RandomElectiveSubjects randomElectiveSubjects, YearGroup yearGroup, int howMany) {
        Map<Student, Set<Course>> studentElectives = studentList.stream().collect(Collectors.toMap(
                        student -> student,
                        student -> new HashSet<>(randomElectiveSubjects.getControlledRandomElectives(howMany, yearGroup))
                )
        );
        studentElectives.forEach((Student::setElectives));

        return studentElectives.values()
                .stream()
                .toList();
    }

    public static List<Student> generateStudents(int numberOfStudentsPerYear, RandomNameGenerator randomNameGenerator) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfStudentsPerYear)
                .map(Utils::splitNames)
                .map(array -> new Student(array[0], array[1]))
                .toList();
    }

    public static List<Student> generateStudentsWithAcademicLevel(int numberOfStudentsPerYear, RandomNameGenerator randomNameGenerator, YearGroup yearGroup, JuddCoursePresets coursePresets) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfStudentsPerYear)
                .map(Utils::splitNames)
                .map(array -> new Student(array[0], array[1]))
                .map(student -> student.setAcademicLevel(coursePresets.getAcademicLevel(yearGroup)))
                .toList();
    }

    public static String[] splitNames(String fullName) {
        return fullName.split(" ");

    }
}
