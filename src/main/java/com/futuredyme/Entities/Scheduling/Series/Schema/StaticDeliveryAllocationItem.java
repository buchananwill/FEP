package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Table(name = "static_delivery_allocation_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_staticdeliveryallocationitem", columnNames = {"static_delivery_allocation_id", "cycle_subspan_group_id"})
})
@Audited
public class StaticDeliveryAllocationItem implements SelfSerializing<StaticDeliveryAllocationItem, StaticDeliveryAllocationItemDto, Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "static_delivery_allocation_id", nullable = false)
    private StaticDeliveryAllocation staticDeliveryAllocation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    protected StaticDeliveryAllocationItem() {
    }

    protected StaticDeliveryAllocationItem(StaticDeliveryAllocation staticDeliveryAllocation, CycleSubspanGroup cycleSubspanGroup) {
        this.staticDeliveryAllocation = staticDeliveryAllocation;
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public void setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public StaticDeliveryAllocation getStaticDeliveryAllocation() {
        return staticDeliveryAllocation;
    }

    public void setStaticDeliveryAllocation(StaticDeliveryAllocation staticDeliveryAllocation) {
        this.staticDeliveryAllocation = staticDeliveryAllocation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public StaticDeliveryAllocationItemDto convertToDto() {
        return new StaticDeliveryAllocationItemDto(getId(), getCycleSubspanGroup().getId(), getStaticDeliveryAllocation().convertToDto());
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return this.getStaticDeliveryAllocation().getDeliveryAllocation().getWorkProjectSeriesSchema();
    }

    public List<CycleSubspan> getCycleSubspans(int fromIndex, int toIndex) {
        return getCycleSubspanGroup().getCycleSubspansList().subList(fromIndex, toIndex);
    }
    public List<CycleSubspan> getCycleSubspans() {
        return getCycleSubspanGroup().getCycleSubspansList();
    }
}