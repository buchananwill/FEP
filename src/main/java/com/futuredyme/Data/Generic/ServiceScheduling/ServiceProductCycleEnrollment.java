package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "service_product_cycle_enrollment", uniqueConstraints = {
        @UniqueConstraint(
                name = "uc_service_product_cycle_enrollment",
                columnNames = {
                        "service_product_cycle_id",
                        "user_party_role_id",
                        "from_date"
                }
        )
}
)
public class ServiceProductCycleEnrollment implements LongIdentifiable {
    @OneToMany(mappedBy = "serviceProductCycleEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductEnrollment> serviceProductEnrollments = new LinkedHashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole userPartyRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_cycle_id")
    private ServiceProductCycle serviceProductCycle;
    @Column(name = "thru_date")
    private LocalDate thruDate;
    @Column(name = "from_date")
    private LocalDate fromDate;

    public ServiceProductCycleEnrollment(UserPartyRole userPartyRole, ServiceProductCycle serviceProductCycle, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.serviceProductCycle = serviceProductCycle;
        setUserPartyRole(userPartyRole);
    }

    public ServiceProductCycleEnrollment() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(userPartyRole, serviceProductCycle, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleEnrollment that)) return false;
        return Objects.equals(userPartyRole, that.getUserPartyRole()) && Objects.equals(serviceProductCycle, that.getServiceProductCycle()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    protected void setUserPartyRole(UserPartyRole userPartyRole) {
        this.userPartyRole = userPartyRole;
        serviceProductCycle.getServiceProducts().forEach(serviceProduct -> {
                    serviceProduct.getCycleSubspanGroup().getCycleSubSpans().forEach(cycleSubspan -> serviceProductEnrollments.add(
                                    new ServiceProductEnrollment(
                                            this,
                                            userPartyRole,
                                            cycleSubspan
                                    )
                            )
                    );
                }
        );
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public void setServiceProductCycle(ServiceProductCycle serviceProductCycle) {
        this.serviceProductCycle = serviceProductCycle;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public Set<ServiceProductEnrollment> getServiceProductEnrollments() {
        return serviceProductEnrollments;
    }

    public void setServiceProductEnrollments(Set<ServiceProductEnrollment> serviceProductEnrollments) {
        this.serviceProductEnrollments = serviceProductEnrollments;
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