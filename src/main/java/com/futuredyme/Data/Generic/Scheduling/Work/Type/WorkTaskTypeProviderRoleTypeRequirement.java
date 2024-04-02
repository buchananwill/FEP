package com.futuredyme.Data.Generic.Scheduling.Work.Type;

import com.futuredyme.Data.Generic.Interfaces.IntersectionEntityRead;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType;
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
    public WorkTaskType getFirstType() {
        return getWorkTaskType();
    }

    @Override
    public ProviderRoleType getSecondType() {
        return getProviderRoleType();
    }
}