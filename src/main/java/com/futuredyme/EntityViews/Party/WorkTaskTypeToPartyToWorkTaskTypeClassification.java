package com.futuredyme.EntityViews.Party;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_party_to_work_task_type_classification")
public class WorkTaskTypeToPartyToWorkTaskTypeClassification {
    @EmbeddedId
    private WorkTaskTypeToPartyToWorkTaskTypeClassificationId id;


    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("classificationSetId")
    @JoinColumn(name = "classification_set_id")
    private PartyToWorkTaskTypeClassificationSet partyToWorkTaskTypeClassificationSet;

    protected WorkTaskTypeToPartyToWorkTaskTypeClassification() {
    }

    public PartyToWorkTaskTypeClassificationSet getPartyToWorkTaskTypeClassificationSet() {
        return partyToWorkTaskTypeClassificationSet;
    }

    public void setPartyToWorkTaskTypeClassificationSet(PartyToWorkTaskTypeClassificationSet partyToWorkTaskTypeClassificationSet) {
        this.partyToWorkTaskTypeClassificationSet = partyToWorkTaskTypeClassificationSet;
    }

    public WorkTaskTypeToPartyToWorkTaskTypeClassificationId getId() {
        return id;
    }

    public void setId(WorkTaskTypeToPartyToWorkTaskTypeClassificationId id) {
        this.id = id;
    }

    //TODO [Reverse Engineering] generate columns from DB
}