package com.smartcity360.composite;

/**
 * Component interface (Composite pattern, Part B).
 * Buildings (leaves) and zones (composites) both implement it, so a command
 * such as shutdownPower() or reportUsage() works identically at any level.
 */
public interface CityComponent {

    String getName();

    /** Command: cut power to this component and everything beneath it. */
    void shutdownPower();

    /** Query: total electricity usage in kWh of this component and everything beneath it. */
    double reportUsage();

    /** True if any part of this component is still powered. */
    boolean isPoweredOn();

    /** Prints this component (and children) as an indented tree. */
    void display(String indent);
}
