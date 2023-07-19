package com.futuredyme.Utils;

import java.util.*;

public class NDimensionalMatrix<V> {
    protected Map<Integer, V> map = new HashMap<>();

    // Store value in the matrix
    public void put(V value, Object... keys) {
        map.put(Objects.hash(keys), value);
    }

    // Get value from the matrix
    public V get(Object... keys) {
        return map.get(Objects.hash(keys));
    }

}
