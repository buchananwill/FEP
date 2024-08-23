package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "static_delivery_allocation_item_unit", uniqueConstraints = {
        @UniqueConstraint(name = "uc_static_delivery_allocation_item_unit", columnNames = {"work_project_series_schema_id", "cycle_subspan_id"})
})
@Audited
public class StaticDeliveryAllocationItemUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "static_delivery_allocation_item_id", nullable = false)
    private StaticDeliveryAllocationItem staticDeliveryAllocationItem;

    public StaticDeliveryAllocationItemUnit(CycleSubspan cycleSubspan, StaticDeliveryAllocationItem staticDeliveryAllocationItem) {
        this.cycleSubspan = cycleSubspan;
        this.staticDeliveryAllocationItem = staticDeliveryAllocationItem;
        this.workProjectSeriesSchema = staticDeliveryAllocationItem.getWorkProjectSeriesSchema();
    }

    public StaticDeliveryAllocationItemUnit() {
    }

    public StaticDeliveryAllocationItem getStaticDeliveryAllocationItem() {
        return staticDeliveryAllocationItem;
    }


    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }


    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StaticDeliveryAllocationItemUnit that)) return false;
        if (this.getId() != null && that.getId() != null) return Objects.equals(getId(), that.getId());
        else return Objects.equals(getWorkProjectSeriesSchema(), that.getWorkProjectSeriesSchema()) && Objects.equals(getCycleSubspan(), that.getCycleSubspan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getWorkProjectSeriesSchema(), getCycleSubspan());
    }
}