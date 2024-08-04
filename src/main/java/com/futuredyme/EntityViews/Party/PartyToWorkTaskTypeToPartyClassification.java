package com.futuredyme.EntityViews.Party;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "party_to_work_task_type_to_party_classification")
public class PartyToWorkTaskTypeToPartyClassification {
    @EmbeddedId
    private PartyToWorkTaskTypeToPartyClassificationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("classificationSetId")
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToPartyClassificationSet workTaskTypeToPartyClassificationSet;

    public WorkTaskTypeToPartyClassificationSet getWorkTaskTypeToPartyClassificationSet() {
        return workTaskTypeToPartyClassificationSet;
    }

    public void setWorkTaskTypeToPartyClassificationSet(WorkTaskTypeToPartyClassificationSet workTaskTypeToPartyClassificationSet) {
        this.workTaskTypeToPartyClassificationSet = workTaskTypeToPartyClassificationSet;
    }

    public PartyToWorkTaskTypeToPartyClassificationId getId() {
        return id;
    }

    public void setId(PartyToWorkTaskTypeToPartyClassificationId id) {
        this.id = id;
    }

    protected PartyToWorkTaskTypeToPartyClassification() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}