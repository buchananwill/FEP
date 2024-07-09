package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.PartyClassificationItemDto;
import com.futuredyme.Entities.Party.Party;
import jakarta.persistence.*;

@Entity
@Table(name = "provider_role_type_classification_item")
public class PartyClassificationItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_type_classification_id", nullable = false)
    private TaskTypeClassification taskTypeClassification;

    @ManyToOne(optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public PartyClassificationItem() {
    }

    public PartyClassificationItem(TaskTypeClassification taskTypeClassification, Party party) {
        this.taskTypeClassification = taskTypeClassification;
        this.party = party;
        taskTypeClassification.getPartyClassificationItems().add(this);
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public TaskTypeClassification getTaskTypeClassification() {
        return taskTypeClassification;
    }

    public void setTaskTypeClassification(TaskTypeClassification taskTypeClassification) {
        this.taskTypeClassification = taskTypeClassification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PartyClassificationItemDto convertToDto() {
        return new PartyClassificationItemDto(
                getId(),
                getTaskTypeClassification().getId(),
                getParty().getId()
        );
    }
}