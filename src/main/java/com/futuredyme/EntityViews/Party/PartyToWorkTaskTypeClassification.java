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

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private Party party;

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private PartyToWorkTaskTypeClassificationSet classificationSetId;

    protected PartyToWorkTaskTypeClassification() {
    }

    public Long getId() {
        return id;
    }

    public Party getParty() {
        return party;
    }

    public PartyToWorkTaskTypeClassificationSet getClassificationSetId() {
        return classificationSetId;
    }
}