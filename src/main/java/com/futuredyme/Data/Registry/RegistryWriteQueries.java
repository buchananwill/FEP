package com.futuredyme.Data.Registry;

public interface RegistryWriteQueries<T> {
    boolean addEntry(T entry);

    boolean removeEntry(T entry);
}
