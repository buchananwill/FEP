package com.futuredyme.DataStructures;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HashBiMap<K1, K2, V> implements BiMap<K1, K2, V> {

    private final Map<K1, Map<K2, V>> internalMapRowColumn = new HashMap<>();

    @Override
    public int size() {
        return internalMapRowColumn.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMapRowColumn.isEmpty();
    }

    /**
     * Fast for rows, slow for columns.
     * */
    @Override
    public boolean containsKey(Object key) {
        return internalMapRowColumn.containsKey(key) || internalMapRowColumn.values().stream().anyMatch(otherDimension -> otherDimension.containsKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMapRowColumn.values().stream().map(Map::values).flatMap(Collection::stream).anyMatch(v -> v.equals(value));
    }

    @Override
    public Map<K2, V> get(Object key) {
        return internalMapRowColumn.get(key);
    }

    @Nullable
    @Override
    public Map<K2, V> put(K1 key, Map<K2, V> value) {
        return internalMapRowColumn.put(key, value);
    }

    @Override
    public Map<K2, V> remove(Object key) {
        return internalMapRowColumn.remove(key);
    }

    @Override
    public void putAll(@NotNull Map<? extends K1, ? extends Map<K2, V>> m) {
        internalMapRowColumn.putAll(m);
    }

    @Override
    public void clear() {
        internalMapRowColumn.clear();
    }

    @NotNull
    @Override
    public Set<K1> keySet() {
        return internalMapRowColumn.keySet();
    }

    @NotNull
    @Override
    public Collection<Map<K2, V>> values() {
        return internalMapRowColumn.values();
    }

    @NotNull
    @Override
    public Set<Entry<K1, Map<K2, V>>> entrySet() {
        return internalMapRowColumn.entrySet();
    }

    @Override
    public Map<K2, V> getOrDefault(Object key, Map<K2, V> defaultValue) {
        return BiMap.super.getOrDefault(key, defaultValue);
    }

    @Override
    public void forEach(BiConsumer<? super K1, ? super Map<K2, V>> action) {
        BiMap.super.forEach(action);
    }

    @Override
    public void replaceAll(BiFunction<? super K1, ? super Map<K2, V>, ? extends Map<K2, V>> function) {
        BiMap.super.replaceAll(function);
    }

    @Nullable
    @Override
    public Map<K2, V> putIfAbsent(K1 key, Map<K2, V> value) {
        return BiMap.super.putIfAbsent(key, value);
    }

    @Override
    public boolean remove(Object key, Object value) {
        return BiMap.super.remove(key, value);
    }

    @Override
    public boolean replace(K1 key, Map<K2, V> oldValue, Map<K2, V> newValue) {
        return BiMap.super.replace(key, oldValue, newValue);
    }

    @Nullable
    @Override
    public Map<K2, V> replace(K1 key, Map<K2, V> value) {
        return BiMap.super.replace(key, value);
    }

    @Override
    public Map<K2, V> computeIfAbsent(K1 key, @NotNull Function<? super K1, ? extends Map<K2, V>> mappingFunction) {
        return BiMap.super.computeIfAbsent(key, mappingFunction);
    }

    @Override
    public Map<K2, V> computeIfPresent(K1 key, @NotNull BiFunction<? super K1, ? super Map<K2, V>, ? extends Map<K2, V>> remappingFunction) {
        return BiMap.super.computeIfPresent(key, remappingFunction);
    }

    @Override
    public Map<K2, V> compute(K1 key, @NotNull BiFunction<? super K1, ? super Map<K2, V>, ? extends Map<K2, V>> remappingFunction) {
        return BiMap.super.compute(key, remappingFunction);
    }

    @Override
    public Map<K2, V> merge(K1 key, @NotNull Map<K2, V> value, @NotNull BiFunction<? super Map<K2, V>, ? super Map<K2, V>, ? extends Map<K2, V>> remappingFunction) {
        return BiMap.super.merge(key, value, remappingFunction);
    }

    @Override
    public int area() {
        return internalMapRowColumn.values().stream().map(Map::size).mapToInt(Integer::intValue).sum();
    }

    @Override
    public boolean isReallyEmpty() {
        return internalMapRowColumn.isEmpty() || internalMapRowColumn.values().stream().allMatch(Map::isEmpty);
    }

    @Override
    public boolean containsKey(Object key1, Object key2) {
        K1 typedKey1;
        K2 typedKey2;

        if (key1 == null || key2 == null) {
            return false;
        }
        if (internalMapRowColumn.isEmpty()) return false;
        if (internalMapRowColumn.containsKey(key1)) {
            Map<K2, V> k2VMap = internalMapRowColumn.get(key1);
            if (k2VMap.containsKey(key2)) return true;
        }
        return false;
//        return Optional.ofNullable(internalMapRowColumn.get(key1)).map(k2VMap -> k2VMap.containsKey(key2)).orElse(false);
    }

    @Override
    public V get(Object key1, Object key2) {
        if (key1 == null || key2 == null) return null;
        return Optional.ofNullable(internalMapRowColumn.get(key1)).map(k2VMap -> k2VMap.get(key2)).orElse(null);
    }

    @Override
    public @Nullable V put(K1 key, K2 key2, V value) {
        return internalMapRowColumn.computeIfAbsent(key, k1 -> new HashMap<>()).put(key2, value);
    }

    @Override
    public boolean remove(Object key1, Object key2, V value) {
        if (key1 == null || key2 == null) return false;
        return Optional.ofNullable(internalMapRowColumn.get(key1)).map(k2VMap -> k2VMap.remove(key2, value)).orElse(false);
    }

    @Override
    public V removeForce(Object key1, Object key2) {
        if (key1 == null || key2 == null) return null;
        return Optional.ofNullable(internalMapRowColumn.get(key1)).map(k2VMap -> k2VMap.remove(key2)).orElse(null);
    }

    @Override
    public @NotNull Set<K2> keySetColumns() {
        return internalMapRowColumn.values().stream().map(Map::keySet).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    @Override
    public @NotNull Collection<V> valuesCells() {
        return internalMapRowColumn.values().stream().map(Map::values).flatMap(Collection::stream).toList();
    }

    @Override
    public V computeIfAbsent(K1 key1, K2 key2, @NotNull Function<? super K2, ? extends V> mappingFunction) {
        return internalMapRowColumn.computeIfAbsent(key1, k1 -> new HashMap<>()).computeIfAbsent(key2, k2 -> mappingFunction.apply(key2));
    }
}
