package com.futuredyme.Data.Generic.Calendar;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Audited
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "creation_date_time", nullable = false)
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

    private List<WorkTaskSeriesUnit> workTaskSeriesUnits = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Event> events = new LinkedHashSet<>();
    @OneToOne(mappedBy = "schedule")
    private BuildMetric buildMetric;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkProjectSeries> workProjectSeries = new LinkedHashSet<>();

    public Set<WorkProjectSeries> getWorkProjectSeries() {
        return workProjectSeries;
    }

    public void setWorkProjectSeries(Set<WorkProjectSeries> workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public Schedule(LocalDateTime creationDateTime, LocalDateTime scheduleStartDateTime) {
        this.creationDateTime = creationDateTime;
        this.fromDate = scheduleStartDateTime;
    }

    /**
     * HIBERNATE ONLY
     * */
    protected Schedule() {
    }

    public Schedule(LocalDateTime localDateTime) {
        setCreationDateTime(localDateTime);
    }

    public Set<Event> getScheduleEvents() {
        return events;
    }

    public void setScheduleEvents(Set<Event> events) {
        this.events = events;
    }

    public List<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnits;
    }

    public void setWorkTaskSeriesUnits(List<WorkTaskSeriesUnit> workTaskSeriesUnits) {
        this.workTaskSeriesUnits = workTaskSeriesUnits;
    }

    public List<WorkTaskSeriesUnitEnrollment> getServiceProductEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    public void setServiceProductEnrollments(List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments) {
        this.workTaskSeriesUnitEnrollments = workTaskSeriesUnitEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(creationDateTime);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule schedule)) return false;
        if (id != null && schedule.getId() != null) return id.equals(schedule.getId());
        else return Objects.equals(creationDateTime, schedule.getCreationDateTime());
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    public void setCreationDateTime(LocalDateTime creationDateTime) {
        this.creationDateTime = creationDateTime;
    }

    protected void setId(Long id) {
        this.id = id;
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

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public void setBuildMetric(BuildMetric buildMetric) {
        this.buildMetric = buildMetric;
    }
}
