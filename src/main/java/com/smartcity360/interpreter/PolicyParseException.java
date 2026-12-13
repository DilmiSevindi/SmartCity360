package com.smartcity360.interpreter;

/** Thrown when a policy written in the city DSL is not valid. */
public class PolicyParseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PolicyParseException(String message) {
        super(message);
    }
}
