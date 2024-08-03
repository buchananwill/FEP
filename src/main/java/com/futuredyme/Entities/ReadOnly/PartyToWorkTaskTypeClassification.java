package com.futuredyme.Entities.ReadOnly;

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
@Table(name = "party_to_work_task_type_classification")
public class PartyToWorkTaskTypeClassification {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "work_task_type_subset", length = Integer.MAX_VALUE)
    private String workTaskTypeSubset;

    @Column(name = "party_to_work_task_type_class")
    private Long partyToWorkTaskTypeClass;

    public Long getId() {
        return id;
    }

    public String getWorkTaskTypeSubset() {
        return workTaskTypeSubset;
    }

    public Long getPartyToWorkTaskTypeClass() {
        return partyToWorkTaskTypeClass;
    }

    protected PartyToWorkTaskTypeClassification() {
    }
}