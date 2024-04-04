package com.futuredyme.DataStructures;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public interface BiMap<K1, K2, V> extends Map<K1, Map<K2, V>> {


    int area();


    boolean isReallyEmpty();

    /**
     * Fast for rows, slow for columns.
     */
    boolean containsKey(Object key1, Object key2);


    V get(Object key1, Object key2) ;

    @Nullable
    V put(K1 key, K2 key2, V value);


    boolean remove(Object key1, Object key2, V value);

    V removeForce(Object key1, Object key2);



    @NotNull
     Set<K2> keySetColumns() ;

    @NotNull
    Collection<V> valuesCells() ;

    V computeIfAbsent(K1 key1, K2 key2, @NotNull Function<? super K2, ? extends V> mappingFunction) ;

}
