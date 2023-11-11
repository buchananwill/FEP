package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Services.ServiceProduct;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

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
    CombinedCycleSubSpan combinedCycleSubSpan;
    @Id
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "service_product_type"),
            @JoinColumn(name = "service_product_provider")
    })
    ServiceProduct serviceProduct;

    public ServiceProductCyclePart() {
    }

    public ServiceProductCyclePart(CombinedCycleSubSpan combinedCycleSubSpan, ServiceProduct serviceProduct) {
        this.combinedCycleSubSpan = combinedCycleSubSpan;
        this.serviceProduct = serviceProduct;
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public CombinedCycleSubSpan getCombinedCycleSubSpan() {
        return combinedCycleSubSpan;
    }

    public ServiceProduct getServiceProduct() {
        return serviceProduct;
    }

    @Override
    public int compareTo(@NotNull ServiceProductCyclePart o) {
        return combinedCycleSubSpan.compareTo(o.combinedCycleSubSpan);
    }
}
