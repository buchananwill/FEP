package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.Interfaces.LongIdentifiable;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "service_product_cycle_purchase", uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductcyclepurchase", columnNames = {"service_product_cycle_id"})
})

public class ServiceProductSeriesPurchase implements LongIdentifiable {
    @OneToMany(mappedBy = "serviceProductSeriesPurchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductPurchase> serviceProductPurchases = new LinkedHashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole userPartyRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_cycle_id")
    private ServiceProductSeries serviceProductSeries;
    @Column(name = "thru_date")
    private LocalDate thruDate;
    @Column(name = "from_date")
    private LocalDate fromDate;

    public ServiceProductSeriesPurchase(UserPartyRole userPartyRole, ServiceProductSeries serviceProductSeries, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.serviceProductSeries = serviceProductSeries;
        setUserPartyRole(userPartyRole);
    }

    public ServiceProductSeriesPurchase() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(userPartyRole, serviceProductSeries, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductSeriesPurchase that)) return false;
        return Objects.equals(userPartyRole, that.getUserPartyRole()) && Objects.equals(serviceProductSeries, that.getServiceProductCycle()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    protected void setUserPartyRole(UserPartyRole userPartyRole) {
        this.userPartyRole = userPartyRole;
        serviceProductSeries.getServiceProducts().forEach(serviceProduct -> {
                    serviceProduct.getCycleSubspanGroup().getCycleSubSpans().forEach(cycleSubspan -> serviceProductPurchases.add(
                                    new ServiceProductPurchase(
                                            this,
                                            userPartyRole,
                                            cycleSubspan
                                    )
                            )
                    );
                }
        );
    }

    public ServiceProductSeries getServiceProductCycle() {
        return serviceProductSeries;
    }

    public void setServiceProductCycle(ServiceProductSeries serviceProductSeries) {
        this.serviceProductSeries = serviceProductSeries;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public Set<ServiceProductPurchase> getServiceProductPurchases() {
        return serviceProductPurchases;
    }

    public void setServiceProductPurchases(Set<ServiceProductPurchase> serviceProductPurchases) {
        this.serviceProductPurchases = serviceProductPurchases;
    }

    public LocalDate getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDate thruDate) {
        this.thruDate = thruDate;
    }

    public Long getId() {
        return id;
    }
}