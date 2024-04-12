package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Secondary.TimeSpanDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class TimeSpanService extends AbstractTypeService<CycleSubspan, TimeSpan, TimeSpanDto> {

    private final TimeSpanRepository timeSpanRepository;

    private final

    public TimeSpanService(TimeSpanRepository timeSpanRepository) {
        this.timeSpanRepository = timeSpanRepository;
    }


    @Override
    protected Function<TimeSpanDto, TimeSpan> getEntityCreateAndSaveFunction() {
        return (dto) -> timeSpanRepository.save(getEntityCreationFunction().apply(dto));
    }

    @Override
    protected Function<TimeSpanDto, TimeSpan> getEntityCreationFunction() {
        return (timeSpanDto -> {

        })
                ;
    }

    @Override
    protected JpaRepository<TimeSpan, Long> getRepository() {
        return null;
    }

    @Override
    protected JpaSpecificationExecutor<TimeSpan> getSpecificationExecutor() {
        return null;
    }
}
