package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTaskUtilization;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "asset_role")
@Audited
public class AssetRole implements SelfSerializing<AssetRole, AssetRoleDto, Long>, EntityWithType<AssetRole, AssetRoleType, AssetRoleTypeDto>, LongIdentifiable, ResourceRole {

    @Transient
    private final RoleCycleSubspanManager roleCycleSubspanManager = new RoleCycleSubspanManager(this::getAssetRoleAvailabilities, this::getWorkTaskSeriesResourceRequirementItems);

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public static final String CAMEL_CASE = "assetRole";
    @ManyToOne
    private Asset asset; // The asset associated with this role.

    private String name; // Useful if this asset performs this role intermittently, and the distinct eras need separate records.

    @JoinColumn(name = "type_id")
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType type;
    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "assetRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkTaskUtilization> workTaskUtilizations = new ArrayList<>();
    @OneToMany(mappedBy = "assetRole")
    private Collection<AssetRoleAvailability> assetRoleAvailabilities = new ArrayList<>();

    @OneToMany(mappedBy = "assetRoleFulfillment", orphanRemoval = true)
    private Set<WorkTaskSeriesResourceRequirementItem> workTaskSeriesResourceRequirementItems = new LinkedHashSet<>();
    private static final Set<String> LOCATION_TYPES = Set.of("room", "studio", "classroom", "class room", "location");

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Set<WorkTaskSeriesResourceRequirementItem> getWorkTaskSeriesResourceRequirementItems() {
        return workTaskSeriesResourceRequirementItems;
    }

    public void setWorkTaskSeriesResourceRequirementItems(Set<WorkTaskSeriesResourceRequirementItem> workTaskSeriesResourceRequirementItems) {
        this.workTaskSeriesResourceRequirementItems = workTaskSeriesResourceRequirementItems;
    }

    public AssetRole(Asset asset, String name, AssetRoleType type) {
        this.asset = asset;
        this.name = name;
        this.type = type;
    }

    public AssetRole() {
    }

    public List<WorkTaskUtilization> getWorkTaskUtilizations() {
        return workTaskUtilizations;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRole assetRole)) return false;
        return Objects.equals(id, assetRole.getId());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public AssetRoleType getType() {
        return this.type;
    }

    @Override
    public void setType(AssetRoleType type) {
        this.type =type;
    }

    @Override
    public AssetRoleDto convertToDto() {
        return AssetRoleDto.extract(this);
    }

    public Integer getMaximumAllocationPerCycle(Cycle cycle) {
        return cycle.getCycleSubSpans().size();
    }

    public Collection<AssetRoleAvailability> getAssetRoleAvailabilities() {
        return assetRoleAvailabilities;
    }

    public void setAssetRoleAvailabilities(Collection<AssetRoleAvailability> assetRoleAvailabilities) {
        this.assetRoleAvailabilities = assetRoleAvailabilities;
    }

    @Override
    public Set<CycleSubspan> getAllowableCycleSubspans() {
        return roleCycleSubspanManager.getAllowableCycleSubspans();

    }

    @Override
    public Set<CycleSubspan> getAllocatedCycleSubspans(Schedule schedule) {
        return roleCycleSubspanManager.getAllocatedCycleSubspans(schedule);
    }

    public boolean isLocation() {
        return type.getAllNodes().stream().map(AssetRoleType::getName).map(String::toLowerCase).anyMatch(LOCATION_TYPES::contains);
    }
}
