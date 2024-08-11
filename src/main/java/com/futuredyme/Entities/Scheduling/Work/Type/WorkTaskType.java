package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.ValidationType;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

/**
 * To allow flexibility in structuring and categorizing WorkTaskTypes, the ID field alone is used for identity.<br>
 * <strong>New WorkTaskTypes must therefore be immediately persisted, before adding to a graph or otherwise processing.</strong>
 * */
@NamedEntityGraph(
        name = WorkTaskType.CAMEL_CASE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "validationType", subgraph = "deliveryValidationType.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        type = KnowledgeLevel.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "levelOrdinal"),
                                @NamedAttributeNode(value = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "deliveryValidationType.subgraph",
                        type = ValidationType.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@NamedQuery(
        name = "WorkTaskType.findByWorkProjectSeriesSchemaIdList",
        query = "from WorkTaskType wtt " +
                "join WorkProjectSeriesSchema wpss on wpss.workTaskType = wtt " +
                "where wpss.id in :idList"
)
@Entity
@Table(name = "work_task_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_worktasktype_short_code", columnNames = {"short_code", "knowledge_level_id"})
})
@Audited
public class WorkTaskType implements
        ClosureNode<WorkTaskType, WorkTaskTypeClosure>,
        SelfSerializing<WorkTaskType, WorkTaskTypeDto, Long>,
        IntersectionEntityRead<KnowledgeDomain, KnowledgeLevel>,
        TypeFor<WorkTask, WorkTaskType, WorkTaskTypeDto>
{

    public static final String CAMEL_CASE = "workTaskType";
    @Transient
    private final ClosureManager<WorkTaskType, WorkTaskTypeClosure> closureManager = new ClosureManager<>(this, WorkTaskTypeClosure::new);

    @Transient
    Integer cachedHashcode = null;

    @Basic
    @Column(name = "name", unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "short_code", length = 2)
    private String shortCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "knowledge_domain_id")
    private KnowledgeDomain knowledgeDomain;
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;
    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "validation_type_id")
    private ValidationType validationType;
    @Column(name = "duration_in_cycle_subspans", nullable = false)
    private Integer durationInCycleSubspans = 1;
    @Column(name = "duration_in_minutes")
    private Integer durationInMinutes;

    @ManyToOne
    @JoinColumn(name = "work_task_type_resource_requirement_id")
    private WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("depth asc")
    private List<WorkTaskTypeClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();
    @OneToMany(mappedBy = "workTaskType")
    private Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Collection<ProviderRoleTypeWorkTaskTypeSuitability> providerRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();

    @OneToMany(mappedBy = "type")
    private Collection<WorkTask> entities = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeries> workTaskSeries = new LinkedHashSet<>();

    @OneToMany(mappedBy = "workTaskType", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true)
    private List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions = new ArrayList<>();

    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
    }

    public WorkTaskType(String name, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, ValidationType validationType) {
        this.name = name;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.validationType = validationType;
        closureManager.addRecursiveRelationship();
        if (knowledgeDomain != null) knowledgeDomain.getWorkTaskTypes().add(this);
        if (knowledgeLevel != null) knowledgeLevel.getWorkTaskTypes().add(this);
        if (validationType != null) validationType.getWorkTaskTypes().add(this);
    }

    public static @NotNull Set<WorkTaskTypeResourceRequirement> getWorkTaskTypeResourceRequirements(Set<WorkTaskType> workTaskTypes) {
        return workTaskTypes.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    public WorkTaskTypeResourceRequirement getWorkTaskTypeResourceRequirement() {
        return workTaskTypeResourceRequirement;
    }

    public void setWorkTaskTypeResourceRequirement(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement) {
        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
    }

    public List<WorkTaskTypeCycleLayerExclusion> getWorkTaskTypeCycleLayerPermissions() {
        return workTaskTypeCycleLayerExclusions;
    }

    public void setWorkTaskTypeCycleLayerPermissions(List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions) {
        this.workTaskTypeCycleLayerExclusions = workTaskTypeCycleLayerExclusions;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public Set<WorkTaskSeries> getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(Set<WorkTaskSeries> workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }


    public List<AssetRoleTypeWorkTaskTypeSuitability> getAssetRoleTypeWorkTaskTypeSuitabilities() {
        return assetRoleTypeWorkTaskTypeSuitabilities;
    }

    public Integer getDurationInMinutes() {
        return durationInMinutes;
    }

    public void setDurationInMinutes(Integer durationInMinutes) {
        this.durationInMinutes = durationInMinutes;
    }

    public Integer getDurationInCycleSubspans() {
        return durationInCycleSubspans;
    }

    public void setDurationInCycleSubspans(Integer durationInCycleSubspans) {
        this.durationInCycleSubspans = durationInCycleSubspans;
    }

    public Collection<TaskSequenceSchemaItem> getWorkProjectSchemaItems() {
        return taskSequenceSchemaItems;
    }

    @Override
    public int hashCode() {
        if (cachedHashcode == null)
            cachedHashcode = Objects.hash(id);
        return cachedHashcode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskType that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public String toString() {
        return getName();
    }

    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @Nullable
    public ServiceCategory getServiceCategory() {
        ServiceCategory knowledgeLevelServiceCategory = getKnowledgeLevelServiceCategory();
        ServiceCategory knowledgeDomainServiceCategory = getKnowledgeDomainServiceCategory();
        return knowledgeDomainServiceCategory != null ? knowledgeDomainServiceCategory : knowledgeLevelServiceCategory;
    }

    private @Nullable ServiceCategory getKnowledgeLevelServiceCategory() {
        return Optional.ofNullable(getKnowledgeLevel()).map(KnowledgeLevel::getServiceCategory).orElse(null);
    }

    private @Nullable ServiceCategory getKnowledgeDomainServiceCategory() {
        return Optional.ofNullable(getKnowledgeDomain())
                .map(KnowledgeDomain::getServiceCategory)
                .orElse(null);
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
    }

    public ValidationType getValidationType() {
        return validationType;
    }

    public List<WorkTaskTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<WorkTaskTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public ClosureManager<WorkTaskType, WorkTaskTypeClosure> getClosureManager() {
        return closureManager;
    }

    public List<WorkTaskTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public WorkTaskTypeClosure attachToClosure(WorkTaskType parent, int depth) {
        return new WorkTaskTypeClosure(parent, this, depth);
    }

    public void addClosure(WorkTaskTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(WorkTaskType parent) {
        closureManager.attachToParent(parent);
    }

    public List<WorkTaskTypeClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<WorkTaskType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Collection<WorkProjectSeriesSchema> getWorkProjectSeriesSchemas() {
        return workProjectSeriesSchemas;
    }

    public void setServiceProductCycleSchemas(Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas) {
        this.workProjectSeriesSchemas = workProjectSeriesSchemas;
    }

    @Override
    public WorkTaskTypeDto convertToDto() {
        return WorkTaskTypeDto.extract(this);
    }

    public Collection<ProviderRoleTypeWorkTaskTypeSuitability> getProviderRoleTypeWorkTaskTypeSuitabilities() {
        return providerRoleTypeWorkTaskTypeSuitabilities;
    }

    @Override
    public KnowledgeDomain getEntityA() {
        return getKnowledgeDomain();
    }

    @Override
    public KnowledgeLevel getEntityB() {
        return getKnowledgeLevel();
    }

    public Collection<WorkTask> getEntities() {
        return entities;
    }

}
