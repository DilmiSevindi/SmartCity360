package com.smartcity360.interpreter;

/** Non-terminal: logical NOT of a sub-rule. */
public class NotExpression implements Expression {

    private final Expression inner;

    public NotExpression(Expression inner) {
        this.inner = inner;
    }

    @Override
    public boolean interpret(Context context) {
        return !inner.interpret(context);
    }

    @Override
    public String toString() {
        return "(NOT " + inner + ")";
    }
}
