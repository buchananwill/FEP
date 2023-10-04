package com.futuredyme.Data.Party.Individual;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;

import java.util.Set;

public class Student extends Person {

    private Set<Course> electives;

    public Student(String firstName, String lastName) {
        super(firstName, lastName);
    }

    public AcademicLevel getAcademicLevel() {
        return academicLevel;
    }

    public Student setAcademicLevel(AcademicLevel academicLevel) {
        this.academicLevel = academicLevel;
        return this;
    }

    private AcademicLevel academicLevel;

    public Set<Course> getElectives() {
        return electives;
    }

    public Student setElectives(Set<Course> electives) {
        this.electives = electives;
        return this;
    }
}
