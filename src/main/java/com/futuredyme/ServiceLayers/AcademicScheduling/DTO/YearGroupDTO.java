package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.util.List;

public class YearGroupDTO {
    private final String academicLevel;
    private final List<StudentDTO> studentDTOList;

    public YearGroupDTO(String academicLevel, List<StudentDTO> studentDTOList) {
        this.academicLevel = academicLevel;
        this.studentDTOList = studentDTOList;
    }

    public String getAcademicLevel() {
        return academicLevel;
    }


    public List<StudentDTO> getStudentList() {
        return studentDTOList;
    }


}
