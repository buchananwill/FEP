package com.futuredyme.Data.Education;

public record Level(String description, int rank) implements Comparable<Level> {
    public Level {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be blank");
        }
        if (rank < 0) {
            throw new IllegalArgumentException("Rank must be non-negative");
        }
    }

    @Override
    public int compareTo(Level other) {
        return Integer.compare(this.rank, other.rank);
    }

    @Override
    public String toString() {
        return this.description;
    }

}
