package com.smartcity360.interpreter;

/** Terminal expression: a numeric literal such as 55 or 7.5. */
public class NumberExpression implements ValueExpression {

    private final double value;

    public NumberExpression(double value) {
        this.value = value;
    }

    @Override
    public double evaluate(Context context) {
        return value;
    }

    @Override
    public String toString() {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }
}
