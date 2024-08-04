package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WorkTaskTypeToPartyToWorkTaskTypeClassificationId implements Serializable {
    private static final long serialVersionUID = -9045262824853143534L;

    @ManyToOne
    @JoinColumn(name = "id")
    private WorkTaskType id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private PartyToWorkTaskTypeClassificationSet classificationSetId;

    public WorkTaskType getId() {
        return id;
    }

    public PartyToWorkTaskTypeClassificationSet getClassificationSetId() {
        return classificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTaskTypeToPartyToWorkTaskTypeClassificationId entity = (WorkTaskTypeToPartyToWorkTaskTypeClassificationId) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.classificationSetId, entity.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, classificationSetId);
    }

}