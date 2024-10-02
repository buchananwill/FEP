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
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;

@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Organization extends Party implements ClosureNode<Organization, OrganizationRelationship>, SelfSerializing<Organization, OrganizationDto, Long>, EntityWithType<Organization, OrganizationType, OrganizationTypeDto> {

    public static final String PASCAL_CASE = "Organization";
    public static final String CAMEL_CASE = "organization";
    @Transient
    private final ClosureManager<Organization, OrganizationRelationship> closureManager = new ClosureManager<>(this, OrganizationRelationship::new).setShortestPath(false);
    @Basic
    @Column(unique = true)
    private String name;

    @OneToOne(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true)
    private WorkSchemaNodeAssignment workSchemaNodeAssignment;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    @Fetch(FetchMode.SUBSELECT)
    private List<OrganizationRelationship> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    @Fetch(FetchMode.SUBSELECT)
    private List<OrganizationRelationship> closuresAsChild = new ArrayList<>();

    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    private OrganizationType type;

    @OneToMany(mappedBy = "organization", orphanRemoval = true)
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

    public List<WorkProjectSeriesAssignment> getWorkProjectSeriesAssignments() {
        return workProjectSeriesAssignments;
    }

    public WorkSchemaNodeAssignment getWorkSchemaNodeAssignment() {
        return workSchemaNodeAssignment;
    }

    public void setWorkSchemaNodeAssignment(WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
    }

    @Override
    public PartyType getPartyType() {
        return PartyType.ORGANIZATION;
    }

    public List<OrganizationRelationship> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<OrganizationRelationship> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<Organization, OrganizationRelationship> getClosureManager() {
        return closureManager;
    }

    public void setClosuresAsChild(List<OrganizationRelationship> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<OrganizationRelationship> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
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

    public OrganizationType getType() {
        return type;
    }

    public void setType(OrganizationType type) {
        this.type = type;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public OrganizationDto convertToDto() {
        return OrganizationDto.extract(this);
    }

    public List<WorkProjectSeries> getWorkProjectSeriesList(Schedule schedule) {
        return getWorkProjectSeriesAssignments()
                .stream()
                .map(WorkProjectSeriesAssignment::getWorkProjectSeries)
                .filter(workProjectSeries -> workProjectSeries.getSchedule().equals(schedule))
                .toList();
    }

    public List<WorkProjectSeries> getWorkProjectSeriesHierarchyList(Schedule schedule) {
        return getClosuresAsChild().stream()
                .map(Closure::getParent)
                .map(org -> org.getWorkProjectSeriesList(schedule))
                .flatMap(Collection::stream)
                .distinct()
                .toList();
    }
}
