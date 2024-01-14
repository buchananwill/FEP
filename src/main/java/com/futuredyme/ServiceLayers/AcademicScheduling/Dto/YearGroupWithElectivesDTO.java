package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import java.util.List;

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
