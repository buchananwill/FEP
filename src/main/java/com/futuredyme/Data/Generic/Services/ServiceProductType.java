package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation.DeliveryValidationType;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PRODUCT_TYPE,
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
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        type = KnowledgeLevel.class,
                        attributeNodes = {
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
public class ServiceProductType {

    @Basic
    String name;
    @Id
    @GeneratedValue
    private Integer id;
    @ManyToOne(optional = false)
    private ServiceCategory serviceCategory;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private KnowledgeDomain knowledgeDomain;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne
    private DeliveryValidationType deliveryValidationType;

    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsDescendant = new HashSet<>();
    @OneToMany(mappedBy = "serviceProductType")
    private Collection<ServiceProductCycleSchema> serviceProductCycleSchemas = new HashSet<>();
    @OneToMany(mappedBy = "userRoleType")
    private Collection<UserPartyRole> userPartyRoles = new HashSet<>();
    @OneToMany(mappedBy = "providerRoleType")
    private Collection<ProviderPartyRole> providerPartyRoles = new HashSet<>();
    private ServiceProductType(Builder builder) {
        this.serviceCategory = builder.getServiceCategory();
        this.deliveryValidationType = builder.getDeliveryValidationType();
        this.knowledgeLevel = builder.getKnowledgeLevel();
        this.knowledgeDomain = builder.getKnowledgeDomain();
        name = builder.getName() != null ? builder.getName() : builder.generateName(this);

        // Once all the fields are set up, add self to otherside collections.
        this.serviceCategory.getServiceProductTypes().add(this);
        this.knowledgeLevel.getServiceProductTypes().add(this);
        this.knowledgeDomain.getServiceProductTypes().add(this);
        this.deliveryValidationType.getServiceProductTypes().add(this);

    }public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    protected ServiceProductType() {
    }
    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory, knowledgeDomain, knowledgeLevel, deliveryValidationType);
    }

    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory()) && Objects.equals(knowledgeDomain, that.getKnowledgeDomain()) && Objects.equals(knowledgeLevel, that.getKnowledgeLevel()) && Objects.equals(deliveryValidationType, that.getDeliveryValidationType());
    }
@Override
    public String toString() {
        return "ServiceProductType{" + " " + getName() + "}";
    }public DeliveryValidationType getDeliveryValidationType() {
        return deliveryValidationType;
    }

        public String getName() {
        return name;
    }
    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }public void setDeliveryValidationType(DeliveryValidationType deliveryValidationType) {
        this.deliveryValidationType = deliveryValidationType;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsAncestor() {
        return serviceProductTypeClosuresAsAncestor;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsDescendant() {
        return serviceProductTypeClosuresAsDescendant;
    }

    public Integer getId() {
        return id;
    }

public Collection<ServiceProductCycleSchema> getServiceProductCycleSchemas() {
        return serviceProductCycleSchemas;
    }

public void setServiceProductCycleSchemas(Collection<ServiceProductCycleSchema> serviceProductCycleSchemas) {
        this.serviceProductCycleSchemas = serviceProductCycleSchemas;
    }

        public Collection<UserPartyRole> getUserPartyRoles() {
        return userPartyRoles;
    }
    public void setUserPartyRoles(Collection<UserPartyRole> userPartyRoles) {
        this.userPartyRoles = userPartyRoles;
    }public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

        public Collection<ProviderPartyRole> getProviderPartyRoles() {
        return providerPartyRoles;
    }
    public void setProviderPartyRoles(Collection<ProviderPartyRole> providerPartyRoles) {
        this.providerPartyRoles = providerPartyRoles;
    }public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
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
    }    public KnowledgeDomain getKnowledgeDomain() {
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
