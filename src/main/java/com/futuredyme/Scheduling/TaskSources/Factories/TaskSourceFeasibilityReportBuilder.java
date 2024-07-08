package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeCycleFeasibility;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeCycleSubspanGroupRequirement;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class TaskSourceFeasibilityReportBuilder implements Supplier<NodeCycleFeasibility> {

    private final AbstractSchemaNodeFactory abstractSchemaNodeFactory;

    private final FeasibilityReport feasibilityReport;

    public TaskSourceFeasibilityReportBuilder(AbstractSchemaNodeFactory abstractSchemaNodeFactory, FeasibilityReport feasibilityReport) {
        this.abstractSchemaNodeFactory = abstractSchemaNodeFactory;
        this.feasibilityReport = feasibilityReport;
    }

    @Override
    public NodeCycleFeasibility get() {
        NodeCycleFeasibility nodeCycleFeasibility = new NodeCycleFeasibility(abstractSchemaNodeFactory.getWorkSchemaNode(), feasibilityReport);
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens = abstractSchemaNodeFactory.getEntryTokenManager().peekUnusedTokenQueue();
        Integer cycleSubspansRequired = entryTokens.stream().map(EntryToken::size).reduce(Integer::sum).orElse(0);
        nodeCycleFeasibility.setCycleSubspansRequirement(cycleSubspansRequired);
        List<NodeCycleSubspanGroupRequirement> list = entryTokens.stream()
                .collect(Collectors.groupingBy(EntryToken::size))
                .entrySet().stream()
                .map(entry -> new NodeCycleSubspanGroupRequirement(nodeCycleFeasibility, new IntegerScalarProduct(entry.getValue().size(), entry.getKey())))
                .toList();
        return nodeCycleFeasibility;
    }

}
