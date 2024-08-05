package com.futuredyme.Dto;

import com.futuredyme.Entities.Calendar.AutoBuildParameters;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import java.io.Serializable;

/**
 * DTO for {@link AutoBuildParameters}
 */
public record AutoBuildParametersDto(@Max(72000000) @Positive Integer multiStepUndoTimeoutMs,
                                     @Max(20) @Positive Integer multiUndoIncrement, boolean saveBuild,
                                     boolean forceSaveMetrics) implements Serializable {
}