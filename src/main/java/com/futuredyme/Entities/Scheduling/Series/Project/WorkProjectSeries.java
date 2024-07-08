package com.futuredyme.Entities.Scheduling.Series.Project;


import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Roles.Party.PartyRoleRelationship;
import com.futuredyme.Entities.Party.PartyProxy;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;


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
                                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "levelOrdinal")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Entity
@Table(
        name = "work_project_series"
)
@Audited
public class WorkProjectSeries {

    public static final String GRAPH = "workProjectSeries.graph";

    @Id
    UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;
    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_proxy")
    private PartyProxy partyProxy = new PartyProxy();
    @OneToMany(cascade = {CascadeType.ALL}, mappedBy = "workProjectSeries", fetch = FetchType.LAZY)
    private Set<WorkTaskSeries> workTaskSeries = new HashSet<>();
    @OneToMany(mappedBy = "workProjectSeries", fetch = FetchType.LAZY, cascade = {CascadeType.ALL})
    private List<WorkProjectSeriesEnrollment> workProjectSeriesEnrollments = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    private boolean completedStatus = false;
    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private ProviderRole providerRoleProxy;
    @OneToMany(mappedBy = "workProjectSeries", cascade = {CascadeType.REMOVE}, orphanRemoval = true)
    private Set<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks = new HashSet<>();
    @OneToMany(mappedBy = "workProjectSeries", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkProjectSeriesMetric> workProjectSeriesMetric = new HashSet<>();

    @Transient
    private List<CycleSubspan> cycleSubspanCache = null;

    @OneToOne(orphanRemoval = true)
    @JoinColumn(name = "work_project_series_assignment_id", unique = true)
    private WorkProjectSeriesAssignment workProjectSeriesAssignment;

    public WorkProjectSeries(WorkProjectSeriesSchema workProjectSeriesSchema, Schedule schedule) {
        if (workProjectSeriesSchema == null) {
            throw new IllegalArgumentException("Schema must be provided.");
        }
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.schedule = schedule;
        this.id = UUID.randomUUID();
        this.partyProxy.setDateOfBirth(LocalDate.now());
        this.partyProxy.setName("Proxy " + workProjectSeriesSchema.getWorkTaskType().getName());
        providerRoleProxy = new ProviderRole(workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain(), partyProxy);
        providerRoleProxy.setName("Provider " + partyProxy.getName());
    }

    protected WorkProjectSeries() {
        // for Hibernate
    }

    public WorkProjectSeriesAssignment getWorkProjectSeriesAssignment() {
        return workProjectSeriesAssignment;
    }

    public void setWorkProjectSeriesAssignment(WorkProjectSeriesAssignment workProjectSeriesAssignment) {
        validateAssignment(workProjectSeriesAssignment);
        this.workProjectSeriesAssignment = workProjectSeriesAssignment;
    }

    private void validateAssignment(WorkProjectSeriesAssignment workProjectSeriesAssignment) {
        WorkProjectSeriesSchema workProjectSeriesSchemaSourceNode = workProjectSeriesAssignment.getSourceNode().getWorkProjectSeriesSchema();
        if (!workProjectSeriesSchemaSourceNode.equals(getWorkProjectSeriesSchema())) throw new IllegalArgumentException("Source Node Schema of assignment must match schema for this WorkProjectSeries");
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }


    protected Set<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public Set<WorkTaskSeries> getWorkTaskSeriesSetView() {
        return Collections.unmodifiableSet(workTaskSeries);
    }

    public PartyProxy getPartyProxy() {
        return partyProxy;
    }

    protected void setPartyProxy(PartyProxy partyProxy) {
        this.partyProxy = partyProxy;
    }

    protected void setServiceProductCycleSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public ProviderRole getProviderPartyRoleProxy() {
        return providerRoleProxy;
    }

    public List<WorkProjectSeriesEnrollment> getWorkProjectSeriesEnrollments() {
        return workProjectSeriesEnrollments;
    }

    public Stream<CycleSubspan> stream() {
        return workTaskSeries.stream().sorted().map(WorkTaskSeries::getCycleSubspanGroup).flatMap(CycleSubspanGroup::streamPeriods);
    }

    public boolean addTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        Set<CycleSubspan> allPeriodsCurrent = new HashSet<>(getCycleSubspansCache());
        for (CycleSubspanJoin cycleSubspanJoin : cycleSubSpanGroup.getCycleSubspanJoins()) {
            if (allPeriodsCurrent.contains(cycleSubspanJoin.getCycleSubspan())) return false;
        }
        this.workTaskSeries.add(new WorkTaskSeries(cycleSubSpanGroup, providerRoleProxy, this));
        cycleSubspanCache = null;
        return true;
    }

    public List<CycleSubspan> getCycleSubspansCache() {
        if (this.cycleSubspanCache == null) {
            this.cycleSubspanCache = workTaskSeries.stream()
                    .map(WorkTaskSeries::getCycleSubspans)
                    .flatMap(Collection::stream)
                    .toList();
        }
        return cycleSubspanCache;
    }

    public boolean removeWorkTaskSeries(CycleSubspanGroup cycleSubSpanGroup) {
        boolean removed = this.workTaskSeries.removeIf(workTaskSeries -> workTaskSeries.getCycleSubspanGroup().equals(cycleSubSpanGroup));
        if (removed) {
            cycleSubspanCache = null;
        }
        return removed;
    }

    public int getSize() {
        return getCycleSubspansCache().size();
    }

    public boolean getCompletedStatus() {
        return this.completedStatus;
    }

    public void setCompletedStatus(boolean buildStatus) {
        this.completedStatus = buildStatus;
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

    public void addServiceUser(UserRole userRole) {
        workTaskSeries.stream()
                .map(WorkTaskSeries::getProviderRole)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(workProjectSeriesSchema.getWorkTaskType(), providerPartyRole, userRole));
        this.workProjectSeriesEnrollments.add(new WorkProjectSeriesEnrollment(userRole, this, LocalDate.now()));
    }

    public Set<WorkProjectSeriesNodeLink> getWorkProjectSeriesNodeLinks() {
        return workProjectSeriesNodeLinks;
    }

    public Set<WorkProjectSeriesMetric> getWorkProjectSeriesMetric() {
        return workProjectSeriesMetric;
    }

    public WorkTaskType getWorkTaskType() {
        return getWorkProjectSeriesSchema().getWorkTaskType();
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return this.workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }
}
