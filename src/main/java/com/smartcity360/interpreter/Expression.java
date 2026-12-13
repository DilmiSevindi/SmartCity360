package com.smartcity360.interpreter;

/**
 * Abstract expression (Interpreter pattern, Part E) for BOOLEAN sub-rules.
 * Every grammar rule that yields true/false is a class implementing this.
 */
public interface Expression {
    boolean interpret(Context context);
}
