package com.futuredyme.Data.Registry;

import java.util.Set;

// Stores a registry of entries type T. Responsible for basic content queries.
public interface RegistryReadQueries<T> {
    Set<T> getAllEntries();

    boolean contains(T entry);
}
