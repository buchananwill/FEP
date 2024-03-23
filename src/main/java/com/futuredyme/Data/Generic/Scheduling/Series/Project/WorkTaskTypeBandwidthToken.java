package com.futuredyme.Data.Generic.Scheduling.Series.Project;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@SchedulingLogic.Assumption("Current usage depends on shared tokens being for cycles with exactly the same number of span allocations.")
@Entity
@Table(name = "knowledge_domain_bandwidth_token")
@Audited
public class WorkTaskTypeBandwidthToken {

    @Id
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    private Integer value;
    @OneToMany(mappedBy = "workTaskTypeBandwidthToken", fetch = FetchType.LAZY, cascade = {CascadeType.ALL})
    private Collection<WorkProjectSeries> workProjectSeries = new HashSet<>();

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public WorkTaskTypeBandwidthToken(UUID id, Integer value, WorkTaskType workTaskType) {
        this.id = id;
        this.value = value;
        this.workTaskType = workTaskType;
    }

    public WorkTaskTypeBandwidthToken() {
    }

    protected void setId(UUID id) {
        this.id = id;
    }

    protected void setValue(Integer value) {
        this.value = value;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return workTaskType.getKnowledgeDomain();
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return workTaskType.getKnowledgeLevel();
    }

    public Integer getValue() {
        return value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskTypeBandwidthToken that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[";
//                +
//                "courseId=" + getId + ", " +
//                "serviceProductCategory=" + knowledgeDomain + ", " +
//                "serviceProductGroup=" + knowledgeLevel + ", " +
//                "value=" + value + ']';
    }

    public Collection<WorkProjectSeries> getWorkProjectSeries() {
        return workProjectSeries;
    }

}
