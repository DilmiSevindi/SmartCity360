package com.smartcity360.flyweight;

/**
 * Context object: holds the EXTRINSIC (unique) state - id, location, on/off -
 * plus a reference to the shared StreetLightType.
 */
public class StreetLight {

    private final int id;
    private final double latitude;
    private final double longitude;
    private final StreetLightType type;   // shared flyweight
    private boolean on;

    public StreetLight(int id, double latitude, double longitude, StreetLightType type) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
    }

    public void switchOn() {
        on = true;
    }

    public void switchOff() {
        on = false;
    }

    public boolean isOn() {
        return on;
    }

    public StreetLightType getType() {
        return type;
    }

    public String status() {
        return String.format("Light #%d at (%.4f, %.4f) is %s | %s",
                id, latitude, longitude, on ? "ON" : "OFF", type.describe());
    }
}
