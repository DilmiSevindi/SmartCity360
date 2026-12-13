package com.smartcity360.composite;

/** Leaf: a single building with its own meter. It has no children. */
public class Building implements CityComponent {

    private final String name;
    private final double usageKwh;
    private boolean powered = true;

    public Building(String name, double usageKwh) {
        this.name = name;
        this.usageKwh = usageKwh;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {
        powered = false;
    }

    @Override
    public double reportUsage() {
        return powered ? usageKwh : 0.0;
    }

    @Override
    public boolean isPoweredOn() {
        return powered;
    }

    @Override
    public void display(String indent) {
        System.out.printf("%s[Building] %s - %.1f kWh %s%n",
                indent, name, reportUsage(), powered ? "" : "(POWER OFF)");
    }
}
