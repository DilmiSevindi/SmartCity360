package com.smartcity360.decorator;

/**
 * Component interface (Decorator pattern, Part A).
 * Anything that can push a payload onto the network is a DataStream,
 * whether it is the raw meter or a meter wrapped in security layers.
 */
public interface DataStream {

    /** Sends the payload and returns what actually goes "on the wire". */
    String transmit(String data);

    /** Human-readable description of the layers, outermost first. */
    String describe();
}
