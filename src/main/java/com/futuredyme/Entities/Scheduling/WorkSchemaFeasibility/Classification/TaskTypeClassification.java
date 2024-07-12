package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.TaskTypeClassificationDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType.ASSET_TO_WORK_TASK_TYPE;
import static com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType.PARTY_TO_WORK_TASK_TYPE;

@Entity
@Table(name = "task_type_classification")
public class TaskTypeClassification {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", length = 50)
    private String name;

    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

//    @ManyToOne(optional = false)
//    @JoinColumn(name = "work_task_type_resource_requirement_id", nullable = false)
//    private WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement;

    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;

    @Column(name = "cycle_subspan_total")
    private Integer cycleSubspanTotal;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<TaskTypeClassificationItem> taskTypeClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<PartyClassificationItem> partyClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<AssetClassificationItem> assetClassificationItems = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "classification_type", nullable = false)
    private ClassificationType classificationType;
    @OneToMany(mappedBy = "rootTaskTypeClassification")
    private Collection<TaskTypeFeasibility> taskTypeFeasibility;

//    public WorkTaskTypeResourceRequirement getWorkTaskTypeResourceRequirement() {
//        return workTaskTypeResourceRequirement;
//    }
//
//    public void setWorkTaskTypeResourceRequirement(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement) {
//        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
//    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TaskTypeClassification(WorkTaskTypeBandwidthClassification workTaskTypeBandwidthClassification) {
        setClassificationType(ClassificationType.WORK_TASK_TYPE_TO_PARTY);
        workTaskTypeBandwidthClassification.getSetOfT().forEach(this::createClassificationItem);
        workTaskTypeBandwidthClassification.getSetOfU().forEach(this::createClassificationItem);
//        setWorkTaskTypeResourceRequirement(workTaskTypeBandwidthClassification.getClassificationReference()); TODO Does the classification reference need storing? It ought to be recoverable from the other two references.
    }

    private void createClassificationItem(WorkTaskType workTaskType) {
        new TaskTypeClassificationItem(this, workTaskType);
    }

    private void createClassificationItem(Party party) {
        new PartyClassificationItem(this, party);
    }

    public TaskTypeClassification(ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification) {
        setClassificationType(ClassificationType.PARTY_TO_WORK_TASK_TYPE);
        providerRoleSuitabilityClassification.getSetOfU().forEach(this::createClassificationItem);
        providerRoleSuitabilityClassification.getSetOfT().forEach(this::createClassificationItem);
//        setProviderRoleType(providerRoleSuitabilityClassification.getClassificationReference()); TODO see above.
    }

    public TaskTypeClassification() {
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

    public List<PartyClassificationItem> getPartyClassificationItems() {
        return partyClassificationItems;
    }

    public List<TaskTypeClassificationItem> getTaskTypeClassificationItems() {
        return taskTypeClassificationItems;
    }

    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public void setProviderRoleType(ProviderRoleType providerRoleType) {
        this.providerRoleType = providerRoleType;
    }

    public void setTaskTypeClassificationItems(List<TaskTypeClassificationItem> taskTypeClassificationItems) {
        this.taskTypeClassificationItems = taskTypeClassificationItems;
    }

    public WorkTaskTypeBandwidthClassification getWorkTaskTypeBandwidthClassification() {
        if (!getClassificationType().equals(ClassificationType.WORK_TASK_TYPE_TO_PARTY)) throw new IllegalArgumentException("Incorrect classification type for this entity");
        return new WorkTaskTypeBandwidthClassification(
                getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet()),
                getPartyClassificationItems().stream().map(PartyClassificationItem::getParty).collect(Collectors.toSet())
        );
    }

    public List<AssetClassificationItem> getAssetClassificationItems() {
        return assetClassificationItems;
    }

    public void setAssetClassificationItems(List<AssetClassificationItem> assetClassificationItems) {
        this.assetClassificationItems = assetClassificationItems;
    }

    public void setProviderRoleTypeClassificationItems(List<PartyClassificationItem> partyClassificationItems) {
        this.partyClassificationItems = partyClassificationItems;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Integer getCycleSubspanTotal() {
        return cycleSubspanTotal;
    }

    public void setCycleSubspanTotal(Integer cycleSubspanTotal) {
        this.cycleSubspanTotal = cycleSubspanTotal;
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
                getProviderRoleType() != null ? getProviderRoleType().convertToDto() : null,
                getAssetRoleType() != null ? getAssetRoleType().convertToDto() : null,
                getCycleSubspanTotal(),
                getFeasibilityReport().getId(),
                getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::convertToDto).toList(),
                getPartyClassificationItems().stream().map(PartyClassificationItem::convertToDto).toList(),
                getAssetClassificationItems().stream().map(AssetClassificationItem::convertToDto).toList(),
                currentType.name(),
                name
        );
    }

    private String generateConcatNameTaskTypes(List<TaskTypeClassificationItem> taskTypeClassificationItems) {
        return joinAndTruncate(
                taskTypeClassificationItems.stream()
                        .map(TaskTypeClassificationItem::getWorkTaskType)
                        .map(WorkTaskType::getName));
    }

    private String generateConcatNameParties(List<PartyClassificationItem> partyClassificationItems) {
        return joinAndTruncate(partyClassificationItems.stream()
                .map(PartyClassificationItem::getParty)
                .map(Party::getName));
    }

    private String generateConcatNameAssets(List<AssetClassificationItem> assetClassificationItems) {
        return joinAndTruncate(assetClassificationItems.stream()
                .map(AssetClassificationItem::getAsset)
                .map(Asset::getName));

    }

    private static String joinAndTruncate(Stream<String> stringStream) {
        String result = stringStream.collect(Collectors.joining(", "));
        return result.length() > 50 ? result.substring(0, 47) + "..." : result;
    }
}