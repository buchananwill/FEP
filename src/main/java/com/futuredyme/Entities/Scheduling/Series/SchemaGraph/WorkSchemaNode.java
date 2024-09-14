package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes.*;

@Entity
@Check(constraints = "((work_project_series_schema_id IS NOT NULL)::int + " +
        "(carousel_group_id IS NOT NULL)::int + " +
        "(carousel_id IS NOT NULL)::int) " +
        " <= 1")
@Check(constraints = "(carousel_option_id IS NOT NULL)::int <= " +
        "(work_project_series_schema_id IS NOT NULL)::int ")
@Audited
@Table(name = "work_schema_node")
public class WorkSchemaNode implements ClosureNode<WorkSchemaNode, WorkSchemaClosure>, WorkSchemaNodeTaskSourceResolver, SelfSerializing<WorkSchemaNode, WorkSchemaNodeDto, Long> {

    @Transient
    private final ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = new ClosureManager<>(this, WorkSchemaClosure::new);

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_level_id")
    @NotAudited
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_domain_id")
    @NotAudited
    private KnowledgeDomain knowledgeDomain;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema = null;

    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_id")
    private Carousel carousel = null;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_group_id")
    private CarouselGroup carouselGroup = null;

    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_option_id")
    private CarouselOption carouselOption;

    @Column(name = "allow_bundle", nullable = false)
    private Boolean allowBundle = true;

    @Column(name = "prefer_carousel", nullable = false)
    private Boolean preferCarousel = false;

    @Column(name = "priority", nullable = false)
    private Float priority = 1F;

    @Column(name = "dominance_factor", nullable = false)
    private Float dominanceFactor = 1F;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "workSchemaNode", fetch = FetchType.LAZY)
    private List<WorkSchemaNodeAssignment> workSchemaNodeAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "sourceNode", orphanRemoval = true)
    private List<WorkProjectSeriesAssignment> workProjectSeriesAssignments = new ArrayList<>();

    /**
     * For HIBERNATE
     * */
    protected WorkSchemaNode() {
    }

    /**
     * With no set behaviour
     */
    public WorkSchemaNode(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public WorkSchemaNode(Boolean allowBundle) {
        this.allowBundle = allowBundle;
        closureManager.addRecursiveRelationship();
    }

    /**
     * CarouselOption node
     */
    public WorkSchemaNode(CarouselOption carouselOption) {
        this.carouselOption = carouselOption;
        closureManager.addRecursiveRelationship();
        setAllowBundle(false);
    }

    /**
     * Leaf Node
     */
    public WorkSchemaNode(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        closureManager.addRecursiveRelationship();
        setAllowBundle(false);
    }

    /**
     * CarouselGroup Node
     */
    public WorkSchemaNode(CarouselGroup carouselGroup) {
        this.carouselGroup = carouselGroup;
        closureManager.addRecursiveRelationship();
    }

    /**
     * Carousel Node
     */
    public WorkSchemaNode(Carousel carousel) {
        this.carousel = carousel;
        if (carousel.getCarouselOrdinal() != null) setPriority((float) carousel.getCarouselOrdinal());
        closureManager.addRecursiveRelationship();
    }

    public List<WorkProjectSeriesAssignment> getWorkProjectSeriesAssignments() {
        return workProjectSeriesAssignments;
    }

    public void setWorkProjectSeriesAssignments(List<WorkProjectSeriesAssignment> workProjectSeriesAssignments) {
        this.workProjectSeriesAssignments = workProjectSeriesAssignments;
    }

    public Boolean getPreferCarousel() {
        return preferCarousel;
    }

    public Float getDominanceFactor() {
        return dominanceFactor;
    }

    public void setDominanceFactor(Float dominanceFactor) {
        this.dominanceFactor = dominanceFactor;
    }

    public Float getPriority() {
        return priority;
    }

    public void setPriority(Float priority) {
        this.priority = priority;
    }

    public CarouselOption getCarouselOption() {
        return carouselOption;
    }

    protected void setCarouselOption(CarouselOption carouselOption) {
        this.carouselOption = carouselOption;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public void setKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        this.knowledgeDomain = knowledgeDomain;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        return Objects.hash(workProjectSeriesSchema, carousel, carouselGroup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkSchemaNode that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema()) && Objects.equals(carousel, that.getCarousel()) && Objects.equals(carouselGroup, that.getCarouselGroup());
    }

    public Long getId() {
        return id;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public Carousel getCarousel() {
        return carousel;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        validateProposedResolutionPath(CAROUSEL_GROUP);
        this.carouselGroup = carouselGroup;
    }

    public void setCarousel(Carousel carousel) {
        validateProposedResolutionPath(CAROUSEL);
        this.carousel = carousel;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (workProjectSeriesSchema != null) {
            WorkSchemaNodeTypes proposedType = carouselOption == null ? LEAF : CAROUSEL_OPTION;
            validateProposedResolutionPath(proposedType);
        if (getClosuresAsParent().size() > 1)
            throw new IllegalArgumentException("WorkProjectSeriesSchema must be assigned to an open WorkSchemaNode with no children.");
        } else if (this.getWorkProjectSeriesSchema() != null) {
            getWorkProjectSeriesSchema().getWorkSchemaNodes().remove(this);
        }
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        if (this.workProjectSeriesSchema != null) {
            this.workProjectSeriesSchema.getWorkSchemaNodes().add(this);
        }
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isPreferCarousel() {
        return carousel != null || preferCarousel || getClosureManager().getParents(1).stream().anyMatch(workSchemaNode -> workSchemaNode.getResolutionMode().equals(CAROUSEL_GROUP));
    }

    public void setPreferCarousel(Boolean preferCarousel) {
        this.preferCarousel = preferCarousel;
    }

    private void validateProposedResolutionPath(WorkSchemaNodeTypes proposedType) {
        WorkSchemaNodeTypes currentResolutionType = getResolutionMode();
        if (!Set.of(OPEN, SERIAL).contains(currentResolutionType) && currentResolutionType != proposedType) // TODO Allowing serial nodes to change type, but maybe need to check if have children first? Need a proper permitted transformation map?
            throw new IllegalArgumentException(String.format("WorkSchemaNode is already connected to a resolution path: %s. Cannot accept %s", currentResolutionType.name(), proposedType.name()));
        boolean canAcceptChild = canBecomeChildAs(proposedType);
        if (!canAcceptChild)
            throw new IllegalArgumentException(String.format("Resolution type %s is not permitted by existing parents", proposedType.name()));
    }

    public boolean canBecomeChildAs(WorkSchemaNodeTypes proposedType) {
        Set<WorkSchemaNode> parents = getClosureManager().getParents(1);
        if (parents.isEmpty()) return true;
        return parents.stream().allMatch(parent -> parent.getPermittedChildTypes().contains(proposedType));
    }

    public Set<WorkSchemaNodeTypes> getPermittedChildTypes() {
        WorkSchemaNodeTypes resolutionMode = getResolutionMode();
        return switch (resolutionMode) {
            case CAROUSEL_OPTION ->
                    Set.of(); // CarouselOption cannot have additional children.
            case LEAF -> Set.of();
            case OPEN -> getClosuresAsChild()
                    .stream()
                    .sorted(Comparator.comparing(WorkSchemaClosure::getDepth))
                    .map(WorkSchemaClosure::getParent)
                    .filter(n -> !n.getResolutionMode().equals(OPEN))
                    .findFirst()
                    .map(WorkSchemaNode::getPermittedChildTypes)
                    .orElse(Set.of(OPEN, CAROUSEL_GROUP, CAROUSEL, CAROUSEL_OPTION, LEAF)); // In theory, OPEN should permit the types of its next highest parent, since it doesn't directly change the resolution behaviour.
            case CAROUSEL_GROUP -> Set.of(CAROUSEL); // Must have Carousel children because really CarouselGroup is convenience placement for assigning an entire set of auto-Carousels.
            case CAROUSEL -> Set.of(OPEN, CAROUSEL_GROUP, SERIAL, LEAF, CAROUSEL_OPTION); // Can have anything except another Carousel, but CarouselGroup will be forced into serial mode.
            case SERIAL -> Set.of(OPEN, CAROUSEL, LEAF, SERIAL, CAROUSEL_GROUP); // Can have any general, including another Serial (which is how CarouselGroup resolves when Bundle is not allowed, BUT CarouselGroup will resolve as CarouselGroup until actually attached.).
        };
    }

    @Override
    public WorkSchemaNodeDto convertToDto() {
        Long workProjectSeriesSchemaId = workProjectSeriesSchema != null ? workProjectSeriesSchema.getId() : carouselOption != null ? carouselOption.getWorkProjectSeriesSchema().getId() : null;
        Long knowledgeLevelId = knowledgeLevel != null ? knowledgeLevel.getId() : null;
        Long knowledgeDomainId = knowledgeDomain != null ? knowledgeDomain.getId() : null;
        Long carouselGroupId = carouselGroup != null ? carouselGroup.getId() : null;
        Long carouselId = carousel != null ? carousel.getId() : null;
        Long carouselOptionId = carouselOption != null ? carouselOption.getId() : null;
        List<Long> workSchemaNodeAssignmentIds = workSchemaNodeAssignments.stream()
                .map(WorkSchemaNodeAssignment::getId)
                .collect(Collectors.toList());

        return new WorkSchemaNodeDto.Builder()
                .withWorkProjectSeriesSchemaId(workProjectSeriesSchemaId)
                .withId(id)
                .withName(name)
                .withAllowBundle(allowBundle)
                .withDominanceFactor(dominanceFactor)
                .withPriority(priority)
                .withPreferCarousel(preferCarousel)
                .withResolutionMode(getResolutionMode().name())
                .withKnowledgeLevelId(knowledgeLevelId)
                .withKnowledgeDomainId(knowledgeDomainId)
                .withCarouselId(carouselId)
                .withCarouselGroupId(carouselGroupId)
                .withWorkSchemaNodeAssignmentIds(workSchemaNodeAssignmentIds)
                .withCarouselOptionId(carouselOptionId)
                .build();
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<WorkSchemaNodeAssignment> getWorkSchemaNodeAssignments() {
        return workSchemaNodeAssignments;
    }

    public boolean isUniqueRoot() {
        return getClosureManager().isUniqueRoot();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction) {
        WorkSchemaNodeResolver workSchemaNodeResolver = new WorkSchemaNodeResolver(this);
        return workSchemaNodeResolver.resolve(resolverFunction);
    }

    private List<Object> getSingletonCoercionReferences() {
        ArrayList<Object> objects = new ArrayList<>();
        objects.add(carousel);
        objects.add(carouselOption);
        objects.add(workProjectSeriesSchema);
        return objects;
    }

    public Boolean getAllowBundle() {
        return allowBundle && getSingletonCoercionReferences().stream().allMatch(Objects::isNull);
    }

    public void setAllowBundle(Boolean allowBundle) {
        this.allowBundle = allowBundle;
    }

    public boolean resolveAllowBundleRollup() {
        return getAllowBundle() && closureManager.getParents(1).stream().allMatch(WorkSchemaNode::resolveAllowBundleRollup);
    }

    public WorkSchemaNodeTypes getResolutionMode() {
        return carouselOption != null ? CAROUSEL_OPTION :
                workProjectSeriesSchema != null ? LEAF :
                carousel != null || (!resolveAllowBundleRollup() && isPreferCarousel()) ? CAROUSEL :
                                carouselGroup != null ? (resolveAllowBundleRollup() ? CAROUSEL_GROUP : SERIAL) :
                                        resolveAllowBundleRollup() ? OPEN : SERIAL;
    }

    public String getOrGenerateName() {
        return Optional.ofNullable(getName()).orElseGet(() -> String.format("WorkSchemaNode %d", getId()));
    }

    public WorkSchemaNode getRoot() {
        return getClosureManager().findFurthestAncestor();
    }

    @PreRemove
    public void onDelete() {
        workSchemaNodeAssignments.forEach(workSchemaNodeAssignment -> workSchemaNodeAssignment.setWorkSchemaNode(null));
    }

    public static String generateCarouselName(CarouselGroup carouselGroup, int ordinal) {
        return String.format("Carousel %s.%d", carouselGroup.getName(), ordinal);
    }

}