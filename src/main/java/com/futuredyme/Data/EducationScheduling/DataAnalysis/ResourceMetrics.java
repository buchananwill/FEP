package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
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

    public static int countSubjectPeriodRequirements(CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, KnowledgeDomain subject) {
        Map<KnowledgeLevel, List<CycleFactory>> serviceProductGroupListMap = cycleFactoryRegistryReadOnly.getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getServiceProductType().getServiceCategory().getName().equalsIgnoreCase(subject.getName()))
                .collect(Collectors.groupingBy(cycleFactory -> cycleFactory.getServiceProductCycleSchema().getKnowledgeLevel()));

        Map<String, Map<CategoryBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap = new HashMap<>();
        extractStringMapFromYearGroupProductCategory(serviceProductGroupListMap, serviceProducGroupNameBandwidthTokenIntegerMap);
        Map<String, Integer> yearGroupNameToTotalContactTimeMap = getStringIntegerMap(serviceProducGroupNameBandwidthTokenIntegerMap);

        // Name = service product category name, record = year group to contact time total.
        return yearGroupNameToTotalContactTimeMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    public static void extractStringMapFromYearGroupProductCategory(Map<KnowledgeLevel, List<CycleFactory>> knowledgeLevelListMapListMap, Map<String, Map<CategoryBandwidthToken, Integer>> knowledgeLevelBandwidthTokenIntegerMap) {
        knowledgeLevelListMapListMap.forEach((yearGroupProductCategory, cycleFactoryList) -> {
            Map<CategoryBandwidthToken, Integer> categoryBandwidthTokenIntegerMap = knowledgeLevelBandwidthTokenIntegerMap.computeIfAbsent(yearGroupProductCategory.getName(), k -> new HashMap<>());
            compileBandwidthTokenIntegerMap(cycleFactoryList, categoryBandwidthTokenIntegerMap);
        });
    }

    @NotNull
    public static Map<String, Integer> getStringIntegerMap(Map<String, Map<CategoryBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap) {
        return serviceProducGroupNameBandwidthTokenIntegerMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    Set<Map.Entry<CategoryBandwidthToken, Integer>> entries = entry.getValue().entrySet();
                    return getSummedProducts(entries);}
        ));
    }

    public static int calculateContactBandwidthNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTotalTaskBandwidth() * cycleFactory.getCourse().getSpanAllocationsPerCycle();
    }

    @SchedulingLogic.Assumption("Assumes that all Bandwidth Tokens are associated with a single, consistent Span Allocation.")
    public static void compileBandwidthTokenIntegerMap(List<CycleFactory> cycleFactoryList, Map<CategoryBandwidthToken, Integer> categoryBandwidthTokenIntegerMap) {
        for (CycleFactory cycleFactory : cycleFactoryList) {
            CategoryBandwidthToken categoryBandwidthToken = cycleFactory.getCategoryBandwidthToken();
            int spanAllocationsPerCycle = cycleFactory.getCourse().getSpanAllocationsPerCycle();
            categoryBandwidthTokenIntegerMap.putIfAbsent(categoryBandwidthToken, spanAllocationsPerCycle);
        }
    }

    public static int getSummedProducts(Set<Map.Entry<CategoryBandwidthToken, Integer>> entries) {
        return entries.stream().map(subEntry -> subEntry.getKey().getValue() * subEntry.getValue()).mapToInt(Integer::intValue).sum();
    }
}
