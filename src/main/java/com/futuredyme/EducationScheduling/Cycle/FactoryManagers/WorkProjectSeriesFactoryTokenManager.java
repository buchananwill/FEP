package com.futuredyme.EducationScheduling.Cycle.FactoryManagers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.GenericEntryTokenManager;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class WorkProjectSeriesFactoryTokenManager extends GenericEntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    public Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> getTokenToDeliveryAllocationMap() {
        return tokenToDeliveryAllocationMap;
    }

    private final Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> tokenToDeliveryAllocationMap = new HashMap<>();

    public WorkProjectSeriesFactoryTokenManager(WorkProjectSeriesFactory taskSource) {
        super(taskSource);
        convertDeliveryAllocationsToEntryTokens();
    }

    private void convertDeliveryAllocationsToEntryTokens() {
        WorkProjectSeriesSchema workProjectSeriesSchema = getWorkProjectSeriesSchema();
        List<DeliveryAllocation> deliveryAllocations = workProjectSeriesSchema.getDeliveryAllocations();
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens = deliveryAllocations
                .stream()
                .map(this::convertDeliveryAllocationToEntryTokens)
                .flatMap(List::stream)
                .toList();
        this.addAll(entryTokens);
        validateTokens();
    }

    private WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return this.getTaskSource().unboxSource().getWorkProjectSeriesSchema();
    }


    private @NotNull List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> convertDeliveryAllocationToEntryTokens(DeliveryAllocation deliveryAllocation) {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> list = Stream.generate(getEntryTokenSupplier(deliveryAllocation))
                .limit(deliveryAllocation.getCount())
                .toList();
        list.forEach(token -> tokenToDeliveryAllocationMap.put(token, deliveryAllocation));
        return list;
    }

    private void validateTokens() {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenList = this.peekUnusedTokenQueue();
        List<Integer> tokenSizeList = entryTokenList.stream().map(EntryToken::size).toList();
        int totalAuctionTokenValue = tokenSizeList.stream().mapToInt(Integer::intValue).sum();
        int totalDeliveryAllocationsPerCycle = getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle();
        if (totalAuctionTokenValue != totalDeliveryAllocationsPerCycle) {
            throw new IllegalStateException(String.format("Expected initial token value: %s; actual: %s", totalDeliveryAllocationsPerCycle, totalAuctionTokenValue));
        }

    }

    private static @NotNull Supplier<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getEntryTokenSupplier(DeliveryAllocation deliveryAllocation) {
        return () -> new EntryToken<>(deliveryAllocation.getSize());
    }
}
