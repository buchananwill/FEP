package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Dto.Generic.Tertiary.WorkTaskDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskUnitDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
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
        name = WorkTask.WORK_TASK_SERIES_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProject", subgraph = "workProjectSeries.subgraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workSchema")
                        }
                )}
)

@Entity
@Table(name = "work_task_series", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"work_project_series_id", "cycle_subspan_group_id"})
})
@Audited
public class WorkTask {

    public static final String WORK_TASK_SERIES_GRAPH = "WorkTaskSeries.graph";
    @Id
    @GeneratedValue
    private Long id;

    /**
     * Allows the <strong>WorkType</strong> to be overridden for a specific WorkTaskSeries. Otherwise, defers to the project.
     * */
    @ManyToOne
    @JoinColumn(name = "work_type_id")
    private WorkType workType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_id")
    private WorkProject workProject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubspanGroup;

    @OneToMany(mappedBy = "workTask", cascade = {CascadeType.ALL})
    @Fetch(FetchMode.SUBSELECT)
    private List<WorkTaskUnit> workTaskUnits = new ArrayList<>();

    @Setter
    @Getter
    @OneToMany(mappedBy = "workTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskResourceRequirementItem> workTaskResourceRequirementItems = new LinkedHashSet<>();

    @Getter
    @Setter
    @OneToMany(mappedBy = "workTask", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkTaskSeriesEnrollment> workTaskSeriesEnrollments = new LinkedHashSet<>();

    protected WorkTask() {
    }

    public WorkTask(CycleSubspanGroup cycleSubspanGroup, WorkProject workProject) {
        this.workProject = workProject;
        this.cycleSubspanGroup = cycleSubspanGroup;
        setWorkType(workProject.getWorkType());
    }

    private void addResourceRequirementItem(ResourceRequirementItem resourceRequirementItem) {
        this.workTaskResourceRequirementItems.add(new WorkTaskResourceRequirementItem(this, resourceRequirementItem));
    }

    public WorkTask(WorkType workType, CycleSubspanGroup cycleSubspanGroup) {
        setWorkType(workType);
        this.cycleSubspanGroup = cycleSubspanGroup;
    }


    public WorkTaskDto convertToDto() {

        return new WorkTaskDto(
                getId(),
                getWorkType().getId(),
                getCycleSubspanGroup().getSize(),
                getCycleSubspanGroup().getId(),
                getWorkTaskSeriesUnitDtoList()
        );
    }

    public Long getId() {
        return id;
    }

    public WorkType getWorkType() {
        return workType != null ? workType : getWorkProject().getWorkSchema().getWorkType();
    }

    /**
     * Immutable
     */
    protected void setWorkType(WorkType workType) {
        this.workType = workType;
        workType.getResourceRequirementItems()
                .forEach(this::addResourceRequirementItem);
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    private List<WorkTaskUnitDto> getWorkTaskSeriesUnitDtoList() {
        return getWorkTaskUnits()
                .stream()
                .map(WorkTaskUnit::convertToDto)
                .toList();
    }

    public WorkProject getWorkProject() {
        return workProject;
    }

    public List<WorkTaskUnit> getWorkTaskUnits() {
        return workTaskUnits;
    }

    public void setWorkProject(WorkProject workProject) {
        this.workProject = workProject;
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
        return getWorkProject().getSchedule().getCycle();
    }    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroup, workProject);
    }

    private int getCycleDay() {
        List<CycleSubspan> cycleSubspans = getCycleSubspans();
        return !cycleSubspans.isEmpty() ? cycleSubspans.get(0).getZeroIndexedCycleDay() : 0;
    }

    public List<CycleSubspan> getCycleSubspans() {
        if (!workTaskUnits.isEmpty()) return workTaskUnits.stream().map(WorkTaskUnit::getCycleSubspan).toList();
        else return new ArrayList<>(cycleSubspanGroup.getCycleSubSpans());
    }

    public Integer getSize() {
        return getCycleSubspanGroup().getSize();
    }    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTask that)) return false;
        if (Objects.nonNull(this.getCycleSubspanGroup()) && Objects.nonNull(that.getCycleSubspanGroup()) && Objects.nonNull(this.getWorkProject()) && Objects.nonNull(that.getWorkProject()))
            return cycleSubspanGroup.equals(that.getCycleSubspanGroup()) && workProject.equals(that.getWorkProject());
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
        return workTaskResourceRequirementItems.stream()
                .map(WorkTaskResourceRequirementItem::getProviderRoleFulfillment)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<AssetRole> getAssetRoles() {
        return workTaskResourceRequirementItems.stream()
                .map(WorkTaskResourceRequirementItem::getAssetRoleFulfillment)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * TODO: If WorkTaskSeries is allowed to exist independently of a project, it needs to be attached to a Schedule directly.
     * */
    public Schedule getSchedule() {
        return getWorkProject().getSchedule();
    }

    public String getSubject() {
        return getWorkType().getNameSpaceIdentifier();
    }

    public WorkTaskSeriesEnrollment addEnrollment(UserRole userRole) {
        WorkTaskSeriesEnrollment workTaskSeriesEnrollment = new WorkTaskSeriesEnrollment(userRole, this);
        workTaskSeriesEnrollments.add(workTaskSeriesEnrollment);
        return workTaskSeriesEnrollment;
    }

    @PrePersist
    public void generateUnits() {
        if (workTaskUnits.isEmpty()) {
            getCycleSubspans().stream().map(cs -> new WorkTaskUnit(this, cs)).forEach(workTaskUnits::add);
        }
    }
}
