package com.futuredyme.Data.Education;

public record AcademicLevel(String description, int rank) implements Comparable<AcademicLevel> {
    public AcademicLevel {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be blank");
        }
        if (rank < 0) {
            throw new IllegalArgumentException("Rank must be non-negative");
        }
    }

    @Override
    public int compareTo(AcademicLevel other) {
        return Integer.compare(this.rank, other.rank);
    }

    @Override
    public String toString() {
        return this.description;
    }

}
