package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.EducationScheduling.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.EducationScheduling.Serial.SerialWorkProjectSeriesFactory;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Entity
@Check(constraints = "((work_project_series_schema_id IS NOT NULL)::int + " +
        "(carousel_group_id IS NOT NULL)::int + " +
        "(work_schema_list_id IS NOT NULL)::int + " +
        "(carousel_id IS NOT NULL)::int) <= 1")
@Audited
public class WorkSchemaNode implements ClosureNode<WorkSchemaNode, WorkSchemaClosure>, WorkSchemaNodeTaskSourceResolver, SelfSerializing<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    @Transient
    private final ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = new ClosureManager<>(this, WorkSchemaClosure::new);

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 50)
    private String name;

    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    @NotAudited
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne
    @JoinColumn(name = "knowledge_domain_id")
    @NotAudited
    private KnowledgeDomain knowledgeDomain;

    @ManyToOne
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema = null;

    @OneToOne(cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JoinColumn(name = "carousel_id")
    private Carousel carousel = null;

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "carousel_group_id")
    private CarouselGroup carouselGroup = null;

    @ManyToOne
    @JoinColumn(name = "work_schema_list_id")
    private WorkSchemaList workSchemaList = null;

    @OneToMany(mappedBy = "parent")
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child")
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workSchemaNode")
    private List<WorkSchemaNodeAssignment> workSchemaNodeAssignment = new ArrayList<>();

    /**
     * With no set behaviour
     */
    public WorkSchemaNode() {
    }

     /**
     * Leaf Node
     */
    public WorkSchemaNode(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        closureManager.addRecursiveRelationship();
    }

    /**
     * CarouselGroup Node
     */
    public WorkSchemaNode(CarouselGroup carouselGroup) {
        this.carouselGroup = carouselGroup;
        closureManager.addRecursiveRelationship();
    }

    /**
     * WorkSchemaList Node
     */
    public WorkSchemaNode(WorkSchemaList workSchemaList) {
        this.workSchemaList = workSchemaList;
        closureManager.addRecursiveRelationship();
    }

    /**
     * Carousel Node
     */
    public WorkSchemaNode(Carousel carousel) {
        this.carousel = carousel;
        closureManager.addRecursiveRelationship();
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public void setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
    }


    /*
     * Use one of these constructors:
     *
     */

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public WorkSchemaList getWorkSchemaList() {
        return workSchemaList;
    }

    public void setWorkSchemaList(WorkSchemaList workSchemaList) {
        validateSingleNodeResolutionPath();
        this.workSchemaList = workSchemaList;
    }

    private void validateSingleNodeResolutionPath() {
        if (!isAvailableToConnect())
            throw new IllegalArgumentException("WorkSchemaNode is already connected to a resolution path.");
    }

    public boolean isAvailableToConnect() {
        return carousel == null && workSchemaList == null && workProjectSeriesSchema == null && carouselGroup == null;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        validateSingleNodeResolutionPath();
        this.carouselGroup = carouselGroup;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        validateSingleNodeResolutionPath();
        if (getClosuresAsParent().size() > 1)
            throw new IllegalArgumentException("WorkProjectSeriesSchema must be assigned to a leaf WorkSchemaNode.");
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public List<WorkSchemaClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<WorkSchemaClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<WorkSchemaNode, WorkSchemaClosure> getClosureManager() {
        return this.closureManager;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public void setCarousel(Carousel carousel) {
        validateSingleNodeResolutionPath();
        this.carousel = carousel;
    }

    public List<WorkSchemaNodeAssignment> getWorkSchemaNodeAssignments() {
        return workSchemaNodeAssignment;
    }

    public boolean isUniqueRoot() {
        return getClosureManager().isUniqueRoot();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundle) {
        // If there are no children
        if (closureManager.hasNoChildren()) {
            return (getWorkProjectSeriesSchema() != null) ?
                    List.of(resolverFunction.apply(this)) :
                    new ArrayList<>();
        }

        // If bundling is allowed and carouselGroup is not null
        if (allowBundle && carouselGroup != null) {
            return closureManager.getChildren(1).stream()
                    .map(child -> child.resolve(resolverFunction, true))
                    .flatMap(List::stream)
                    .toList();
        }

        // Otherwise, resolve children without bundling
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildrenWithoutBundling(resolverFunction);

        // Handle various cases of carousel, carouselGroup, and workSchemaList
        if (carousel != null) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), carousel));
        }
        if (carouselGroup != null) {
            return List.of(new SerialWorkProjectSeriesFactory(childTaskSourceList, carouselGroup));
        }
        if (workSchemaList != null) {
            return List.of(new SerialWorkProjectSeriesFactory(childTaskSourceList, workSchemaList));
        }

        // Default case if none of the above conditions are met
        return new ArrayList<>();
    }

    private @NotNull List<WorkSchemaNodeTaskSource> resolveChildrenWithoutBundling(Function<WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction) {
        return closureManager.getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, false))
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public WorkSchemaNodeDto convertToDto() {
        UUID workProjectSeriesSchemaId = workProjectSeriesSchema != null ? workProjectSeriesSchema.getId() : null;
        Long knowledgeLevelId = knowledgeLevel != null ? knowledgeLevel.getId() : null;
        Long knowledgeDomainId = knowledgeDomain != null ? knowledgeDomain.getId() : null;
        UUID carouselId = carousel != null ? carousel.getId() : null;
        UUID carouselGroupId = carouselGroup != null ? carouselGroup.getId() : null;
        UUID workSchemaListId = workSchemaList != null ? workSchemaList.getId() : null;
        List<Long> workSchemaNodeAssignmentIds = workSchemaNodeAssignment.stream()
                .map(WorkSchemaNodeAssignment::getId)
                .collect(Collectors.toList());

        return new WorkSchemaNodeDto.Builder()
                .withWorkProjectSeriesSchemaId(workProjectSeriesSchemaId)
                .withId(id)
                .withName(name)
                .withKnowledgeLevelId(knowledgeLevelId)
                .withKnowledgeDomainId(knowledgeDomainId)
                .withCarouselId(carouselId)
                .withCarouselGroupId(carouselGroupId)
                .withWorkSchemaListId(workSchemaListId)
                .withWorkSchemaNodeAssignmentIds(workSchemaNodeAssignmentIds)
                .build();
    }
}