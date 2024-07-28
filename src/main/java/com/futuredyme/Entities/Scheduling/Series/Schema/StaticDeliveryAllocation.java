package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Dto.StaticDeliveryAllocationDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Entity
@Table(name = "static_delivery_allocation", uniqueConstraints = {
        @UniqueConstraint(name = "uc_staticdeliveryallocation", columnNames = {"cycle_id", "delivery_allocation_id"})
})
@Audited
public class StaticDeliveryAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "delivery_allocation_id", nullable = false)
    private DeliveryAllocation deliveryAllocation;

    @OneToMany(mappedBy = "staticDeliveryAllocation", cascade = {CascadeType.MERGE, CascadeType.REFRESH, CascadeType.REMOVE, CascadeType.DETACH}, orphanRemoval = true)
    private List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems = new ArrayList<>();

    public static Predicate<StaticDeliveryAllocation> getCyclePredicate(Cycle cycle) {
        return staticDeliveryAllocation -> staticDeliveryAllocation.getCycle().equals(cycle);
    }

    protected StaticDeliveryAllocation() {
    }

    public StaticDeliveryAllocation(Cycle cycle, DeliveryAllocation deliveryAllocation) {
        this.cycle = cycle;
        this.deliveryAllocation = deliveryAllocation;
        deliveryAllocation.getStaticDeliveryAllocations().add(this);
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public List<CycleSubspanGroup> getCycleSubspanGroups() {
        return getStaticDeliveryAllocationItems().stream().map(StaticDeliveryAllocationItem::getCycleSubspanGroup).toList();
    }

    public List<StaticDeliveryAllocationItem> getStaticDeliveryAllocationItems() {
        return staticDeliveryAllocationItems;
    }

    public void setStaticDeliveryAllocationItems(List<StaticDeliveryAllocationItem> staticDeliveryAllocationItems) {
        this.staticDeliveryAllocationItems = staticDeliveryAllocationItems;
    }

    public StaticDeliveryAllocationItem addItem(@NotNull CycleSubspanGroup cycleSubspanGroup) {
        validateAllConditions(cycleSubspanGroup);
        StaticDeliveryAllocationItem staticDeliveryAllocationItem = new StaticDeliveryAllocationItem(this, cycleSubspanGroup);
        staticDeliveryAllocationItems.add(staticDeliveryAllocationItem);
        return staticDeliveryAllocationItem;
    }

    private void validateAllConditions(@NotNull CycleSubspanGroup cycleSubspanGroup) {
        validateAgainstReferenceCycle(cycleSubspanGroup);
        validateAgainstDeliveryAllocationSize(cycleSubspanGroup);
        validateAgainstDeliveryAllocationCount();
    }

    private void validateAgainstReferenceCycle(@NotNull CycleSubspanGroup cycleSubspanGroup) {
        if (!cycleSubspanGroup.getParentCycle().orElseThrow().equals(cycle)) throw new IllegalArgumentException("CycleSubspanGroup must belong to the referenced cycle of this entity");
    }

    private void validateAgainstDeliveryAllocationSize(@NotNull CycleSubspanGroup cycleSubspanGroup) {
        if (!cycleSubspanGroup.getSize().equals(deliveryAllocation.getSize())) throw new IllegalArgumentException("CycleSubspanGroup must match size of the referenced DeliveryAllocation");
    }

    private void validateAgainstDeliveryAllocationCount() {
        if (staticDeliveryAllocationItems.size() == deliveryAllocation.getCount()) throw new IllegalArgumentException("Number of StaticDeliveryAllocationItems already equals the count of DeliveryAllocation. Remove a static allocation before adding a new one");
    }

    public boolean removeItem(@NotNull CycleSubspanGroup cycleSubspanGroup) {
        validateAgainstDeliveryAllocationSize(cycleSubspanGroup);
        validateAgainstReferenceCycle(cycleSubspanGroup);
        return staticDeliveryAllocationItems.removeIf(staticDeliveryAllocationItem -> staticDeliveryAllocationItem.getCycleSubspanGroup().equals(cycleSubspanGroup));
    }

    public DeliveryAllocation getDeliveryAllocation() {
        return deliveryAllocation;
    }

    public void setDeliveryAllocation(DeliveryAllocation deliveryAllocation) {
        this.deliveryAllocation = deliveryAllocation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StaticDeliveryAllocationDto convertToDto() {
        return new StaticDeliveryAllocationDto(
                getId(),
                getCycle().getId(),
                getDeliveryAllocation().convertToDto()
        );
    }
}