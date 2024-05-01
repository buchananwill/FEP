package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link CycleSubspanJoin}
 */
@GenerateZodSchema
public class CycleSubspanJoinDto implements Serializable, DtoWrapper<CycleSubspanJoin, CycleSubspanJoinDto, Long>, IntersectionDto<UUID, Long> {
    private final Long id;
    private final UUID cycleSubspanGroupId;
    private final Integer cycleSubspanGroupSize;
    private final Integer joinOrdinal;
    private final Long cycleSubspanId;
    private final String cycleSubspanDescription;

    public CycleSubspanJoinDto(
            Long id,
            UUID cycleSubspanGroupId,
            Integer cycleSubspanGroupSize,
            Integer joinOrdinal,
            Long cycleSubspanId,
            String cycleSubspanDescription
    ) {
        this.id = id;
        this.joinOrdinal = joinOrdinal;
        this.cycleSubspanGroupSize = cycleSubspanGroupSize;
        this.cycleSubspanGroupId = cycleSubspanGroupId;
        this.cycleSubspanId = cycleSubspanId;
        this.cycleSubspanDescription = cycleSubspanDescription;
    }

    public static CycleSubspanJoinDto extract(CycleSubspanJoin cycleSubspanJoin) {
        return new CycleSubspanJoinDto(
                cycleSubspanJoin.getId(),
                cycleSubspanJoin.getCycleSubspanGroup().getId(),
                cycleSubspanJoin.getCycleSubspanGroup().getSize(),
                cycleSubspanJoin.getJoinOrdinal(),
                cycleSubspanJoin.getCycleSubspan().getId(),
                cycleSubspanJoin.getCycleSubspan().getDescription()
        );
    }

    public Long getId() {
        return id;
    }

    public Integer getJoinOrdinal() {
        return joinOrdinal;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoinDto that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(cycleSubspanGroupId, that.cycleSubspanGroupId) && Objects.equals(cycleSubspanGroupSize, that.cycleSubspanGroupSize) && Objects.equals(joinOrdinal, that.joinOrdinal) && Objects.equals(cycleSubspanId, that.cycleSubspanId) && Objects.equals(cycleSubspanDescription, that.cycleSubspanDescription);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cycleSubspanGroupId, cycleSubspanGroupSize, joinOrdinal, cycleSubspanId, cycleSubspanDescription);
    }

    @Override
    public CycleSubspanJoinDto unWrapDto() {
        return this;
    }

    public Integer getCycleSubspanGroupSize() {
        return cycleSubspanGroupSize;
    }

    public UUID getCycleSubspanGroupId() {
        return cycleSubspanGroupId;
    }

    @Override
    public UUID getIdEntityA() {
        return getCycleSubspanGroupId();
    }

    @Override
    public Long getIdEntityB() {
        return getCycleSubspanId();
    }

    public Long getCycleSubspanId() {
        return cycleSubspanId;
    }

    public String getCycleSubspanDescription() {
        return cycleSubspanDescription;
    }
}
