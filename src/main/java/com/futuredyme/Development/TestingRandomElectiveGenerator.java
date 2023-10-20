package com.futuredyme.Development;

import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycleCache;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.util.*;

import static com.futuredyme.Sandbox.Utils.generatePersons;

public class TestingRandomElectiveGenerator {
    public static void main(String[] args) {
        UISetup.initLAF();

        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year groups.
        JuddYearGroup juddYearGroup = JuddYearGroup.YEAR_12;
        // Generalised LessonCycle Registry.
        LessonCycleCache cycleRegistry = new LessonCycleCache();
        CycleBoxCache cycleBoxCache = new CycleBoxCache();
        // Loop length control.
        int numberOfPersonsPerYear = 240;
        // Judd Sandbox Data.
        Cycle juddCycleConstants = JuddTimetableConstants.buildTimetable();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddCycleConstants, cycleRegistry);
        // Random Year 12 Subject choices.
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
        int sum = 0;
        int sampleSize = 1;
        int numberOfElectivesAvailable = juddCourses.getOptionalCourses(juddCourses.getAcademicLevel(juddYearGroup)).size();

        for (int i = 0; i < sampleSize; i++) {
        List<Person> personsList = generatePersons(numberOfPersonsPerYear, randomNameGenerator);

        Map<Person, List<ServiceProductCycleSchema>> yearGroupElectives = Utils.randomiseElectives(personsList, randomElectiveSubjects, juddCourses.getAcademicLevel(juddYearGroup), 4, new HashMap<>());


//        System.out.println("Electives available: " + numberOfElectivesAvailable);

//        personsList.forEach(person -> System.out.println(person.getElectives()));

        Set<Set<ServiceProductCycleSchema>> sets = new HashSet<>(yearGroupElectives.values().stream().map(HashSet::new).toList());

        sum += sets.size();

        }

        int average = sum / sampleSize;

        System.out.println("Number available: " + numberOfElectivesAvailable);

        System.out.println("Average Number of different combinations chosen: " + average);

    }
}
