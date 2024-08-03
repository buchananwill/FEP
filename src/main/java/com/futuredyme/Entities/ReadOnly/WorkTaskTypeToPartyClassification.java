package com.futuredyme.Entities.ReadOnly;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "work_task_type_to_party_classification")
public class WorkTaskTypeToPartyClassification {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "party_subset")
    private String partySubset;

    @Column(name = "work_task_type_to_party_class")
    private Long workTaskTypeToPartyClass;

    public Long getWorkTaskTypeToPartyClass() {
        return workTaskTypeToPartyClass;
    }

    public String getPartySubset() {
        return partySubset;
    }



    public Long getId() {
        return id;
    }
}
