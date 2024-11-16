package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.TimeSpanRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TimeSpanService extends AbstractTypeService<CycleSubspan, TimeSpan, TimeSpanDto> {

    private final TimeSpanRepository timeSpanRepository;

    private final TimeDivisionService timeDivisionService;

    public TimeSpanService(TimeSpanRepository timeSpanRepository, TimeDivisionService timeDivisionService) {
        this.timeSpanRepository = timeSpanRepository;
        this.timeDivisionService = timeDivisionService;
    }


    @Override
    protected Function<TimeSpanDto, TimeSpan> getEntityCreateAndSaveFunction() {
        return (dto) -> timeSpanRepository.save(getEntityCreationFunction().apply(dto));
    }

    @Override
    protected Function<TimeSpanDto, TimeSpan> getEntityCreationFunction() {
        return (timeSpanDto -> {
            TimeDivision endTimeDivision = timeDivisionService.getOrCreateEntity(new TimeDivisionDto(timeSpanDto.getEndTimeDivisionId(), timeSpanDto.getEndTimeDivisionInstant()));
            TimeDivision startTimeDivision = timeDivisionService.getOrCreateEntity(new TimeDivisionDto(timeSpanDto.getStartTimeDivisionId(), timeSpanDto.getStartTimeDivisionInstant()));
            return new TimeSpan(startTimeDivision, endTimeDivision, timeSpanDto.getName());
        })
                ;
    }

    @Override
    protected JpaRepository<TimeSpan, Long> getRepository() {
        return timeSpanRepository;
    }

    @Override
    protected JpaSpecificationExecutor<TimeSpan> getSpecificationExecutor() {
        return timeSpanRepository;
    }

    @Override
    public TimeSpan getOrCreateEntity(TimeSpanDto dto) {
        // Try to find by ID first
        Optional<TimeSpan> existingTypeById = Optional.ofNullable(dto.getId()).flatMap(id -> getRepository().findById(id));
        if (existingTypeById.isPresent()) {
            return existingTypeById.get();
        }

        // If not found, try to find by start and end time
        Specification<TimeSpan> specificationStart = SpecificationUtils.createSpecification(timeSpanRoot -> timeSpanRoot.get("startTimeDivision").get("instant"), dto.getStartTimeDivisionInstant());
        Specification<TimeSpan> specificationEnd = SpecificationUtils.createSpecification(timeSpanRoot -> timeSpanRoot.get("endTimeDivision").get("instant"), dto.getEndTimeDivisionInstant());
        Optional<TimeSpan> existingTypeByName = getSpecificationExecutor().findOne(specificationStart.and(specificationEnd));
        return existingTypeByName.orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));
    }

    public Map<LocalTime, List<TimeSpan>> findByStartTimeDivision(Collection<TimeDivision> values) {
        return timeSpanRepository.findByStartTimeDivisionIn(values).stream().collect(Collectors.groupingBy(TimeSpan::getStartTime));
    }
}
