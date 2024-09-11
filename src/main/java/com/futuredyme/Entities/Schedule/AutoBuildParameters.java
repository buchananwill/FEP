package com.futuredyme.Entities.Schedule;

import com.futuredyme.Dto.AutoBuildParametersDto;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

@Embeddable
public class AutoBuildParameters {
    public static final int TWO_HOURS_IN_MILLISECONDS = 72_000_000;
    public static final int TWENTY_WOULD_1100_STEPS_AFTER_10_INCREMENTS = 20;
    @Column(name = "multi_step_undo_timeout_ms", nullable = true)
    @Positive
    @Max(TWO_HOURS_IN_MILLISECONDS)
    private Integer multiStepUndoTimeoutMs = 20_000;

    @Column(name = "multi_undo_increment", nullable = true)
    @Positive
    @Max(TWENTY_WOULD_1100_STEPS_AFTER_10_INCREMENTS)
    private Integer multiUndoIncrement = 5;

    @Column(name = "save_build", nullable = true)
    private boolean saveBuild = true;

    @Column(name = "force_save_metrics", nullable = true)
    private boolean forceSaveMetrics = false;

    public AutoBuildParameters() {
    }

    public AutoBuildParameters(AutoBuildParametersDto autoBuildParametersDto) {
        forceSaveMetrics = autoBuildParametersDto.forceSaveMetrics();
        saveBuild = autoBuildParametersDto.saveBuild();
        if (autoBuildParametersDto.multiStepUndoTimeoutMs() != null) multiStepUndoTimeoutMs = autoBuildParametersDto.multiStepUndoTimeoutMs();
        if (autoBuildParametersDto.multiUndoIncrement() != null) multiUndoIncrement = autoBuildParametersDto.multiUndoIncrement();
    }

    public boolean getForceSaveMetrics() {
        return forceSaveMetrics;
    }

    public void setForceSaveMetrics(boolean forceSaveMetrics) {
        this.forceSaveMetrics = forceSaveMetrics;
    }

    public boolean getSaveBuild() {
        return saveBuild;
    }

    public void setSaveBuild(boolean saveBuild) {
        this.saveBuild = saveBuild;
    }

    public Integer getMultiUndoIncrement() {
        return multiUndoIncrement;
    }

    public void setMultiUndoIncrement(Integer multiUndoIncrement) {
        this.multiUndoIncrement = multiUndoIncrement;
    }

    public Integer getMultiStepUndoTimeoutMs() {
        return multiStepUndoTimeoutMs;
    }

    public void setMultiStepUndoTimeoutMs(Integer multiStepUndoTimeoutMs) {
        this.multiStepUndoTimeoutMs = multiStepUndoTimeoutMs;
    }
}