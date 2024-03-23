package com.futuredyme.Data.Domain.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceMetrics {

    public static void extractMapFromKnowledgeLevel(Map<KnowledgeLevel, List<CycleFactory>> knowledgeLevelListMapListMap, Map<String, Map<WorkTaskTypeBandwidthToken, Integer>> knowledgeLevelBandwidthTokenIntegerMap) {
        for (Map.Entry<KnowledgeLevel, List<CycleFactory>> entry : knowledgeLevelListMapListMap.entrySet()) {
            KnowledgeLevel knowledgeLevel = entry.getKey();
            List<CycleFactory> cycleFactoryList = entry.getValue();
            Map<WorkTaskTypeBandwidthToken, Integer> categoryBandwidthTokenIntegerMap = knowledgeLevelBandwidthTokenIntegerMap.computeIfAbsent(knowledgeLevel.getName(), k -> new HashMap<>());
            compileBandwidthTokenIntegerMap(cycleFactoryList, categoryBandwidthTokenIntegerMap);
        }
    }

    @NotNull
    public static Map<String, Integer> getStringIntegerMap(Map<String, Map<WorkTaskTypeBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap) {
        return serviceProducGroupNameBandwidthTokenIntegerMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    Set<Map.Entry<WorkTaskTypeBandwidthToken, Integer>> entries = entry.getValue().entrySet();
                    return getSummedProducts(entries);}
        ));
    }

    public static int calculateContactBandwidthNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTotalTaskBandwidth() * cycleFactory.getCourse().getDeliveryAllocationsPerCycle();
    }

    @SchedulingLogic.Assumption("Assumes that all Bandwidth Tokens are associated with a single, consistent Span Allocation.")
    public static void compileBandwidthTokenIntegerMap(List<CycleFactory> cycleFactoryList, Map<WorkTaskTypeBandwidthToken, Integer> categoryBandwidthTokenIntegerMap) {
        for (CycleFactory cycleFactory : cycleFactoryList) {
            WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken = cycleFactory.getCategoryBandwidthToken();
            int deliveryAllocationsPerCycle = cycleFactory.getCourse().getDeliveryAllocationsPerCycle();
            categoryBandwidthTokenIntegerMap.putIfAbsent(workTaskTypeBandwidthToken, deliveryAllocationsPerCycle);
        }
    }

    public static int getSummedProducts(Set<Map.Entry<WorkTaskTypeBandwidthToken, Integer>> entries) {
        return entries.stream().map(subEntry -> subEntry.getKey().getValue() * subEntry.getValue()).mapToInt(Integer::intValue).sum();
    }
}
