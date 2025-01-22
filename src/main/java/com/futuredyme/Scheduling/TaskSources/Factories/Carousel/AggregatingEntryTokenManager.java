package com.futuredyme.Scheduling.TaskSources.Factories.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.GenericEntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class AggregatingEntryTokenManager extends GenericEntryTokenManager<WorkProjectFactory, CycleWorkerGrouping> {
    public AggregatingEntryTokenManager(TaskSource<WorkProjectFactory, CycleWorkerGrouping> taskSource, Set<WorkSchemaNodeTaskSource> taskSources) {
        super(taskSource);
        initEntryTokens(taskSources);
    }

    private void initEntryTokens(Set<WorkSchemaNodeTaskSource> taskSources) {
        List<LinkedList<EntryToken<WorkProjectFactory, CycleWorkerGrouping>>> tokenListList = taskSources.stream()
                .map(TaskSource::getUnusedTokenList)
                .map(LinkedList::new)
                .peek(list -> list.sort((token1, token2) -> token2.size() - token1.size()))
                .toList();
        extracted(tokenListList);
    }

    private void extracted(List<LinkedList<EntryToken<WorkProjectFactory, CycleWorkerGrouping>>> tokenListList) {
        List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> entryTokenList = createAggregateList(tokenListList);
        this.addAll(entryTokenList);
    }

    public static @NotNull List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> createAggregateList(List<LinkedList<EntryToken<WorkProjectFactory, CycleWorkerGrouping>>> tokenListList) {
        List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> entryTokenList = new ArrayList<>();
        boolean listsHaveTokens = true;
        while (listsHaveTokens) {
            listsHaveTokens = false;
            int largestTokenSize = 0;
            for (LinkedList<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> entryTokens : tokenListList) {
                if (entryTokens.isEmpty())continue;
                EntryToken<WorkProjectFactory, CycleWorkerGrouping> entryToken = entryTokens.remove(0);
                largestTokenSize = Math.max(entryToken.size(), largestTokenSize);
            }
            if (largestTokenSize > 0) {
                listsHaveTokens = true;
                entryTokenList.add(new EntryToken<>(largestTokenSize));
            }
        }
        return entryTokenList;
    }

}
