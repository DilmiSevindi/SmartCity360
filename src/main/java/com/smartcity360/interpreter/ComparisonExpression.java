package com.smartcity360.interpreter;

/** Non-terminal: compares two values, e.g. noise &lt;= 55. */
public class ComparisonExpression implements Expression {

    public enum Operator {
        LT("<"), LE("<="), GT(">"), GE(">="), EQ("=="), NE("!=");

        private final String symbol;

        Operator(String symbol) {
            this.symbol = symbol;
        }

        public String symbol() {
            return symbol;
        }

        public static Operator fromSymbol(String s) {
            if (s.equals("=")) {
                return EQ;
            }
            for (Operator op : values()) {
                if (op.symbol.equals(s)) {
                    return op;
                }
            }
            return null;
        }
    }

    private final ValueExpression left;
    private final Operator operator;
    private final ValueExpression right;

    public ComparisonExpression(ValueExpression left, Operator operator, ValueExpression right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    @Override
    public boolean interpret(Context context) {
        double l = left.evaluate(context);
        double r = right.evaluate(context);
        return switch (operator) {
            case LT -> l < r;
            case LE -> l <= r;
            case GT -> l > r;
            case GE -> l >= r;
            case EQ -> l == r;
            case NE -> l != r;
        };
    }

    @Override
    public String toString() {
        return "(" + left + " " + operator.symbol() + " " + right + ")";
    }
}
