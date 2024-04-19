package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.ServiceLayers.Repositories.TimeDivisionRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class TimeDivisionService extends AbstractBaseService<TimeDivision, TimeDivisionDto, Long> {

    private final TimeDivisionRepository timeDivisionRepository;

    public TimeDivisionService(TimeDivisionRepository timeDivisionRepository) {
        this.timeDivisionRepository = timeDivisionRepository;
    }

    @Override
    public TimeDivision getOrCreateEntity(TimeDivisionDto timeDivisionDto) {
        return timeDivisionRepository.findById(timeDivisionDto.getId()).orElseGet(
                () -> timeDivisionRepository
                .findByInstant(timeDivisionDto.getInstant())
                .orElseGet(() -> getEntityCreateAndSaveFunction().apply(timeDivisionDto))
        );
    }

    @Override
    protected Function<TimeDivisionDto, TimeDivision> getEntityCreationFunction() {
        return timeDivisionDto -> new TimeDivision(timeDivisionDto.getInstant());
    }

    @Override
    protected PatchFromDto<TimeDivision, TimeDivisionDto> getPuttingFunction() {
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
}
