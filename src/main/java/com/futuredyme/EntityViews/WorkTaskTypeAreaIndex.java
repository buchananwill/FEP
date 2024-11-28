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
@Table(name = "work_task_type_area_index")
public class WorkTaskTypeAreaIndex implements SelfSerializing<WorkTaskTypeAreaIndex, WorkTaskTypeAreaIndexDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "work_task_type_index")
    private Integer workTaskTypeIndex;

    @Column(name = "task_area")
    private Double taskArea;

    @Column(name = "asset_classification_list", length = Integer.MAX_VALUE)
    private String assetClassificationList;

    @Column(name = "provider_classification_list", length = Integer.MAX_VALUE)
    private String providerClassificationList;

    @Column(name = "num_inner_sets")
    private Long numInnerSets;

    @Column(name = "asset_classification_set_id")
    private Integer assetClassificationSetId;

    @Column(name = "provider_classification_set_id")
    private Integer providerClassificationSetId;

    @Column(name = "total_area_for_asset_classification")
    private Double totalAreaForAssetClassification;

    @Column(name = "total_area_for_provider_classification")
    private Double totalAreaForProviderClassification;

    @Column(name = "ratio_tasks_over_asset_roles")
    private Double ratioTasksOverAssetRoles;

    @Column(name = "ratio_tasks_over_provider_roles")
    private Double ratioTasksOverProviderRoles;

    @Column(name = "asset_roles_required")
    private Long assetRolesRequired;

    @Column(name = "provider_roles_required")
    private Long providerRolesRequired;

    @Override
    public WorkTaskTypeAreaIndexDto convertToDto() {
        return MapperProvider.getMapper(WorkTaskTypeAreaIndexMapper.class).toDto(this);
    }
}