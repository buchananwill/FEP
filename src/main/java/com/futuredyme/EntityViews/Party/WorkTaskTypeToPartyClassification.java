package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_party_classification")
public class WorkTaskTypeToPartyClassification {

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private WorkTaskType workTaskType;

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToPartyClassificationSet classificationSetId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public WorkTaskTypeToPartyClassificationSet getClassificationSetId() {
        return classificationSetId;
    }

    protected WorkTaskTypeToPartyClassification() {
    }
}