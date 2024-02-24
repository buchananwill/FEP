package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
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
