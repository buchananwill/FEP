package com.futuredyme.Data.Registry;

import com.futuredyme.Data.EducationScheduling.Cycle.SimpleRegistryQueries;

import java.util.Set;

public class Courses implements SimpleRegistryQueries {

    @Override
    public Set getAllEntries() {
        return null;
    }

    @Override
    public boolean addCycle(Object entry) {
        return false;
    }

    @Override
    public boolean removeCycle(Object entry) {
        return false;
    }

    @Override
    public boolean contains(Object entry) {
        return false;
    }
}
