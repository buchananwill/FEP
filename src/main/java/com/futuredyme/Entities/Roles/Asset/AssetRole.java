package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItem;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "asset_role")
@Audited
public class AssetRole implements SelfSerializing<AssetRole, AssetRoleDto, Long>, EntityWithType<AssetRole, AssetRoleType, AssetRoleTypeDto>, LongIdentifiable, ResourceRole {

    @Transient
    private final RoleCycleSubspanManager roleCycleSubspanManager = new RoleCycleSubspanManager(this::getAssetRoleAvailabilities, this::getWorkTaskSeriesResourceRequirementItems);

    @Setter
    @Getter
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public static final String CAMEL_CASE = "assetRole";
    @Setter
    @Getter
    @ManyToOne
    private Asset asset; // The asset associated with this role.

    @Setter
    @Getter
    private String name; // Useful if this asset performs this role intermittently, and the distinct eras need separate records.

    @JoinColumn(name = "type_id")
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType type;
    @Setter
    @Getter
    @Id
    @GeneratedValue
    private Long id;

    @Setter
    @Getter
    @OneToMany(mappedBy = "assetRole")
    private Collection<AssetRoleAvailability> assetRoleAvailabilities = new ArrayList<>();

    @Setter
    @Getter
    @OneToMany(mappedBy = "assetRoleFulfillment", orphanRemoval = true)
    private Set<WorkTaskSeriesResourceRequirementItem> workTaskSeriesResourceRequirementItems = new LinkedHashSet<>();
    private static final Set<String> LOCATION_TYPES = Set.of("room", "studio", "classroom", "class room", "location");

    public AssetRole(Asset asset, String name, AssetRoleType type) {
        this.asset = asset;
        this.name = name;
        this.type = type;
    }

    public AssetRole() {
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

    @Override
    public Set<Long> getAllowableCycleSubspansIdList() {
        return roleCycleSubspanManager.getAllowableCycleSubspans();

    }

    @Override
    public Set<Long> getAllocatedCycleSubspansIdList(Schedule schedule) {
        return roleCycleSubspanManager.getAllocatedCycleSubspans(schedule);
    }

    public boolean isLocation() {
        return type.getAllNodes().stream().map(AssetRoleType::getName).map(String::toLowerCase).anyMatch(LOCATION_TYPES::contains);
    }
}
