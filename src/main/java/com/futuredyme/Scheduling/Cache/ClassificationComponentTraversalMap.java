package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.Classification;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ClassificationComponentTraversalMap<T extends LongIdentifiable, U extends LongIdentifiable, V> extends Map<Set<Classification<T, U, V>>, List<Integer>> {
}
