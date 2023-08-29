package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;

import java.util.*;
import java.util.stream.Stream;

public class RandomElectiveSubjects {
    private final CoursePresets coursePresets;

    public RandomElectiveSubjects(CoursePresets coursePresets) {
        this.coursePresets = coursePresets;
    }

    public List<Course> getRandomElectives(int howMany, YearGroup yearGroup) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        List<Course> courses = new LinkedList<>(optionalCourses);
        Collections.shuffle(courses);
        if (howMany > courses.size()) throw new IllegalArgumentException("Not enough electives");
        return Stream.generate(() -> courses.remove(0))
                .limit(howMany)
                .toList();
    }
}
