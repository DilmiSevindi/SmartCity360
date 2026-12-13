package com.smartcity360.interpreter;

/**
 * Non-terminal: value BETWEEN low AND high (inclusive).
 * If low &gt; high the range wraps past the end of the scale, which is how
 * overnight hour ranges such as "hour BETWEEN 22 AND 6" are expressed.
 */
public class BetweenExpression implements Expression {

    private final ValueExpression value;
    private final ValueExpression low;
    private final ValueExpression high;

    public BetweenExpression(ValueExpression value, ValueExpression low, ValueExpression high) {
        this.value = value;
        this.low = low;
        this.high = high;
    }

    @Override
    public boolean interpret(Context context) {
        double v = value.evaluate(context);
        double lo = low.evaluate(context);
        double hi = high.evaluate(context);
        return lo <= hi ? (v >= lo && v <= hi) : (v >= lo || v <= hi);
    }

    @Override
    public String toString() {
        return "(" + value + " BETWEEN " + low + " AND " + high + ")";
    }
}
