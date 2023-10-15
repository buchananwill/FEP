package com.futuredyme.REST.AcademicScheduling.DTO;

import java.util.List;

public class YearGroupDTO {
    private String academicLevel;
    private List<StudentDTO> studentDTOList;

    public YearGroupDTO() {
    }

    public String getAcademicLevel() {
        return academicLevel;
    }

    public void setAcademicLevel(String academicLevel) {
        this.academicLevel = academicLevel;
    }

    public List<StudentDTO> getStudentList() {
        return studentDTOList;
    }

    public void setStudentList(List<StudentDTO> studentDTOList) {
        this.studentDTOList = studentDTOList;
    }
}
