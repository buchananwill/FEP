package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class CycleSubspanBatchService extends AbstractBatchWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> {

    private final CycleSubspanService cycleSubspanService;

    private final TimeSpanBatchService timeSpanBatchService;

    public CycleSubspanBatchService(CycleSubspanService cycleSubspanService, TimeSpanBatchService timeSpanBatchService) {
        this.cycleSubspanService = cycleSubspanService;
        this.timeSpanBatchService = timeSpanBatchService;
    }

    @Override
    protected AbstractBaseWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> getBaseWithTypeService() {
        return cycleSubspanService;
    }

    @Override
    public @NotNull List<CycleSubspan> createAndSaveEntities(List<CycleSubspanDto> entityDtoList) {
        BiFunction<TimeSpan, CycleSubspanDto, CycleSubspan> createEntityWithTypeAndDtoFunction = cycleSubspanService.getCreateEntityWithTypeAndDtoFunction();
        List<CycleSubspan> list = entityDtoList.stream().map(cycleSubspanDto -> {
            TimeSpan orCreateEntity = timeSpanBatchService.getAbstractBaseService().getOrCreateEntity(cycleSubspanDto.getTimeSpanDto());
            return createEntityWithTypeAndDtoFunction.apply(orCreateEntity, cycleSubspanDto);
        }).toList();
        return cycleSubspanService.getRepository().saveAll(list);
    }

    @Override
    protected @NotNull List<CycleSubspan> updateEntities(List<CycleSubspanDto> cycleSubspanDtos) {
        List<CycleSubspan> cycleSubspans = super.updateEntities(cycleSubspanDtos);
        PatchFromDto<CycleSubspan, CycleSubspanDto> puttingFunction = cycleSubspanService.getPatchingFunction();
        Map<Long, CycleSubspanDto> longCycleSubspanDtoMap = MappingFunctions.mapIdsToEntities(cycleSubspanDtos);
        Map<Long, CycleSubspan> longCycleSubspanMap = MappingFunctions.mapIdsToEntities(cycleSubspans);
        Map<CycleSubspan, CycleSubspanDto> cycleSubspanCycleSubspanDtoMap = MappingFunctions.joinMapsOnCommonKey(longCycleSubspanMap, longCycleSubspanDtoMap);
        cycleSubspanCycleSubspanDtoMap.forEach(puttingFunction::apply);
        return cycleSubspanCycleSubspanDtoMap.keySet().stream().toList();
    }

    @Override
    protected AbstractBatchService<TimeSpan, TimeSpanDto, Long> getBatchServiceForType() {
        return timeSpanBatchService;
    }

    @Override
    protected Function<CycleSubspanDto, TimeSpanDto> getTypeDtoAccessor() {
        return CycleSubspanDto::getTimeSpanDto;
    }

    @Override
    protected BiConsumer<CycleSubspan, TimeSpan> getEntityTypeSetter() {
        return CycleSubspan::setTimeSpan;
    }

    @Override
    public void deleteEntitiesFromIdList(List<Long> idList) {
        JpaRepository<CycleSubspan, Long> repository = cycleSubspanService.getRepository();
        List<CycleSubspan> allById = repository.findAllById(idList);
        repository.deleteAll(allById);
        repository.flush();
    }
}
