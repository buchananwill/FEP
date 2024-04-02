package com.futuredyme.Data.Generic.Scheduling.Work.Type;

import com.futuredyme.Data.Generic.Interfaces.IntersectionEntityRead;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Interfaces.TypeFor;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;

/**
 * To allow flexibility in structuring and categorizing WorkTaskTypes, the ID field alone is used for identity.<br>
 * <strong>New WorkTaskTypes must therefore be immediately persisted, before adding to a graph or otherwise processing.</strong>
 * */
@NamedEntityGraph(
        name = WorkTaskType.WORK_TASK_TYPE,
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
@Entity
@Table(name = "work_task_type")
@Audited
public class WorkTaskType implements
        ClosureNode<WorkTaskType, WorkTaskTypeClosure>,
        SelfSerializing<WorkTaskType, WorkTaskTypeDto, Long>,
        IntersectionEntityRead<KnowledgeDomain, KnowledgeLevel>,
        TypeFor<WorkTask, WorkTaskType>
{

    public static final String WORK_TASK_TYPE = "workTaskType";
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

    public Set<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(Set<WorkTaskSeries> workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    private WorkTaskType(Builder builder) {
        this.validationType = builder.getDeliveryValidationType();
        this.knowledgeLevel = builder.getKnowledgeLevel();
        this.knowledgeDomain = builder.getKnowledgeDomain();
        name = builder.getName() != null ? builder.getName() : builder.generateName(this);

        // Once all the fields are set up, add self to other side collections.

        if (knowledgeLevel != null) this.knowledgeLevel.getWorkTaskTypes().add(this);
        if (knowledgeDomain != null) this.knowledgeDomain.getWorkTaskTypes().add(this);
        if (validationType != null) this.validationType.getServiceProductTypes().add(this);
        closureManager.addRecursiveRelationship();
    }

    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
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
    public KnowledgeDomain getFirstType() {
        return getKnowledgeDomain();
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    @Override
    public KnowledgeLevel getSecondType() {
        return getKnowledgeLevel();
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public Collection<WorkTask> getEntities() {
        return entities;
    }

    public static class Builder {
        private KnowledgeLevel knowledgeLevel;
        private WorkTaskType parentType = null;
        private String name = null;
        private KnowledgeDomain knowledgeDomain = null;

        private ValidationType validationType = null;

        public Builder() {
        }

        private KnowledgeLevel getKnowledgeLevel() {

            return knowledgeLevel != null ? knowledgeLevel : parentType != null ? parentType.getKnowledgeLevel() : null;
        }

        public Builder setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
            this.knowledgeLevel = knowledgeLevel;
            return this;
        }

        public Builder setParentType(WorkTaskType parentType) {
            this.parentType = parentType;
            return this;
        }

        private KnowledgeDomain getKnowledgeDomain() {
            return knowledgeDomain != null ? knowledgeDomain : parentType != null ? parentType.getKnowledgeDomain() : null;
        }

        public Builder setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
            this.knowledgeDomain = knowledgeDomain;
            return this;
        }

        private ValidationType getDeliveryValidationType() {
            return validationType != null ? validationType : parentType != null ?  parentType.getDeliveryValidationType() : null;
        }

        public Builder setDeliveryValidationType(ValidationType validationType) {
            this.validationType = validationType;
            return this;
        }

        private ServiceCategory getServiceCategory() {
            return knowledgeDomain.getServiceCategory();
        }

        public Builder setServiceCategory(ServiceCategory serviceCategory) {
            return this;
        }

        public WorkTaskType build() {
//            if (parentType == null && (knowledgeDomain == null || knowledgeLevel == null || validationType == null || serviceCategory == null))
//                throw new IllegalArgumentException("No Service Product Category or Parent Type Supplied" + this);

            WorkTaskType workTaskType = new WorkTaskType(this);

            if (parentType != null) {
//                workTaskType.setParentType(parentType);
//                workTaskType.attachToParent(parentType);
            }


            return workTaskType;
        }

        public String getName() {
            return name;
        }

        public WorkTaskType.Builder setName(String name) {
            this.name = name;
            return this;
        }

        public String generateName(WorkTaskType workTaskType) {
            return workTaskType.getKnowledgeLevel().getName() + " " + workTaskType.getKnowledgeDomain().getName();
        }
    }
}
