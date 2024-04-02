package com.futuredyme.Data.Generic.Scheduling.Series.Task;

import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = WorkTaskSeries.SERVICE_PRODUCT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeries", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "providerRole"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workProjectSeriesSchema")
                        }
                )}
)

@Entity
@Table(name = "work_task_series", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"work_project_series_id", "cycle_subspan_group_id"})
})
@Audited
public class WorkTaskSeries implements Comparable<WorkTaskSeries> {

    public static final String SERVICE_PRODUCT_GRAPH = "WorkTaskSeries.graph";
    @Id
    @GeneratedValue
    private Long id;

    /**
     * Allows the <strong>WorkTaskType</strong> to be overridden for a specific WorkTaskSeries. Otherwise, defers to the project.
     * */
    @ManyToOne
    @JoinColumn(name = "work_task_type_id")
    private WorkTaskType workTaskType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_id")
    private WorkProjectSeries workProjectSeries;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubSpanGroup;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderRole providerRole;
    @OneToMany(mappedBy = "workTaskSeries", cascade = {CascadeType.ALL})
    private List<WorkTaskSeriesUnit> workTaskSeriesUnits = new ArrayList<>();

    public WorkTaskType getWorkTaskType() {
        return workTaskType != null ? workTaskType : getWorkProjectSeries().getServiceProductCycleSchema().getWorkTaskType();
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    protected WorkTaskSeries() {
    }
    public WorkTaskSeries(CycleSubspanGroup cycleSubSpanGroup, ProviderRole providerRole, WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        this.providerRole = providerRole;
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public CycleSubspanGroup getCycleSubSpanGroup() {
        return cycleSubSpanGroup;
    }

    /**
     * The Java runtime identity of a ServiceProduct is derived from its CycleSubspanGroup. This must only be changed in a single database round-trip transaction.
     * */
    public void setCycleSubSpanGroup(CycleSubspanGroup cycleSubSpanGroup) {
        assert this.workTaskSeriesUnits.isEmpty();
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    public ProviderRole getProviderRole() {
        return providerRole;
    }

    public void setProviderRole(ProviderRole providerRole) {
        assert this.workTaskSeriesUnits.isEmpty();
        this.providerRole = providerRole;
        providerRole.getWorkTaskSeries().add(this);
        generateDeliveries();
    }

    public Set<WorkTaskSeriesUnit> clearDeliveries() {
        HashSet<WorkTaskSeriesUnit> staleDeliveries = new HashSet<>();
        if (!workTaskSeriesUnits.isEmpty()) {
            staleDeliveries.addAll(workTaskSeriesUnits);
            workTaskSeriesUnits.clear();
        }
        return staleDeliveries;
    }

    @Override
    public int compareTo(@NotNull WorkTaskSeries o) {
            int cycleSubspanGroupComparison = this.getCycleSubspanGroup().compareTo(o.getCycleSubspanGroup());
        if (o.getWorkProjectSeries().equals(this.getWorkProjectSeries()))
            return cycleSubspanGroupComparison;
        else {
            if (cycleSubspanGroupComparison != 0) return cycleSubspanGroupComparison;
            else return getWorkProjectSeries().hashCode() - o.getWorkProjectSeries().hashCode();
        }
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubSpanGroup;
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup, workProjectSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeries that)) return false;
        return cycleSubSpanGroup.equals(that.getCycleSubspanGroup()) && workProjectSeries.equals(that.getWorkProjectSeries());
    }

    protected void setWorkProjectSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }



    /**
     * Deliveries must be cleared first.
     */
    public List<WorkTaskSeriesUnit> generateDeliveries() {
        assert this.providerRole != null && this.cycleSubSpanGroup != null && workTaskSeriesUnits.isEmpty();
        List<WorkTaskSeriesUnit> workTaskSeriesUnitList = getWorkTaskSeriesUnits();
        cycleSubSpanGroup.getCycleSubSpans()
                .stream()
                .map(cycleSubspan -> new WorkTaskSeriesUnit(this, cycleSubspan))
                .forEach(workTaskSeriesUnitList::add);
        return new ArrayList<>(workTaskSeriesUnits);
    }

    public List<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnits;
    }

    protected void setWorkTaskSeriesUnits(List<WorkTaskSeriesUnit> workTaskSeriesUnits) {
        this.workTaskSeriesUnits = workTaskSeriesUnits;
    }

    public Set<CycleSubspan> getCycleSubspans() {
        if (!workTaskSeriesUnits.isEmpty()) return workTaskSeriesUnits.stream().map(WorkTaskSeriesUnit::getCycleSubspan).collect(Collectors.toCollection(TreeSet::new));
        else return cycleSubSpanGroup.getCycleSubSpans();
    }
}
