package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class TaskSourceFeasibilityReportBuilder implements Supplier<WorkSchemaNodeFeasibility> {

    private static final Logger log = LoggerFactory.getLogger(TaskSourceFeasibilityReportBuilder.class);
    private final AbstractSchemaNodeFactory abstractSchemaNodeFactory;

    private final FeasibilityReport feasibilityReport;

    public TaskSourceFeasibilityReportBuilder(AbstractSchemaNodeFactory abstractSchemaNodeFactory, FeasibilityReport feasibilityReport) {
        this.abstractSchemaNodeFactory = abstractSchemaNodeFactory;
        this.feasibilityReport = feasibilityReport;
    }

    @Override
    public WorkSchemaNodeFeasibility get() {
        WorkSchemaNodeFeasibility workSchemaNodeFeasibility = new WorkSchemaNodeFeasibility(abstractSchemaNodeFactory.getWorkSchemaNode(), feasibilityReport);
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens = abstractSchemaNodeFactory.getEntryTokenManager().peekUnusedTokenQueue();
        Integer cycleSubspansYetToBeAllocated = entryTokens.stream().map(EntryToken::size).reduce(Integer::sum).orElse(0);
        int staticallyAllocatedCycleSubspans = abstractSchemaNodeFactory.getCanTessellate().getSize();
        workSchemaNodeFeasibility.setCycleSubspansRequirement(cycleSubspansYetToBeAllocated+staticallyAllocatedCycleSubspans);
        List<CycleSubspanGroupSnapshot> list = entryTokens.stream()
                .collect(Collectors.groupingBy(EntryToken::size))
                .entrySet().stream()
                .map(entry -> new CycleSubspanGroupSnapshot(new IntegerScalarProduct(entry.getValue().size(), entry.getKey()), workSchemaNodeFeasibility))
                .toList();
        log.debug(workSchemaNodeFeasibility.toString());
        return workSchemaNodeFeasibility;
    }

}
