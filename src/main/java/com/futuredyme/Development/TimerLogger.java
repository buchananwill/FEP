package com.futuredyme.Development;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TimerLogger {
    private final List<LocalTime> times = new ArrayList<>();
    private final List<String> strings = new ArrayList<>();
    private int counter = 0;


    public void log(String message) {
        LocalTime now = LocalTime.now();
        times.add(counter, now);
        strings.add(counter, message);
        counter++;
    }

    public void printLog() {
        if (times.isEmpty()) return;

        LocalTime previousTimeMarker = times.get(0);

        for (int nextTime = 0; nextTime < times.size(); nextTime++) {
            LocalTime nextTimeMarker = times.get(nextTime);
            double micros = (double) Duration.between(previousTimeMarker, nextTimeMarker).toNanos() / 1000;
            String formattedDuration = String.format("%.2e", micros);
            System.out.println("micro seconds: " + micros);
            System.out.println(strings.get(nextTime));
            previousTimeMarker = nextTimeMarker;
        }
    }
}
