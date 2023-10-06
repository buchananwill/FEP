package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Faculty.Department;
import com.futuredyme.Data.Party.Type.Person;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RandomTeachers {
    private final JuddCoursePresets coursePresets;
    private final RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

    public RandomTeachers(JuddCoursePresets coursePresets) {
        this.coursePresets = coursePresets;
    }

    public Department getRandomTeachers(int howMany, AcademicSubject academicSubject) {
        Department department = new Department();
        List<Person> people = Utils.generatePersons(howMany, randomNameGenerator);

        department.setSubjectDomains(new HashSet<>(Collections.singleton(academicSubject)));
        department.setMembersOfGroup(new HashSet<>(people));

        return department;
    }

    public static List<Department> getJuddPresetDepartments(JuddCoursePresets juddCoursePresets) {
        RandomTeachers randomTeachers = new RandomTeachers(juddCoursePresets);

        return juddCoursePresets.getAllCourses()
                .stream()
                .map(Course::getCurriculum)
                .map(Curriculum::getAcademicSubject)
                .distinct()
                .map(subject -> randomTeachers.getRandomTeachers(juddCoursePresets.getTeachersPerSubject(subject), subject))
                .toList();

    }

}
