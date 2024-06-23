package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes;

import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

/**
 * Given the ID of a Cycle, returns a TimetableQuery for that Cycle
 * */
@Component
public class TimetableQueryProducer implements Function<Long, TimetableQuery> {

    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;

    public TimetableQueryProducer(CycleSubspanJoinRepository cycleSubspanJoinRepository) {
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
    }

    @Override
    public TimetableQuery apply(Long cycleId) {
        List<CycleSubspanJoin> fromCycleSubspanJoin = cycleSubspanJoinRepository.findAllWithGraph(cycleId);
        return new TimetableQuery(fromCycleSubspanJoin);
    }
}
