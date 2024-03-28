package com.futuredyme.Data.Generic.Roles.Party;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskCompetencyDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Objects;

@Entity
@Table(name = AcademicConstants.WORK_TASK_COMPETENCY, uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_task_competency", columnNames = {"provider_role_id", "work_task_type_id"})
})
@Audited
public class WorkTaskCompetency implements SelfSerializing<WorkTaskCompetency, WorkTaskCompetencyDto> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.WORK_TASK_COMPETENCY_COLUMN_ID_NAME, nullable = false)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_role_id", nullable = false)
    private ProviderRole providerRole;
    @Column(name = AcademicConstants.WORK_TASK_COMPETENCY_COLUMN_COMPETENCYRATING_NAME, nullable = false)
    private Float competencyRating = 1F;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private WorkTaskType workTaskType;

    protected WorkTaskCompetency() {
    }

    public WorkTaskCompetency(ProviderRole providerRole) {
        this.providerRole = providerRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskCompetency that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        else return Objects.equals(providerRole, that.getProviderRole()) && Objects.equals(workTaskType, that.getWorkTaskType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(providerRole, workTaskType);
    }

    public WorkTaskCompetency(ProviderRole providerRole, WorkTaskType workTaskType) {
        this.providerRole = providerRole;
        this.workTaskType = workTaskType;
        providerRole.getWorkTaskCompetencies().add(this);
        workTaskType.getWorkTaskCompetencies().add(this);
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public WorkTaskCompetency setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
        return this;
    }

    public Long getId() {
        return id;
    }

    public WorkTaskCompetency setId(Long id) {
        this.id = id;
        return this;
    }

    public Float getCompetencyRating() {
        return competencyRating;
    }

    public WorkTaskCompetency setCompetencyRating(Float competencyRating) {
        this.competencyRating = competencyRating;
        return this;
    }

    public ProviderRole getProviderRole() {
        return providerRole;
    }

    public WorkTaskCompetency setProviderPartyRole(ProviderRole providerRole) {
        this.providerRole = providerRole;
        return this;
    }

    @Override
    public WorkTaskCompetencyDto convertToDto() {
        return new WorkTaskCompetencyDto(this);
    }
}