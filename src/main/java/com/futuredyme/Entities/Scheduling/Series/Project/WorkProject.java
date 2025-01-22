package com.futuredyme.Entities.Scheduling.Series.Project;


import com.futuredyme.Dto.Generic.Tertiary.WorkTaskDto;
import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Dto.WorkProjectWithSchemaLabelsDto;
import com.futuredyme.Dto.WorkSchemaWithLabelsDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.*;


@NamedEntityGraph(
        name = WorkProject.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workSchema", subgraph = "workSchema.subgraph"),
                @NamedAttributeNode(value = "organization")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workType", subgraph = "workType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "workType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workTypeCategory"),
                                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "color"),
                                @NamedAttributeNode(value = "shortCode")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "levelOrdinal"),
                                @NamedAttributeNode(value = "knowledgeLevelSeries"),
                                @NamedAttributeNode(value = "color")
                        }
                ),
        }
)
@Entity
@Table(name = "work_project")
@Audited
public class WorkProject implements SelfSerializing<WorkProject, WorkProjectDto, Long> {

    public static final String GRAPH = "workProject.graph";
    @Transient
    private final CycleSubspanManager cycleSubspanManager = new CycleSubspanManager(this);

    @Id
    @Getter
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "work_project_id_gen")
    @SequenceGenerator(name = "work_project_id_gen", sequenceName = "work_project_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @OneToMany(cascade = {CascadeType.ALL}, mappedBy = "workProject", fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private Set<WorkTask> workTask = new HashSet<>();

    @OneToMany(mappedBy = "workProject", fetch = FetchType.LAZY, cascade = {CascadeType.REMOVE})
    private List<WorkProjectEnrollment> workProjectEnrollments = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema", nullable = false)
    private WorkSchema workSchema;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_type_id", nullable = false)
    private WorkType workType;

    private boolean completedStatus = false;

    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_node_id")
    private WorkSchemaNode sourceNode;

    public WorkProject(@NotNull WorkSchema workSchema, @NotNull Schedule schedule) {
        this.workSchema = workSchema;
        this.workType = workSchema.getWorkType();
        this.schedule = schedule;
        schedule.getWorkProject().add(this);
//        retrieveStaticAllocations();
    }

    protected WorkProject() {
        // for Hibernate
    }

    private void retrieveStaticAllocations() {
        workSchema.getStaticDeliveryAllocations(schedule.getCycle())
                .forEach(this::addWorkTask);

    }

    public boolean addWorkTask(CycleSubspanGroup cycleSubSpanGroup) {
        return cycleSubspanManager.addTaskSeries(cycleSubSpanGroup);
    }

    public Collection<WorkTask> getWorkTaskSetView() {
        return cycleSubspanManager.getWorkTaskSetView();
    }

    protected void setServiceProductCycleSchema(WorkSchema workSchema) {
        this.workSchema = workSchema;
    }

    public List<WorkProjectEnrollment> getWorkProjectEnrollments() {
        return workProjectEnrollments;
    }

    public boolean removeWorkTask(CycleSubspanGroup cycleSubSpanGroup) {
        return cycleSubspanManager.removeTaskSeries(cycleSubSpanGroup);
    }

    public int getSize() {
        return getCycleSubspanSetView().size();
    }

    public Set<CycleSubspan> getCycleSubspanSetView() {
        return cycleSubspanManager.getCycleSubspanSetView();
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return workSchema.getWorkType().getKnowledgeDomain();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProject that)) return false;
        return Objects.equals(id, that.getId());
    }


    @Override
    public String toString() {

        return "LessonCycle{" + workSchema + getId();
    }

    public WorkProjectEnrollment addEnrollment(UserRole userRole) {
        WorkProjectEnrollment workProjectEnrollment = new WorkProjectEnrollment(userRole, this, LocalDate.now());
        this.workProjectEnrollments.add(workProjectEnrollment);
        workTask.stream()
                .map(WorkTask::getProviderRoles)
                .flatMap(Collection::stream)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(workSchema.getWorkType(), providerPartyRole, userRole));
        return workProjectEnrollment;
    }

    @Override
    public WorkProjectDto convertToDto() {
        return WorkProjectDto.extract(this);
    }

    public List<WorkTaskDto> getWorkTaskDtoList() {
        return getWorkTask()
                .stream()
                .map(WorkTask::convertToDto)
                .toList();
    }

    protected Set<WorkTask> getWorkTask() {
        return workTask;
    }

    public WorkProjectWithSchemaLabelsDto convertToWorkProjectWithLabelsDto() {
        WorkSchema workSchemaVariable = getWorkSchema();
        WorkTypeDto workTypeDto = getWorkType().convertToDto();
        WorkTypeDto workTypeDtoOfSchema = workSchemaVariable.getWorkType().convertToDto();
        WorkSchemaWithLabelsDto nestedDto = new WorkSchemaWithLabelsDto(
                workSchemaVariable.getId(),
                workSchemaVariable.getName(),
                workTypeDtoOfSchema,
                workSchemaVariable.getUserToProviderRatio()
        );
        return new WorkProjectWithSchemaLabelsDto(
                getId(),
                getSchedule().getId(),
                getCompletedStatus(),
                nestedDto,
                workTypeDto
        );
    }

    public WorkSchema getWorkSchema() {
        return this.workSchema;
    }

    public void setWorkSchema(WorkSchema workSchema) {
        this.workSchema = workSchema;
    }

    public WorkType getWorkType() {
        return workType;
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

    public void setWorkType(WorkType workType) {
        this.workType = workType;
    }

    public List<CycleSubspanGroup> getCycleSubspanGroupListView() {
        return cycleSubspanManager.getWorkTaskSetView().stream()
                .map(WorkTask::getCycleSubspanGroup)
                .toList();
    }
}
