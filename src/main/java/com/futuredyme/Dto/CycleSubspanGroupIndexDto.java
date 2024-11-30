package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.CycleSlice;
import com.futuredyme.EntityViews.time.CycleSubspanGroupIndex;
import com.futuredyme.Utils.Maths;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalTime;
import java.util.*;

// TODO Schedule BOM: add the group start time and group end time to this entity.
/**
 * DTO for {@link CycleSubspanGroupIndex}
 */
public final class CycleSubspanGroupIndexDto implements Serializable, DtoWrapper<CycleSubspanGroupIndex, CycleSubspanGroupIndexDto, Long>, CycleSlice {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long cycleSubspanGroupId;
    private final String cycleSubspanIndexList;
    private final Integer cycleSubspanGroupIndex;
    private final Long cycleId;
    private final Integer size;
    private final Integer zeroIndexedCycleDay;
    private final String subsetIdList;
    private final List<Long> subsetIdListCached = new ArrayList<>();
    private final Set<Integer> indexSetCached = new HashSet<>();
    private final int zeroIndexedCached;
    @Getter
    private final LocalTime groupStartTime;
    @Getter
    private final LocalTime groupEndTime;

    /**
     *
     */
    public CycleSubspanGroupIndexDto(
            Long cycleSubspanGroupId,
            String cycleSubspanIndexList,
            Integer cycleSubspanGroupIndex,
            Long cycleId,
            Integer size,
            Integer zeroIndexedCycleDay,
            String subsetIdList, LocalTime groupStartTime, LocalTime groupEndTime) {
        this.cycleSubspanGroupId = cycleSubspanGroupId;
        this.cycleSubspanIndexList = cycleSubspanIndexList;
        this.cycleSubspanGroupIndex = cycleSubspanGroupIndex;
        this.cycleId = cycleId;
        this.size = size;
        this.zeroIndexedCycleDay = zeroIndexedCycleDay;
        this.subsetIdList = subsetIdList;
        this.groupStartTime = groupStartTime;
        this.groupEndTime = groupEndTime;
        subsetIdListCached.addAll(cacheSubsetList());
        indexSetCached.addAll(cacheIndexSet());
        zeroIndexedCached = cacheZeroIndex();
    }

    private Set<Integer> cacheIndexSet() {
        return Maths.parseToNumberCollection(cycleSubspanIndexList, str -> Maths.correctToZeroIndexing(Integer.parseInt(str)), new HashSet<>());
    }

    private Set<Long> cacheSubsetList() {

        return Maths.parseToNumberCollection(subsetIdList, Long::parseLong, new HashSet<>());
    }

    private int cacheZeroIndex() {
        return Maths.correctToZeroIndexing(cycleSubspanGroupIndex);
    }
    public Set<Integer> getCycleSubspanIndexIntSetZeroIndexed() {
        return indexSetCached;
    }

    public List<Long> getCycleSubspanGroupSubsetIdList() {
        return subsetIdListCached;
    }

    public int getZeroIndexed() {
        return zeroIndexedCached;
    }

    public Long cycleSubspanGroupId() {
        return cycleSubspanGroupId;
    }

    public String cycleSubspanIndexList() {
        return cycleSubspanIndexList;
    }

    public Integer cycleSubspanGroupIndex() {
        return cycleSubspanGroupIndex;
    }

    public Long cycleId() {
        return cycleId;
    }

    public Integer size() {
        return size;
    }

    public Integer zeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    public String subsetIdList() {
        return subsetIdList;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CycleSubspanGroupIndexDto) obj;
        return Objects.equals(this.cycleSubspanGroupId, that.cycleSubspanGroupId) &&
                Objects.equals(this.cycleSubspanIndexList, that.cycleSubspanIndexList) &&
                Objects.equals(this.cycleSubspanGroupIndex, that.cycleSubspanGroupIndex) &&
                Objects.equals(this.cycleId, that.cycleId) &&
                Objects.equals(this.size, that.size) &&
                Objects.equals(this.zeroIndexedCycleDay, that.zeroIndexedCycleDay) &&
                Objects.equals(this.subsetIdList, that.subsetIdList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroupId, cycleSubspanIndexList, cycleSubspanGroupIndex, cycleId, size, zeroIndexedCycleDay, subsetIdList);
    }

    @Override
    public String toString() {
        return "CycleSubspanGroupIndexDto[" +
                "cycleSubspanGroupId=" + cycleSubspanGroupId + ", " +
                "cycleSubspanIndexList=" + cycleSubspanIndexList + ", " +
                "cycleSubspanGroupIndex=" + cycleSubspanGroupIndex + ", " +
                "cycleId=" + cycleId + ", " +
                "size=" + size + ", " +
                "zeroIndexedCycleDay=" + zeroIndexedCycleDay + ", " +
                "subsetIdList=" + subsetIdList + ']';
    }

    @Override
    public CycleSubspanGroupIndexDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return cycleSubspanGroupId;
    }

    @Override
    public LocalTime getStartTime() {
        return groupStartTime;
    }

    @Override
    public int getCycleDay() {
        return zeroIndexedCycleDay;
    }

    @Override
    public LocalTime getEndTime() {
        return getGroupEndTime();
    }
}