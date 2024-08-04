package com.futuredyme.EntityViews.Party;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Collection;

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
    @OneToMany(mappedBy = "workTaskTypeToPartyClassificationSet")
    private Collection<PartyToWorkTaskTypeToPartyClassification> partyToWorkTaskTypeToPartyClassifications;

    @OneToMany(mappedBy = "classificationSetId")
    private Collection<WorkTaskTypeToPartyClassification> workTaskTypeToPartyClassifications;

    protected WorkTaskTypeToPartyClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<PartyToWorkTaskTypeToPartyClassification> getPartyToWorkTaskTypeToPartyClassifications() {
        return partyToWorkTaskTypeToPartyClassifications;
    }

    public void setPartyToWorkTaskTypeToPartyClassifications(Collection<PartyToWorkTaskTypeToPartyClassification> partyToWorkTaskTypeToPartyClassifications) {
        this.partyToWorkTaskTypeToPartyClassifications = partyToWorkTaskTypeToPartyClassifications;
    }

    public Collection<WorkTaskTypeToPartyClassification> getWorkTaskTypeToPartyClassifications() {
        return workTaskTypeToPartyClassifications;
    }

    public void setWorkTaskTypeToPartyClassifications(Collection<WorkTaskTypeToPartyClassification> workTaskTypeToPartyClassifications) {
        this.workTaskTypeToPartyClassifications = workTaskTypeToPartyClassifications;
    }
}