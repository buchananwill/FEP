package com.futuredyme.Entities.Calendar;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Embeddable
public class DateAndTimeAndZone {

    public static final String EUROPE_LONDON_DEFAULT_TIME_ZONE = "Europe/London";
    @Column(name = "date_time")
    private LocalDateTime dateTime;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "time_zone")
    private ZoneId timeZone = ZoneId.of(EUROPE_LONDON_DEFAULT_TIME_ZONE);

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public ZoneId getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(ZoneId timeZone) {
        this.timeZone = timeZone;
    }
}