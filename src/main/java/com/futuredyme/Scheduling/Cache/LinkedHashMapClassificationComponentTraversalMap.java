package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import io.jsonwebtoken.lang.Strings;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

public class LinkedHashMapClassificationComponentTraversalMap<T extends LongIdentifiable, U extends LongIdentifiable, V> extends LinkedHashMap<Set<Classification<T, U, V>>, List<Integer>> implements ClassificationComponentTraversalMap<T, U, V> {
    @Override
    public String toString() {

        return "LinkedHashMapClassificationComponentTraversalMap{" +
                String.join("\n", this.entrySet()
                        .stream()
                        .map(entry ->
                                String.join(", ", entry.getKey().stream().map(Classification::toString).toList()) +
                        "[" + String.join(", ", entry.getValue().stream().map(String::valueOf).toList()) + "]")
                        .toList()) +
                "}";
    }
}
