package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesUnitDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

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
public class WorkTaskSeries {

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

    @OneToMany(mappedBy = "workTaskSeries", cascade = {CascadeType.ALL})
    @Fetch(FetchMode.SUBSELECT)
    private List<WorkTaskSeriesUnit> workTaskSeriesUnits = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskSeries", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeriesResourceRequirementItem> workTaskSeriesResourceRequirementItems = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskSeries", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkTaskSeriesEnrollment> workTaskSeriesEnrollments = new LinkedHashSet<>();

    public Set<WorkTaskSeriesEnrollment> getWorkTaskSeriesEnrollments() {
        return workTaskSeriesEnrollments;
    }

    public void setWorkTaskSeriesEnrollments(Set<WorkTaskSeriesEnrollment> workTaskSeriesEnrollments) {
        this.workTaskSeriesEnrollments = workTaskSeriesEnrollments;
    }

    protected WorkTaskSeries() {
    }



    public WorkTaskSeries(CycleSubspanGroup cycleSubspanGroup, WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        this.cycleSubspanGroup = cycleSubspanGroup;
        setWorkTaskType(workProjectSeries.getWorkTaskType());
    }

    private void addResourceRequirementItem(ResourceRequirementItem resourceRequirementItem) {
        this.workTaskSeriesResourceRequirementItems.add(new WorkTaskSeriesResourceRequirementItem(this, resourceRequirementItem));
    }

    public WorkTaskSeries(WorkTaskType workTaskType, CycleSubspanGroup cycleSubspanGroup) {
        setWorkTaskType(workTaskType);
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public Set<WorkTaskSeriesResourceRequirementItem> getWorkTaskSeriesResourceRequirementItems() {
        return workTaskSeriesResourceRequirementItems;
    }

    public void setWorkTaskSeriesResourceRequirementItems(Set<WorkTaskSeriesResourceRequirementItem> workTaskSeriesResourceRequirementItems) {
        this.workTaskSeriesResourceRequirementItems = workTaskSeriesResourceRequirementItems;
    }


    public WorkTaskSeriesDto convertToDto() {

        return new WorkTaskSeriesDto(
                getId(),
                getWorkTaskType().getId(),
                getCycleSubspanGroup().getSize(),
                getCycleSubspanGroup().getId(),
                getWorkTaskSeriesUnitDtoList()
        );
    }

    public Long getId() {
        return id;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType != null ? workTaskType : getWorkProjectSeries().getWorkProjectSeriesSchema().getWorkTaskType();
    }

    /**
     * Immutable
     */
    protected void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
        workTaskType.getResourceRequirementItems()
                .forEach(this::addResourceRequirementItem);
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    private List<WorkTaskSeriesUnitDto> getWorkTaskSeriesUnitDtoList() {
        return getWorkTaskSeriesUnits()
                .stream()
                .map(WorkTaskSeriesUnit::convertToDto)
                .toList();
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    public List<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnits;
    }

    public void setWorkProjectSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public void setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime mapStartTimeToCycleBeginningThisWeek() {
        LocalTime startTime = getStartTime();
        return mapTimeToThisWeek(startTime);
    }

    public LocalTime getStartTime() {
        return getCycleSubspanGroup().getStartTime();
    }

    private LocalDateTime mapTimeToThisWeek(LocalTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        Cycle cycle = getCycle();
        DayOfWeek cycleDayZero = cycle.getCycleDayZero();
        TemporalAdjuster previousOrSame = TemporalAdjusters.previousOrSame(cycleDayZero);
        LocalDateTime referenceStart = now.with(previousOrSame);
        return referenceStart.with(endTime).plusDays(getCycleDay());
    }

    private Cycle getCycle() {
        return getWorkProjectSeries().getSchedule().getCycle();
    }    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroup, workProjectSeries);
    }

    private int getCycleDay() {
        List<CycleSubspan> cycleSubspans = getCycleSubspans();
        return !cycleSubspans.isEmpty() ? cycleSubspans.get(0).getZeroIndexedCycleDay() : 0;
    }

    public List<CycleSubspan> getCycleSubspans() {
        if (!workTaskSeriesUnits.isEmpty()) return workTaskSeriesUnits.stream().map(WorkTaskSeriesUnit::getCycleSubspan).toList();
        else return new ArrayList<>(cycleSubspanGroup.getCycleSubSpans());
    }

    public Integer getSize() {
        return getCycleSubspanGroup().getSize();
    }    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeries that)) return false;
        if (Objects.nonNull(this.getCycleSubspanGroup()) && Objects.nonNull(that.getCycleSubspanGroup()) && Objects.nonNull(this.getWorkProjectSeries()) && Objects.nonNull(that.getWorkProjectSeries()))
            return cycleSubspanGroup.equals(that.getCycleSubspanGroup()) && workProjectSeries.equals(that.getWorkProjectSeries());
        else return this.hashCode() == that.hashCode();
    }

    public LocalDateTime mapEndTimeToCycleBeginningThisWeek() {
        LocalTime endTime = getEndTime();
        return mapTimeToThisWeek(endTime);
    }

    public LocalTime getEndTime() {
        return getCycleSubspanGroup().getEndTime();
    }

    public List<ProviderRole> getProviderRoles() {
        return workTaskSeriesResourceRequirementItems.stream()
                .map(WorkTaskSeriesResourceRequirementItem::getProviderRoleFulfillment)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<AssetRole> getAssetRoles() {
        return workTaskSeriesResourceRequirementItems.stream()
                .map(WorkTaskSeriesResourceRequirementItem::getAssetRoleFulfillment)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * TODO: If WorkTaskSeries is allowed to exist independently of a project, it needs to be attached to a Schedule directly.
     * */
    public Schedule getSchedule() {
        return getWorkProjectSeries().getSchedule();
    }

    public String getSubject() {
        return getWorkTaskType().getNameSpaceIdentifier();
    }

    public WorkTaskSeriesEnrollment addEnrollment(UserRole userRole) {
        WorkTaskSeriesEnrollment workTaskSeriesEnrollment = new WorkTaskSeriesEnrollment(userRole, this);
        workTaskSeriesEnrollments.add(workTaskSeriesEnrollment);
        return workTaskSeriesEnrollment;
    }

    @PrePersist
    public void generateUnits() {
        if (workTaskSeriesUnits.isEmpty()) {
            getCycleSubspans().stream().map(cs -> new WorkTaskSeriesUnit(this, cs)).forEach(workTaskSeriesUnits::add);
        }
    }
}
