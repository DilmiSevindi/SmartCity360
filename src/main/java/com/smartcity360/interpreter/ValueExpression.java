package com.smartcity360.interpreter;

/**
 * Abstract expression for NUMERIC terminals (literals and variables).
 * Kept separate from {@link Expression} so the type system stops rules like
 * "noise AND 5" from ever being built.
 */
public interface ValueExpression {
    double evaluate(Context context);
}
