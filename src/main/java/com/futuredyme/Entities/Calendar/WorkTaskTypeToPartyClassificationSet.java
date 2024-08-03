package com.futuredyme.Entities.Calendar;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_party_classification_set")
public class WorkTaskTypeToPartyClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "work_task_type_subset", length = Integer.MAX_VALUE)
    private String workTaskTypeSubset;

    @Column(name = "party_subset", length = Integer.MAX_VALUE)
    private String partySubset;

    public Long getId() {
        return id;
    }

    public String getWorkTaskTypeSubset() {
        return workTaskTypeSubset;
    }

    public String getPartySubset() {
        return partySubset;
    }

    protected WorkTaskTypeToPartyClassificationSet() {
    }
}