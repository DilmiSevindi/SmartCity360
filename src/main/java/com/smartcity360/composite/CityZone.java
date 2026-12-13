package com.smartcity360.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite: a zone (city, district or street) that contains other
 * CityComponents. Commands are forwarded recursively to every child.
 */
public class CityZone implements CityComponent {

    private final String name;
    private final ZoneLevel level;
    private final List<CityComponent> children = new ArrayList<>();

    public CityZone(String name, ZoneLevel level) {
        this.name = name;
        this.level = level;
    }

    /** Adds a child and returns this zone so calls can be chained. */
    public CityZone add(CityComponent child) {
        children.add(child);
        return this;
    }

    public void remove(CityComponent child) {
        children.remove(child);
    }

    public List<CityComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {
        for (CityComponent child : children) {
            child.shutdownPower();
        }
    }

    @Override
    public double reportUsage() {
        double total = 0;
        for (CityComponent child : children) {
            total += child.reportUsage();
        }
        return total;
    }

    @Override
    public boolean isPoweredOn() {
        for (CityComponent child : children) {
            if (child.isPoweredOn()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void display(String indent) {
        System.out.printf("%s[%s] %s - %.1f kWh%n", indent, level, name, reportUsage());
        for (CityComponent child : children) {
            child.display(indent + "    ");
        }
    }
}
