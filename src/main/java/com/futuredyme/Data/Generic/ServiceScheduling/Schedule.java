package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.BuildMetric;
import jakarta.persistence.*;
import org.springframework.context.annotation.Bean;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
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

    @OneToMany(mappedBy = "schedule",cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ServiceProductCycle> serviceProductCycles = new LinkedHashSet<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceProductEnrollment> serviceProductEnrollments = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceProductDelivery> serviceProductDeliveries = new ArrayList<>();

    @OneToOne(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private BuildMetric buildMetric;

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public Schedule setBuildMetric(BuildMetric buildMetric) {
        this.buildMetric = buildMetric;
        return this;
    }

    public Schedule() {
    }

    public Schedule(LocalDateTime localDateTime) {
        setCreationDateTime(localDateTime);
    }

    @Bean
    public static Schedule getSchedule() {
        return new Schedule(LocalDateTime.now());
    }

    public List<ServiceProductDelivery> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    public void setServiceProductDeliveries(List<ServiceProductDelivery> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    public List<ServiceProductEnrollment> getServiceProductEnrollments() {
        return serviceProductEnrollments;
    }

    public void setServiceProductEnrollments(List<ServiceProductEnrollment> serviceProductEnrollments) {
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
