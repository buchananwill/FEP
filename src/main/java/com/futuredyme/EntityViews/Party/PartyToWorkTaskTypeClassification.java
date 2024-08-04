package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Party.Party;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "party_to_work_task_type_classification")
public class PartyToWorkTaskTypeClassification {
    @Id
    @JoinColumn(name = "id")
    @OneToOne
    private Party id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private PartyToWorkTaskTypeClassificationSet classificationSetId;

    public Party getId() {
        return id;
    }

    public PartyToWorkTaskTypeClassificationSet getClassificationSetId() {
        return classificationSetId;
    }

    protected PartyToWorkTaskTypeClassification() {
    }
}