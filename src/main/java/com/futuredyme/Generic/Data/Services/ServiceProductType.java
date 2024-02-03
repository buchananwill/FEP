package com.futuredyme.Generic.Data.Services;

import com.futuredyme.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@NamedEntityGraph(
        name = ServiceProductType.SERVICE_PRODUCT_TYPE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory",subgraph = "serviceCategory.subgraph"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "deliveryValidationType", subgraph = "deliveryValidationType.subgraph")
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
                        type = DeliveryValidationType.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Entity
@Table(name = "service_product_type")
public class ServiceProductType {

    public static final String SERVICE_PRODUCT_TYPE = "serviceProductType";
    @Basic
    String name;

    protected void setId(Integer id) {
        this.id = id;
    }

    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne(optional = false)
    private ServiceCategory serviceCategory;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private KnowledgeDomain knowledgeDomain;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private DeliveryValidationType deliveryValidationType;

    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsDescendant = new HashSet<>();
    @OneToMany(mappedBy = "serviceProductType")
    private Collection<ServiceProductSeriesSchema> serviceProductSeriesSchemas = new HashSet<>();

    private ServiceProductType(Builder builder) {
        this.serviceCategory = builder.getServiceCategory();
        this.deliveryValidationType = builder.getDeliveryValidationType();
        this.knowledgeLevel = builder.getKnowledgeLevel();
        this.knowledgeDomain = builder.getKnowledgeDomain();
        name = builder.getName() != null ? builder.getName() : builder.generateName(this);

        // Once all the fields are set up, add self to other side collections.
        this.serviceCategory.getServiceProductTypes().add(this);
        this.knowledgeLevel.getServiceProductTypes().add(this);
        this.knowledgeDomain.getServiceProductTypes().add(this);
        this.deliveryValidationType.getServiceProductTypes().add(this);

    }
 /**
  * For <strong>Hibernate</strong>.
  * */
    protected ServiceProductType() {
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory, knowledgeDomain, knowledgeLevel, deliveryValidationType);
    }public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(deliveryValidationType, that.getDeliveryValidationType());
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
    }    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsDescendant() {
        return serviceProductTypeClosuresAsDescendant;
    }

    public Integer getId() {
        return id;
    }

    public Collection<ServiceProductSeriesSchema> getServiceProductCycleSchemas() {
        return serviceProductSeriesSchemas;
    }

    public void setServiceProductCycleSchemas(Collection<ServiceProductSeriesSchema> serviceProductSeriesSchemas) {
        this.serviceProductSeriesSchemas = serviceProductSeriesSchemas;
    }

    public static class Builder {
        private KnowledgeLevel knowledgeLevel;
        private ServiceProductType parentType = null;
        private String name = null;
        private KnowledgeDomain knowledgeDomain = null;

        private DeliveryValidationType deliveryValidationType = null;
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

        public Builder setParentType(ServiceProductType parentType) {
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

        private DeliveryValidationType getDeliveryValidationType() {
            return deliveryValidationType != null ? deliveryValidationType : parentType.getDeliveryValidationType();
        }

        public Builder setDeliveryValidationType(DeliveryValidationType deliveryValidationType) {
            this.deliveryValidationType = deliveryValidationType;
            return this;
        }

        private ServiceCategory getServiceCategory() {
            return serviceCategory != null ? serviceCategory : parentType.getServiceCategory();
        }

        public Builder setServiceCategory(ServiceCategory serviceCategory) {
            this.serviceCategory = serviceCategory;
            return this;
        }

        public ServiceProductType build() {
            if (parentType == null && (knowledgeDomain == null || knowledgeLevel == null || deliveryValidationType == null || serviceCategory == null))
                throw new IllegalArgumentException("No Service Product Category or Parent Type Supplied" + this);

            ServiceProductType serviceProductType = new ServiceProductType(this);


            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(serviceProductType, serviceProductType, 0);
            serviceProductType.serviceProductTypeClosuresAsAncestor.add(serviceProductTypeClosure);
            serviceProductType.serviceProductTypeClosuresAsDescendant.add(serviceProductTypeClosure);

            if (parentType != null) {
                serviceProductType.setParentType(parentType);
            }


            return serviceProductType;
        }

        public String getName() {
            return name;
        }

        public ServiceProductType.Builder setName(String name) {
            this.name = name;
            return this;
        }

        public String generateName(ServiceProductType serviceProductType) {
            return serviceProductType.getKnowledgeLevel().getName() + " " + serviceProductType.getKnowledgeDomain().getName();
        }
    }    public DeliveryValidationType getDeliveryValidationType() {
        return deliveryValidationType;
    }

    public void setDeliveryValidationType(DeliveryValidationType deliveryValidationType) {
        this.deliveryValidationType = deliveryValidationType;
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

    public ServiceProductType getParentType() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(productTypeClosure -> productTypeClosure.getDescendant().equals(this) && productTypeClosure.getDepth() == 1).map(ServiceProductTypeClosure::getAncestor).findFirst().orElse(this);
    }

    private void cascadeParentClosures(ServiceProductType parentType) {
        // Closure relationship mapping
        ServiceProductType nextParent = parentType;
        ServiceProductType previousParent = null;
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

    public void setParentType(ServiceProductType parentType) {
        Set<ServiceProductType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType);
    }

    public Set<ServiceProductType> getAllParentTypes() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(serviceProductTypeClosure -> serviceProductTypeClosure.getDepth() > 0).map(ServiceProductTypeClosure::getAncestor).collect(Collectors.toSet());
    }





}
