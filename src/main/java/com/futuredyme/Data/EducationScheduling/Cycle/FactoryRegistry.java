package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Registry.RegistryWriteQueries;

import java.util.HashSet;
import java.util.Set;

public class FactoryRegistry implements RegistryReadQueries<CycleFactory>, RegistryWriteQueries<CycleFactory> {
    private final Set<CycleFactory> activeFactories = new HashSet<>();
    private final Set<CycleFactory> completedFactories = new HashSet<>();

    @Override
    public Set<CycleFactory> getAllEntries() {
        return new HashSet<>(activeFactories);
    }

    @Override
    public boolean contains(CycleFactory entry) {
        return activeFactories.contains(entry) || completedFactories.contains(entry);
    }

    @Override
    public boolean addEntry(CycleFactory entry) {
        return activeFactories.add(entry);
    }

    @Override
    public boolean removeEntry(CycleFactory entry) {
        return activeFactories.remove(entry);
    }
}
