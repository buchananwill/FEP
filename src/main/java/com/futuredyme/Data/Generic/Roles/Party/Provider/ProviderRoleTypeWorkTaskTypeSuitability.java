package com.futuredyme.Data.Generic.Roles.Party.Provider;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskCompetencyDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.util.Objects;

/**
 * Describes the suitability of a given party to perform a given role type within a given task type.
 * */
@Entity
@Table(name = AcademicConstants.WORK_TASK_COMPETENCY, uniqueConstraints = {
        @UniqueConstraint(name = "uc_provider_role_type_work_task_type_suitability", columnNames = {"party_id", "provider_role_type_id", "work_task_type_id"})
})
@Audited
public class ProviderRoleTypeWorkTaskTypeSuitability implements SelfSerializing<ProviderRoleTypeWorkTaskTypeSuitability, WorkTaskCompetencyDto> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.WORK_TASK_COMPETENCY_COLUMN_ID_NAME, nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_role_type_id", nullable = false)
    private ProviderRoleType providerRoleType;
    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private WorkTaskType workTaskType;

    @Column(name = AcademicConstants.PROVIDER_ROLE_TYPE_WORK_TASK_TYPE_SUITABILITY_RATING, nullable = false)
    private Float rating = 1F;


    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public Party getParty() {
        return party;
    }

    protected ProviderRoleTypeWorkTaskTypeSuitability() {
    }

    public ProviderRoleTypeWorkTaskTypeSuitability(Party party, ProviderRoleType providerRoleType, WorkTaskType workTaskType) {
        this.party = party;
        this.providerRoleType = providerRoleType;
        this.workTaskType = workTaskType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderRoleTypeWorkTaskTypeSuitability that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        else return Objects.equals(party, that.getParty()) && Objects.equals(workTaskType, that.getWorkTaskType()) && Objects.equals(providerRoleType, that.getProviderRoleType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(party, workTaskType, providerRoleType);
    }

    public ProviderRoleTypeWorkTaskTypeSuitability(Party party, WorkTaskType workTaskType) {
        this.party = party;
        this.workTaskType = workTaskType;
        party.getWorkTaskTypeProviderRoleTypeSuitabilities().add(this);
        workTaskType.getProviderRoleTypeWorkTaskTypeSuitabilities().add(this);
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public ProviderRoleTypeWorkTaskTypeSuitability setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
        return this;
    }

    public Long getId() {
        return id;
    }

    public ProviderRoleTypeWorkTaskTypeSuitability setId(Long id) {
        this.id = id;
        return this;
    }

    public Float getRating() {
        return rating;
    }

    public ProviderRoleTypeWorkTaskTypeSuitability setRating(Float rating) {
        this.rating = rating;
        return this;
    }

    @Override
    public WorkTaskCompetencyDto convertToDto() {
        return new WorkTaskCompetencyDto(this);
    }
}