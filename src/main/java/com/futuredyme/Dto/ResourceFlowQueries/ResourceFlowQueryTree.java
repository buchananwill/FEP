package com.futuredyme.Dto.ResourceFlowQueries;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.*;

@Getter
@EqualsAndHashCode
public final class ResourceFlowQueryTree {
    private final TreeMap<Long, Integer> items;

    public ResourceFlowQueryTree(Map<Long, Integer> items) {
        TreeMap<Long, Integer> normalizedItemMap = new TreeMap<>(Comparator.comparing(Long::longValue));
        normalizedItemMap.putAll(items);
        this.items = normalizedItemMap;
    }

    public boolean isSupersetOf(ResourceFlowQueryTree other) {
        if (items.size() < other.items.size()) return false;

        // Check if this ResourceFlowQuery is a superset of the other
        for (Map.Entry<Long, Integer> entry : other.items().entrySet()) {
            Long key = entry.getKey();
            Integer value = entry.getValue();

            // If the current query lacks the key or has a lesser value, it's not a superset
            if (!items.containsKey(key) || items.get(key) < value) {
                return false;
            }
        }
        return true;
    }

    public Map<Long, Integer> items() {
        return items;
    }

}
