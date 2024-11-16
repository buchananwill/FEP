package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.ServiceLayers.Repositories.TimeDivisionRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Service
public class TimeDivisionService extends AbstractBaseService<TimeDivision, TimeDivisionDto, Long> {

    private final TimeDivisionRepository timeDivisionRepository;

    public TimeDivisionService(TimeDivisionRepository timeDivisionRepository) {
        this.timeDivisionRepository = timeDivisionRepository;
    }

    @Override
    public TimeDivision getOrCreateEntity(TimeDivisionDto timeDivisionDto) {
        TimeDivision timeDivision = null;
        Long id = timeDivisionDto.getId();
        LocalTime instant = timeDivisionDto.getInstant();
        if (id != null) {
            timeDivision = timeDivisionRepository.findById(id).orElse(null);
        }
        if (timeDivision == null) {
            timeDivision = timeDivisionRepository.findByInstant(instant).orElse(null);
        }
        if (timeDivision == null) {
            timeDivision = getEntityCreateAndSaveFunction().apply(timeDivisionDto);
        }
       return timeDivision;
    }

    @Override
    protected Function<TimeDivisionDto, TimeDivision> getEntityCreationFunction() {
        return timeDivisionDto -> new TimeDivision(timeDivisionDto.getInstant());
    }

    @Override
    protected PatchFromDto<TimeDivision, TimeDivisionDto> getPatchingFunction() {
        return (timeDivision, timeDivisionDto) -> {
            timeDivision.setInstant(timeDivisionDto.getInstant());
            return timeDivision;
        };
    }

    @Override
    protected JpaRepository<TimeDivision, Long> getRepository() {
        return timeDivisionRepository;
    }

    @Override
    protected JpaSpecificationExecutor<TimeDivision> getSpecificationExecutor() {
        return timeDivisionRepository;
    }

    @Transactional
    public Map<LocalTime, TimeDivision> findOrCreate(Set<LocalTime> collect) {
        Map<LocalTime, TimeDivision> timeToDivisionMap = new HashMap<>();
        List<TimeDivision> timeDivisionList = timeDivisionRepository.findByInstantIn(collect);
        timeDivisionList.forEach(td -> timeToDivisionMap.put(td.getInstant(), td));
        timeDivisionRepository.saveAllAndFlush(
                collect.stream().filter(lt -> !timeToDivisionMap.containsKey(lt)).map(TimeDivision::new).toList()
        ).forEach(td -> timeToDivisionMap.put(td.getInstant(), td));

        return timeToDivisionMap;
    }
}
