package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.REST.AcademicScheduling.DTO.NamedNumberRecord;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceMetrics {

    public static int countSubjectPeriodRequirements(CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCategory subject) {
        Map<ServiceProductGroup, List<CycleFactory>> serviceProductGroupListMap = cycleFactoryRegistryReadOnly.getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getServiceProductType().getProductCategory().getName().equalsIgnoreCase(subject.getName()))
                .collect(Collectors.groupingBy(cycleFactory -> cycleFactory.getCourse().getServiceProductGroup()));

        Map<String, Map<CategoryBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap = new HashMap<>();
        compileIntermediateMap(serviceProductGroupListMap, serviceProducGroupNameBandwidthTokenIntegerMap);
        Map<String, Integer> yearGroupNameToTotalContactTimeMap = getStringIntegerMap(serviceProducGroupNameBandwidthTokenIntegerMap);

        // Name = service product category name, record = year group to contact time total.
        return yearGroupNameToTotalContactTimeMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    public static void compileIntermediateMap(Map<ServiceProductGroup, List<CycleFactory>> serviceProductGroupListMap, Map<String, Map<CategoryBandwidthToken, Integer>> serviceProducGroupNameBandwidthTokenIntegerMap) {
        serviceProductGroupListMap.forEach((serviceProductGroup, cycleFactoryList) -> {
            Map<CategoryBandwidthToken, Integer> categoryBandwidthTokenIntegerMap = serviceProducGroupNameBandwidthTokenIntegerMap.computeIfAbsent(serviceProductGroup.getGroupName(), k -> new HashMap<>());
            compileBandwithTokenIntegerMap(cycleFactoryList, categoryBandwidthTokenIntegerMap);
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

    public static void compileBandwithTokenIntegerMap(List<CycleFactory> value, Map<CategoryBandwidthToken, Integer> categoryBandwidthTokenIntegerMap) {
        for (CycleFactory cycleFactory : value) {
            CategoryBandwidthToken categoryBandwidthToken = cycleFactory.getCategoryBandwidthToken();
            int spanAllocationsPerCycle = cycleFactory.getCourse().getSpanAllocationsPerCycle();
            categoryBandwidthTokenIntegerMap.putIfAbsent(categoryBandwidthToken, spanAllocationsPerCycle);
        }
    }

    public static int getSummedProducts(Set<Map.Entry<CategoryBandwidthToken, Integer>> entries) {
        return entries.stream().map(subEntry -> subEntry.getKey().getValue() * subEntry.getValue()).mapToInt(Integer::intValue).sum();
    }
}
