package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.ScheduleStatus;
import com.futuredyme.Scheduling.Build.Managers.ScheduleInitializer;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreatorFactory;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service
public class ScheduleService extends AbstractBaseService<Schedule, ScheduleDto> {

    private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);
    private final SingletonBuildManager singletonBuildManager;
    private final ScheduleRepository scheduleRepository;
    private final ScheduleInitializer scheduleInitializer;

    public ScheduleService(SingletonBuildManager singletonBuildManager, ScheduleRepository scheduleRepository, ScheduleInitializer scheduleInitializer) {
        this.singletonBuildManager = singletonBuildManager;
        this.scheduleRepository = scheduleRepository;
        this.scheduleInitializer = scheduleInitializer;
    }

    public ScheduleDto buildSchedule(Long cycleId, ScheduleParametersDto autoBuildParametersDto) {
        ScheduleDto scheduleDto = scheduleInitializer.initializeSchedule(cycleId, autoBuildParametersDto);
        return singletonBuildManager.doBuild(scheduleDto);
    }

    public ScheduleDto getSchedule(Long id) {
        return scheduleRepository.findById(id).orElseThrow().convertToDto();
    }

    @Override
    protected Function<ScheduleDto, Schedule> getEntityCreationFunction() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    protected PatchFromDto<Schedule, ScheduleDto> getPatchingFunction() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    protected JpaRepository<Schedule, Long> getRepository() {
        return scheduleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Schedule> getSpecificationExecutor() {
        return scheduleRepository;
    }

    @Override
    protected Specification<Schedule> createSpecFromDto(ScheduleDto scheduleDto) {
        Boolean active = scheduleDto.active();
        Long cycleId = scheduleDto.cycleId();
        String status = scheduleDto.status();
        Specification<Schedule> activeSpec = SpecificationUtils.createSpecification(scheduleRoot -> scheduleRoot.get("active"), active);
        Specification<Schedule> cycleIdSpec = SpecificationUtils.createSpecification(scheduleRoot -> scheduleRoot.get("cycle").get("id"), cycleId);
        Specification<Schedule> statusSpec = SpecificationUtils.createSpecification(scheduleRoot -> scheduleRoot.get("status"), ScheduleStatus.valueOf(status));
        return activeSpec.and(cycleIdSpec).and(statusSpec);
    }

    public List<String> getCostParameterList() {
        return CostFunctionCreatorFactory.getDefaultList();
    }
}
