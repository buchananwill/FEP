package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Projects.TaskSequenceSchemaItem;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.ValidationType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * To allow flexibility in structuring and categorizing WorkTaskTypes, the ID field alone is used for identity.<br>
 * <strong>New WorkTaskTypes must therefore be immediately persisted, before adding to a graph or otherwise processing.</strong>
 * */
@NamedEntityGraph(
        name = WorkTaskType.CAMEL_CASE,
        attributeNodes = {
                @NamedAttributeNode(value = "name", subgraph = "workTaskType.name"),
                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph"),
                @NamedAttributeNode(value = "validationType", subgraph = "deliveryValidationType.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workTaskType.name",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        type = KnowledgeLevel.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "levelOrdinal"),
                                @NamedAttributeNode(value = "knowledgeLevelSeries")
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
        @UniqueConstraint(name = "uc_work_task_type_name", columnNames = {"name", "knowledge_domain_id", "knowledge_level_id"})
})
@Audited
public class WorkTaskType implements
        SelfSerializing<WorkTaskType, WorkTaskTypeDto, Long>,
        IntersectionEntityRead<KnowledgeDomain, KnowledgeLevel>,
        TypeFor<WorkTask, WorkTaskType, WorkTaskTypeDto>
{

    public static final String CAMEL_CASE = "workTaskType";
    public static final int NO_KNOWLEDGE_LEVEL = -1;

    @Transient
    Integer cachedHashcode = null;

    @Transient
    private final Map<ProviderRoleType, Long> providerRoleTypeCountMapCache = new HashMap<>();

    @JoinColumn(name = "name")
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    private WorkTaskTypeName name;

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    private KnowledgeDomain knowledgeDomain;

    @ManyToOne(fetch = FetchType.LAZY)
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

    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ResourceRequirementItem> resourceRequirementItems = new LinkedHashSet<>();

    public Set<ResourceRequirementItem> getResourceRequirementItems() {
        return resourceRequirementItems;
    }

    public void setResourceRequirementItems(Set<ResourceRequirementItem> resourceRequirementItems) {
        this.resourceRequirementItems = resourceRequirementItems;
    }

    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
    }

    public WorkTaskType(WorkTaskTypeName name, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, ValidationType validationType) {
        this.name = name;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.validationType = validationType;
        if (knowledgeDomain != null) knowledgeDomain.getWorkTaskTypes().add(this);
        if (knowledgeLevel != null) knowledgeLevel.getWorkTaskTypes().add(this);
        if (validationType != null) validationType.getWorkTaskTypes().add(this);
    }

    public static @NotNull Set<ResourceRequirementItem> getResourceRequirementItems(Set<WorkTaskType> workTaskTypes) {
        return Optional.ofNullable(workTaskTypes).orElse(new HashSet<>())
                .stream()
                .map(WorkTaskType::getResourceRequirementItems)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    public List<WorkTaskTypeCycleLayerExclusion> getWorkTaskTypeCycleLayerPermissions() {
        return workTaskTypeCycleLayerExclusions;
    }

    public void setWorkTaskTypeCycleLayerPermissions(List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions) {
        this.workTaskTypeCycleLayerExclusions = workTaskTypeCycleLayerExclusions;
    }

    public String getShortCode() {
        return knowledgeDomain.getShortCode();
    }

    public void setShortCode(String shortCode) {
        this.getKnowledgeDomain().setShortCode(shortCode);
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
        return getNameSpaceIdentifier();
    }

    public String getNameSpaceIdentifier() {
        return String.format("%s:%s:%s", getKnowledgeDomain().getName(), getKnowledgeLevel().getName(), getName());
    }

    public String getName() {
        return name.getName();
    }

    public void setName(String name) {
        this.name = new WorkTaskTypeName(name);
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @Nullable
    public KnowledgeLevelSeries getKnowledgeLevelSeries() {
        return Optional.ofNullable(getKnowledgeLevel()).map(KnowledgeLevel::getKnowledgeLevelSeries).orElse(null);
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

    public Integer getKnowledgeLevelOrdinal() {
        return Optional.ofNullable(getKnowledgeLevel()).map(KnowledgeLevel::getLevelOrdinal).orElse(NO_KNOWLEDGE_LEVEL);
    }


    public WorkTaskTypeName getWorkTaskTypeName() {
        return name;
    }

    public ResourceRequirementItem addResourceRequirementItem(ProviderRoleType providerRoleType, AssetRoleType assetRoleType) {
        ResourceRequirementItem resourceRequirementItem = new ResourceRequirementItem(this, providerRoleType, assetRoleType);
        resourceRequirementItems.add(resourceRequirementItem);
        providerRoleTypeCountMapCache.clear();
        return resourceRequirementItem;
    }

    public Map<ProviderRoleType, Long> getProviderRoleTypeCountMap() {
        if (providerRoleTypeCountMapCache.isEmpty()) {
            Map<ProviderRoleType, Long> collect = resourceRequirementItems.stream().map(ResourceRequirementItem::getProviderRoleType).filter(Objects::nonNull).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            providerRoleTypeCountMapCache.putAll(collect);
        }
        return Map.copyOf(providerRoleTypeCountMapCache);
    }

}
