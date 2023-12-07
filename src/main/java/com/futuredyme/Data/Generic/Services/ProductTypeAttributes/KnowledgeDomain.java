package com.futuredyme.Data.Generic.Services.ProductTypeAttributes;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;


@Entity
@Table(name = "knowledge_domain")
@NamedEntityGraph(
        name = "KnowledgeDomain",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.WithName")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.WithName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
public class KnowledgeDomain implements IntegerIdentifiable {
    @Basic(fetch = FetchType.EAGER)
    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;



    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;

    @OneToMany(mappedBy = "knowledgeDomain", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProviderPartyRole> providerPartyRoles = new LinkedHashSet<>();


    public KnowledgeDomain(String name, ServiceCategory serviceCategory) {
        setName(name);
        this.serviceCategory = serviceCategory;
        serviceCategory.getKnowledgeDomains().add(this);
    }

    protected KnowledgeDomain() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer subjectId) {
        this.id = subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeDomain that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory());
    }
    @Basic
    public @NotNull String getName() {
        return name;
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "KnowledgeDomain{" +
                serviceCategory.getName() +
                ": '" + name + "'" +
                '}';
    }

    @OneToMany(mappedBy = "knowledgeDomain")
    private Collection<ServiceProductType> serviceProductTypes = new HashSet<>();

    public Set<ProviderPartyRole> getProviderPartyRoles() {
        return providerPartyRoles;
    }

    public KnowledgeDomain setProviderPartyRoles(Set<ProviderPartyRole> providerPartyRoles) {
        this.providerPartyRoles = providerPartyRoles;
        return this;
    }

    public Collection<ServiceProductType> getServiceProductTypes() {
        return serviceProductTypes;
    }

    public void setServiceProductTypes(Collection<ServiceProductType> serviceProductTypes) {
        this.serviceProductTypes = serviceProductTypes;
    }
}
