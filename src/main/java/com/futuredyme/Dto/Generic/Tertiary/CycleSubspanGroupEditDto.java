package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Edit wrapper for {@link CycleSubspan} / {@link com.futuredyme.Entities.Time.CycleSubspanGroup} / {@link com.futuredyme.Entities.Time.CycleSubspanJoin}
 */
@GenerateZodSchema
public class CycleSubspanGroupEditDto implements Serializable, LongIdentifiable {
    private final Long id;
    @NotNull
    private final TimeSpanDto timeSpanDto;
    private final Long parentCycleId;
    private final String description;
    @NotNull
    private final Integer zeroIndexedCycleDay;

    @JsonSetter(nulls = Nulls.AS_EMPTY, contentNulls = Nulls.AS_EMPTY)
    private final List<Integer> sizesStartingAtCycleSubspanId;

    private final Integer maxGroupSize;

    @JsonCreator
    public CycleSubspanGroupEditDto(Long id, TimeSpanDto timeSpanDto, Long parentCycleId, String description, Integer zeroIndexedCycleDay, @Nullable List<Integer> sizesStartingAtCycleSubspanId, Integer maxGroupSize) {
        this.id = id;
        this.timeSpanDto = timeSpanDto;
        this.parentCycleId = parentCycleId;
        this.description = description;
        this.zeroIndexedCycleDay = zeroIndexedCycleDay;
        this.sizesStartingAtCycleSubspanId = sizesStartingAtCycleSubspanId == null ? new ArrayList<>() : sizesStartingAtCycleSubspanId;
        this.maxGroupSize = maxGroupSize;
    }
    public CycleSubspanGroupEditDto(CycleSubspanDto cycleSubspanDto, List<Integer> sizesStartingAtCycleSubspanId, Integer maxGroupSize) {
        id = cycleSubspanDto.getId();
        timeSpanDto = cycleSubspanDto.getTimeSpanDto();
        parentCycleId = cycleSubspanDto.getParentCycleId();
        description = cycleSubspanDto.getDescription();
        zeroIndexedCycleDay = cycleSubspanDto.getZeroIndexedCycleDay();
        this.sizesStartingAtCycleSubspanId = sizesStartingAtCycleSubspanId;
        this.maxGroupSize = maxGroupSize;
    }


    public Long getId() {
        return id;
    }

    public TimeSpanDto getTimeSpanDto() {
        return timeSpanDto;
    }

    public Long getParentCycleId() {
        return parentCycleId;
    }

    public String getDescription() {
        return description;
    }

    public Integer getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, timeSpanDto, parentCycleId, description, zeroIndexedCycleDay);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleSubspanGroupEditDto entity = (CycleSubspanGroupEditDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.timeSpanDto, entity.timeSpanDto) &&
                Objects.equals(this.parentCycleId, entity.parentCycleId) &&
                Objects.equals(this.description, entity.description) &&
                Objects.equals(this.zeroIndexedCycleDay, entity.zeroIndexedCycleDay);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "timeSpan = " + timeSpanDto + ", " +
                "parentCycleId = " + parentCycleId + ", " +
                "description = " + description + ", " +
                "zeroIndexedCycleDay = " + zeroIndexedCycleDay + ")";
    }

    public List<Integer> getSizesStartingAtCycleSubspanId() {
        return sizesStartingAtCycleSubspanId;
    }

    public Integer getMaxGroupSize() {
        return maxGroupSize;
    }
}