package com.futuredyme.EducationScheduling.DataAnalysis;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceMetrics {

    public static void extractMapFromKnowledgeLevel(Map<KnowledgeLevel, List<WorkProjectSeriesFactory>> knowledgeLevelListMapListMap, Map<String, Map<WorkTaskTypeBandwidthToken, Integer>> knowledgeLevelBandwidthTokenIntegerMap) {
        for (Map.Entry<KnowledgeLevel, List<WorkProjectSeriesFactory>> entry : knowledgeLevelListMapListMap.entrySet()) {
            KnowledgeLevel knowledgeLevel = entry.getKey();
            List<WorkProjectSeriesFactory> workProjectSeriesFactoryList = entry.getValue();
            Map<WorkTaskTypeBandwidthToken, Integer> categoryBandwidthTokenIntegerMap = knowledgeLevelBandwidthTokenIntegerMap.computeIfAbsent(knowledgeLevel.getName(), k -> new HashMap<>());
            compileBandwidthTokenIntegerMap(workProjectSeriesFactoryList, categoryBandwidthTokenIntegerMap);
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

    public static int calculateContactBandwidthNeeded(WorkProjectSeriesFactory workProjectSeriesFactory) {
        return workProjectSeriesFactory.getTotalTaskBandwidth() * workProjectSeriesFactory.getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle();
    }

    @SchedulingLogic.Assumption("Assumes that all Bandwidth Tokens are associated with a single, consistent Span Allocation.")
    public static void compileBandwidthTokenIntegerMap(List<WorkProjectSeriesFactory> workProjectSeriesFactoryList, Map<WorkTaskTypeBandwidthToken, Integer> categoryBandwidthTokenIntegerMap) {
        for (WorkProjectSeriesFactory workProjectSeriesFactory : workProjectSeriesFactoryList) {
            WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken = workProjectSeriesFactory.getCategoryBandwidthToken();
            int deliveryAllocationsPerCycle = workProjectSeriesFactory.getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle();
            categoryBandwidthTokenIntegerMap.putIfAbsent(workTaskTypeBandwidthToken, deliveryAllocationsPerCycle);
        }
    }

    public static int getSummedProducts(Set<Map.Entry<WorkTaskTypeBandwidthToken, Integer>> entries) {
        return entries.stream().map(subEntry -> subEntry.getKey().getValue() * subEntry.getValue()).mapToInt(Integer::intValue).sum();
    }
}
