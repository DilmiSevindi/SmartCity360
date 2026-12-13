package com.smartcity360.flyweight;

import java.lang.ref.Reference;
import java.util.ArrayList;
import java.util.List;

/**
 * Rough heap comparison: N unshared lights versus N flyweight-based lights.
 * Numbers are approximate (they depend on the JVM and garbage collector) but
 * the difference is large enough to show the effect clearly.
 */
public final class MemoryBenchmark {

    private static final String MODEL = "LumaStreet LED-X200";
    private static final int WATTAGE = 90;
    private static final int LUMENS = 11000;
    private static final int COLOR_K = 4000;
    private static final String SCHEDULE = "dim 50% 23:00-05:00";

    private MemoryBenchmark() {
    }

    public record Result(int count, long unsharedBytes, long sharedBytes, int flyweights) {
        public double savingPercent() {
            return unsharedBytes <= 0 ? 0 : 100.0 * (unsharedBytes - sharedBytes) / unsharedBytes;
        }
    }

    public static Result compare(int count) {
        long unshared = measureUnshared(count);
        StreetLightFactory factory = new StreetLightFactory();
        long shared = measureShared(count, factory);
        return new Result(count, unshared, shared, factory.typeCount());
    }

    private static long measureUnshared(int count) {
        long before = usedMemory();
        List<UnsharedStreetLight> lights = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            lights.add(new UnsharedStreetLight(i, 7.0 + i * 1e-5, 80.0 + i * 1e-5,
                    MODEL, WATTAGE, LUMENS, COLOR_K, SCHEDULE));
        }
        long after = usedMemory();
        Reference.reachabilityFence(lights);
        return after - before;
    }

    private static long measureShared(int count, StreetLightFactory factory) {
        long before = usedMemory();
        List<StreetLight> lights = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            StreetLightType type = factory.getType(MODEL, WATTAGE, LUMENS, COLOR_K, SCHEDULE);
            lights.add(new StreetLight(i, 7.0 + i * 1e-5, 80.0 + i * 1e-5, type));
        }
        long after = usedMemory();
        Reference.reachabilityFence(lights);
        return after - before;
    }

    private static long usedMemory() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 3; i++) {
            System.gc();
        }
        return rt.totalMemory() - rt.freeMemory();
    }
}
