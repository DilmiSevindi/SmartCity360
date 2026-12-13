package com.smartcity360.decorator;

/**
 * Concrete component: the core data stream of one smart energy meter.
 * It contains NO security logic, which is exactly why decorators can add it
 * without this class ever changing.
 */
public class EnergyMeterStream implements DataStream {

    private final String meterId;

    public EnergyMeterStream(String meterId) {
        this.meterId = meterId;
    }

    @Override
    public String transmit(String data) {
        // The raw payload is what finally leaves the meter.
        return data;
    }

    @Override
    public String describe() {
        return "EnergyMeter[" + meterId + "]";
    }
}
