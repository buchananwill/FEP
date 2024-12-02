package com.futuredyme.Dto;

import com.futuredyme.Entities.Schedule.CostParameter;

import java.io.Serializable;

/**
 * DTO for {@link CostParameter}
 */
public record CostParameterDto(Long id, String name, Long scheduleId, Integer position) implements Serializable {
}