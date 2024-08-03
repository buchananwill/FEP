package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.ServiceLayers.Repositories.BuildMetricRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Function;
@Service
public class BuildMetricService extends AbstractBaseService<BuildMetric, BuildMetricDto, UUID> {

    private final BuildMetricRepository buildMetricRepository;

    public BuildMetricService(BuildMetricRepository buildMetricRepository) {
        this.buildMetricRepository = buildMetricRepository;
    }

    @Override
    protected Function<BuildMetricDto, BuildMetric> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<BuildMetric, BuildMetricDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<BuildMetric, UUID> getRepository() {
        return buildMetricRepository;
    }

    @Override
    protected JpaSpecificationExecutor<BuildMetric> getSpecificationExecutor() {
        return buildMetricRepository;
    }

    @Override
    protected Specification<BuildMetric> createSpecFromDto(BuildMetricDto buildMetricDto) {
        Long scheduleId = buildMetricDto.getScheduleId();
        return SpecificationUtils.createSpecification(root -> root.get("schedule").get("id"), scheduleId);
    }
}
