package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "party_to_work_task_type_classification_set")
public class PartyToWorkTaskTypeClassificationSet implements Classification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> {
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

    @Override
    public Set<Party> getSetOfT() {
        return Optional.ofNullable(getPartyToWorkTaskTypeClassifications()).orElse(new ArrayList<>()).stream().map(PartyToWorkTaskTypeClassification::getParty).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return WorkTaskType.getWorkTaskTypeResourceRequirements(getSetOfU());
    }

    @Override
    public Set<WorkTaskType> getSetOfU() {
        return Optional.ofNullable(getWorkTaskTypeToPartyToWorkTaskTypeClassifications()).orElse(new ArrayList<>()).stream().map(WorkTaskTypeToPartyToWorkTaskTypeClassification::getId).map(WorkTaskTypeToPartyToWorkTaskTypeClassificationId::getId).collect(Collectors.toSet());
    }

    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }
}