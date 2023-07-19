package com.futuredyme.Utils;

public class NDiagonalMatrix<V> extends NDimensionalMatrix<V>{

    @Override
    public void put(V value, Object... keys) {
        map.put(HashUtils.orderInvariantHash(keys), value);
    }

    // Get value from the matrix
    @Override
    public V get(Object... keys) {
        return map.get(HashUtils.orderInvariantHash(keys));
    }

}
