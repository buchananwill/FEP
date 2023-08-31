package com.futuredyme.Data.Education;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Registry.RegistryWriteQueries;

import java.util.Set;

public class CourseRegistry implements RegistryReadQueries<Course>, RegistryWriteQueries<Course> {

    @Override
    public Set<Course> getAllEntries() {
        return null;
    }

    @Override
    public boolean addEntry(Course entry) {
        return false;
    }

    @Override
    public boolean removeEntry(Course entry) {
        return false;
    }

    @Override
    public boolean contains(Course entry) {
        return false;
    }
}
