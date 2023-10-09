package com.futuredyme.Data.Specific.Education;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ElectiveKey implements Serializable {

    private UUID electiveRanking;
    private UUID course;

    public ElectiveKey() {
    }

    public UUID getElectiveRanking() {
        return electiveRanking;
    }

    public void setElectiveRanking(UUID electiveRankingId) {
        this.electiveRanking = electiveRankingId;
    }

    public UUID getCourse() {
        return course;
    }

    public void setCourse(UUID courseId) {
        this.course = courseId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElectiveKey that)) return false;
        return Objects.equals(electiveRanking, that.electiveRanking) && Objects.equals(course, that.course);
    }

    @Override
    public int hashCode() {
        return Objects.hash(electiveRanking, course);
    }
}
