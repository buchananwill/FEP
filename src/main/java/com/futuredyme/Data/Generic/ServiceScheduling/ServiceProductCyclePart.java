package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Services.ServiceProduct;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"service_product_cycle_id", "combined_cycle_subspan"})})
public class ServiceProductCyclePart implements Comparable<ServiceProductCyclePart> {


    @ManyToOne
    @JoinColumn(
            name = "service_product_cycle_id"
    )
    ServiceProductCycle serviceProductCycle;
    @Id
    @ManyToOne
            @JoinColumn(name = "combined_cycle_subspan")
    CycleSubspanGroup cycleSubSpanGroup;
    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "service_product_type"),
            @JoinColumn(name = "service_product_provider")
    })
    ServiceProduct serviceProduct;

    public ServiceProductCyclePart() {
    }

    public ServiceProductCyclePart(CycleSubspanGroup cycleSubSpanGroup, ServiceProduct serviceProduct) {
        this.cycleSubSpanGroup = cycleSubSpanGroup;
        this.serviceProduct = serviceProduct;
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public CycleSubspanGroup getCombinedCycleSubSpan() {
        return cycleSubSpanGroup;
    }

    public ServiceProduct getServiceProduct() {
        return serviceProduct;
    }

    @Override
    public int compareTo(@NotNull ServiceProductCyclePart o) {
        return cycleSubSpanGroup.compareTo(o.cycleSubSpanGroup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCyclePart that)) return false;
        return Objects.equals(cycleSubSpanGroup, that.cycleSubSpanGroup) && Objects.equals(serviceProduct, that.serviceProduct);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup, serviceProduct);
    }
}
