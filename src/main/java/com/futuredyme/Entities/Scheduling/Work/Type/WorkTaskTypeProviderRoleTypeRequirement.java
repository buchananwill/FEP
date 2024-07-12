package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_type_provider_role_type_requirement")
@Audited
public class WorkTaskTypeProviderRoleTypeRequirement implements IntersectionEntityRead<WorkTaskType, ProviderRoleType> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_role_type_id", nullable = false)
    private ProviderRoleType providerRoleType;

    public WorkTaskTypeProviderRoleTypeRequirement(WorkTaskType workTaskType, ProviderRoleType providerRoleType) {
        this.workTaskType = workTaskType;
        this.providerRoleType = providerRoleType;
        workTaskType.getWorkTaskTypeProviderRoleTypeRequirements().add(this);
    }

    protected WorkTaskTypeProviderRoleTypeRequirement() {
    }

    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public void setProviderRoleType(ProviderRoleType providerRoleType) {
        this.providerRoleType = providerRoleType;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public WorkTaskType getEntityA() {
        return getWorkTaskType();
    }

    @Override
    public ProviderRoleType getEntityB() {
        return getProviderRoleType();
    }
}