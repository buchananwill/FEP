package com.futuredyme.REST.AcademicScheduling.DTO;

import jakarta.persistence.criteria.CriteriaBuilder;

import java.util.List;

public record YearGroupWithElectivesDTO(
        Integer yearGroupRankInt,
        Integer carouselRows,
        Integer carouselColumns,
        List<StudentDTO> studentDTOList,
        List<ElectiveDTO> electiveDTOList,
        List<ElectivePreferenceDTO> electivePreferenceDTOList
) {

}
