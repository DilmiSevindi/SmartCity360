package com.smartcity360.decorator;

import java.util.Objects;

/**
 * Abstract decorator: implements DataStream AND holds a DataStream.
 * Every concrete layer extends this, so layers can wrap each other in any order.
 */
public abstract class StreamDecorator implements DataStream {

    protected final DataStream wrapped;

    protected StreamDecorator(DataStream wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "wrapped stream");
    }

    /** Short name of this layer, used by describe(). */
    protected abstract String layerName();

    @Override
    public String describe() {
        return layerName() + " -> " + wrapped.describe();
    }
}
