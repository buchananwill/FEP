package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesUnitDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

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
    private CycleSubspanGroup cycleSubspanGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderRole providerRole;

    @OneToMany(mappedBy = "workTaskSeries", cascade = {CascadeType.ALL})
    @Fetch(FetchMode.SUBSELECT)
    private List<WorkTaskSeriesUnit> workTaskSeriesUnits = new ArrayList<>();
    protected WorkTaskSeries() {
    }

    public WorkTaskSeries(CycleSubspanGroup cycleSubspanGroup, WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;;
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public Set<WorkTaskSeriesUnit> clearDeliveries() {
        HashSet<WorkTaskSeriesUnit> staleDeliveries = new HashSet<>();
        if (!workTaskSeriesUnits.isEmpty()) {
            staleDeliveries.addAll(workTaskSeriesUnits);
            workTaskSeriesUnits.clear();
        }
        return staleDeliveries;
    }

    @Deprecated
    @Override
    public int compareTo(@NotNull WorkTaskSeries o) {
        throw new UnsupportedOperationException("This compare to method is deprecated and waiting to be removed.");
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    public void setWorkProjectSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroup, workProjectSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeries that)) return false;
        if (Objects.nonNull(this.getCycleSubspanGroup()) && Objects.nonNull(that.getCycleSubspanGroup()) && Objects.nonNull(this.getWorkProjectSeries()) && Objects.nonNull(that.getWorkProjectSeries()))
            return cycleSubspanGroup.equals(that.getCycleSubspanGroup()) && workProjectSeries.equals(that.getWorkProjectSeries());
        else return this.hashCode() == that.hashCode();
    }

    public List<CycleSubspan> getCycleSubspans() {
        if (!workTaskSeriesUnits.isEmpty()) return workTaskSeriesUnits.stream().map(WorkTaskSeriesUnit::getCycleSubspan).toList();
        else return new ArrayList<>(cycleSubspanGroup.getCycleSubSpans());
    }

    public WorkTaskSeriesDto convertToDto() {
        ProviderRole providerRoleOrNull = getProviderRole();
        Long providerRoleId = providerRoleOrNull == null ? null : providerRoleOrNull.getId();

        return new WorkTaskSeriesDto(
                getId(),
                getWorkTaskType().getId(),
                getCycleSubspanGroup().getSize(),
                getCycleSubspanGroup().getId(),
                providerRoleId,
                getWorkTaskSeriesUnitDtoList()
        );
    }

    public ProviderRole getProviderRole() {
        return providerRole;
    }

    public Long getId() {
        return id;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType != null ? workTaskType : getWorkProjectSeries().getWorkProjectSeriesSchema().getWorkTaskType();
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public void setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    private List<WorkTaskSeriesUnitDto> getWorkTaskSeriesUnitDtoList() {
        return getWorkTaskSeriesUnits()
                .stream()
                .map(WorkTaskSeriesUnit::convertToDto)
                .toList();
    }

    public List<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnits;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public void setProviderRole(ProviderRole providerRole) {
        assert this.workTaskSeriesUnits.isEmpty();
        this.providerRole = providerRole;
        providerRole.getWorkTaskSeries().add(this);
        generateDeliveries();
    }

    /**
     * Deliveries must be cleared first.
     */
    public List<WorkTaskSeriesUnit> generateDeliveries() {
        List<WorkTaskSeriesUnit> workTaskSeriesUnitList = getWorkTaskSeriesUnits();
        cycleSubspanGroup.getCycleSubSpans()
                .stream()
                .map(cycleSubspan -> new WorkTaskSeriesUnit(this, cycleSubspan))
                .forEach(workTaskSeriesUnitList::add);
        return new ArrayList<>(workTaskSeriesUnits);
    }

    public Integer getSize() {
        return getCycleSubspanGroup().getSize();
    }

    public LocalTime getStartTime() {
        return getCycleSubspanGroup().getStartTime();
    }

    public LocalTime getEndTime() {
        return getCycleSubspanGroup().getEndTime();
    }

    public LocalDateTime mapStartTimeToCycleBeginningThisWeek() {
        LocalTime startTime = getStartTime();
        return mapTimeToThisWeek(startTime);
    }

    private LocalDateTime mapTimeToThisWeek(LocalTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        Cycle cycle = getCycle();
        DayOfWeek cycleDayZero = cycle.getCycleDayZero();
        TemporalAdjuster previousOrSame = TemporalAdjusters.previousOrSame(cycleDayZero);
        LocalDateTime referenceStart = now.with(previousOrSame);
        return referenceStart.with(endTime).plusDays(getCycleDay());
    }

    private int getCycleDay() {
        List<CycleSubspan> cycleSubspans = getCycleSubspans();
        return !cycleSubspans.isEmpty() ? cycleSubspans.get(0).getZeroIndexedCycleDay() : 0;
    }

    private Cycle getCycle() {
        return getWorkProjectSeries().getSchedule().getCycle();
    }

    public LocalDateTime mapEndTimeToCycleBeginningThisWeek() {
        LocalTime endTime = getEndTime();
        return mapTimeToThisWeek(endTime);
    }
}
