package com.futuredyme.Data.Generic.ServiceScheduling;

import jakarta.persistence.*;
import org.springframework.context.annotation.Bean;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "creation_date_time", nullable = false, unique = true)
    private LocalDateTime creationDateTime;

    @Column(name = "from_date")
    private LocalDateTime fromDate;

    @Column(name = "thru_date")
    private LocalDateTime thruDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;

    @OneToMany(mappedBy = "scheduleVersion", orphanRemoval = true)
    private Set<ServiceProductCycle> serviceProductCycles = new LinkedHashSet<>();

    @OneToMany(mappedBy = "scheduleVersion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductEnrollment> serviceProductEnrollments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductDelivery> serviceProductDeliveries = new LinkedHashSet<>();

    public Schedule() {
    }

    public Schedule(LocalDateTime localDateTime) {
        setCreationDateTime(localDateTime);
    }

    @Bean
    public static Schedule getSchedule() {
        return new Schedule(LocalDateTime.now());
    }

    public Set<ServiceProductDelivery> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    public void setServiceProductDeliveries(Set<ServiceProductDelivery> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    public Set<ServiceProductEnrollment> getServiceProductEnrollments() {
        return serviceProductEnrollments;
    }

    public void setServiceProductEnrollments(Set<ServiceProductEnrollment> serviceProductEnrollments) {
        this.serviceProductEnrollments = serviceProductEnrollments;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public Set<ServiceProductCycle> getServiceProductCycles() {
        return serviceProductCycles;
    }

    public void setServiceProductCycles(Set<ServiceProductCycle> serviceProductCycles) {
        this.serviceProductCycles = serviceProductCycles;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(LocalDateTime creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    public Integer getId() {
        return id;
    }

    protected void setId(Integer id) {
        this.id = id;
    }
}
