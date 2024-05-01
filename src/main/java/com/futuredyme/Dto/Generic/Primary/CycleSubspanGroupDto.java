package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO for {@link CycleSubspanGroup}
 */
@GenerateZodSchema
public class CycleSubspanGroupDto implements Serializable, DtoWrapper<CycleSubspanGroup, CycleSubspanGroupDto, UUID>, CollectionDto<CycleSubspanJoinDto, Long> {
    private final List<CycleSubspanJoinDto> cycleSubspanJoins;
    private final UUID id;

    public CycleSubspanGroupDto(UUID id, List<CycleSubspanJoinDto> cycleSubspanJoins) {
        this.cycleSubspanJoins = cycleSubspanJoins;
        this.id = id;
    }

    public static CycleSubspanGroupDto extract(CycleSubspanGroup cycleSubspanGroup) {
        return new CycleSubspanGroupDto(
                cycleSubspanGroup.getId(), cycleSubspanGroup.getCycleSubspanJoins().stream().map(CycleSubspanJoin::convertToDto).toList()
        );
    }

    public List<CycleSubspanJoinDto> getCycleSubspanJoins() {
        return cycleSubspanJoins;
    }

    public UUID getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleSubspanGroupDto entity = (CycleSubspanGroupDto) o;
        return Objects.equals(this.cycleSubspanJoins, entity.cycleSubspanJoins) &&
                Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanJoins, id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "cycleSubspanJoins = " + cycleSubspanJoins + ", " +
                "id = " + id + ")";
    }


    @Override
    public CycleSubspanGroupDto unWrapDto() {
        return this;
    }

    @Override
    public List<CycleSubspanJoinDto> getItemDtoList() {
        return getCycleSubspanJoins();
    }

    /**
     * Returns the list of CycleSubspan IDs.
     * */
    @Override
    public Set<Long> getElementIdSet() {
        return cycleSubspanJoins.stream().map(CycleSubspanJoinDto::getCycleSubspanId).collect(Collectors.toSet());
    }
}