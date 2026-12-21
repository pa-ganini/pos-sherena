package com.orion.event;

import org.springframework.context.ApplicationEvent;

public class DataChangedEvent extends ApplicationEvent {

    public enum Type {
        PRODUCT,
        CATEGORY,
        TRANSACTION
    }

    private final Type type;

    public DataChangedEvent(Object source, Type type) {
        super(source);
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}