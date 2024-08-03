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
@Table(name = "party_to_work_task_type_classification_set")
public class PartyToWorkTaskTypeClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "party_subset", length = Integer.MAX_VALUE)
    private String partySubset;

    @Column(name = "work_task_type_subset", length = Integer.MAX_VALUE)
    private String workTaskTypeSubset;

    public Long getId() {
        return id;
    }

    public String getPartySubset() {
        return partySubset;
    }

    public String getWorkTaskTypeSubset() {
        return workTaskTypeSubset;
    }

    protected PartyToWorkTaskTypeClassificationSet() {
    }
}