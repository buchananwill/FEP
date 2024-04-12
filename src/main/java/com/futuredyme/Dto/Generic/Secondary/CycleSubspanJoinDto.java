package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.CycleSubspanJoin;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link CycleSubspanJoin}
 */
public class CycleSubspanJoinDto implements Serializable, DtoWrapper<CycleSubspanJoin, CycleSubspanJoinDto, Long> {
    private final Long id;
    private final CycleSubspanLeanDto cycleSubspan;
    private final Integer joinOrdinal;

    public CycleSubspanJoinDto(Long id, CycleSubspanLeanDto cycleSubspan, Integer joinOrdinal) {
        this.id = id;
        this.cycleSubspan = cycleSubspan;
        this.joinOrdinal = joinOrdinal;
    }

    public static CycleSubspanJoinDto extract(CycleSubspanJoin cycleSubspanJoin) {
        return new CycleSubspanJoinDto(
                cycleSubspanJoin.getId(),
                cycleSubspanJoin.getCycleSubspan().convertToDto(),
                cycleSubspanJoin.getJoinOrdinal()
        );
    }

    public Long getId() {
        return id;
    }

    public CycleSubspanLeanDto getCycleSubspan() {
        return cycleSubspan;
    }

    public Integer getJoinOrdinal() {
        return joinOrdinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleSubspanJoinDto entity = (CycleSubspanJoinDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.cycleSubspan, entity.cycleSubspan) &&
                Objects.equals(this.joinOrdinal, entity.joinOrdinal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cycleSubspan, joinOrdinal);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "cycleSubspan = " + cycleSubspan + ", " +
                "joinOrdinal = " + joinOrdinal + ")";
    }

    @Override
    public CycleSubspanJoinDto unWrapDto() {
        return this;
    }
}
