package com.smartcity360.flyweight;

/**
 * Flyweight: the INTRINSIC state shared by every street light of the same kind.
 * It is immutable (a record), which is what makes sharing it safe.
 */
public record StreetLightType(String model, int wattage, int lumens,
                              int colorTemperatureK, String dimmingSchedule) {

    public String describe() {
        return String.format("%s %dW %dlm %dK [%s]",
                model, wattage, lumens, colorTemperatureK, dimmingSchedule);
    }
}
