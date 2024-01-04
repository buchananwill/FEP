package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.Interfaces.LongIdentifiable;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "service_product_cycle_enrollment"
)
public class ServiceProductSeriesEnrollment implements LongIdentifiable {
    @OneToMany(mappedBy = "serviceProductSeriesEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductEnrollment> serviceProductEnrollments = new LinkedHashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_product_cycle_id")
    private ServiceProductSeries serviceProductSeries;
    @Column(name = "thru_date")
    private LocalDate thruDate;
    @Column(name = "from_date")
    private LocalDate fromDate;

    public ServiceProductSeriesEnrollment(UserRole userRole, ServiceProductSeries serviceProductSeries, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.serviceProductSeries = serviceProductSeries;
        setUserPartyRole(userRole);
    }

    public ServiceProductSeriesEnrollment() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRole, serviceProductSeries, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductSeriesEnrollment that)) return false;
        return Objects.equals(userRole, that.getUserPartyRole()) && Objects.equals(serviceProductSeries, that.getServiceProductCycle()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserRole getUserPartyRole() {
        return userRole;
    }

    protected void setUserPartyRole(UserRole userRole) {
        this.userRole = userRole;
        serviceProductSeries.getServiceProducts().forEach(serviceProduct ->
                        serviceProduct.getCycleSubspanGroup().getCycleSubSpans().forEach(cycleSubspan -> serviceProductEnrollments.add(
                                new ServiceProductEnrollment(
                                        this,
                                        userRole,
                                        cycleSubspan,
                                        serviceProduct.getSchedule()
                                )
                )
        )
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