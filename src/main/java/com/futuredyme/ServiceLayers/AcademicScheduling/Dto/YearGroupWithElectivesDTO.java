package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record YearGroupWithElectivesDTO(
        String name,
        String id,
        Integer carouselRows,
        Integer carouselColumns,
        List<StudentDTO> studentDTOList,
        List<ElectiveDTO> electiveDTOList,
        List<ElectivePreferenceDTO> electivePreferenceDTOList
) {

}
