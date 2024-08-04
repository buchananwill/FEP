package com.futuredyme.EntityViews.Party;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Collection;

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


    @OneToMany(mappedBy = "partyToWorkTaskTypeClassificationSet")
    private Collection<WorkTaskTypeToPartyToWorkTaskTypeClassification> workTaskTypeToPartyToWorkTaskTypeClassifications;

    @OneToMany(mappedBy = "classificationSetId")
    private Collection<PartyToWorkTaskTypeClassification> partyToWorkTaskTypeClassifications;

    protected PartyToWorkTaskTypeClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<WorkTaskTypeToPartyToWorkTaskTypeClassification> getWorkTaskTypeToPartyToWorkTaskTypeClassifications() {
        return workTaskTypeToPartyToWorkTaskTypeClassifications;
    }

    public void setWorkTaskTypeToPartyToWorkTaskTypeClassifications(Collection<WorkTaskTypeToPartyToWorkTaskTypeClassification> workTaskTypeToPartyToWorkTaskTypeClassifications) {
        this.workTaskTypeToPartyToWorkTaskTypeClassifications = workTaskTypeToPartyToWorkTaskTypeClassifications;
    }

    public Collection<PartyToWorkTaskTypeClassification> getPartyToWorkTaskTypeClassifications() {
        return partyToWorkTaskTypeClassifications;
    }

    public void setPartyToWorkTaskTypeClassifications(Collection<PartyToWorkTaskTypeClassification> partyToWorkTaskTypeClassifications) {
        this.partyToWorkTaskTypeClassifications = partyToWorkTaskTypeClassifications;
    }
}