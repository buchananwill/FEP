package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.GenericData.Timetables.Models.Cycle;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.Sandbox.CycleModelGenerator;
import org.hibernate.Session;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Consumer;

@Component
@Profile("init")
public class RmCycleGenerator implements Consumer<Session> {

    @Bean
    public static RmCycleGenerator getInstance() {
        return new RmCycleGenerator();
    };

    public RmCycleGenerator() {
    }

    public void accept(Session session) {
        LocalTime startTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(17, 30);
        CycleModelGenerator cycleModelGenerator = new CycleModelGenerator(startTime, endTime, 15, 7, DayOfWeek.MONDAY);
        for (int i = 0; i < 6; i++) {
            cycleModelGenerator.addDay(i, startTime, endTime);
        }
        cycleModelGenerator.addCycleSubspanGroupSizes(List.of(1, 2, 3, 4, 6, 8, 12, 16));
        Cycle generatedCycle = cycleModelGenerator.getCycle();
        List<CycleSubspan> list = generatedCycle.getCycleSubSpans().stream().sorted().toList();
        list.forEach(session::persist);

    }
}
