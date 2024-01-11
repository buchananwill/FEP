package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanJoin;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Entity
@Table(name = "schedule_event")
@Inheritance(strategy = InheritanceType.JOINED)
public class ScheduleEvent {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name")
    private String name;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.ALL})
    private EventBoundaryStart eventBoundaryStart;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private EventBoundaryEnd eventBoundaryEnd;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REMOVE}, optional = false)
    @JoinColumn(name = "event_reason_id", nullable = false)
    private EventReason eventReason;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @OneToMany(mappedBy = "scheduleEvent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScheduleEventAttendance> scheduleEventAttendances = new LinkedHashSet<>();

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public ScheduleEvent(Schedule schedule, CycleSubspanGroup cycleSubspanGroup) {
        this.creationTime = LocalDateTime.now();
        this.id = UUID.randomUUID();
        this.schedule = schedule;
        LocalDateTime fromDate = schedule.getFromDate();
        ArrayList<CycleSubspanJoin> cycleSubspanJoins = new ArrayList<>(cycleSubspanGroup.getCycleSubspanJoins());
        cycleSubspanJoins.sort(Comparator.naturalOrder());
        Integer size = cycleSubspanGroup.getSize();
        CycleSubspan firstSubspan = cycleSubspanJoins.get(0).getCycleSubspan();
        CycleSubspan lastSubspan = cycleSubspanJoins.get(size - 1).getCycleSubspan();
        int daysOffsetInSeconds = firstSubspan.getZeroIndexedCycleDay() * TimetableQuery.SECONDS_IN_A_DAY;
        LocalDateTime dayStart = fromDate.plusSeconds(daysOffsetInSeconds);
        LocalTime startTime = firstSubspan.getStartTime();
        LocalTime endTime = lastSubspan.getEndTime();
        LocalDateTime eventStartTime = dayStart.plusHours(startTime.getHour()).plusMinutes(startTime.getMinute());
        LocalDateTime eventEndTime = dayStart.plusHours(endTime.getHour()).plusMinutes(endTime.getMinute());
        setEventStart(eventStartTime);
        setEventEnd(eventEndTime);
    }

    /**
     * For Hibernate
     * */
    protected ScheduleEvent() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Calendar getCalendar() {
        return calendar;
    }

    public void setCalendar(Calendar calendar) {
        this.calendar = calendar;
    }

    public EventReason getEventReason() {
        return eventReason;
    }

    public void setEventReason(EventReason eventReason) {
        this.eventReason = eventReason;
    }

    public Set<ScheduleEventAttendance> getScheduleEventAttendances() {
        return scheduleEventAttendances;
    }

    public void setScheduleEventAttendances(Set<ScheduleEventAttendance> scheduleEventAttendances) {
        this.scheduleEventAttendances = scheduleEventAttendances;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public LocalDateTime getEventEnd() {
        return getEventBoundaryEnd().getInstant();
    }

    public void setEventEnd(LocalDateTime eventEnd) {
        setEventBoundaryEnd(new EventBoundaryEnd(this, eventEnd));
    }

    @PrePersist
    public void validateBoundaries() {
        EventBoundary startEventBoundary = getEventBoundaryStart();
        EventBoundary endEventBoundary = getEventBoundaryEnd();
        if (startEventBoundary.getInstant().isAfter(endEventBoundary.getInstant()))
            throw new IllegalStateException("Event start must be before event end.");

    }

    public EventBoundaryStart getEventBoundaryStart() {
        return eventBoundaryStart;
    }

    public EventBoundaryEnd getEventBoundaryEnd() {
        return eventBoundaryEnd;
    }

    private void setEventBoundaryEnd(EventBoundaryEnd eventBoundaryEnd) {
        this.eventBoundaryEnd = eventBoundaryEnd;
    }

    private void setEventBoundaryStart(EventBoundaryStart eventBoundaryStart) {
        this.eventBoundaryStart = eventBoundaryStart;
    }

    public LocalDateTime getEventStart() {
        return getEventBoundaryStart().getInstant();
    }

    public void setEventStart(LocalDateTime eventStart) {
        setEventBoundaryStart(new EventBoundaryStart(this, eventStart));
    }

    public List<EventBoundary> getEventBoundaries() {
        return List.of(eventBoundaryStart, eventBoundaryEnd);
    }
}
