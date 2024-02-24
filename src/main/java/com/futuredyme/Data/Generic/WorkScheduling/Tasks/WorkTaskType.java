package com.futuredyme.Data.Generic.WorkScheduling.Tasks;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure;
import com.futuredyme.Data.Generic.WorkScheduling.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Data.Generic.MetaData.CircularHierarchyException;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.ValidationType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;
import java.util.stream.Collectors;


@NamedEntityGraph(
        name = WorkTaskType.WORK_TASK_TYPE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory",subgraph = "serviceCategory.subgraph"),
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
public class WorkTaskType {

    public static final String WORK_TASK_TYPE = "workTaskType";
    @Basic
    String name;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(optional = false, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @NotAudited
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @NotAudited
    @JoinColumn(name = "knowledge_domain_id")
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @NotAudited
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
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
    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsDescendant = new HashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    public Integer getDurationInMinutes() {
        return durationInMinutes;
    }

    public void setDurationInMinutes(Integer durationInMinutes) {
        this.durationInMinutes = durationInMinutes;
    }

    private WorkTaskType(Builder builder) {
        this.serviceCategory = builder.getServiceCategory();
        this.validationType = builder.getDeliveryValidationType();
        this.knowledgeLevel = builder.getKnowledgeLevel();
        this.knowledgeDomain = builder.getKnowledgeDomain();
        name = builder.getName() != null ? builder.getName() : builder.generateName(this);

        // Once all the fields are set up, add self to other side collections.
        this.serviceCategory.getServiceProductTypes().add(this);
        this.knowledgeLevel.getServiceProductTypes().add(this);
        this.knowledgeDomain.getServiceProductTypes().add(this);
        this.validationType.getServiceProductTypes().add(this);

    }

 /**
  * For <strong>Hibernate</strong>.
  * */
    protected WorkTaskType() {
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
    }    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(validationType, that.getDeliveryValidationType());
    }public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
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

public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsAncestor() {
        return serviceProductTypeClosuresAsAncestor;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsDescendant() {
        return serviceProductTypeClosuresAsDescendant;
    }

        public Long getId() {
        return id;
    }


protected void setId(Long id) {
        this.id = id;
    }    public Collection<WorkProjectSeriesSchema> getServiceProductCycleSchemas() {
        return workProjectSeriesSchemas;
    }public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

public void setServiceProductCycleSchemas(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas) {
        this.workProjectSeriesSchemas = workProjectSeriesSchemas;
    }

    public Collection<WorkTaskOutput> getWorkTaskOutputs() {
        return workTaskOutputs;
    }        public ValidationType getDeliveryValidationType() {
        return validationType;
    }

    public void setWorkTaskOutputs(Collection<WorkTaskOutput> workTaskOutputs) {
        this.workTaskOutputs = workTaskOutputs;
    }    public void setDeliveryValidationType(ValidationType validationType) {
        this.validationType = validationType;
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

            return knowledgeLevel != null ? knowledgeLevel : parentType.getKnowledgeLevel();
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
            return knowledgeDomain != null ? knowledgeDomain : parentType.getKnowledgeDomain();
        }

        public Builder setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
            this.knowledgeDomain = knowledgeDomain;
            return this;
        }

        private ValidationType getDeliveryValidationType() {
            return validationType != null ? validationType : parentType.getDeliveryValidationType();
        }

        public Builder setDeliveryValidationType(ValidationType validationType) {
            this.validationType = validationType;
            return this;
        }

        private ServiceCategory getServiceCategory() {
            return serviceCategory != null ? serviceCategory : parentType.getServiceCategory();
        }

        public Builder setServiceCategory(ServiceCategory serviceCategory) {
            this.serviceCategory = serviceCategory;
            return this;
        }

        public WorkTaskType build() {
            if (parentType == null && (knowledgeDomain == null || knowledgeLevel == null || validationType == null || serviceCategory == null))
                throw new IllegalArgumentException("No Service Product Category or Parent Type Supplied" + this);

            WorkTaskType workTaskType = new WorkTaskType(this);


            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(workTaskType, workTaskType, 0);
            workTaskType.serviceProductTypeClosuresAsAncestor.add(serviceProductTypeClosure);
            workTaskType.serviceProductTypeClosuresAsDescendant.add(serviceProductTypeClosure);

            if (parentType != null) {
                workTaskType.setParentType(parentType);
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
    }    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public WorkTaskType getParentType() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(productTypeClosure -> productTypeClosure.getDescendant().equals(this) && productTypeClosure.getDepth() == 1).map(ServiceProductTypeClosure::getAncestor).findFirst().orElse(this);
    }

    private void cascadeParentClosures(WorkTaskType parentType) {
        // Closure relationship mapping
        WorkTaskType nextParent = parentType;
        WorkTaskType previousParent = null;
        int depth = 1;
        while (nextParent != previousParent) {
            previousParent = nextParent;
            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(nextParent, this, depth);

            serviceProductTypeClosuresAsDescendant.add(serviceProductTypeClosure);
            nextParent.serviceProductTypeClosuresAsAncestor.add(serviceProductTypeClosure);
            nextParent = nextParent.getParentType();
            depth++;
        }

    }

    public void setParentType(WorkTaskType parentType) {
        Set<WorkTaskType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType);
    }

    public Set<WorkTaskType> getAllParentTypes() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(serviceProductTypeClosure -> serviceProductTypeClosure.getDepth() > 0).map(ServiceProductTypeClosure::getAncestor).collect(Collectors.toSet());
    }











}
