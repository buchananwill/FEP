package com.futuredyme.EntityViews;

import com.futuredyme.EntityViews.Party.WorkTaskTypeToPartyClassification;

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
    private final Long classificationSetId;

    public WorkTaskTypeToPartyClassificationDto(Long id, String partySubset, Long classificationSetId) {
        this.id = id;
        this.partySubset = Arrays.stream(partySubset.split(",")).map(Long::parseLong).toList();
        this.classificationSetId = classificationSetId;
    }

    public Long getId() {
        return id;
    }

    public List<Long> getPartySubset() {
        return partySubset;
    }

    public Long getClassificationSetId() {
        return classificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkTaskTypeToPartyClassificationDto entity = (WorkTaskTypeToPartyClassificationDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.partySubset, entity.partySubset) &&
                Objects.equals(this.classificationSetId, entity.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, partySubset, classificationSetId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partySubset = " + partySubset + ", " +
                "workTaskTypeToPartyClass = " + classificationSetId + ")";
    }
}