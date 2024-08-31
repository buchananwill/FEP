package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Objects;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_classification")
public class WorkTaskTypeToAssetClassification {

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private WorkTaskType workTaskType;

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskTypeToAssetClassification that)) return false;
        return Objects.equals(getWorkTaskType(), that.getWorkTaskType()) && Objects.equals(getClassificationSet(), that.getClassificationSet());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getWorkTaskType(), getClassificationSet());
    }

    @JoinColumn(name = "classification_set_id")
    @ManyToOne
    private WorkTaskTypeToAssetClassificationSet classificationSet;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public WorkTaskTypeToAssetClassificationSet getClassificationSet() {
        return classificationSet;
    }

    protected WorkTaskTypeToAssetClassification() {
    }
}