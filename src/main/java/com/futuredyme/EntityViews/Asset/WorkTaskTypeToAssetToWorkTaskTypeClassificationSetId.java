package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId implements Serializable {
    private static final long serialVersionUID = -15977478339050795L;

    @ManyToOne
    @JoinColumn(name = "id")
    private WorkTaskType id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private AssetToWorkTaskTypeClassificationSet classificationSet;

    public WorkTaskType getId() {
        return id;
    }

    public AssetToWorkTaskTypeClassificationSet getClassificationSet() {
        return classificationSet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId entity = (WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.classificationSet, entity.classificationSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, classificationSet);
    }

}