package com.smartcity360.interpreter;

/**
 * A named city policy compiled from DSL text. A policy describes the
 * COMPLIANT condition: isSatisfiedBy(...) == false means a violation.
 */
public class CityPolicy {

    private final String name;
    private final String source;
    private final Expression rule;

    public CityPolicy(String name, String source) {
        this.name = name;
        this.source = source;
        this.rule = RuleParser.parse(source);   // fails fast on invalid DSL
    }

    public boolean isSatisfiedBy(Context context) {
        return rule.interpret(context);
    }

    public String getName() {
        return name;
    }

    public String getSource() {
        return source;
    }

    /** The parsed syntax tree, fully parenthesised. */
    public String syntaxTree() {
        return rule.toString();
    }
}
