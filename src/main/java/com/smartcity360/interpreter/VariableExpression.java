package com.smartcity360.interpreter;

import java.util.Locale;

/** Terminal expression: a named city reading such as noise or hour. */
public class VariableExpression implements ValueExpression {

    private final String name;

    public VariableExpression(String name) {
        this.name = name.toLowerCase(Locale.ROOT);
    }

    @Override
    public double evaluate(Context context) {
        return context.get(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
