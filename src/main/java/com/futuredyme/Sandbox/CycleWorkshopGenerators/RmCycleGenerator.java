package com.futuredyme.Sandbox.CycleWorkshopGenerators;

import com.futuredyme.GenericData.Scheduling.Models.Cycle;
import com.futuredyme.Sandbox.CycleModelGenerator;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Consumer;

@Component
public class RmCycleGenerator implements Consumer<Session> {

    @Bean
    public static RmCycleGenerator getInstance() {
        return new RmCycleGenerator();
    };

    public RmCycleGenerator() {
    }

    public void accept(Session session) {
        LocalTime startTime = LocalTime.of(7, 0);
        LocalTime endTime = LocalTime.of(19, 0);
        CycleModelGenerator cycleModelGenerator = new CycleModelGenerator(startTime, endTime, 15, 7, DayOfWeek.MONDAY);
        for (int i = 0; i < 5; i++) {
            cycleModelGenerator.addDay(i, startTime, endTime);
        }
        cycleModelGenerator.addCycleSubspanGroupSizes(List.of(1, 2, 3, 4, 6, 8, 12, 16));
        Cycle generatedCycle = cycleModelGenerator.getCycle();
        generatedCycle.getCycleSubSpans().stream().sorted().forEach(session::persist);

    }
}
