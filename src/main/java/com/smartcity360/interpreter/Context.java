package com.smartcity360.interpreter;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Interpreter context: the live city readings a rule is evaluated against,
 * e.g. noise=62, hour=23, duration=90. Names are case-insensitive.
 */
public class Context {

    private final Map<String, Double> values = new HashMap<>();

    public Context set(String name, double value) {
        values.put(name.toLowerCase(Locale.ROOT), value);
        return this;
    }

    public double get(String name) {
        Double v = values.get(name.toLowerCase(Locale.ROOT));
        if (v == null) {
            throw new IllegalArgumentException("No reading supplied for variable '" + name + "'");
        }
        return v;
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
