package com.futuredyme.Data.Education;

import java.util.ArrayList;
import java.util.List;

    public class Course {
        private Curriculum curriculum;
        private int periodsPerCycle = 0;
        private List<Integer> spreadLessons = new ArrayList<>();

        public Course(Curriculum curriculum) {
            if (curriculum == null) {
                throw new IllegalArgumentException("Curriculum must be provided.");
            }
            this.curriculum = curriculum;
        }

        public Curriculum getCurriculum() {
            return curriculum;
        }

        public int getPeriodsPerCycle() {
            return periodsPerCycle;
        }

        public void setPeriodsPerCycle(int periodsPerCycle) {
            this.periodsPerCycle = periodsPerCycle;
        }

        public List<Integer> getSpreadLessons() {
            // Return a new list to prevent external modification
            return new ArrayList<>(spreadLessons);
        }

        public void setSpreadLessons(List<Integer> spreadLessons) {
            if (spreadLessons.stream().mapToInt(Integer::intValue).sum() > periodsPerCycle) {
                throw new IllegalArgumentException("Not enough periods allocated to deliver " + spreadLessons.stream().mapToInt(Integer::intValue).sum() + " periods.");
            }
            this.spreadLessons = new ArrayList<>(spreadLessons);  // Copy the list to prevent external modification
        }

        public String getDescription() {
            return curriculum + " delivered across " + getPeriodsPerCycle() + " periods per cycle with these spreads: " + spreadLessons;
        }

        @Override
        public String toString() {
            return "Course{" +
                    curriculum +
                    ", periodsPerCycle=" + periodsPerCycle +
                    ", spreadLessons=" + spreadLessons +
                    '}';
        }

        public static class Builder {
            private final Course course;

            public Builder(Curriculum curriculum) {
                this.course = new Course(curriculum);
            }

            public Builder setTotalPeriods(int allocation) {
                if (allocation < 1) {
                    throw new IllegalArgumentException("Allocation of periods cannot be less than 1.");
                }
                this.course.setPeriodsPerCycle(allocation);
                return this;  // return this to allow method chaining
            }

            public Builder setSpreadLessons(List<Integer> spreads) {
                this.course.setSpreadLessons(spreads);
                return this;
            }

            public Course build() {
                if (this.course.getCurriculum() == null) {
                    throw new IllegalArgumentException("Curriculum must be set before building a Course");
                }
                if (this.course.getPeriodsPerCycle() < 1) {
                    throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
                }
                return this.course;
            }
        }
    }
