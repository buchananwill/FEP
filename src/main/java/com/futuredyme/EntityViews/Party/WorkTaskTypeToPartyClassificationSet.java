package com.futuredyme.EntityViews.Party;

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

    public Long getId() {
        return id;
    }

    protected WorkTaskTypeToPartyClassificationSet() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}