package com.futuredyme.Data.Education;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Course {
        private Curriculum curriculum;
        private final List<Integer> lessonsTokens = new ArrayList<>();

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
            return lessonsTokens.stream().reduce(0, Integer::sum);
        }


        public List<Integer> getLessonsTokens() {
            // Return a new list to prevent external modification
            return new ArrayList<>(lessonsTokens);
        }

        public void addLessonsTokens(List<Integer> lessonsTokens) {
            this.lessonsTokens.addAll(lessonsTokens); // Add the contents of the list to prevent external modification
            Collections.sort(this.lessonsTokens);
        }

        public String getDescription() {
            return curriculum + " delivered across " + getPeriodsPerCycle() + " periods per cycle with these spreads: " + lessonsTokens;
        }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return Objects.equals(lessonsTokens, course.lessonsTokens) && Objects.equals(curriculum, course.curriculum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(curriculum, lessonsTokens);
    }

    @Override
        public String toString() {
            return "Course{" +
                    curriculum +
                    ", lessonTokens=" + lessonsTokens +
                    '}';
        }

        public static class Builder {
            private final Course course;

            public Builder(Curriculum curriculum) {
                this.course = new Course(curriculum);
            }

            public Builder setLessonTokens(List<Integer> tokens) {
                this.course.addLessonsTokens(tokens);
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


            public Curriculum getCurriculum() {
                return course.getCurriculum();
            }
        }
    }
