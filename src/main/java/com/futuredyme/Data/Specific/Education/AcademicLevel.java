package com.futuredyme.Data.Specific.Education;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public final class AcademicLevel implements Comparable<AcademicLevel> {
    private String description;

    @Id
    private int rank;

    public AcademicLevel(String description, int rank) {
        setDescription(description);
        setRank(rank);
    }

    public AcademicLevel() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    @Override
    public int compareTo(AcademicLevel other) {
        return Integer.compare(this.rank, other.rank);
    }

    public String description() {
        return description;
    }

    @Override
    public int hashCode() {
        return Objects.hash(description, rank);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (AcademicLevel) obj;
        return Objects.equals(this.description, that.description) &&
                this.rank == that.rank;
    }

    @Override
    public String toString() {
        return this.description;
    }


}
