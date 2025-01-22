package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;

import java.time.LocalDateTime;
import java.util.List;

public class WorkTaskEventDto {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Long id;
    private final String title;
    private final Long workTypeId;
    private final List<ProviderRoleDto> providerRoleList;
    private final List<AssetRoleDto> assetRoleList;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public WorkTaskEventDto(LocalDateTime start, LocalDateTime end, Long id, String title, Long workTypeId, List<ProviderRoleDto> providerRoleList, List<AssetRoleDto> assetRoleList) {
        this.start = start;
        this.end = end;
        this.id = id;
        this.title = title;
        this.workTypeId = workTypeId;
        this.providerRoleList = providerRoleList;
        this.assetRoleList = assetRoleList;
    }

    public static WorkTaskEventDto extract(WorkTask workTask) {
        workTask.mapStartTimeToCycleBeginningThisWeek();
        return new WorkTaskEventDto(
                workTask.mapStartTimeToCycleBeginningThisWeek(),
                workTask.mapEndTimeToCycleBeginningThisWeek(),
                workTask.getId(),
                workTask.getWorkType().getNameSpaceIdentifier(),
                workTask.getWorkType().getId(),
                workTask.getProviderRoles().stream().map(ProviderRole::convertToDto).toList(),
                workTask.getAssetRoles().stream().map(AssetRole::convertToDto).toList()
        );
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Long getWorkTypeId() {
        return workTypeId;
    }

    public List<ProviderRoleDto> getProviderRoleList() {
        return providerRoleList;
    }

    public List<AssetRoleDto> getAssetRoleList() {
        return assetRoleList;
    }
}
