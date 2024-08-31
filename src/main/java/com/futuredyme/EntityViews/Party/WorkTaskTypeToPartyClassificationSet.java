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
@Table(name = "work_task_type_to_party_classification_set")
public class WorkTaskTypeToPartyClassificationSet implements Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> {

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

    @Override
    public Set<WorkTaskType> getSetOfT() {
        return Optional.ofNullable(getWorkTaskTypeToPartyClassifications()).orElse(new ArrayList<>()).stream().map(WorkTaskTypeToPartyClassification::getWorkTaskType).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return WorkTaskType.getWorkTaskTypeResourceRequirements(getSetOfT());
    }

    @Override
    public Set<Party> getSetOfU() {
        return Optional.ofNullable(getPartyToWorkTaskTypeToPartyClassifications()).orElse(new ArrayList<>()).stream().map(PartyToWorkTaskTypeToPartyClassification::getId).map(PartyToWorkTaskTypeToPartyClassificationId::getId).collect(Collectors.toSet());
    }

    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }
}