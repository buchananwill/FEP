package com.futuredyme.Data.Generic.Scheduling.Work.Tasks;

import com.futuredyme.Data.Generic.Roles.Asset.AssetRole;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "work_task_utilization")
@Audited
public class WorkTaskUtilization {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "asset_role_id")
    private AssetRole assetRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_id", nullable = false)
    private WorkTask workTask;

    public WorkTask getWorkTask() {
        return workTask;
    }

    public AssetRole getAssetRole() {
        return assetRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskUtilization that)) return false;
        return Objects.equals(id, that.getId());

    }

    @Override
    public int hashCode() {
        return Objects.hash(assetRole, workTask);
    }

    public void setAssetRole(AssetRole assetRole) {
        this.assetRole = assetRole;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}