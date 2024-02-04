package com.futuredyme.Generic.Data.Calendar;

import com.futuredyme.Generic.Data.ServiceScheduling.WorkTaskSeriesUnit;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkTaskSeriesUnitEnrollment;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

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

    @Column(name = "active", nullable = false)
    private Boolean active = false;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)

    private List<WorkTaskSeriesUnit> serviceProductDeliveries = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Event> events = new LinkedHashSet<>();

    public Schedule(LocalDateTime creationDateTime, LocalDateTime scheduleStartDateTime) {
        this.creationDateTime = creationDateTime;
        this.fromDate = scheduleStartDateTime;
    }

    public Set<Event> getScheduleEvents() {
        return events;
    }

    public void setScheduleEvents(Set<Event> events) {
        this.events = events;
    }

    /**
     * HIBERNATE ONLY
     * */
    public Schedule() {
    }

    public Schedule(LocalDateTime localDateTime) {
        setCreationDateTime(localDateTime);
    }


    public List<WorkTaskSeriesUnit> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    public void setServiceProductDeliveries(List<WorkTaskSeriesUnit> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    public List<WorkTaskSeriesUnitEnrollment> getServiceProductEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    public void setServiceProductEnrollments(List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments) {
        this.workTaskSeriesUnitEnrollments = workTaskSeriesUnitEnrollments;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule schedule)) return false;
        if (id != null && schedule.getId() != null) return id.equals(schedule.getId());
        else return Objects.equals(creationDateTime, schedule.getCreationDateTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(creationDateTime);
    }

    public Boolean isActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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
