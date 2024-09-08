package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;

import java.time.LocalDateTime;
import java.util.List;

public class WorkTaskSeriesEventDto {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Long id;
    private final String title;
    private final Long workTaskTypeId;
    private final List<ProviderRoleDto> providerRoleList;
    private final List<AssetRoleDto> assetRoleList;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public WorkTaskSeriesEventDto(LocalDateTime start, LocalDateTime end, Long id, String title, Long workTaskTypeId, List<ProviderRoleDto> providerRoleList, List<AssetRoleDto> assetRoleList) {
        this.start = start;
        this.end = end;
        this.id = id;
        this.title = title;
        this.workTaskTypeId = workTaskTypeId;
        this.providerRoleList = providerRoleList;
        this.assetRoleList = assetRoleList;
    }

    public static WorkTaskSeriesEventDto extract(WorkTaskSeries workTaskSeries) {
        workTaskSeries.mapStartTimeToCycleBeginningThisWeek();
        return new WorkTaskSeriesEventDto(
                workTaskSeries.mapStartTimeToCycleBeginningThisWeek(),
                workTaskSeries.mapEndTimeToCycleBeginningThisWeek(),
                workTaskSeries.getId(),
                workTaskSeries.getWorkTaskType().getNameSpaceIdentifier(),
                workTaskSeries.getWorkTaskType().getId(),
                workTaskSeries.getProviderRoles().stream().map(ProviderRole::convertToDto).toList(),
                workTaskSeries.getAssetRoles().stream().map(AssetRole::convertToDto).toList()
        );
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    public List<ProviderRoleDto> getProviderRoleList() {
        return providerRoleList;
    }

    public List<AssetRoleDto> getAssetRoleList() {
        return assetRoleList;
    }
}
