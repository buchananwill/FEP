package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.List;

public class YearGroupDTO {
    private String academicLevel;
    private List<Student> studentList;

    public YearGroupDTO() {
    }

    public String getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(String academicLevel) {
        this.academicLevel = academicLevel;
    }

    public List<Student> getStudentList() {
        return studentList;
    }

    public void setStudentList(List<Student> studentList) {
        this.studentList = studentList;
    }
}
