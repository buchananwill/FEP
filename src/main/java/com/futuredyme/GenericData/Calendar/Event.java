package com.futuredyme.GenericData.Calendar;

import com.futuredyme.GenericData.Timetables.Functions.TimetableQuery;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanJoin;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Entity
@Table(name = "event")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Event {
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

    /**
     * If present: identifies which automated schedule generated this Event.
     * */
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "schedule_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Schedule schedule;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.ALL})
    private EventBoundaryStart eventBoundaryStart;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private EventBoundaryEnd eventBoundaryEnd;

    /**
     * If present: identifies a task or process that required this event.
     * */
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REMOVE})
    @JoinColumn(name = "event_reason_id")
    private EventReason eventReason;


    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EventAttendance> eventAttendances = new LinkedHashSet<>();

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public Event(Schedule schedule, CycleSubspanGroup cycleSubspanGroup) {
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
    protected Event() {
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

    public Set<EventAttendance> getScheduleEventAttendances() {
        return eventAttendances;
    }

    public void setScheduleEventAttendances(Set<EventAttendance> eventAttendances) {
        this.eventAttendances = eventAttendances;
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
        if (this.eventBoundaryEnd == null) {
            setEventBoundaryEnd(new EventBoundaryEnd(this, eventEnd));
        } else {
            getEventBoundaryEnd().setInstant(eventEnd);
        }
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
        if (getEventBoundaryStart() == null)
            setEventBoundaryStart(new EventBoundaryStart(this, eventStart));
        else {
            getEventBoundaryStart().setInstant(eventStart);
        }
    }

    public List<EventBoundary> getEventBoundaries() {
        return List.of(eventBoundaryStart, eventBoundaryEnd);
    }


}
