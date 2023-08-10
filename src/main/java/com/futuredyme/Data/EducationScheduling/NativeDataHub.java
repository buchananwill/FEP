package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.Interface.RegistryHub;
import com.futuredyme.Data.Registry.Courses;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.EducationScheduling.Cycle.SimpleRegistryQueries;
import com.futuredyme.Data.Registry.Students;

public class NativeDataHub implements RegistryHub {
    private Courses courses;
    private LessonCycles lessonCycles;


    private Students students;

    public void setCourses(Courses courses) {
        this.courses = courses;
    }

    public void setLessonCycles(LessonCycles lessonCycles) {
        this.lessonCycles = lessonCycles;
    }


    public NativeDataHub(Courses courses, LessonCycles lessonCycles) {
        this.courses = courses;
        this.lessonCycles = lessonCycles;
    }


    public Students getStudents() {
        return students;
    }

    public void setStudents(Students students) {
        this.students = students;
    }


    @Override
    public <T> SimpleRegistryQueries<T> getSimpleQueries(Class<T> registryClass) {
        if (registryClass == LessonCycle.class) return (SimpleRegistryQueries<T>) lessonCycles;
        if (registryClass == Course.class) return (SimpleRegistryQueries<T>) courses;
        else throw new IllegalArgumentException("Class of this type not available in registry.");
    }
}
