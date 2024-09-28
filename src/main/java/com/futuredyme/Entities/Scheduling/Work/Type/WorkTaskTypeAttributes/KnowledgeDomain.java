package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.HasColor;
import com.futuredyme.Entities.Interfaces.HasColorAttribute;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.*;


@Entity
@Table(name = "knowledge_domain")
@NamedEntityGraph(
        name = "KnowledgeDomain",
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "color")
        }
)
@Audited
public class KnowledgeDomain implements LongIdentifiable, SelfSerializing<KnowledgeDomain, KnowledgeDomainDto, Long>, ClosureNode<KnowledgeDomain, KnowledgeDomainClosure>, HasColorAttribute {

    @Transient
    private final ClosureManager<KnowledgeDomain, KnowledgeDomainClosure> closureManager = new ClosureManager<>(this, KnowledgeDomainClosure::new);
    @Basic(fetch = FetchType.EAGER)
    String name;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;

    @Column(name = "short_code", length = 3, unique = true)
    private String shortCode;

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

    public Color getColor() {
        return color;
    }

    @Override
    public KnowledgeDomain setColor(HasColor hasColor) {
        if (color != null) {
            color.setAll(hasColor);
        } else {
            setColor(new Color(hasColor));
        }
        return this;
    }

    public void setColor(Color color) {
        this.color = color;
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
        return Objects.hash(name
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeDomain that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Basic
    public @NotNull String getName() {
        return name;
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


    public Collection<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }

    @Override
    public KnowledgeDomainDto convertToDto() {
        return KnowledgeDomainDto.extract(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }
}
