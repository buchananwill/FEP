package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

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
    public ServiceProductCycleEnrollment(UserPartyRole userPartyRole, ServiceProductCycle serviceProductCycle, LocalDate fromDate) {
        this.userPartyRole = userPartyRole;
        this.serviceProductCycle = serviceProductCycle;
        this.fromDate = fromDate;
    }

    public ServiceProductCycleEnrollment() {
    }

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserPartyRole userPartyRole;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_cycle_id")
    private ServiceProductCycle serviceProductCycle;

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public void setServiceProductCycle(ServiceProductCycle serviceProductCycle) {
        this.serviceProductCycle = serviceProductCycle;
    }

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleEnrollment that)) return false;
        return Objects.equals(userPartyRole, that.getUserPartyRole()) && Objects.equals(serviceProductCycle, that.getServiceProductCycle()) && Objects.equals(fromDate, that.getFromDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(userPartyRole, serviceProductCycle, fromDate);
    }

    @Column(name = "thru_date")
    private LocalDate thruDate;

    @Column(name = "from_date")
    private LocalDate fromDate;

    public LocalDate getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDate thruDate) {
        this.thruDate = thruDate;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public Long getId() {
        return id;
    }
}