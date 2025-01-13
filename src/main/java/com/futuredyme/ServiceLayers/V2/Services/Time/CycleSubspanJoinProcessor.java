package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;

import java.util.*;
import java.util.stream.Collectors;

public class CycleSubspanJoinProcessor {
    private final Map<CycleSubspan, Map<Integer, CycleSubspanJoin>> ordinalOneMap = new HashMap<>();
    private final Map<CycleSubspan, Map<Integer, List<CycleSubspanJoin>>> nonOrdinalOneMap = new HashMap<>();
    private final Map<CycleSubspanGroup, List<CycleSubspanJoin>> cycleSubspanGroupListMap;

    public CycleSubspanJoinProcessor(List<CycleSubspanJoin> cycleSubspanJoins) {
        // Group CSJs by CycleSubspan
        Map<CycleSubspan, List<CycleSubspanJoin>> groupedByCycleSubspan = cycleSubspanJoins.stream()
                .collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspan));

        cycleSubspanGroupListMap = cycleSubspanJoins.stream().collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspanGroup));

        // Process each group
        for (Map.Entry<CycleSubspan, List<CycleSubspanJoin>> entry : groupedByCycleSubspan.entrySet()) {
            CycleSubspan cycleSubspan = entry.getKey();
            List<CycleSubspanJoin> csjList = entry.getValue();

            // Partition CSJs into ordinal = 1 and others
            Map<Boolean, List<CycleSubspanJoin>> partitioned = csjList.stream()
                    .collect(Collectors.partitioningBy(csj -> csj.getJoinOrdinal() == 1));

            // Map for joinOrdinal = 1
            Map<Integer, CycleSubspanJoin> ordinalOne = partitioned.get(true).stream()
                    .collect(Collectors.toMap(
                            this::getCycleSubspanGroupSize, // Assuming ID as key
                            csj -> csj
                    ));

            // Map for joinOrdinal != 1
            Map<Integer, List<CycleSubspanJoin>> nonOrdinalOne = partitioned.get(false).stream()
                    .collect(Collectors.groupingBy(
                            this::getCycleSubspanGroupSize
                    ));

            // Store in class-level maps
            ordinalOneMap.put(cycleSubspan, ordinalOne);
            nonOrdinalOneMap.put(cycleSubspan, nonOrdinalOne);
        }
    }

    public Integer getCycleSubspanGroupSize(CycleSubspanJoin csj) {
        return cycleSubspanGroupListMap.get(csj.getCycleSubspanGroup()).size();
    }

    /**
     * Returns the map for joinOrdinal = 1 for a given CycleSubspan.
     */
    public Map<Integer, CycleSubspanJoin> getOrdinalOneMap(CycleSubspan cycleSubspan) {
        return ordinalOneMap.getOrDefault(cycleSubspan, Collections.emptyMap());
    }

    /**
     * Returns the map for joinOrdinal != 1 for a given CycleSubspan.
     */
    public Map<Integer, List<CycleSubspanJoin>> getNonOrdinalOneMap(CycleSubspan cycleSubspan) {
        return nonOrdinalOneMap.getOrDefault(cycleSubspan, Collections.emptyMap());
    }

    public List<CycleSubspan> getCycleSubspanList() {
        HashSet<CycleSubspan> cycleSubspans = new HashSet<>(ordinalOneMap.keySet());
        cycleSubspans.addAll(nonOrdinalOneMap.keySet());
        return cycleSubspans.stream().sorted(Comparator.comparing(CycleSubspan::getCycleSubspanIndex)).toList();
    }


}
