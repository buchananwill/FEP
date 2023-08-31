package com.futuredyme;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilder;
import com.futuredyme.Data.EducationScheduling.School.SchoolFactory;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    /** General Notes On Current Allocation Workflow:
     * 1. Creation of timetable framework.
     * 2. Manual designation of fixed cycles (e.g. Games)
     * 3. Allocation of AcademicSubjects or Courses designated as part of an intersecting box.
     * 4. Allocation of remaining courses.
     * */

    public static void main(String[] args) {
        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();


        // Test Year groups.
        YearGroup year7Group = YearGroup.YEAR_7;
        YearGroup year8Group = YearGroup.YEAR_8;
        YearGroup year9Group = YearGroup.YEAR_9;
        YearGroup year10Group = YearGroup.YEAR_10;
        YearGroup year11Group = YearGroup.YEAR_11;

        // Loop length control.
        int numberOfStudentsPerYear = 180;
        List<Student> year7Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year7Group);
        List<Student> year8Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year8Group);
        List<Student> year9Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year9Group);
        List<Student> year10Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year10Group);
        List<Student> year11Students = generateStudents(numberOfStudentsPerYear, randomNameGenerator, year11Group);



        // Generalised LessonCycle Registry.
        LessonCycleRegistry cycleRegistry = new LessonCycleRegistry();
        CycleBoxRegistry cycleBoxRegistry = new CycleBoxRegistry();

        // Judd Sandbox Data.
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);





        // Random Year 9 Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);

        List<Set<Course>> year9Electives = randomiseElectives(year9Students, randomElectiveSubjects, year9Group, 5);
        List<Set<Course>> year10Electives = randomiseElectives(year10Students, randomElectiveSubjects, year10Group, 4);
        List<Set<Course>> year11Electives = randomiseElectives(year11Students, randomElectiveSubjects, year11Group, 4);


        // Generalised Workflow instantiation.
        SchoolBuilder juddBuilder = new SchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);
        SchoolFactory factory = new SchoolFactory(juddBuilder, cycleBoxRegistry);

        // Injected test arguments.
//        factory.buildYearGroup(year11Students, year11Group, year11Electives);
//        factory.buildYearGroup(year10Students, year10Group, year10Electives);
//        factory.buildYearGroup(year9Students, year9Group, year9Electives);
        factory.buildYearGroup(year8Students, year8Group, new ArrayList<>());
        factory.buildYearGroup(year7Students, year7Group, new ArrayList<>());

//        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getAllBoxes();

        List<TessellationBox<TimetablePeriod>> allBoxes = factory.getStudentBoxesMap()
                .values()
                .stream()
                .map(box -> (TessellationBox<TimetablePeriod>) box)
                .toList();

//        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry, cycleBoxRegistry);





    }

    @NotNull
    private static List<Set<Course>> randomiseElectives(List<Student> studentList, RandomElectiveSubjects randomElectiveSubjects, YearGroup year9Group, int howMany) {
        Map<Student, Set<Course>> studentElectives = studentList.stream().collect(Collectors.toMap(
                        student -> student,
                        student -> new HashSet<>(randomElectiveSubjects.getRandomElectives(howMany, year9Group))
                )
        );
        studentElectives.forEach((Student::setElectives));

        return studentElectives.values()
                .stream()
                .toList();
    }

    private static List<Student> generateStudents(int numberOfStudentsPerYear, RandomNameGenerator randomNameGenerator, YearGroup yearGroup) {
        return Stream.generate(randomNameGenerator::getNextName)
                .limit(numberOfStudentsPerYear)
                .map(fullName -> fullName.split(" "))
                .map(array -> new Student(array[0], array[1]))
                .map(student -> student.setCurrentYearGroup(yearGroup))
                .toList();
    }

}