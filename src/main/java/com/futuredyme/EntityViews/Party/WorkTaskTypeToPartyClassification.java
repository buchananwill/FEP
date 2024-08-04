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
    @Id
    @JoinColumn(name = "id")
    @OneToOne
    private WorkTaskType id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToPartyClassificationSet classificationSetId;

    public WorkTaskType getId() {
        return id;
    }

    public WorkTaskTypeToPartyClassificationSet getClassificationSetId() {
        return classificationSetId;
    }

    protected WorkTaskTypeToPartyClassification() {
    }
}