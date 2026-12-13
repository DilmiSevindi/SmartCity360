package com.smartcity360.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight factory: guarantees that one StreetLightType exists per distinct
 * combination of intrinsic values, creating it only on first request.
 */
public final class StreetLightFactory {

    private final Map<String, StreetLightType> cache = new HashMap<>();
    private int requests;

    public StreetLightType getType(String model, int wattage, int lumens,
                                   int colorTemperatureK, String dimmingSchedule) {
        requests++;
        String key = model + "|" + wattage + "|" + lumens + "|" + colorTemperatureK + "|" + dimmingSchedule;
        return cache.computeIfAbsent(key,
                k -> new StreetLightType(model, wattage, lumens, colorTemperatureK, dimmingSchedule));
    }

    /** Number of distinct shared flyweights actually created. */
    public int typeCount() {
        return cache.size();
    }

    /** Number of times a type was requested (lights created). */
    public int requestCount() {
        return requests;
    }
}
