package com.futuredyme.Generic.Data.ServiceScheduling;


import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.Generic.Data.Calendar.Schedule;
import com.futuredyme.Generic.Data.Party.PartyProxy;
import com.futuredyme.Generic.MetaData.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Generic.Data.Roles.ProviderRole;
import com.futuredyme.Generic.Data.Roles.ServiceCompetency;
import com.futuredyme.Generic.Data.Roles.UserRole;
import com.futuredyme.Generic.Data.Models.CycleSubspan;
import com.futuredyme.Generic.Data.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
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
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "levelOrdinal")
                        }
                ),
                @NamedSubgraph(
                        name = "categoryBandwidthRecord.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "value")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Entity
@Table(
        name = "work_project_series"
)
public class WorkProjectSeries {

    public static final String GRAPH = "workProjectSeries.graph";

    @Id
    UUID id;

    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_proxy")
    private PartyProxy partyProxy = new PartyProxy();
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "workProjectSeries", fetch = FetchType.LAZY)
    private Set<WorkTaskSeries> workTaskSeries = new HashSet<>();
    @OneToMany(mappedBy = "workProjectSeries", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<WorkProjectSeriesEnrollment> workProjectSeriesEnrollments = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken;
    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private ProviderRole providerRoleProxy;

    public WorkProjectSeries(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (workProjectSeriesSchema == null) {
            throw new IllegalArgumentException("Schema must be provided.");
        }
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.id = UUID.randomUUID();
        this.partyProxy.setDateOfBirth(LocalDate.now());
        this.partyProxy.setName("Proxy " + workProjectSeriesSchema.getServiceProductType().getName());
        providerRoleProxy = new ProviderRole(workProjectSeriesSchema.getServiceProductType().getKnowledgeDomain(), partyProxy).setName("Provider " + partyProxy.getName());
        ServiceCompetency serviceCompetency = new ServiceCompetency(providerRoleProxy);
        serviceCompetency.setServiceProductType(workProjectSeriesSchema.getServiceProductType());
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
        WorkProjectSeries workProjectSeries = new WorkProjectSeries(this.workProjectSeriesSchema);
        workProjectSeries.workTaskSeries = this.workTaskSeries;
        workProjectSeries.workProjectSeriesEnrollments = this.workProjectSeriesEnrollments;
        workProjectSeries.completedStatus = this.completedStatus;
        return workProjectSeries;
    }

    public WorkProjectSeries deepCopyThisCycle() {
        WorkProjectSeries copiedCycle = new WorkProjectSeries(this.getServiceProductCycleSchema());
        this.workTaskSeries.stream()
                .map(copyServiceProduct(copiedCycle))
                .forEach(copiedCycle.getServiceProducts()::add);
        copiedCycle.setKnowledgeDomainBandwidthToken(this.getKnowledgeDomainBandwidthToken());
        copiedCycle.setCompletedStatus(this.completedStatus);
        return copiedCycle;
    }

    @NotNull
    private static Function<WorkTaskSeries, WorkTaskSeries> copyServiceProduct(WorkProjectSeries copiedCycle) {
        return serviceProduct -> {
            WorkTaskSeries copiedWorkTaskSeries = new WorkTaskSeries(serviceProduct.getCycleSubSpanGroup(), copiedCycle.providerRoleProxy, copiedCycle);
            copiedWorkTaskSeries.setSchedule(serviceProduct.getSchedule());
            return copiedWorkTaskSeries;
        };
    }

    public WorkProjectSeriesSchema getServiceProductCycleSchema() {
        return this.workProjectSeriesSchema;
    }

    protected void setServiceProductCycleSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public List<Schedule> getScheduleList() {
        return workTaskSeries.stream().map(WorkTaskSeries::getSchedule).toList();
    }

    public void setScheduleAllProducts(Schedule schedule) {

        if (!workTaskSeries.isEmpty()){
            Set<WorkTaskSeries> updatedWorkTaskSeries = new HashSet<>();
            workTaskSeries.forEach(serviceProduct -> {
                serviceProduct.setSchedule(schedule);
                updatedWorkTaskSeries.add(serviceProduct);
            });
            this.setServiceProducts(updatedWorkTaskSeries);
        }
    }

    public KnowledgeDomainBandwidthToken getKnowledgeDomainBandwidthToken() {
        return this.knowledgeDomainBandwidthToken;
    }

    public void setKnowledgeDomainBandwidthToken(KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken) {
        this.knowledgeDomainBandwidthToken = knowledgeDomainBandwidthToken;
    }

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

    public void addProduct(WorkTaskSeries workTaskSeries) {
        this.workTaskSeries.add(workTaskSeries);
    }

    public Set<CycleSubspan> getAllCycleSubspans() {
        return workTaskSeries.stream().sorted()
                .map(WorkTaskSeries::getCycleSubspans)
                .flatMap(Set::stream)
                .collect(Collectors.toCollection(TreeSet::new));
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
        return workProjectSeriesSchema.getServiceProductType().getKnowledgeDomain();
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
                .map(WorkTaskSeries::getProviderPartyRole)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(workProjectSeriesSchema.getServiceProductType(), providerPartyRole, serviceUser));
        this.workProjectSeriesEnrollments.add(new WorkProjectSeriesEnrollment(serviceUser, this, LocalDate.now()));
    }
}
