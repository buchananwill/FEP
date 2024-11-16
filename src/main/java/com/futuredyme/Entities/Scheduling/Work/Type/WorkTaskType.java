package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Dto.mapping.WorkTaskTypeMapper;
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
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Formula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Utils.Maths.correctToZeroIndexing;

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
                @NamedAttributeNode(value = "workValidationType", subgraph = "deliveryValidationType.subgraph")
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
                        type = WorkValidationType.class,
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

    @JoinColumn(name = "name")
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    private WorkTaskTypeName name;

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_domain_id", nullable = false)
    private KnowledgeDomain knowledgeDomain;

    @Getter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;

    @ManyToOne(fetch = FetchType.LAZY)
    @NotAudited
    @JoinColumn(name = "validation_type_id")
    private WorkValidationType workValidationType;

    @Formula("""
            (SELECT cwapc.classification_set_id FROM classification_with_available_parties_count cwapc
            where cwapc.work_task_type_id = id)
            """)
    @NotAudited
    private Long partyClassificationSetId;

    @Formula("""
            (SELECT cwaac.classification_set_id FROM classification_with_available_assets_count cwaac
            where cwaac.work_task_type_id = id)
            """)
    @NotAudited
    private Long assetClassificationSetId;

    @Formula("""
            (SELECT wttai.work_task_type_index FROM work_task_type_area_index wttai
            where wttai.id = id)
            """)
    @NotAudited
    private Long workTaskTypeIndex;

    @Getter
    @OneToMany(mappedBy = "workTaskType")
    private Collection<WorkProjectSeriesSchema> workProjectSeriesSchemas = new HashSet<>();

    @OneToMany(mappedBy = "workTaskType")
    private Collection<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    @Getter
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Collection<ProviderRoleTypeWorkTaskTypeSuitability> providerRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();

    @OneToMany(mappedBy = "type")
    private Collection<WorkTask> entities = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeries> workTaskSeries = new LinkedHashSet<>();

    @Getter
    @OneToMany(mappedBy = "workTaskType", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true)
    private List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions = new ArrayList<>();

    @Getter
    @OneToMany(mappedBy = "workTaskType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ResourceRequirementItem> resourceRequirementItems = new LinkedHashSet<>();
    /**
     * For <strong>Hibernate</strong>.
     */
    protected WorkTaskType() {
    }

    public WorkTaskType(WorkTaskTypeName name, KnowledgeDomain knowledgeDomain, KnowledgeLevel knowledgeLevel, WorkValidationType workValidationType) {
        this.name = name;
        this.knowledgeDomain = knowledgeDomain;
        this.knowledgeLevel = knowledgeLevel;
        this.workValidationType = workValidationType;
        if (knowledgeDomain != null) knowledgeDomain.getWorkTaskTypes().add(this);
        if (knowledgeLevel != null) knowledgeLevel.getWorkTaskTypes().add(this);
        if (workValidationType != null) workValidationType.getWorkTaskTypes().add(this);
    }

    public static @NotNull Set<ResourceRequirementItem> getResourceRequirementItems(Set<WorkTaskType> workTaskTypes) {
        return Optional.ofNullable(workTaskTypes).orElse(new HashSet<>())
                .stream()
                .map(WorkTaskType::getResourceRequirementItems)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    public Long getWorkTaskTypeIndex() {
        return correctToZeroIndexing(workTaskTypeIndex);
    }
    public short getWorkTaskTypeIndexShort() {
        Long longIndex = getWorkTaskTypeIndex();
        if (AuctionHouseStateShort.indexExceedsRange(longIndex))
            throw new IllegalArgumentException("Index for WorkTaskType exceeds permitted range.");
        return longIndex.shortValue();
    }

    public Long getPartyClassificationSetId() {
        return correctToZeroIndexing(partyClassificationSetId);
    }

    public Long getAssetClassificationSetId() {
        return correctToZeroIndexing(assetClassificationSetId);
    }

    public String getShortCode() {
        return knowledgeDomain.getShortCode();
    }

    public void setShortCode(String shortCode) {
        this.getKnowledgeDomain().setShortCode(shortCode);
    }

    public KnowledgeDomain getKnowledgeDomain() {
        return knowledgeDomain;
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

    public WorkValidationType getWorkValidationType() {
        return workValidationType;
    }


    @Override
    public WorkTaskTypeDto convertToDto() {
        return MapperProvider.getMapper(WorkTaskTypeMapper.class).toDto(this);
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
        return resourceRequirementItem;
    }

}
