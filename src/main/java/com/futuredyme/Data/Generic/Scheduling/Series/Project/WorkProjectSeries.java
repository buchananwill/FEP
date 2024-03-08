package com.futuredyme.Data.Generic.Scheduling.Series.Project;


import com.futuredyme.Data.Domain.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Party.PartyProxy;
import com.futuredyme.Data.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Roles.ServiceCompetency;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@NamedEntityGraph(
        name = WorkProjectSeries.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "knowledgeDomainBandwidthToken", subgraph = "categoryBandwidthRecord.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workTaskType", subgraph = "serviceProductType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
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
                        name = "categoryBandwidthRecord.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "value")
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
    @ManyToOne(cascade = {CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @NotAudited
    private KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken;
    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private ProviderRole providerRoleProxy;
    @OneToMany(mappedBy = "workProjectSeries", cascade = {CascadeType.REMOVE}, orphanRemoval = true)
    private Set<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks = new HashSet<>();
    @OneToMany(mappedBy = "workProjectSeries", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkProjectSeriesMetric> workProjectSeriesMetric = new HashSet<>();

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public WorkProjectSeries(WorkProjectSeriesSchema workProjectSeriesSchema, Schedule schedule) {
        if (workProjectSeriesSchema == null) {
            throw new IllegalArgumentException("Schema must be provided.");
        }
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.schedule = schedule;
        this.id = UUID.randomUUID();
        this.partyProxy.setDateOfBirth(LocalDate.now());
        this.partyProxy.setName("Proxy " + workProjectSeriesSchema.getWorkTaskType().getName());
        providerRoleProxy = new ProviderRole(workProjectSeriesSchema.getWorkTaskType().getKnowledgeDomain(), partyProxy).setName("Provider " + partyProxy.getName());
        ServiceCompetency serviceCompetency = new ServiceCompetency(providerRoleProxy);
        serviceCompetency.setWorkTaskType(workProjectSeriesSchema.getWorkTaskType());
        providerRoleProxy.getServiceCompetencies().add(serviceCompetency);
    }

    protected WorkProjectSeries() {
        // for Hibernate
    }

    /**
     * Returns a new TreeSet containing the current service products. Cannot be used to modify the ServiceProductSeries.
     * */
    public Set<WorkTaskSeries> getServiceProducts() {
        return new TreeSet<>(workTaskSeries);
    }

    private void setServiceProducts(Set<WorkTaskSeries> workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    public PartyProxy getPartyProxy() {
        return partyProxy;
    }

    protected void setPartyProxy(PartyProxy partyProxy) {
        this.partyProxy = partyProxy;
    }

    public ProviderRole getProviderPartyRoleProxy() {
        return providerRoleProxy;
    }

    protected void setProviderPartyRoleProxy(ProviderRole providerRoleProxy) {
        this.providerRoleProxy = providerRoleProxy;
    }

    /**
     * Currently copies all the data - should it leave behind the relationships?
     * */
    public WorkProjectSeries shallowCopyThisCycle() {
        WorkProjectSeries workProjectSeries = new WorkProjectSeries(this.getServiceProductCycleSchema(), schedule);
        workProjectSeries.workTaskSeries = this.workTaskSeries;
        workProjectSeries.workProjectSeriesEnrollments = this.workProjectSeriesEnrollments;
        workProjectSeries.completedStatus = this.completedStatus;
        return workProjectSeries;
    }

    public WorkProjectSeriesSchema getServiceProductCycleSchema() {
        return this.workProjectSeriesSchema;
    }

    protected void setServiceProductCycleSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public WorkProjectSeries deepCopyThisCycle() {
        WorkProjectSeries workProjectSeriesCopy = new WorkProjectSeries(this.getServiceProductCycleSchema(), schedule);
        this.workTaskSeries.stream()
                .map(copyWorkTaskSeries(workProjectSeriesCopy))
                .forEach(workProjectSeriesCopy.getServiceProducts()::add);
        workProjectSeriesCopy.setKnowledgeDomainBandwidthToken(this.getKnowledgeDomainBandwidthToken());
        workProjectSeriesCopy.setCompletedStatus(this.completedStatus);
        return workProjectSeriesCopy;
    }

    @NotNull
    private static Function<WorkTaskSeries, WorkTaskSeries> copyWorkTaskSeries(WorkProjectSeries workProjectSeriesCopy) {
        return workTaskSeries -> new WorkTaskSeries(workTaskSeries.getCycleSubSpanGroup(), workProjectSeriesCopy.getProviderPartyRoleProxy(), workProjectSeriesCopy);
    }

    public KnowledgeDomainBandwidthToken getKnowledgeDomainBandwidthToken() {
        return this.knowledgeDomainBandwidthToken;
    }

    public void setKnowledgeDomainBandwidthToken(KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken) {
        this.knowledgeDomainBandwidthToken = knowledgeDomainBandwidthToken;
    }

//    public void setScheduleAllWorkTaskSeries(Schedule schedule) {
//
//        if (!workTaskSeries.isEmpty()){
//            Set<WorkTaskSeries> updatedWorkTaskSeriesList = new HashSet<>();
//            workTaskSeries.forEach(workTaskSeries -> {
////                workTaskSeries.setSchedule(schedule);
//                updatedWorkTaskSeriesList.add(workTaskSeries);
//            });
//            this.setServiceProducts(updatedWorkTaskSeriesList);
//        }
//    }

    public List<WorkProjectSeriesEnrollment> getServiceProductCycleEnrollments() {
        return workProjectSeriesEnrollments;
    }

    protected void setServiceProductCycleEnrollments(List<WorkProjectSeriesEnrollment> workProjectSeriesEnrollments) {
        this.workProjectSeriesEnrollments = workProjectSeriesEnrollments;
    }

    public void setCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Stream<CycleSubspan> stream() {
        return workTaskSeries.stream().sorted().map(WorkTaskSeries::getCycleSubspanGroup).flatMap(CycleSubspanGroup::streamPeriods);
    }

    public boolean addProduct(CycleSubspanGroup cycleSubSpanGroup) {
        Set<CycleSubspan> allPeriodsCurrent = getAllCycleSubspans();
        if (cycleSubSpanGroup.streamPeriods().anyMatch(allPeriodsCurrent::contains)) return false;
        this.workTaskSeries.add(new WorkTaskSeries(cycleSubSpanGroup, providerRoleProxy, this));
        return true;
    }

    public Set<CycleSubspan> getAllCycleSubspans() {
        return workTaskSeries.stream().sorted()
                .map(WorkTaskSeries::getCycleSubspans)
                .flatMap(Set::stream)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public void addProduct(WorkTaskSeries workTaskSeries) {
        this.workTaskSeries.add(workTaskSeries);
    }

    public boolean removeProduct(CycleSubspanGroup cycleSubSpanGroup) {
        return this.workTaskSeries.removeIf(product -> product.getCycleSubspanGroup().equals(cycleSubSpanGroup));
    }

    public int getSize() {
        return getAllCycleSubspans().size();
    }

    public boolean getCompletedStatus() {
        return this.completedStatus;
    }

    public void setCompletedStatus(boolean buildStatus) {
        this.completedStatus = buildStatus;
    }

    public KnowledgeDomain getSubject() {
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

    public boolean hasEnrolledUser(UserRole person) {
        return workProjectSeriesEnrollments.stream().anyMatch(serviceProductSeriesEnrollment -> serviceProductSeriesEnrollment.getUserPartyRole().equals(person));
    }

    public void addServiceUser(UserRole serviceUser) {
        workTaskSeries.stream()
                .map(WorkTaskSeries::getProviderRole)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(workProjectSeriesSchema.getWorkTaskType(), providerPartyRole, serviceUser));
        this.workProjectSeriesEnrollments.add(new WorkProjectSeriesEnrollment(serviceUser, this, LocalDate.now()));
    }

    public Set<WorkProjectSeriesNodeLink> getWorkProjectSeriesNodeLinks() {
        return workProjectSeriesNodeLinks;
    }

    public Set<WorkProjectSeriesMetric> getWorkProjectSeriesMetric() {
        return workProjectSeriesMetric;
    }

}
