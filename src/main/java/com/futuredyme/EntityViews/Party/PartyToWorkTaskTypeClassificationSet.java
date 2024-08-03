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
@Table(name = "party_to_work_task_type_classification_set")
public class PartyToWorkTaskTypeClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    public Long getId() {
        return id;
    }

    protected PartyToWorkTaskTypeClassificationSet() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}