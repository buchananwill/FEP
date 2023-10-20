package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductType;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.Specific.Groups.Department;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.SubjectName.*;

public class RandomTeachers {

    public static void main(String[] args) {
        Map<SubjectName, Integer> allTeachers = new HashMap<>(TEACHER_NUMBERS_1);
        allTeachers.putAll(TEACHER_NUMBERS_2);
        allTeachers.putAll(TEACHER_NUMBERS_3);

        Integer total = allTeachers.values().stream().reduce(Integer::sum).orElse(0);

        allTeachers.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().toString(),
                entry -> Utils.generatePersons(entry.getValue(), randomNameGenerator)
        ));


        System.out.println("Number of teachers at Judd: " + total);


    }

    private final JuddCoursePresets coursePresets;
    private static final RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_1 = Map.of(
            ART, 2,
            BIOLOGY, 8,
            CHEMISTRY, 7,
            CLASSICAL_CIV, 2,
            COMPUTING, 2,
            DESIGN_AND_T, 4,
            ECONOMICS, 3,
            ENGLISH, 10,
            FORM_PERIOD, 0,
            FRENCH, 3);

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_2 = Map.of(
            FURTHER_MATHS_1, 0,
            FURTHER_MATHS_2, 0,
            GAMES, 0,
            GEOGRAPHY, 5,
            GERMAN, 6,
            GP, 0,
            HISTORY, 5,
            LATIN, 2,
            LEARNING_DEVELOPMENT, 0,
            MATHS, 15);

    private static final Map<SubjectName, Integer> TEACHER_NUMBERS_3 = Map.of(
            MUSIC, 3,
            PE, 8,
            PHILOSOPHY, 2,
            PHYSICS, 6,
            RS, 5,
            REGISTRATION, 0
            );

    public RandomTeachers(JuddCoursePresets coursePresets) {
        this.coursePresets = coursePresets;
    }

    public Department getRandomTeachers(int howMany, ServiceProductBasis serviceProductBasis) {
        Department department = new Department();
        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);

        department.setSubjectDomains(new HashSet<>(Collections.singleton(serviceProductBasis)));
        department.setMembersOfGroup(new HashSet<>(people));

        return department;
    }

    public static List<Department> getJuddPresetDepartments(JuddCoursePresets juddCoursePresets) {
        RandomTeachers randomTeachers = new RandomTeachers(juddCoursePresets);

        return juddCoursePresets.getAllCourses()
                .stream()
                .map(ServiceProductCycleSchema::getServiceProductType)
                .map(ServiceProductType::getProductBasis)
                .distinct()
                .map(subject -> randomTeachers.getRandomTeachers(juddCoursePresets.getTeachersPerSubject(subject), subject))
                .toList();

    }

}
