package com.futuredyme.Utils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
/** NOTE: This implementation skips over the case of choosing no elements.
 * */
public class ExhuastiveIterativeCombinatorial<T> {
    private final List<T> elements;
    private final AtomicInteger combinationCounter = new AtomicInteger(1);
    private final long maxCombinations;

    public ExhuastiveIterativeCombinatorial(Set<T> elements) {
        this.elements = List.copyOf(elements);
        maxCombinations = (long) Math.pow(2, elements.size());
    }

    public boolean hasNextCombination() {
        if (combinationCounter.get() >= maxCombinations)
            return false;
        return true;
    }

    public Set<T> getNextCombination() {
        if (!hasNextCombination()) return null;
        int nextCombinationBinary = combinationCounter.getAndIncrement();
        Set<T> nextCombination = new HashSet<>();
        for (int include = 0; include < elements.size(); include++) {
            if ((nextCombinationBinary & (1 << include)) != 0) nextCombination.add(elements.get(include));
        }
        return nextCombination;
    }

    public Set<T> getElementSet() {
        return Set.copyOf(elements);
    }
}
