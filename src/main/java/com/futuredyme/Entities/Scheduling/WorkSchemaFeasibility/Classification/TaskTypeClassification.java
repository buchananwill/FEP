package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.TaskTypeClassificationDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.DataAnalysis.AssetRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeClassification;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType.*;

@NamedEntityGraphs(
        {@NamedEntityGraph(
                name = TaskTypeClassification.WITH_WORK_TASK_TYPE_ITEMS,
                attributeNodes = {
                        @NamedAttributeNode(value = "taskTypeClassificationItems", subgraph = "taskTypeClassificationItems.subgraph"),
                        @NamedAttributeNode(value = "partyClassificationItems", subgraph = "partyClassificationItems.subgraph"),
                        @NamedAttributeNode(value = "assetClassificationItems", subgraph = "assetClassificationItems.subgraph"),
                        @NamedAttributeNode(value = "cycleSubspanTotal"),
                        @NamedAttributeNode(value = "name"),
                        @NamedAttributeNode(value = "classificationType")
                },
                subgraphs = {
                        @NamedSubgraph(
                                name = "taskTypeClassificationItems.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode("workTaskType")
                                }
                        ),
                        @NamedSubgraph(
                                name = "partyClassificationItems.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode("party")
                                }
                        ),
                        @NamedSubgraph(
                                name = "assetClassificationItems.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode("asset")
                                }
                        )
                }
        ),

        }
)
@Entity
@Table(name = "task_type_classification")
public class TaskTypeClassification {
    public static final String WITH_WORK_TASK_TYPE_ITEMS = "TaskTypeClassification.withItems";
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "cycle_subspan_total")
    private Integer cycleSubspanTotal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<TaskTypeClassificationItem> taskTypeClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<PartyClassificationItem> partyClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<AssetClassificationItem> assetClassificationItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "classification_type", nullable = false)
    private ClassificationType classificationType;
    @OneToMany(mappedBy = "rootTaskTypeClassification")
    private Collection<TaskTypeFeasibility> taskTypeFeasibility;

    public TaskTypeClassification(ClassificationType classificationType) {
        this.classificationType = classificationType;
    }


    public TaskTypeClassification() {
    }

    public void createWorkTaskTypeClassificationItem(WorkTaskType workTaskType) {
        new TaskTypeClassificationItem(this, workTaskType);
    }

    public void createPartyClassificationItem(Party party) {
        new PartyClassificationItem(this, party);
    }

    public void createAssetClassificationItem(Asset asset) {
        new AssetClassificationItem(this, asset);
    }

    public ProviderRoleSuitabilityClassification getProviderRoleSuitabilityClassification() {
        if (!getClassificationType().equals(ClassificationType.PARTY_TO_WORK_TASK_TYPE)) throw new IllegalArgumentException("Incorrect classification type for this entity");
        Set<WorkTaskType> workTaskTypes = getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet());
        return new ProviderRoleSuitabilityClassification(
                getPartyClassificationItems().stream().map(PartyClassificationItem::getParty).collect(Collectors.toSet()),
                workTaskTypes,
                workTaskTypes.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).collect(Collectors.toSet())
        );
    }

    public ClassificationType getClassificationType() {
        return classificationType;
    }

    public void setClassificationType(ClassificationType classificationType) {
        this.classificationType = classificationType;
    }

    public List<TaskTypeClassificationItem> getTaskTypeClassificationItems() {
        return taskTypeClassificationItems;
    }

    public List<PartyClassificationItem> getPartyClassificationItems() {
        return partyClassificationItems;
    }

    public void setTaskTypeClassificationItems(List<TaskTypeClassificationItem> taskTypeClassificationItems) {
        this.taskTypeClassificationItems = taskTypeClassificationItems;
    }

    public AssetRoleSuitabilityClassification getAssetRoleSuitabilityClassification() {
        if (!getClassificationType().equals(ASSET_TO_WORK_TASK_TYPE)) throw new IllegalArgumentException("Incorrect classification type for this entity");
        Set<WorkTaskType> workTaskTypes = getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet());
        return new AssetRoleSuitabilityClassification(
                getAssetClassificationItems().stream().map(AssetClassificationItem::getAsset).collect(Collectors.toSet()),
                workTaskTypes,
                workTaskTypes.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).collect(Collectors.toSet())
        );
    }

    public List<AssetClassificationItem> getAssetClassificationItems() {
        return assetClassificationItems;
    }

    public void setAssetClassificationItems(List<AssetClassificationItem> assetClassificationItems) {
        this.assetClassificationItems = assetClassificationItems;
    }

    public Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> getWorkTaskTypeBandwidthClassification() {
        if (!(getClassificationType().equals(ClassificationType.WORK_TASK_TYPE_TO_PARTY) || getClassificationType().equals(WORK_TASK_TYPE_TO_ASSET))) throw new IllegalArgumentException("Incorrect classification type for this entity");
        return new WorkTaskTypeClassification<>(
                getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet()),
                getPartyClassificationItems().stream().map(PartyClassificationItem::getParty).collect(Collectors.toSet())
        );
    }

    public void setProviderRoleTypeClassificationItems(List<PartyClassificationItem> partyClassificationItems) {
        this.partyClassificationItems = partyClassificationItems;
    }

    public Collection<TaskTypeFeasibility> getTaskTypeClassificationFeasibility() {
        return taskTypeFeasibility;
    }

    public void setTaskTypeClassificationFeasibility(Collection<TaskTypeFeasibility> taskTypeFeasibility) {
        this.taskTypeFeasibility = taskTypeFeasibility;
    }

    public TaskTypeClassificationDto convertToDto() {
        ClassificationType currentType = getClassificationType();
        String name = getName() != null ? getName() :
                currentType == ASSET_TO_WORK_TASK_TYPE ? generateConcatNameAssets(getAssetClassificationItems()) :
                        currentType == PARTY_TO_WORK_TASK_TYPE ? generateConcatNameParties(getPartyClassificationItems()) :
                                generateConcatNameTaskTypes(getTaskTypeClassificationItems());

        return new TaskTypeClassificationDto(
                getId(),
                getCycleSubspanTotal(),
                getFeasibilityReport().getId(),
                getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::convertToDto).toList(),
                getPartyClassificationItems().stream().map(PartyClassificationItem::convertToDto).toList(),
                getAssetClassificationItems().stream().map(AssetClassificationItem::convertToDto).toList(),
                currentType.name(),
                name
        );
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    private String generateConcatNameAssets(List<AssetClassificationItem> assetClassificationItems) {
        return joinAndTruncate(assetClassificationItems.stream()
                .map(AssetClassificationItem::getAsset)
                .map(Asset::getName));

    }

    private String generateConcatNameParties(List<PartyClassificationItem> partyClassificationItems) {
        return joinAndTruncate(partyClassificationItems.stream()
                .map(PartyClassificationItem::getParty)
                .map(Party::getName));
    }

    private String generateConcatNameTaskTypes(List<TaskTypeClassificationItem> taskTypeClassificationItems) {
        return joinAndTruncate(
                taskTypeClassificationItems.stream()
                        .map(TaskTypeClassificationItem::getWorkTaskType)
                        .map(WorkTaskType::getName));
    }

    public Long getId() {
        return id;
    }

    public Integer getCycleSubspanTotal() {
        return cycleSubspanTotal;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    private static String joinAndTruncate(Stream<String> stringStream) {
        String result = stringStream.collect(Collectors.joining(", "));
        return result.length() > 50 ? result.substring(0, 47) + "..." : result;
    }

    public void setCycleSubspanTotal(Integer cycleSubspanTotal) {
        this.cycleSubspanTotal = cycleSubspanTotal;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean hasWorkTaskType(WorkTaskType workTaskType) {
        return getTaskTypeClassificationItems().stream()
                .anyMatch(taskTypeClassificationItem -> taskTypeClassificationItem.getWorkTaskType().equals(workTaskType));
    }

    public boolean isClassificationType(ClassificationType queryType) {
        return queryType.equals(this.classificationType);
    }

    public static class Factory {

        public static TaskTypeClassification createWttToAssetClassification(Classification<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>> classification) {
            return Factory.create(classification, WORK_TASK_TYPE_TO_ASSET, Factory::getWorkTaskTypeConsumer, Factory::getAssetConsumer);
        }

        private static <T extends LongIdentifiable, U> TaskTypeClassification create(Classification<T, U, Set<WorkTaskTypeResourceRequirement>> classification, ClassificationType type, Function<TaskTypeClassification, Consumer<T>> getTConsumer, Function<TaskTypeClassification, Consumer<U>> getUConsumer) {
            TaskTypeClassification taskTypeClassification = new TaskTypeClassification(type);
            classification.getSetOfT().forEach(getTConsumer.apply(taskTypeClassification));
            classification.getSetOfU().forEach(getUConsumer.apply(taskTypeClassification));
            return taskTypeClassification;
        }

        private static Consumer<WorkTaskType> getWorkTaskTypeConsumer(TaskTypeClassification taskTypeClassification) {
            return taskTypeClassification::createWorkTaskTypeClassificationItem;
        }

        private static Consumer<Asset> getAssetConsumer(TaskTypeClassification taskTypeClassification) {
            return taskTypeClassification::createAssetClassificationItem;
        }

        public static TaskTypeClassification createWttToPartyClassification(Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification) {
            return Factory.create(classification, WORK_TASK_TYPE_TO_PARTY, Factory::getWorkTaskTypeConsumer, Factory::getPartyConsumer);
        }

        private static Consumer<Party> getPartyConsumer(TaskTypeClassification taskTypeClassification) {
            return taskTypeClassification::createPartyClassificationItem;
        }

        public static TaskTypeClassification createPartyToWttClassification(Classification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> classification) {
            return Factory.create(classification, PARTY_TO_WORK_TASK_TYPE, Factory::getPartyConsumer, Factory::getWorkTaskTypeConsumer);
        }

        public static TaskTypeClassification createAssetToWttClassification(Classification<Asset, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> classification) {
            return Factory.create(classification, ASSET_TO_WORK_TASK_TYPE, Factory::getAssetConsumer, Factory::getWorkTaskTypeConsumer);
        }
    }
}