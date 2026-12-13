package com.freshmart.order.builder;

import java.util.Collections;
import java.util.List;

/** Thrown by {@link OrderBuilder#build()} when one or more order rules are violated. */
public class OrderValidationException extends RuntimeException {

    private final List<String> errors;

    public OrderValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = Collections.unmodifiableList(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
