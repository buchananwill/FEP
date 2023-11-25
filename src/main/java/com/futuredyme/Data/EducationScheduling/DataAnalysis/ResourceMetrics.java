package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceMetrics {

    public static void extractMapFromKnowledgeLevel(Map<KnowledgeLevel, List<CycleFactory>> knowledgeLevelListMapListMap, Map<String, Map<KnowledgeDomainBandwidthToken, Integer>> knowledgeLevelBandwidthTokenIntegerMap) {
        for (Map.Entry<KnowledgeLevel, List<CycleFactory>> entry : knowledgeLevelListMapListMap.entrySet()) {
            KnowledgeLevel knowledgeLevel = entry.getKey();
            List<CycleFactory> cycleFactoryList = entry.getValue();
            Map<KnowledgeDomainBandwidthToken, Integer> categoryBandwidthTokenIntegerMap = knowledgeLevelBandwidthTokenIntegerMap.computeIfAbsent(knowledgeLevel.getName(), k -> new HashMap<>());
            compileBandwidthTokenIntegerMap(cycleFactoryList, categoryBandwidthTokenIntegerMap);
        }
    }

    @NotNull
    public static Map<String, Integer> getStringIntegerMap(Map<String, Map<KnowledgeDomainBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap) {
        return serviceProducGroupNameBandwidthTokenIntegerMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    Set<Map.Entry<KnowledgeDomainBandwidthToken, Integer>> entries = entry.getValue().entrySet();
                    return getSummedProducts(entries);}
        ));
    }

    public static int calculateContactBandwidthNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTotalTaskBandwidth() * cycleFactory.getCourse().getSpanAllocationsPerCycle();
    }

    @SchedulingLogic.Assumption("Assumes that all Bandwidth Tokens are associated with a single, consistent Span Allocation.")
    public static void compileBandwidthTokenIntegerMap(List<CycleFactory> cycleFactoryList, Map<KnowledgeDomainBandwidthToken, Integer> categoryBandwidthTokenIntegerMap) {
        for (CycleFactory cycleFactory : cycleFactoryList) {
            KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken = cycleFactory.getCategoryBandwidthToken();
            int spanAllocationsPerCycle = cycleFactory.getCourse().getSpanAllocationsPerCycle();
            categoryBandwidthTokenIntegerMap.putIfAbsent(knowledgeDomainBandwidthToken, spanAllocationsPerCycle);
        }
    }

    public static int getSummedProducts(Set<Map.Entry<KnowledgeDomainBandwidthToken, Integer>> entries) {
        return entries.stream().map(subEntry -> subEntry.getKey().getValue() * subEntry.getValue()).mapToInt(Integer::intValue).sum();
    }
}
