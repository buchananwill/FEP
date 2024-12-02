package com.futuredyme.EntityViews;

import com.futuredyme.Dto.mapping.WorkTaskTypeAreaIndexMapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "work_task_type_task_area_rank")
public class WorkTaskTypeAreaRank implements SelfSerializing<WorkTaskTypeAreaRank, WorkTaskTypeAreaRankDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "work_task_type_rank")
    private Integer workTaskTypeRank;

    @Column(name = "task_area")
    private Double taskArea;

    @Column(name = "asset_roles_required_per_task")
    private Long assetRolesRequiredPerTask;
    @Column(name = "provider_roles_required_per_task")
    private Long providerRolesRequiredPerTask;

    @Column(name = "asset_classification_rank")
    private Integer assetClassificationRank;

    @Column(name = "provider_classification_rank")
    private Integer providerClassificationRank;

    @Override
    public WorkTaskTypeAreaRankDto convertToDto() {
        return MapperProvider.getMapper(WorkTaskTypeAreaIndexMapper.class).toDto(this);
    }
}