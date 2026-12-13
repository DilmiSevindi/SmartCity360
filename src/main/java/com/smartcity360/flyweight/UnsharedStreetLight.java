package com.smartcity360.flyweight;

/**
 * NAIVE version used only for the memory comparison: every light stores its
 * own private copy of the intrinsic data. This is what Flyweight avoids.
 */
class UnsharedStreetLight {

    private final int id;
    private final double latitude;
    private final double longitude;
    private final String model;
    private final int wattage;
    private final int lumens;
    private final int colorTemperatureK;
    private final String dimmingSchedule;
    private boolean on;

    UnsharedStreetLight(int id, double latitude, double longitude, String model, int wattage,
                        int lumens, int colorTemperatureK, String dimmingSchedule) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        // new String(...) forces a genuinely separate copy, as separate records from a database would be
        this.model = new String(model);
        this.wattage = wattage;
        this.lumens = lumens;
        this.colorTemperatureK = colorTemperatureK;
        this.dimmingSchedule = new String(dimmingSchedule);
    }

    boolean isOn() {
        return on;
    }
}
