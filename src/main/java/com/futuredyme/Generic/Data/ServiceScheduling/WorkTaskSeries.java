package com.futuredyme.Generic.Data.ServiceScheduling;

import com.futuredyme.Generic.Data.Calendar.Schedule;
import com.futuredyme.Generic.Data.Party.Party;
import com.futuredyme.Generic.Data.Roles.ProviderRole;
import com.futuredyme.Generic.Data.Models.CycleSubspan;
import com.futuredyme.Generic.Data.Models.CycleSubspanGroup;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = WorkTaskSeries.SERVICE_PRODUCT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeries", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "providerRole", subgraph = "providerPartyRole.subgraph"),
                @NamedAttributeNode(value = "providerParty", subgraph = "providerParty.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "providerPartyRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "providerParty.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)

@Entity
@Table(name = "service_product", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"work_project_series_id", "cycle_subspan_group_id", "schedule_version_id"})
})
public class WorkTaskSeries implements Comparable<WorkTaskSeries> {

    public static final String SERVICE_PRODUCT_GRAPH = "ServiceProduct.graph";
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_id")
    Party providerParty;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_version_id", nullable = false)
    private Schedule schedule;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "work_project_series_id"
    )
    private WorkProjectSeries workProjectSeries;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubSpanGroup;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderRole providerRole;
    @OneToMany(mappedBy = "workTaskSeries", cascade = {CascadeType.ALL})
    private List<WorkTaskSeriesUnit> serviceProductDeliveries = new ArrayList<>();
    protected WorkTaskSeries() {
    }
    public WorkTaskSeries(CycleSubspanGroup cycleSubSpanGroup, ProviderRole providerRole, WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        this.providerRole = providerRole;
        this.providerParty = providerRole.getParty();
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
        generateDeliveries();
    }

    public CycleSubspanGroup getCycleSubSpanGroup() {
        return cycleSubSpanGroup;
    }

    /**
     * The Java runtime identity of a ServiceProduct is derived from its CycleSubspanGroup. This must only be changed in a single database round-trip transaction.
     * */
    public void setCycleSubSpanGroup(CycleSubspanGroup cycleSubSpanGroup) {
        assert this.serviceProductDeliveries.isEmpty();
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    public Party getProviderParty() {
        return providerParty;
    }

    protected void setProviderParty(Party providerParty) {
        this.providerParty = providerParty;
    }

    public ProviderRole getProviderPartyRole() {
        return providerRole;
    }

    public void setProviderPartyRole(ProviderRole providerRole) {
        assert this.serviceProductDeliveries.isEmpty();
        this.providerRole = providerRole;
        setProviderParty(providerRole.getParty());
       generateDeliveries();
    }

    /**
     * Deliveries must be cleared first.
     */
    public List<WorkTaskSeriesUnit> generateDeliveries() {
        assert this.providerRole != null && this.cycleSubSpanGroup != null && this.schedule != null && serviceProductDeliveries.isEmpty();
        List<WorkTaskSeriesUnit> workTaskSeriesUnitList = new ArrayList<>();
        cycleSubSpanGroup.getCycleSubSpans()
                .stream()
                .map(cycleSubspan -> new WorkTaskSeriesUnit(this, cycleSubspan))
                .forEach(workTaskSeriesUnitList::add);
        setServiceProductDeliveries(workTaskSeriesUnitList);
        return new ArrayList<>(serviceProductDeliveries);
    }

    public Set<WorkTaskSeriesUnit> clearDeliveries() {
        HashSet<WorkTaskSeriesUnit> staleDeliveries = new HashSet<>();
        if (!serviceProductDeliveries.isEmpty()) {
            staleDeliveries.addAll(serviceProductDeliveries);
            serviceProductDeliveries.clear();
        }
        return staleDeliveries;
    }

    @Override
    public int compareTo(@NotNull WorkTaskSeries o) {
            int cycleSubspanGroupComparison = this.getCycleSubspanGroup().compareTo(o.getCycleSubspanGroup());
        if (o.getServiceProductCycle().equals(this.getServiceProductCycle()))
            return cycleSubspanGroupComparison;
        else {
            if (cycleSubspanGroupComparison != 0) return cycleSubspanGroupComparison;
            else return getServiceProductCycle().hashCode() - o.getServiceProductCycle().hashCode();
        }
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubSpanGroup;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup, workProjectSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeries that)) return false;
        return cycleSubSpanGroup.equals(that.getCycleSubspanGroup()) && workProjectSeries.equals(that.getServiceProductCycle());
    }

    public WorkProjectSeries getServiceProductCycle() {
        return workProjectSeries;
    }

    protected void setServiceProductSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public List<WorkTaskSeriesUnit> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    protected void setServiceProductDeliveries(List<WorkTaskSeriesUnit> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    @PrePersist
    private void validateAttributes() {

        if (!this.providerParty.equals(this.providerRole.getParty())) throw new IllegalStateException("Provider Role must match Party Id assigned to that role.");
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public Set<CycleSubspan> getCycleSubspans() {
        if (!serviceProductDeliveries.isEmpty()) return serviceProductDeliveries.stream().map(WorkTaskSeriesUnit::getCycleSubspan).collect(Collectors.toCollection(TreeSet::new));
        else return cycleSubSpanGroup.getCycleSubSpans();
    }
}
