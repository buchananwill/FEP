package com.futuredyme.Entities.Calendar;

import com.futuredyme.Dto.Generic.Secondary.EventDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * DTO: {@link EventDto}
 * */
@Entity
@Table(name = "event")
@Audited
public class Event {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "title")
    private String title;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dateTime", column = @Column(name = "start_date_time")),
            @AttributeOverride(name = "date", column = @Column(name = "start_date")),
            @AttributeOverride(name = "timeZone", column = @Column(name = "start_time_zone"))
    })
    private DateAndTimeAndZone start;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dateTime", column = @Column(name = "end_date_time")),
            @AttributeOverride(name = "date", column = @Column(name = "end_date")),
            @AttributeOverride(name = "timeZone", column = @Column(name = "end_time_zone"))
    })
    private DateAndTimeAndZone end;

    @ManyToOne(optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @OneToMany(mappedBy = "event", orphanRemoval = true)
    private Set<EventAttendance> eventAttendances = new LinkedHashSet<>();
    

    /**
     * For Hibernate
     * */
    protected Event() {
    }

    public ZoneId getStartTimeZone() {
        return start.getTimeZone();
    }

    public void setStartTimeZone(ZoneId timeZone) {
        this.start.setTimeZone(timeZone);
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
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

    public Set<EventAttendance> getEventAttendances() {
        return eventAttendances;
    }

    public void setScheduleEventAttendances(Set<EventAttendance> eventAttendances) {
        this.eventAttendances = eventAttendances;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String name) {
        this.title = name;
    }

    public UUID getId() {
        return id;
    }


    @PrePersist
    public void validateBoundaries() {

        if (this.getStart().isAfter(this.getEnd()))
            throw new IllegalStateException("Event start must be before event end.");

    }

    public LocalDateTime getStart() {
        return start.getDateTime();
    }

    public LocalDateTime getEnd() {
        return end.getDateTime();
    }
    
    public void setEnd(LocalDateTime end) {
        this.end.setDateTime(
        end
                
        );  
    }





    public void setStart(LocalDateTime eventStart) {
      this.start.setDateTime(
              
        eventStart
      );
    }


}
