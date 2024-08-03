package com.futuredyme.EntityViews;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkTaskTypeToPartyClassification}
 */
public class WorkTaskTypeToPartyClassificationDto implements Serializable {
    private final Long id;
    private final List<Long> partySubset;
    private final Long workTaskTypeToPartyClass;

    public WorkTaskTypeToPartyClassificationDto(Long id, String partySubset, Long workTaskTypeToPartyClass) {
        this.id = id;
        this.partySubset = Arrays.stream(partySubset.split(",")).map(Long::parseLong).toList();
        this.workTaskTypeToPartyClass = workTaskTypeToPartyClass;
    }

    public Long getId() {
        return id;
    }

    public List<Long> getPartySubset() {
        return partySubset;
    }

    public Long getWorkTaskTypeToPartyClass() {
        return workTaskTypeToPartyClass;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkTaskTypeToPartyClassificationDto entity = (WorkTaskTypeToPartyClassificationDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.partySubset, entity.partySubset) &&
                Objects.equals(this.workTaskTypeToPartyClass, entity.workTaskTypeToPartyClass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, partySubset, workTaskTypeToPartyClass);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partySubset = " + partySubset + ", " +
                "workTaskTypeToPartyClass = " + workTaskTypeToPartyClass + ")";
    }
}