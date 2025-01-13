package com.futuredyme.Entities.Time;

import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * TimeDivisions are essentially a LocalTime,
 * but their purpose is to normalise the creation of TimeSpans, and CycleTimeSpans.
 * By enumerating and therefore limiting the options available for demarcating TimeSpans,
 * we avoid arbitrarily small variations in the beginnings and endings of TimeSpans.
 * */

@Entity
@Table(
        name = "time_division",
        uniqueConstraints = {
                @UniqueConstraint(name = "uc_time_division_instant", columnNames = {"instant"})
        }
)
@Audited
public class TimeDivision implements Comparable<TimeDivision>, SelfSerializing<TimeDivision, TimeDivisionDto, Long> {

    private static Map<LocalTime, TimeDivision> instanceMap = new TreeMap<>();
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Basic
    @Column(nullable = false)
    private LocalTime instant;

    public TimeDivision(LocalTime instant) {
        this.instant = instant;
    }

    protected TimeDivision() {
    }

    @Override
    public int compareTo(@NotNull TimeDivision o) {
        return this.instant.compareTo(o.getInstant());
    }

    public LocalTime getInstant() {
        return instant;
    }

    public void setInstant(LocalTime instant) {
        this.instant = instant;
    }

    @Override
    public TimeDivisionDto convertToDto() {
        return new TimeDivisionDto(getId(), getInstant());
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(instant);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeDivision that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        else return Objects.equals(instant, that.getInstant());
    }

    public static class Factory {
        public static TimeDivision getTimeDivision(LocalTime instant) {
            TimeDivision timeDivision = instanceMap.computeIfAbsent(instant, k -> new TimeDivision());
            timeDivision.instant = instant;
            return timeDivision;
        }
    }
}
