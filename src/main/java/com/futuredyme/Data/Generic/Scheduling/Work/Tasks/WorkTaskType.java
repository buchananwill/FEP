package com.futuredyme.Data.Generic.Scheduling.Work.Tasks;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Roles.Asset.WorkTaskAssetRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.ValidationType;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.ServiceLayers.Dto.Generic.WorkTaskTypeDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;


@NamedEntityGraph(
        name = WorkTaskType.WORK_TASK_TYPE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph"),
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
                        name = "serviceCategory.subgraph",
                        type = ServiceCategory.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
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
public class WorkTaskType implements ClosureNode<WorkTaskType, WorkTaskTypeClosure>, SelfSerializing<WorkTaskType, WorkTaskTypeDto> {
    public static final String WORK_TASK_TYPE = "workTaskType";
    @Transient
    private final ClosureManager<WorkTaskType, WorkTaskTypeClosure> closureManager = new ClosureManager<>(this);

    @Basic
    @Column(name = "name", unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;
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
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    @NotAudited
    private Set<WorkTaskInput> workTaskInputs = new LinkedHashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    @NotAudited
    private Collection<WorkTaskOutput> workTaskOutputs;
    @OneToMany(mappedBy = "parent", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskTypeBandwidthToken> workTaskTypeBandwidthTokens = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskAssetRole> workTaskAssetRoles = new LinkedHashSet<>();

    public Set<WorkTaskAssetRole> getWorkTaskAssetRoles() {
        return workTaskAssetRoles;
    }

    public void setWorkTaskAssetRoles(Set<WorkTaskAssetRole> workTaskAssetRoles) {
        this.workTaskAssetRoles = workTaskAssetRoles;
    }

    public Set<WorkTaskTypeBandwidthToken> getWorkTaskTypeBandwidthTokens() {
        return workTaskTypeBandwidthTokens;
    }

    public void setWorkTaskTypeBandwidthTokens(Set<WorkTaskTypeBandwidthToken> workTaskTypeBandwidthTokens) {
        this.workTaskTypeBandwidthTokens = workTaskTypeBandwidthTokens;
    }

    private WorkTaskType(Builder builder) {
        this.serviceCategory = builder.getServiceCategory();
        this.validationType = builder.getDeliveryValidationType();
        this.knowledgeLevel = builder.getKnowledgeLevel();
        this.knowledgeDomain = builder.getKnowledgeDomain();
        name = builder.getName() != null ? builder.getName() : builder.generateName(this);

        // Once all the fields are set up, add self to other side collections.
        if (serviceCategory != null) this.serviceCategory.getServiceProductTypes().add(this);
        if (knowledgeLevel != null) this.knowledgeLevel.getServiceProductTypes().add(this);
        if (knowledgeDomain != null) this.knowledgeDomain.getServiceProductTypes().add(this);
        if (validationType != null) this.validationType.getServiceProductTypes().add(this);
        closureManager.addRecursiveRelationship();
    }
    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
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

    public Set<WorkTaskInput> getWorkTaskInputs() {
        return workTaskInputs;
    }

    public void setWorkTaskInputs(Set<WorkTaskInput> workTaskInputs) {
        this.workTaskInputs = workTaskInputs;
    }

    public Collection<TaskSequenceSchemaItem> getWorkProjectSchemaItems() {
        return taskSequenceSchemaItems;
    }

    public void setWorkProjectSchemaItems(Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems) {
        this.taskSequenceSchemaItems = taskSequenceSchemaItems;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory, knowledgeDomain, knowledgeLevel, validationType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(validationType, that.getDeliveryValidationType());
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

    public List<WorkTaskTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<WorkTaskTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<WorkTaskTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public WorkTaskTypeClosure attachToClosure(WorkTaskType parent, int depth) {
        return new WorkTaskTypeClosure(parent, this, depth);
    }

        @Override
    public void addClosure(WorkTaskTypeClosure closure) {
        closureManager.addClosure(closure);
    }
    @Override
    public void attachToParent(WorkTaskType parent) {
        closureManager.attachParent(parent);
    }public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    @Override
    public List<WorkTaskTypeClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<WorkTaskType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public Collection<WorkProjectSeriesSchema> getWorkProjectSeriesSchemas() {
        return workProjectSeriesSchemas;
    }

    public void setServiceProductCycleSchemas(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas) {
        this.workProjectSeriesSchemas = workProjectSeriesSchemas;
    }

    public Collection<WorkTaskOutput> getWorkTaskOutputs() {
        return workTaskOutputs;
    }

    public void setWorkTaskOutputs(Collection<WorkTaskOutput> workTaskOutputs) {
        this.workTaskOutputs = workTaskOutputs;
    }

    @Override
    public WorkTaskTypeDto convertToDto() {
        return new WorkTaskTypeDto(this);
    }

    public static class Builder {
        private KnowledgeLevel knowledgeLevel;
        private WorkTaskType parentType = null;
        private String name = null;
        private KnowledgeDomain knowledgeDomain = null;

        private ValidationType validationType = null;
        private ServiceCategory serviceCategory = null;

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
            return serviceCategory != null ?
                    serviceCategory
                    : parentType.getServiceCategory();
        }

        public Builder setServiceCategory(ServiceCategory serviceCategory) {
            this.serviceCategory = serviceCategory;
            return this;
        }

        public WorkTaskType build() {
//            if (parentType == null && (knowledgeDomain == null || knowledgeLevel == null || validationType == null || serviceCategory == null))
//                throw new IllegalArgumentException("No Service Product Category or Parent Type Supplied" + this);

            WorkTaskType workTaskType = new WorkTaskType(this);

            if (parentType != null) {
//                workTaskType.setParentType(parentType);
                workTaskType.attachToParent(parentType);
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

        public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }





    public ValidationType getDeliveryValidationType() {
        return validationType;
    }

    public void setDeliveryValidationType(ValidationType validationType) {
        this.validationType = validationType;
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }


}
