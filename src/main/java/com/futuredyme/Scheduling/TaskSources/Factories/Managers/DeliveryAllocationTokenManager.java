package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.GenericEntryTokenManager;
import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class DeliveryAllocationTokenManager extends GenericEntryTokenManager<WorkProjectFactory, CycleWorkerGrouping> {

    private final Map<EntryToken<WorkProjectFactory, CycleWorkerGrouping>, DeliveryAllocationDto> tokenToDeliveryAllocationMap = new HashMap<>();

    public DeliveryAllocationTokenManager(WorkProjectFactory taskSource, List<DeliveryAllocationDto> deliveryAllocationList) {
        super(taskSource);
        convertDeliveryAllocationsToEntryTokens(deliveryAllocationList);
    }

    private void convertDeliveryAllocationsToEntryTokens(List<DeliveryAllocationDto> deliveryAllocations) {
        List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> entryTokens = deliveryAllocations
                .stream()
                .map(this::convertDeliveryAllocationToEntryTokens)
                .flatMap(List::stream)
                .toList();
        this.addAll(entryTokens);
    }


    private @NotNull List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> convertDeliveryAllocationToEntryTokens(DeliveryAllocationDto deliveryAllocation) {
        List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> list = convertAllocationToEntryToken(deliveryAllocation);
        list.forEach(token -> tokenToDeliveryAllocationMap.put(token, deliveryAllocation));
        return list;
    }

    public static @NotNull List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> convertAllocationToEntryToken(DeliveryAllocationDto deliveryAllocation) {
        return Stream.generate(getEntryTokenSupplier(deliveryAllocation))
                .limit(deliveryAllocation.count())
                .toList();
    }

//    public void validateTokens(WorkSchemaDto workSchema) {
//        List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> entryTokenList = this.peekUnusedTokenQueue();
//        List<Integer> tokenSizeList = entryTokenList.stream().map(EntryToken::size).toList();
//        int totalAuctionTokenValue = tokenSizeList.stream().mapToInt(Integer::intValue).sum();
//        int totalDeliveryAllocationsPerCycle = workSchema.getDeliveryAllocationsPerCycle();
//        if (totalAuctionTokenValue != totalDeliveryAllocationsPerCycle) {
//            throw new IllegalStateException(String.format("Expected initial token value: %s; actual: %s", totalDeliveryAllocationsPerCycle, totalAuctionTokenValue));
//        }
//
//    }

    private static @NotNull Supplier<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> getEntryTokenSupplier(DeliveryAllocationDto deliveryAllocation) {
        return () -> new EntryToken<>(deliveryAllocation.deliveryAllocationSize());
    }

    public Map<EntryToken<WorkProjectFactory, CycleWorkerGrouping>, DeliveryAllocationDto> getTokenToDeliveryAllocationMap() {
        return tokenToDeliveryAllocationMap;
    }
}
