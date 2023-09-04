package com.futuredyme.Development;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimerLogger {

    private final Map<LocalTime, String> timerMap = new HashMap<>();
    private LocalTime previousTimeMarker;

    public void log(String message) {
        LocalTime now = LocalTime.now();
        timerMap.put(now, message);
        if (previousTimeMarker == null) {
            previousTimeMarker = now;
        }
    }

    public void printLog() {
        StringBuilder callAuctionLog = new StringBuilder();
        List<LocalTime> timesInOrder = timerMap.keySet().stream().sorted(Comparator.naturalOrder()).toList();
        previousTimeMarker = timesInOrder.get(0);
        callAuctionLog.append(timerMap.get(previousTimeMarker)).append("\n");
        for (int nextTime = 1; nextTime < timesInOrder.size(); nextTime++) {
            LocalTime nextTimeMarker = timesInOrder.get(nextTime);
            long millis = Duration.between(previousTimeMarker, nextTimeMarker).toMillis();
            callAuctionLog.append(millis).append("ms : ").append(timerMap.get(nextTimeMarker)).append("\n");
            previousTimeMarker = nextTimeMarker;
        }

        System.out.println(callAuctionLog);
    }
}
