package dev.p8.client.util;

import java.util.concurrent.ThreadLocalRandom;

public final class Rng {
    private Rng() { }

    /** Inclusive integer range; tolerates min > max. */
    public static int between(int min, int max) {
        if (max < min) { int t = min; min = max; max = t; }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static double between(double min, double max) {
        if (max < min) { double t = min; min = max; max = t; }
        if (max == min) return min;
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    /** percent 0..100 */
    public static boolean chance(double percent) {
        return ThreadLocalRandom.current().nextDouble(100.0) < percent;
    }
}
