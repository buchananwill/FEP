package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.Map;
import java.util.TreeMap;

/**
 * TimeDivisions are essentially a LocalTime,
 * but their purpose is to normalise the creation of TimeSpans, and CycleTimeSpans.
 * By enumerating and therefore limiting the options available for demarcating TimeSpans,
 * we avoid arbitrarily small variations in the beginnings and endings of TimeSpans.
 * */

@Entity
public class TimeDivision implements Comparable<TimeDivision> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime instant;

    public TimeDivision() {
    }

    @Override
    public int compareTo(@NotNull TimeDivision o) {
        return this.instant.compareTo(o.getInstant());
    }

    public Long getId() {
        return id;
    }

    public static class Factory {
        public static TimeDivision getTimeDivision(LocalTime instant) {
            TimeDivision timeDivision = instanceMap.computeIfAbsent(instant, k -> new TimeDivision());
            timeDivision.instant = instant;
            return timeDivision;
        }
    }

    public LocalTime getInstant() {
        return instant;
    }

    private static Map<LocalTime, TimeDivision> instanceMap = new TreeMap<>();
}
