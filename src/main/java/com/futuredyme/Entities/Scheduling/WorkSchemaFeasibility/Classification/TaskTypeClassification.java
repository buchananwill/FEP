package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "task_type_classification")
public class TaskTypeClassification {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<TaskTypeClassificationItem> taskTypeClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<PartyClassificationItem> partyClassificationItems = new ArrayList<>();

    @OneToMany(mappedBy = "taskTypeClassification", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<AssetClassificationItem> assetClassificationItems = new ArrayList<>();

    public TaskTypeClassification(WorkTaskTypeBandwidthClassification workTaskTypeBandwidthClassification) {
        setClassificationType(ClassificationType.WORK_TASK_TYPE_TO_PARTY);
        workTaskTypeBandwidthClassification.getSetOfT().forEach(this::createClassificationItem);
        workTaskTypeBandwidthClassification.getSetOfU().forEach(this::createClassificationItem);
        setProviderRoleType(workTaskTypeBandwidthClassification.getClassificationReference());
    }

    public TaskTypeClassification(ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification) {
        setClassificationType(ClassificationType.PARTY_TO_WORK_TASK_TYPE);
        providerRoleSuitabilityClassification.getSetOfU().forEach(this::createClassificationItem);
        providerRoleSuitabilityClassification.getSetOfT().forEach(this::createClassificationItem);
    }

    public ProviderRoleSuitabilityClassification getProviderRoleSuitabilityClassification() {
        if (!getClassificationType().equals(ClassificationType.PARTY_TO_WORK_TASK_TYPE)) throw new IllegalArgumentException("Incorrect classification type for this entity");
        return new ProviderRoleSuitabilityClassification(getPartyClassificationItems().stream().map(PartyClassificationItem::getParty).collect(Collectors.toSet()), getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet()), getProviderRoleType());
    }
    public WorkTaskTypeBandwidthClassification getWorkTaskTypeBandwidthClassification() {
        if (!getClassificationType().equals(ClassificationType.WORK_TASK_TYPE_TO_PARTY)) throw new IllegalArgumentException("Incorrect classification type for this entity");
        return new WorkTaskTypeBandwidthClassification(getTaskTypeClassificationItems().stream().map(TaskTypeClassificationItem::getWorkTaskType).collect(Collectors.toSet()), getPartyClassificationItems().stream().map(PartyClassificationItem::getParty).collect(Collectors.toSet()), getProviderRoleType());
    }

    public TaskTypeClassification() {
    }

    private void createClassificationItem(Party party) {
        new PartyClassificationItem(this, party);
    }

    private void createClassificationItem(WorkTaskType workTaskType) {
        new TaskTypeClassificationItem(this, workTaskType);
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "classification_type", nullable = false)
    private ClassificationType classificationType;

    public ClassificationType getClassificationType() {
        return classificationType;
    }

    public void setClassificationType(ClassificationType classificationType) {
        this.classificationType = classificationType;
    }

    public List<AssetClassificationItem> getAssetClassificationItems() {
        return assetClassificationItems;
    }

    public void setAssetClassificationItems(List<AssetClassificationItem> assetClassificationItems) {
        this.assetClassificationItems = assetClassificationItems;
    }

    public List<PartyClassificationItem> getPartyClassificationItems() {
        return partyClassificationItems;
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

    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public void setProviderRoleType(ProviderRoleType providerRoleType) {
        this.providerRoleType = providerRoleType;
    }

    public List<TaskTypeClassificationItem> getTaskTypeClassificationItems() {
        return taskTypeClassificationItems;
    }

    public void setTaskTypeClassificationItems(List<TaskTypeClassificationItem> taskTypeClassificationItems) {
        this.taskTypeClassificationItems = taskTypeClassificationItems;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @OneToMany(mappedBy = "taskTypeClassification")
    private Collection<TaskTypeClassificationFeasibility> taskTypeClassificationFeasibility;

    public Collection<TaskTypeClassificationFeasibility> getTaskTypeClassificationFeasibility() {
        return taskTypeClassificationFeasibility;
    }

    public void setTaskTypeClassificationFeasibility(Collection<TaskTypeClassificationFeasibility> taskTypeClassificationFeasibility) {
        this.taskTypeClassificationFeasibility = taskTypeClassificationFeasibility;
    }
}