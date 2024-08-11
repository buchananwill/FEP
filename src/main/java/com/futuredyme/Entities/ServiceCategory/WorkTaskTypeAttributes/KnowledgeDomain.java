package com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Entity
@Table(name = "knowledge_domain", uniqueConstraints = {
        @UniqueConstraint(name = "uc_knowledgedomain", columnNames = {"service_category_id", "name"})
})
@NamedEntityGraph(
        name = "KnowledgeDomain",
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.WithName")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.WithName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                )
        }
)
public class KnowledgeDomain implements LongIdentifiable, SelfSerializing<KnowledgeDomain, KnowledgeDomainDto, Long>, ClosureNode<KnowledgeDomain, KnowledgeDomainClosure> {

    @Transient
    private final ClosureManager<KnowledgeDomain, KnowledgeDomainClosure> closureManager = new ClosureManager<>(this, KnowledgeDomainClosure::new);
    @Basic(fetch = FetchType.EAGER)
    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "knowledgeDomain", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<ProviderRole> providerRoles = new LinkedHashSet<>();
    @OneToMany(mappedBy = "knowledgeDomain", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Collection<WorkTaskType> workTaskTypes = new ArrayList<>();
    @OneToMany(mappedBy = "knowledgeDomain", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<KnowledgeDomainClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth asc")
    private List<KnowledgeDomainClosure> closuresAsParent = new ArrayList<>();

    public KnowledgeDomain(String name) {
        setName(name);
        closureManager.addRecursiveRelationship();
    }

    protected KnowledgeDomain() {
    }

    public List<KnowledgeDomainClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public void setClosuresAsParent(List<KnowledgeDomainClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public List<KnowledgeDomainClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<KnowledgeDomain, KnowledgeDomainClosure> getClosureManager() {
        return closureManager;
    }

    public void setClosuresAsChild(List<KnowledgeDomainClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public List<WorkSchemaNode> getWorkSchemaNodes() {
        return workSchemaNodes;
    }

    public void setWorkSchemaNodes(List<WorkSchemaNode> workSchemaNodes) {
        this.workSchemaNodes = workSchemaNodes;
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

    public Collection<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }

    public void setServiceProductTypes(Collection<WorkTaskType> workTaskTypes) {
        this.workTaskTypes = workTaskTypes;
    }

    @Override
    public KnowledgeDomainDto convertToDto() {
        return new KnowledgeDomainDto(
                getId(),
                getName()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }
}
