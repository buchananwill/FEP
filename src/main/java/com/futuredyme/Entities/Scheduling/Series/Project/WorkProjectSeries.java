package com.futuredyme.Entities.Scheduling.Series.Project;


import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Dto.WorkProjectSeriesSchemaWithLabelsDto;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.*;


@NamedEntityGraph(
        name = WorkProjectSeries.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workTaskType", subgraph = "workTaskType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "workTaskType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "levelOrdinal")
                        }
                ),
        }
)
@Entity
@Table(name = "work_project_series")
@Audited
public class WorkProjectSeries implements SelfSerializing<WorkProjectSeries, WorkProjectSeriesDto, UUID> {

    public static final String GRAPH = "workProjectSeries.graph";
    @Transient
    private final CycleSubspanManager cycleSubspanManager = new CycleSubspanManager(this);

    @Id
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToMany(cascade = {CascadeType.ALL}, mappedBy = "workProjectSeries", fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private Set<WorkTaskSeries> workTaskSeries = new HashSet<>();

    @OneToMany(mappedBy = "workProjectSeries", fetch = FetchType.LAZY, cascade = {CascadeType.REMOVE})
    private List<WorkProjectSeriesEnrollment> workProjectSeriesEnrollments = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    private boolean completedStatus = false;

    public WorkProjectSeries(@NotNull WorkProjectSeriesSchema workProjectSeriesSchema, @NotNull Schedule schedule) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workTaskType = workProjectSeriesSchema.getWorkTaskType();
        this.schedule = schedule;
        schedule.getWorkProjectSeries().add(this);
        this.id = UUID.randomUUID();
        retrieveStaticAllocations();
    }

    private void retrieveStaticAllocations() {
        workProjectSeriesSchema.getStaticDeliveryAllocations(schedule.getCycle())
                .forEach(this::addWorkTaskSeries);

    }

    public boolean addWorkTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        return cycleSubspanManager.addTaskSeries(cycleSubSpanGroup);
    }

    protected WorkProjectSeries() {
        // for Hibernate
    }

    public Collection<WorkTaskSeries> getWorkTaskSeriesSetView() {
        return cycleSubspanManager.getWorkTaskSeriesSetView();
    }

    protected void setServiceProductCycleSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public List<WorkProjectSeriesEnrollment> getWorkProjectSeriesEnrollments() {
        return workProjectSeriesEnrollments;
    }

    public boolean removeWorkTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        return cycleSubspanManager.removeTaskSeries(cycleSubSpanGroup);
    }

    public int getSize() {
        return getCycleSubspanSetView().size();
    }

    public Set<CycleSubspan> getCycleSubspanSetView() {
        return cycleSubspanManager.getCycleSubspanSetView();
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeries that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    protected void setId(UUID id) {
        this.id = id;
    }

    @Override
    public String toString() {

        return "LessonCycle{" + workProjectSeriesSchema + getId();
    }

    public WorkProjectSeriesEnrollment addEnrollment(UserRole userRole) {
        WorkProjectSeriesEnrollment workProjectSeriesEnrollment = new WorkProjectSeriesEnrollment(userRole, this, LocalDate.now());
        this.workProjectSeriesEnrollments.add(workProjectSeriesEnrollment);
        workTaskSeries.stream()
                .map(WorkTaskSeries::getProviderRoles)
                .flatMap(Collection::stream)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(workProjectSeriesSchema.getWorkTaskType(), providerPartyRole, userRole));
        return workProjectSeriesEnrollment;
    }

    @Override
    public WorkProjectSeriesDto convertToDto() {
        return WorkProjectSeriesDto.extract(this);
    }

    public List<WorkTaskSeriesDto> getWorkTaskSeriesDtoList() {
        return getWorkTaskSeries()
                .stream()
                .map(WorkTaskSeries::convertToDto)
                .toList();
    }

    protected Set<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public WorkProjectSeriesWithSchemaLabelsDto convertToWorkProjectSeriesWithLabelsDto() {
        WorkProjectSeriesSchema workProjectSeriesSchemaVariable = getWorkProjectSeriesSchema();
        WorkTaskTypeDto workTaskTypeDto = getWorkTaskType().convertToDto();
        WorkTaskTypeDto workTaskTypeDtoOfSchema = workProjectSeriesSchemaVariable.getWorkTaskType().convertToDto();
        WorkProjectSeriesSchemaWithLabelsDto nestedDto = new WorkProjectSeriesSchemaWithLabelsDto(
                workProjectSeriesSchemaVariable.getId(),
                workProjectSeriesSchemaVariable.getName(),
                workTaskTypeDtoOfSchema,
                workProjectSeriesSchemaVariable.getWorkProjectBandwidth(),
                workProjectSeriesSchemaVariable.getUserToProviderRatio()
        );
        return new WorkProjectSeriesWithSchemaLabelsDto(
                getId(),
                getSchedule().getId(),
                getCompletedStatus(),
                nestedDto,
                workTaskTypeDto
        );
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return this.workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public boolean getCompletedStatus() {
        return this.completedStatus;
    }

    public void setCompletedStatus(boolean buildStatus) {
        this.completedStatus = buildStatus;
    }

    public List<CycleSubspanGroup> getCycleSubspanGroupListView() {
        return cycleSubspanManager.getWorkTaskSeriesSetView().stream()
                .map(WorkTaskSeries::getCycleSubspanGroup)
                .toList();
    }

    public Map<ProviderRoleType, Long> getProviderRoleTypeCountMap() {
        return getWorkTaskType().getProviderRoleTypeCountMap();
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }
}
