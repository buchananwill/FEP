package com.futuredyme.Entities.Party.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Party.PartyType;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.*;

@NamedEntityGraph(
        name = Organization.PASCAL_CASE,
        attributeNodes = {
                @NamedAttributeNode("name"),
                @NamedAttributeNode(value = "workSchemaNodeAssignment", subgraph = "workSchemaNodeAssignmentSubgraph"),
                @NamedAttributeNode(value = "type", subgraph = "organizationTypeSubgraph"),
                @NamedAttributeNode(value = "closuresAsParent", subgraph = "Organization.closuresAsParentSubgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workSchemaNodeAssignmentSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode("workSchemaNodeId")
                        }
                ),
                @NamedSubgraph(
                        name = "organizationTypeSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode("name")
                        }
                ),
                @NamedSubgraph(
                        name = "Organization.closuresAsParentSubgraph",
                        attributeNodes = {
                                @NamedAttributeNode("child"),
                                @NamedAttributeNode("parent"),
                                @NamedAttributeNode("depth"),
                                @NamedAttributeNode("weighting")
                        }
                )
        }
)
@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Organization extends Party implements ClosureNode<Organization, OrganizationRelationship>, SelfSerializing<Organization, OrganizationDto, Long>, EntityWithType<Organization, OrganizationType, OrganizationTypeDto> {

    public static final String PASCAL_CASE = "Organization";
    public static final String CAMEL_CASE = "organization";
    @Transient
    private final ClosureManager<Organization, OrganizationRelationship> closureManager = new ClosureManager<>(this, OrganizationRelationship::new).setShortestPath(false);

    @Setter
    @Getter
    @Basic
    @Column(unique = true)
    private String name;

    @Setter
    @Getter
    @OneToOne(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true)
    private WorkSchemaNodeAssignment workSchemaNodeAssignment;

    @Getter
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    @Fetch(FetchMode.SUBSELECT)
    private List<OrganizationRelationship> closuresAsParent = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    @Fetch(FetchMode.SUBSELECT)
    private List<OrganizationRelationship> closuresAsChild = new ArrayList<>();

    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    private OrganizationType type;

    @Getter
    @OneToMany(mappedBy = "organization", orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WorkProjectSeriesAssignment> workProjectSeriesAssignments = new ArrayList<>();

    /**
     * For HIBERNATE only.
     * */
    protected Organization() {
    }


    public Organization(String name, OrganizationType type) {
        this.name = name;
        this.type = type;
        this.closureManager.addRecursiveRelationship();
    }

    /**
     * Use this constructor in a database initialisation scenario.
     * */
    public Organization(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    @Override
    public PartyType getPartyType() {
        return PartyType.ORGANIZATION;
    }

    @Override
    public ClosureManager<Organization, OrganizationRelationship> getClosureManager() {
        return closureManager;
    }

    public List<OrganizationRelationship> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public void addClosure(OrganizationRelationship closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(Organization parent) {
        closureManager.attachToParent(parent);
    }

    public List<OrganizationRelationship> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<Organization> getAllNodes() {
        return closureManager.getAllNodes();
    }

    @Override
    public OrganizationDto convertToDto() {
        return OrganizationDto.extract(this);
    }

    public List<WorkProjectSeries> getWorkProjectSeriesHierarchyList(Schedule schedule) {
        return getClosuresAsChild().stream()
                .map(Closure::getParent)
                .map(org -> org.getWorkProjectSeriesList(schedule))
                .flatMap(Collection::stream)
                .distinct()
                .toList();
    }

    public List<WorkProjectSeries> getWorkProjectSeriesList(Schedule schedule) {
        return getWorkProjectSeriesAssignments()
                .stream()
                .map(WorkProjectSeriesAssignment::getWorkProjectSeries)
                .filter(workProjectSeries -> workProjectSeries.getSchedule().equals(schedule))
                .toList();
    }

}
