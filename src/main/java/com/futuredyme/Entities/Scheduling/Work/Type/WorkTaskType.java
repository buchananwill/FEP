package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;

/**
 * To allow flexibility in structuring and categorizing WorkTaskTypes, the ID field alone is used for identity.<br>
 * <strong>New WorkTaskTypes must therefore be immediately persisted, before adding to a graph or otherwise processing.</strong>
 * */
@NamedEntityGraph(
        name = WorkTaskType.CAMEL_CASE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "validationType", subgraph = "deliveryValidationType.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        type = KnowledgeLevel.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "levelOrdinal"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "deliveryValidationType.subgraph",
                        type = ValidationType.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@NamedQuery(
        name = "WorkTaskType.findByWorkProjectSeriesSchemaIdList",
        query = "from WorkTaskType wtt " +
                "join WorkProjectSeriesSchema wpss on wpss.workTaskType = wtt " +
                "where wpss.id in :idList"
)
@Entity
@Table(name = "work_task_type")
@Audited
public class WorkTaskType implements
        ClosureNode<WorkTaskType, WorkTaskTypeClosure>,
        SelfSerializing<WorkTaskType, WorkTaskTypeDto, Long>,
        IntersectionEntityRead<KnowledgeDomain, KnowledgeLevel>,
        TypeFor<WorkTask, WorkTaskType, WorkTaskTypeDto>
{

    public static final String CAMEL_CASE = "workTaskType";
    @Transient
    private final ClosureManager<WorkTaskType, WorkTaskTypeClosure> closureManager = new ClosureManager<>(this, WorkTaskTypeClosure::new);

    @Basic
    @Column(name = "name", unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "knowledge_domain_id")
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "validation_type_id")
    private ValidationType validationType;
    @Column(name = "duration_in_cycle_subspans", nullable = false)
    private Integer durationInCycleSubspans = 1;
    @Column(name = "duration_in_minutes")
    private Integer durationInMinutes;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskTypeBandwidthToken> workTaskTypeBandwidthTokens = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AssetRoleTypeWorkTaskTypeSuitability> assetRoleTypeWorkTaskTypeSuitabilities = new LinkedHashSet<>();
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<ProviderRoleTypeWorkTaskTypeSuitability> providerRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskTypeProviderRoleTypeRequirement> workTaskTypeProviderRoleTypeRequirements = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskTypeAssetRoleTypeRequirement> workTaskTypeAssetRoleTypeRequirements = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DeliveryAllocation> deliveryAllocations = new LinkedHashSet<>();
    @OneToMany(mappedBy = "type")
    private Collection<WorkTask> entities = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeries> workTaskSeries = new LinkedHashSet<>();


    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
    }

    public WorkTaskType(String name, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, ValidationType validationType) {
        this.name = name;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.validationType = validationType;
        closureManager.addRecursiveRelationship();
        if (knowledgeDomain != null) knowledgeDomain.getWorkTaskTypes().add(this);
        if (knowledgeLevel != null) knowledgeLevel.getWorkTaskTypes().add(this);
        if (validationType != null) validationType.getWorkTaskTypes().add(this);
    }

    public Set<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(Set<WorkTaskSeries> workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    public Set<DeliveryAllocation> getDeliveryAllocations() {
        return deliveryAllocations;
    }

    public void setDeliveryAllocations(Set<DeliveryAllocation> deliveryAllocations) {
        this.deliveryAllocations = deliveryAllocations;
    }

    public Set<WorkTaskTypeAssetRoleTypeRequirement> getWorkTaskTypeAssetRoleTypeRequirements() {
        return workTaskTypeAssetRoleTypeRequirements;
    }

    public void setWorkTaskTypeAssetRoleTypeRequirements(Set<WorkTaskTypeAssetRoleTypeRequirement> workTaskTypeAssetRoleTypeRequirements) {
        this.workTaskTypeAssetRoleTypeRequirements = workTaskTypeAssetRoleTypeRequirements;
    }

    public Set<WorkTaskTypeProviderRoleTypeRequirement> getWorkTaskTypeProviderRoleTypeRequirements() {
        return workTaskTypeProviderRoleTypeRequirements;
    }

    public void setWorkTaskTypeProviderRoleTypeRequirements(Set<WorkTaskTypeProviderRoleTypeRequirement> workTaskTypeProviderRoleTypeRequirements) {
        this.workTaskTypeProviderRoleTypeRequirements = workTaskTypeProviderRoleTypeRequirements;
    }

    public Set<AssetRoleTypeWorkTaskTypeSuitability> getAssetRoleTypeWorkTaskTypeSuitabilities() {
        return assetRoleTypeWorkTaskTypeSuitabilities;
    }

    public Set<WorkTaskTypeBandwidthToken> getWorkTaskTypeBandwidthTokens() {
        return workTaskTypeBandwidthTokens;
    }

    public Integer getDurationInMinutes() {
        return durationInMinutes;
    }

    public void setDurationInMinutes(Integer durationInMinutes) {
        this.durationInMinutes = durationInMinutes;
    }

    public Integer getDurationInCycleSubspans() {
        return durationInCycleSubspans;
    }

    public void setDurationInCycleSubspans(Integer durationInCycleSubspans) {
        this.durationInCycleSubspans = durationInCycleSubspans;
    }

    public Collection<TaskSequenceSchemaItem> getWorkProjectSchemaItems() {
        return taskSequenceSchemaItems;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskType that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public String toString() {
        return getName();
    }

    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public ServiceCategory getServiceCategory() {
        return knowledgeDomain.getServiceCategory();
    }

    public ValidationType getDeliveryValidationType() {
        return validationType;
    }

    public List<WorkTaskTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<WorkTaskTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<WorkTaskType, WorkTaskTypeClosure> getClosureManager() {
        return closureManager;
    }

    public List<WorkTaskTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public WorkTaskTypeClosure attachToClosure(WorkTaskType parent, int depth) {
        return new WorkTaskTypeClosure(parent, this, depth);
    }

    public void addClosure(WorkTaskTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(WorkTaskType parent) {
        closureManager.attachToParent(parent);
    }

    public List<WorkTaskTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<WorkTaskType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Collection<WorkProjectSeriesSchema> getWorkProjectSeriesSchemas() {
        return workProjectSeriesSchemas;
    }

    public void setServiceProductCycleSchemas(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas) {
        this.workProjectSeriesSchemas = workProjectSeriesSchemas;
    }

    @Override
    public WorkTaskTypeDto convertToDto() {
        return new WorkTaskTypeDto(this);
    }

    public Collection<ProviderRoleTypeWorkTaskTypeSuitability> getProviderRoleTypeWorkTaskTypeSuitabilities() {
        return providerRoleTypeWorkTaskTypeSuitabilities;
    }

    @Override
    public KnowledgeDomain getEntityA() {
        return getKnowledgeDomain();
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    @Override
    public KnowledgeLevel getEntityB() {
        return getKnowledgeLevel();
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public Collection<WorkTask> getEntities() {
        return entities;
    }

}
