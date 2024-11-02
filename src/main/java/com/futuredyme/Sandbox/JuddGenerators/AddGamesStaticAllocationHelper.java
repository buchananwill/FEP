package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.ServiceLayers.Repositories.StaticDeliveryAllocationItemRepository;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.GAMES;

// TODO re-incorporate this somewhere into the init-flow.
@Component
public class AddGamesStaticAllocationHelper {

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final CycleSubspanService cycleSubspanService;
    private final StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository;


    public AddGamesStaticAllocationHelper(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, CycleService cycleService, CycleSubspanService cycleSubspanService,
                                          StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.cycleSubspanService = cycleSubspanService;
        this.staticDeliveryAllocationItemRepository = staticDeliveryAllocationItemRepository;
    }

    @Transactional
    public void addGamesStaticAllocations(List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemas) {
        List<Long> list = workProjectSeriesSchemas.stream()
                .filter(workProjectSeriesSchemaDto -> workProjectSeriesSchemaDto.name().toLowerCase().contains(GAMES.toLowerCase()))
                .map(WorkProjectSeriesSchemaDto::id)
                .toList();
        List<StaticDeliveryAllocationItem> staticDeliveryAllocations = new ArrayList<>();

        List<WorkProjectSeriesSchema> entitiesByIdList = workProjectSeriesSchemaService.getEntitiesByIdList(list);
        Map<Integer, WorkProjectSeriesSchema> levelOrdinalToSchemaMap = entitiesByIdList.stream().collect(Collectors.toMap(
                workProjectSeriesSchema -> workProjectSeriesSchema.getWorkTaskType().getKnowledgeLevel().getLevelOrdinal(),
                Function.identity()
        ));
        List<CycleSubspan> entitiesFromDtoExampleList = cycleSubspanService.getEntitiesFromDtoExampleList(List.of(new CycleSubspanDto(
                null,
                null,
                1L,
                null,
                null,
                null
        )));
        Map<Integer, CycleSubspanGroup> doublePeriodsMappedToZICD = entitiesFromDtoExampleList.stream()
                .filter(cycleSubspan -> cycleSubspan.getStartTime().isAfter(LocalTime.of(13, 0)))
                .map(CycleSubspan::getCycleSubspanJoins)
                .flatMap(List::stream)
                .map(CycleSubspanJoin::getCycleSubspanGroup)
                .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize().equals(2))
                .distinct()
                .collect(Collectors.toMap(
                        CycleSubspanGroup::getCycleDay,
                        cycleSubspanGroup -> cycleSubspanGroup
                ));
        for (int i = 0; i < 14; i++) {
            CycleSubspanGroup cycleSubspanGroup = doublePeriodsMappedToZICD.get(i);
            if (cycleSubspanGroup == null) continue;
            int dayOfWeekInt = i % 7;
            WorkProjectSeriesSchema workProjectSeriesSchema = null;
            switch (dayOfWeekInt) {
                case 0 -> {
                    workProjectSeriesSchema = levelOrdinalToSchemaMap.get(8);
                }
                case 1 -> {
                    workProjectSeriesSchema = levelOrdinalToSchemaMap.get(9);
                }
                case 2 -> {
                    if (i == 2) {
                        workProjectSeriesSchema = levelOrdinalToSchemaMap.get(12);
                    } else {
                        workProjectSeriesSchema = levelOrdinalToSchemaMap.get(13);
                    }
                }
                case 3 -> {
                    if (i == 3) {
                        workProjectSeriesSchema = levelOrdinalToSchemaMap.get(10);
                    } else {
                        workProjectSeriesSchema = levelOrdinalToSchemaMap.get(11);
                    }
                }
                case 4 -> {
                    workProjectSeriesSchema = levelOrdinalToSchemaMap.get(7);
                }

            }
            if (workProjectSeriesSchema != null) staticDeliveryAllocations.add(workProjectSeriesSchema.addStaticDeliveryAllocationItem(cycleSubspanGroup));
        }
        staticDeliveryAllocationItemRepository.saveAllAndFlush(staticDeliveryAllocations);

    }

}
