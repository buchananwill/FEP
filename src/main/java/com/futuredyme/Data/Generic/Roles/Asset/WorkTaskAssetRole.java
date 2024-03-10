package com.futuredyme.Data.Generic.Roles.Asset;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "work_task_asset_role")
@Audited
public class WorkTaskAssetRole {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskAssetRole that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Column(name = "name")
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_role_type_id", nullable = false)
    private AssetRoleType assetRoleType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}