package com.futuredyme.Entities.Schedule;

import com.futuredyme.Dto.CostParameterDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.mapping.AutoBuildParametersMapper;
import com.futuredyme.Dto.mapping.CostParameterMapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import com.futuredyme.Entities.Scheduling.Series.ReportStatus;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreatorFactory;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Audited
public class Schedule implements SelfSerializing<Schedule, ScheduleDto, Long> {
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    private AutoBuildParameters autoBuildParameters;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status = ReportStatus.PENDING;

    @Setter
    @Column(name = "creation_date_time", nullable = false)
    private LocalDateTime creationDateTime;

    // TODO: Replace this with the embeddable time class.
    @Column(name = "from_date")
    private LocalDateTime fromDate;

    @Column(name = "thru_date")
    private LocalDateTime thruDate;

    @Setter
    @Column(name = "active", nullable = false)
    private Boolean active = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)

    private List<WorkTaskSeriesUnit> workTaskSeriesUnits = new ArrayList<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkProjectSeries> workProjectSeries = new LinkedHashSet<>();

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CostParameter> costParameters = new LinkedHashSet<>();

    /**
     * HIBERNATE ONLY
     * */
    protected Schedule() {
    }

    public Schedule(Cycle cycle) {
        this.cycle = cycle;
        this.creationDateTime = LocalDateTime.now();
    }

    public Set<CostParameter> getCostParameters() {
        return costParameters;
    }

    public void setCostParameters(Set<CostParameter> costParameters) {
        this.costParameters = costParameters;
    }

    public List<WorkTaskSeriesUnit> getWorkTaskSeriesUnits() {
        return workTaskSeriesUnits;
    }

    public void setWorkTaskSeriesUnits(List<WorkTaskSeriesUnit> workTaskSeriesUnits) {
        this.workTaskSeriesUnits = workTaskSeriesUnits;
    }

    public List<WorkTaskSeriesUnitEnrollment> getServiceProductEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    public void setServiceProductEnrollments(List<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments) {
        this.workTaskSeriesUnitEnrollments = workTaskSeriesUnitEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(creationDateTime);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Schedule schedule)) return false;
        if (id != null && schedule.getId() != null) return id.equals(schedule.getId());
        else return Objects.equals(creationDateTime, schedule.getCreationDateTime());
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreationDateTime() {
        return creationDateTime;
    }

    @Override
    public ScheduleDto convertToDto() {
        CostParameterMapper mapper = MapperProvider.getMapper(CostParameterMapper.class);
        return new ScheduleDto(
                getId(),
                getCreationDateTime(),
                getFromDate(),
                getThruDate(),
                isActive(),
                getCycle().getId(),
                getStatus().toString(),
                MapperProvider.getMapper(AutoBuildParametersMapper.class).toDto(autoBuildParameters),
                getCostParameters().stream().map(mapper::toDto).sorted(Comparator.comparing(CostParameterDto::position)).toList()
        );
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public Boolean isActive() {
        return active;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public boolean saveBuild() {
        return getAutoBuildParameters().getSaveBuild();
    }

    public AutoBuildParameters getAutoBuildParameters() {
        return autoBuildParameters;
    }

    public void setAutoBuildParameters(AutoBuildParameters autoBuildParameters) {
        this.autoBuildParameters = autoBuildParameters;
    }

    public boolean forceSaveMetrics() {
        return getAutoBuildParameters().getForceSaveMetrics();
    }

    public int getMultiUndoTimeoutMs() {
        return getAutoBuildParameters().getMultiStepUndoTimeoutMs();
    }

    public int getMultiUndoIncrement() {
        return getAutoBuildParameters().getMultiUndoIncrement();
    }

    public List<WorkTaskSeries> getWorkTaskSeries() {
        return getWorkProjectSeries().stream()
                .map(WorkProjectSeries::getWorkTaskSeriesSetView)
                .flatMap(Collection::stream)
                .toList();
    }

    public Set<WorkProjectSeries> getWorkProjectSeries() {
        return workProjectSeries;
    }

    public void setWorkProjectSeries(Set<WorkProjectSeries> workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public void addCostParameters(List<String> stringList) {
        Set<CostParameter> costParameterSet = costParameters;
        for (String stringKey : stringList) {
            int position = CostFunctionCreatorFactory.getDefaultList().indexOf(stringKey);
            if (position < 0) continue; // TODO: Explore dynamic cost ordering, or more flexible ways of storing/accessing the cost parameter keys.
            CostParameter costParameter = new CostParameter(this, stringKey, position);
            costParameterSet.add(costParameter);
        }
    }
}
