package parking;

import java.time.Duration;

public class Payment {
    public static long calculate(Duration duration) {
        long seconds = Math.max(0, duration.getSeconds());

        if (seconds <= 20 * 60) {
            return 0;
        }

        long hours = (seconds + 3600 - 1) / 3600;

        if (seconds <= 12 * 60 * 60) {
            return hours * 200;
        }

        long days = (seconds + 24 * 3600 - 1) / (24 * 3600);
        return days * 200;
    }
}
