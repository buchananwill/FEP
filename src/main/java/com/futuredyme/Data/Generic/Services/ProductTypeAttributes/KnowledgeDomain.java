package com.futuredyme.Data.Generic.Services.ProductTypeAttributes;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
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
    private Set<ProviderRole> providerRoles = new LinkedHashSet<>();
    @OneToMany(mappedBy = "knowledgeDomain", cascade = CascadeType.ALL, orphanRemoval = true)
    private Collection<WorkTaskType> workTaskTypes = new HashSet<>();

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

    public Set<ProviderRole> getProviderPartyRoles() {
        return providerRoles;
    }

    public KnowledgeDomain setProviderPartyRoles(Set<ProviderRole> providerRoles) {
        this.providerRoles = providerRoles;
        return this;
    }

    public Collection<WorkTaskType> getServiceProductTypes() {
        return workTaskTypes;
    }

    public void setServiceProductTypes(Collection<WorkTaskType> workTaskTypes) {
        this.workTaskTypes = workTaskTypes;
    }
}
