package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.WorkSchemaNodeDto;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Entity
@Check(constraints = "((work_project_series_schema_id IS NOT NULL)::int + " +
        "(carousel_group_id IS NOT NULL)::int + " +
        "(work_schema_list_id IS NOT NULL)::int + " +
        "(carousel_id IS NOT NULL)::int + " +
        "(carousel_option_id IS NOT NULL)::int)" +
        " <= 1")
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

    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    @NotAudited
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_list_id")
    private WorkSchemaList workSchemaList = null;

    @OneToOne(orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "carousel_option_id")
    private CarouselOption carouselOption;

    @Column(name = "allow_bundle", nullable = false)
    private Boolean allowBundle = true;

    @Column(name = "priority", nullable = false)
    private Float priority = 1F;

    @Column(name = "dominance_factor", nullable = false)
    private Float dominanceFactor = 1F;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<WorkSchemaClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL)
    private List<WorkSchemaClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workSchemaNode", fetch = FetchType.LAZY)
    private List<WorkSchemaNodeAssignment> workSchemaNodeAssignment = new ArrayList<>();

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

    public Boolean getAllowBundle() {
        return allowBundle;
    }

    public void setAllowBundle(Boolean allowBundle) {
        this.allowBundle = allowBundle;
    }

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
        return Objects.hash(workProjectSeriesSchema, carousel, carouselGroup, workSchemaList);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkSchemaNode that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema()) && Objects.equals(carousel, that.getCarousel()) && Objects.equals(carouselGroup, that.getCarouselGroup()) && Objects.equals(workSchemaList, that.getWorkSchemaList());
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

    public WorkSchemaList getWorkSchemaList() {
        return workSchemaList;
    }

    public void setWorkSchemaList(WorkSchemaList workSchemaList) {
        validateSingleNodeResolutionPath(WorkSchemaNodeTypes.SERIAL);
        this.workSchemaList = workSchemaList;
    }

    private void validateSingleNodeResolutionPath(WorkSchemaNodeTypes proposedType) {
        WorkSchemaNodeTypes currentConnection = currentConnection();
        if (currentConnection != WorkSchemaNodeTypes.OPEN)
            throw new IllegalArgumentException(String.format("WorkSchemaNode is already connected to a resolution path: %s. Cannot accept %s", currentConnection.name(), proposedType.name()));
    }

    public WorkSchemaNodeTypes currentConnection() {
        return carousel != null ? WorkSchemaNodeTypes.CAROUSEL :
                        workProjectSeriesSchema != null ? WorkSchemaNodeTypes.LEAF :
                                carouselGroup != null ? WorkSchemaNodeTypes.CAROUSEL_GROUP :
                                        carouselOption != null ? WorkSchemaNodeTypes.CAROUSEL_OPTION :
                                                WorkSchemaNodeTypes.OPEN;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        validateSingleNodeResolutionPath(WorkSchemaNodeTypes.CAROUSEL_GROUP);
        this.carouselGroup = carouselGroup;
    }

    public void setCarousel(Carousel carousel) {
        validateSingleNodeResolutionPath(WorkSchemaNodeTypes.CAROUSEL);
        this.carousel = carousel;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        validateSingleNodeResolutionPath(WorkSchemaNodeTypes.LEAF);
        if (getClosuresAsParent().size() > 1)
            throw new IllegalArgumentException("WorkProjectSeriesSchema must be assigned to an open WorkSchemaNode with no children.");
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

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<WorkSchemaNodeAssignment> getWorkSchemaNodeAssignments() {
        return workSchemaNodeAssignment;
    }

    public boolean isUniqueRoot() {
        return getClosureManager().isUniqueRoot();
    }

    @Override
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundle) {
        WorkSchemaNodeResolver workSchemaNodeResolver = new WorkSchemaNodeResolver(this);
        return workSchemaNodeResolver.resolve(resolverFunction, allowBundle && getAllowBundle());
    }

    @Override
    public WorkSchemaNodeDto convertToDto() {
        UUID workProjectSeriesSchemaId = workProjectSeriesSchema != null ? workProjectSeriesSchema.getId() : null;
        Long knowledgeLevelId = knowledgeLevel != null ? knowledgeLevel.getId() : null;
        Long knowledgeDomainId = knowledgeDomain != null ? knowledgeDomain.getId() : null;
        UUID carouselId = carousel != null ? carousel.getId() : null;
        UUID carouselGroupId = carouselGroup != null ? carouselGroup.getId() : null;
        Long carouselOptionId = carouselOption != null ? carouselOption.getId() : null;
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
                .withWorkSchemaNodeAssignmentIds(workSchemaNodeAssignmentIds)
                .withCarouselOptionId(carouselOptionId)
                .build();
    }
}