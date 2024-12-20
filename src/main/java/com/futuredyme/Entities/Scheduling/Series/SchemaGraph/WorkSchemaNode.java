package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.mapping.WorkSchemaNodeMapper;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.type.SqlTypes;

import java.util.*;
import java.util.function.BiFunction;

import static com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeType.*;

@NamedEntityGraphs(
        value = {
                @NamedEntityGraph(
                        name = WorkSchemaNode.WORK_SCHEMA_NODE_GRAPH,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "knowledgeLevel"),
                                @NamedAttributeNode(value = "knowledgeDomain"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "carouselGroup"),
                                @NamedAttributeNode(value = "carouselOption"),
                                @NamedAttributeNode(value = "dominanceFactor"),
                                @NamedAttributeNode(value = "priority"),
                                @NamedAttributeNode(value = "closuresAsChild"),
                                @NamedAttributeNode(value = "childrenAs")
                        }
                ),
                @NamedEntityGraph(
                        name = WorkSchemaNode.WORK_SCHEMA_NODE_GRAPH_WITH_CHILDREN,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "knowledgeLevel"),
                                @NamedAttributeNode(value = "knowledgeDomain"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "carouselGroup"),
                                @NamedAttributeNode(value = "carouselOption"),
                                @NamedAttributeNode(value = "dominanceFactor"),
                                @NamedAttributeNode(value = "priority"),
                                @NamedAttributeNode(value = "closuresAsParent", subgraph = "closuresAsParent.subgraph"),
                                @NamedAttributeNode(value = "childrenAs")
                        },
                        subgraphs = {
                                @NamedSubgraph(
                                        name = "closuresAsParent.subgraph",
                                        attributeNodes = {
                                                @NamedAttributeNode("depth"),
                                                @NamedAttributeNode(value = "child"),
                                                @NamedAttributeNode(value = "weighting")
                                        }
                                )
                        }
                )
        }
)
@Entity
@Check(constraints = "((work_project_series_schema_id IS NOT NULL)::int + " +
        "(carousel_group_id IS NOT NULL)::int + " +
        "(carousel_id IS NOT NULL)::int) " +
        " <= 1")
@Check(constraints = "(carousel_option_id IS NOT NULL)::int <= " +
        "(work_project_series_schema_id IS NOT NULL)::int ")
@Audited
@Table(name = "work_schema_node")
public class WorkSchemaNode implements ClosureNode<WorkSchemaNode, WorkSchemaClosure>, WorkSchemaNodeTaskSourceResolver, SelfSerializing<WorkSchemaNode, WorkSchemaNodeDto, Long>, Nameable {

    public static final String WORK_SCHEMA_NODE_GRAPH = "workSchemaNode.graphWithParents";
    public static final String WORK_SCHEMA_NODE_GRAPH_WITH_CHILDREN = "workSchemaNode.graphWithChildren";
    @Transient
    private final ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = new ClosureManager<>(this, WorkSchemaClosure::new);

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Setter
    @Getter
    @Column(name = "name", unique = true, length = 63, nullable = false)
    private String name = "work_schema_node_" + UUID.randomUUID().hashCode();

    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_level_id")
    @NotAudited
    private KnowledgeLevel knowledgeLevel;

    @Setter
    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_domain_id")
    @NotAudited
    private KnowledgeDomain knowledgeDomain;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema = null;

    @Getter
    @OneToOne(mappedBy = "workSchemaNode")
    private Carousel carousel = null;

    @Getter
    @OneToOne(mappedBy = "workSchemaNode")
    private CarouselGroup carouselGroup = null;

    @Getter
    @OneToOne(mappedBy = "workSchemaNode")
    private CarouselOption carouselOption = null;

    @Setter
    @Getter
    @Column(name = "priority", nullable = false)
    private Float priority = 1F;
    @Setter
    @Getter
    @Column(name = "dominance_factor", nullable = false)
    private Float dominanceFactor = 1F;
    @Getter
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();
    @Getter
    @OneToMany(mappedBy = "child", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();
    @Getter
    @OneToMany(mappedBy = "sourceNode", orphanRemoval = true)
    @NotAudited
    private List<WorkProjectSeriesAssignment> workProjectSeriesAssignments = new ArrayList<>();

    @Getter
    @Setter
    @Column(name = "children_as", columnDefinition = "children_collection_type")
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private ChildrenCollectionType childrenAs = ChildrenCollectionType.BUNDLE;

    /**
     * For HIBERNATE
     */
    protected WorkSchemaNode() {
    }

    /**
     * With no set behaviour
     */
    public WorkSchemaNode(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public WorkSchemaNode(Boolean isNewNode) {
        closureManager.addRecursiveRelationship();
    }

    /**
     * CarouselOption node
     */
    public WorkSchemaNode(CarouselOption carouselOption) {
        this.carouselOption = carouselOption;
        closureManager.addRecursiveRelationship();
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
     * Carousel Node
     */
    public WorkSchemaNode(Carousel carousel) {
        this.carousel = carousel;
        if (carousel.getCarouselOrdinal() != null) setPriority((float) carousel.getCarouselOrdinal());
        closureManager.addRecursiveRelationship();
    }

    public static String generateCarouselName(CarouselGroup carouselGroup, int ordinal) {
        return String.format("Carousel %s.%d", carouselGroup.getName(), ordinal);
    }


    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(31, id);
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkSchemaNode that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return getName().equals(that.getName());
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        validateProposedResolutionPath(CAROUSEL_GROUP);
        this.carouselGroup = carouselGroup;
    }

    public void setCarouselOption(CarouselOption carouselOption) {
        validateProposedResolutionPath(CAROUSEL_OPTION);
        this.carouselOption = carouselOption;
        setWorkProjectSeriesSchema(carouselOption.getWorkProjectSeriesSchema());
    }

    public void setCarousel(Carousel carousel) {
        validateProposedResolutionPath(CAROUSEL);
        this.carousel = carousel;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        if (workProjectSeriesSchema != null) {
            WorkSchemaNodeType proposedType = carouselOption == null ? LEAF : CAROUSEL_OPTION;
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

    public boolean isPreferCarousel() {
        return carousel != null || childrenAs.equals(ChildrenCollectionType.CAROUSEL) || getClosureManager().getParents(1).stream().anyMatch(workSchemaNode -> workSchemaNode.getResolutionMode().equals(CAROUSEL_GROUP));
    }

    private void validateProposedResolutionPath(WorkSchemaNodeType proposedType) {
        WorkSchemaNodeType currentResolutionType = getResolutionMode();
        if (!Set.of(OPEN, SERIAL).contains(currentResolutionType) && currentResolutionType != proposedType) // TODO Allowing serial nodes to change type, but maybe need to check if have children first? Need a proper permitted transformation map?
            throw new IllegalArgumentException(String.format("WorkSchemaNode is already connected to a resolution path: %s. Cannot accept %s", currentResolutionType.name(), proposedType.name()));
        boolean canAcceptChild = canBecomeChildAs(proposedType);
        if (!canAcceptChild)
            throw new IllegalArgumentException(String.format("Resolution type %s is not permitted by existing parents", proposedType.name()));
    }

    public boolean canBecomeChildAs(WorkSchemaNodeType proposedType) {
        Set<WorkSchemaNode> parents = getClosureManager().getParents(1);
        if (parents.isEmpty()) return true;
        return parents.stream().allMatch(parent -> parent.getPermittedChildTypes().contains(proposedType));
    }

    public Set<WorkSchemaNodeType> getPermittedChildTypes() {
        WorkSchemaNodeType resolutionMode = getResolutionMode();
        return switch (resolutionMode) {
            case CAROUSEL_OPTION -> Set.of(); // CarouselOption cannot have additional children.
            case LEAF -> Set.of();
            case OPEN -> getClosuresAsChild()
                    .stream()
                    .sorted(Comparator.comparing(WorkSchemaClosure::getDepth))
                    .map(WorkSchemaClosure::getParent)
                    .filter(n -> !n.getResolutionMode().equals(OPEN))
                    .findFirst()
                    .map(WorkSchemaNode::getPermittedChildTypes)
                    .orElse(Set.of(OPEN, CAROUSEL_GROUP, CAROUSEL, CAROUSEL_OPTION, LEAF)); // In theory, OPEN should permit the types of its next highest parent, since it doesn't directly change the resolution behaviour.
            case CAROUSEL_GROUP ->
                    Set.of(CAROUSEL); // Must have Carousel children because really CarouselGroup is convenience placement for assigning an entire set of auto-Carousels.
            case CAROUSEL ->
                    Set.of(OPEN, CAROUSEL_GROUP, SERIAL, LEAF, CAROUSEL_OPTION); // Can have anything except another Carousel, but CarouselGroup will be forced into serial mode.
            case SERIAL ->
                    Set.of(OPEN, CAROUSEL, LEAF, SERIAL, CAROUSEL_GROUP); // Can have any general, including another Serial (which is how CarouselGroup resolves when Bundle is not allowed, BUT CarouselGroup will resolve as CarouselGroup until actually attached.).
        };
    }

    @Override
    public WorkSchemaNodeDto convertToDto() {
        return WorkSchemaNodeMapper.INSTANCE.toDto(this);
    }

    public boolean isUniqueRoot() {
        return getClosureManager().isUniqueRoot();
    }

    @Override
    public ClosureManager<WorkSchemaNode, WorkSchemaClosure> getClosureManager() {
        return this.closureManager;
    }

    @Override
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, SchedulingContext schedulingContext) {
        WorkSchemaNodeResolver workSchemaNodeResolver = new WorkSchemaNodeResolver(this);
        return workSchemaNodeResolver.resolve(resolverFunction, schedulingContext);
    }

    private List<Object> getSingletonCoercionReferences() {
        ArrayList<Object> objects = new ArrayList<>();
        objects.add(carousel);
        objects.add(carouselOption);
        objects.add(workProjectSeriesSchema);
        return objects;
    }

    public Boolean getAllowBundle() {
        return getChildrenAs().equals(ChildrenCollectionType.BUNDLE) && getSingletonCoercionReferences().stream().allMatch(Objects::isNull);
    }

    public boolean resolveAllowBundleRollup() {
        return getAllowBundle() && closureManager.getParents(1).stream().allMatch(WorkSchemaNode::resolveAllowBundleRollup);
    }

    /**
     * 28/11/24 This method no longer checks parents; it simply returns the local resolution.
     * */
    public WorkSchemaNodeType getResolutionMode() {
        return carouselOption != null ? CAROUSEL_OPTION : // CAROUSEL OPTION
                workProjectSeriesSchema != null ? LEAF : // LEAF
                        carousel != null || childrenAs.equals(ChildrenCollectionType.CAROUSEL) ? CAROUSEL : // CAROUSEL
                                carouselGroup != null ? CAROUSEL_GROUP : // CAROUSEL GROUP
                                        childrenAs.equals(ChildrenCollectionType.SERIAL) ? SERIAL : // SERIAL
                                         OPEN; // OPEN
    }

    public String getOrGenerateName() {
        return Optional.ofNullable(getName()).orElseGet(() -> String.format("WorkSchemaNode %d", getId()));
    }

    public WorkSchemaNode getRoot() {
        return getClosureManager().findFurthestAncestor();
    }

    public String getKnowledgeDomainName() {
        return Optional.ofNullable(workProjectSeriesSchema).map(WorkProjectSeriesSchema::getKnowledgeDomain).map(KnowledgeDomain::getName).orElse(String.format("No Schema %d", getId()));
    }
}