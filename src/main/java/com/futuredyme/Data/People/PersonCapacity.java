package com.futuredyme.Data.People;

import com.futuredyme.Data.Tessellation.Capacity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PersonCapacity<P extends Person> implements Capacity<P> {

    private final Set<P> pCapacity = new HashSet<>();

    private final int size;

    public PersonCapacity(int size) {
        this.size = size;
    }

    public boolean add(P person) {
        if (pCapacity.size()==size) return false;
        else return pCapacity.add(person);
    }
    public boolean remove(P person) {
        return pCapacity.remove(person);
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public Set<P> getShape() {
        return new HashSet<>(pCapacity);
    }

    @Override
    public Capacity<P> getIntersectionOfCapacities(Capacity<P> otherCapacity) {
        return null;
    }

    @Override
    public Capacity<P> getUnionOfCapacities(Capacity<P> otherCapacity) {
        return null;
    }
}
