package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Dto.mapping.ParallelWpsNeededForCarouselOptionMapper;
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
@Table(name = "parallel_wps_needed_for_carousel_options", schema = "org_some_data")
public class ParallelWpsNeededForCarouselOption implements SelfSerializing<ParallelWpsNeededForCarouselOption, ParallelWpsNeededForCarouselOptionDto, Long> {
    @Id
    @Column(name = "carousel_option_id")
    private Long carouselOptionId;

    @Column(name = "work_project_series_schema_id")
    private Long workProjectSeriesSchemaId;

    @Column(name = "breakpoint")
    private Float breakpoint;

    @Column(name = "user_count")
    private Long userCount;

    @Column(name = "courses_needed")
    private Double coursesNeeded;

    @Override
    public ParallelWpsNeededForCarouselOptionDto convertToDto() {
        return MapperProvider.getMapper(ParallelWpsNeededForCarouselOptionMapper.class).toDto(this);
    }

    @Override
    public Long getId() {
        return carouselOptionId;
    }
}