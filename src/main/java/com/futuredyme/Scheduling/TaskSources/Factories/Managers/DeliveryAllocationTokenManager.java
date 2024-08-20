package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.GenericEntryTokenManager;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class DeliveryAllocationTokenManager extends GenericEntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> tokenToDeliveryAllocationMap = new HashMap<>();

    public DeliveryAllocationTokenManager(WorkProjectSeriesFactory taskSource, List<DeliveryAllocation> deliveryAllocationList) {
        super(taskSource);
        convertDeliveryAllocationsToEntryTokens(deliveryAllocationList);
    }

    private void convertDeliveryAllocationsToEntryTokens(List<DeliveryAllocation> deliveryAllocations) {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens = deliveryAllocations
                .stream()
                .map(this::convertDeliveryAllocationToEntryTokens)
                .flatMap(List::stream)
                .toList();
        this.addAll(entryTokens);
    }


    private @NotNull List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> convertDeliveryAllocationToEntryTokens(DeliveryAllocation deliveryAllocation) {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> list = convertAllocationToEntryToken(deliveryAllocation);
        list.forEach(token -> tokenToDeliveryAllocationMap.put(token, deliveryAllocation));
        return list;
    }

    public static @NotNull List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> convertAllocationToEntryToken(DeliveryAllocation deliveryAllocation) {
        return Stream.generate(getEntryTokenSupplier(deliveryAllocation))
                .limit(deliveryAllocation.getCount())
                .toList();
    }

    public void validateTokens(WorkProjectSeriesSchema workProjectSeriesSchema) {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenList = this.peekUnusedTokenQueue();
        List<Integer> tokenSizeList = entryTokenList.stream().map(EntryToken::size).toList();
        int totalAuctionTokenValue = tokenSizeList.stream().mapToInt(Integer::intValue).sum();
        int totalDeliveryAllocationsPerCycle = workProjectSeriesSchema.getDeliveryAllocationsPerCycle();
        if (totalAuctionTokenValue != totalDeliveryAllocationsPerCycle) {
            throw new IllegalStateException(String.format("Expected initial token value: %s; actual: %s", totalDeliveryAllocationsPerCycle, totalAuctionTokenValue));
        }

    }

    private static @NotNull Supplier<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getEntryTokenSupplier(DeliveryAllocation deliveryAllocation) {
        return () -> new EntryToken<>(deliveryAllocation.getSize());
    }

    public Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> getTokenToDeliveryAllocationMap() {
        return tokenToDeliveryAllocationMap;
    }
}
