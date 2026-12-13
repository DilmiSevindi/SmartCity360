package com.smartcity360.interpreter;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Client-side helper: turns DSL text into an abstract syntax tree of
 * Expression objects (the Interpreter pattern itself does not prescribe
 * parsing, so a small recursive-descent parser does it).
 *
 * Grammar (lowest to highest precedence):
 * <pre>
 *   rule       := orRule
 *   orRule     := andRule ( "OR" andRule )*
 *   andRule    := notRule ( "AND" notRule )*
 *   notRule    := "NOT" notRule | primary
 *   primary    := "(" rule ")" | comparison | between
 *   comparison := value ( "&lt;" | "&lt;=" | "&gt;" | "&gt;=" | "==" | "=" | "!=" ) value
 *   between    := value "BETWEEN" value "AND" value
 *   value      := NUMBER | IDENTIFIER
 * </pre>
 */
public final class RuleParser {

    private static final Pattern TOKEN = Pattern.compile(
            "\\s*(<=|>=|!=|==|<|>|=|\\(|\\)|[A-Za-z_][A-Za-z0-9_]*|\\d+(?:\\.\\d+)?)");
    private static final Set<String> KEYWORDS = Set.of("AND", "OR", "NOT", "BETWEEN");

    private final List<String> tokens;
    private int pos;

    private RuleParser(String source) {
        this.tokens = tokenize(source);
    }

    public static Expression parse(String source) {
        RuleParser parser = new RuleParser(source);
        Expression rule = parser.parseOr();
        if (parser.pos < parser.tokens.size()) {
            throw new PolicyParseException("Unexpected token '" + parser.tokens.get(parser.pos) + "'");
        }
        return rule;
    }

    // ---- grammar rules ----

    private Expression parseOr() {
        Expression left = parseAnd();
        while (isKeyword(peek(), "OR")) {
            pos++;
            left = new OrExpression(left, parseAnd());
        }
        return left;
    }

    private Expression parseAnd() {
        Expression left = parseNot();
        while (isKeyword(peek(), "AND")) {
            pos++;
            left = new AndExpression(left, parseNot());
        }
        return left;
    }

    private Expression parseNot() {
        if (isKeyword(peek(), "NOT")) {
            pos++;
            return new NotExpression(parseNot());
        }
        return parsePrimary();
    }

    private Expression parsePrimary() {
        if ("(".equals(peek())) {
            pos++;
            Expression inner = parseOr();
            if (!")".equals(peek())) {
                throw new PolicyParseException("Expected ')' but found " + describe(peek()));
            }
            pos++;
            return inner;
        }
        ValueExpression left = parseValue();
        if (isKeyword(peek(), "BETWEEN")) {
            pos++;
            ValueExpression low = parseValue();
            if (!isKeyword(peek(), "AND")) {
                throw new PolicyParseException("Expected AND after BETWEEN <low> but found " + describe(peek()));
            }
            pos++;
            ValueExpression high = parseValue();
            return new BetweenExpression(left, low, high);
        }
        ComparisonExpression.Operator op = peek() == null ? null : ComparisonExpression.Operator.fromSymbol(peek());
        if (op == null) {
            throw new PolicyParseException("Expected a comparison operator or BETWEEN but found " + describe(peek()));
        }
        pos++;
        return new ComparisonExpression(left, op, parseValue());
    }

    private ValueExpression parseValue() {
        String t = peek();
        if (t == null) {
            throw new PolicyParseException("Unexpected end of rule");
        }
        pos++;
        if (Character.isDigit(t.charAt(0))) {
            return new NumberExpression(Double.parseDouble(t));
        }
        if (Character.isLetter(t.charAt(0)) || t.charAt(0) == '_') {
            if (KEYWORDS.contains(t.toUpperCase())) {
                throw new PolicyParseException("Keyword '" + t + "' cannot be used as a value");
            }
            return new VariableExpression(t);
        }
        throw new PolicyParseException("Expected a number or variable but found '" + t + "'");
    }

    // ---- helpers ----

    private String peek() {
        return pos < tokens.size() ? tokens.get(pos) : null;
    }

    private static boolean isKeyword(String token, String keyword) {
        return token != null && token.equalsIgnoreCase(keyword);
    }

    private static String describe(String token) {
        return token == null ? "end of rule" : "'" + token + "'";
    }

    private static List<String> tokenize(String source) {
        List<String> out = new ArrayList<>();
        Matcher m = TOKEN.matcher(source);
        int p = 0;
        while (p < source.length()) {
            if (source.substring(p).isBlank()) {
                break;
            }
            m.region(p, source.length());
            if (!m.lookingAt()) {
                throw new PolicyParseException("Unexpected character '" + source.charAt(p) + "' at position " + p);
            }
            out.add(m.group(1));
            p = m.end();
        }
        return out;
    }
}
