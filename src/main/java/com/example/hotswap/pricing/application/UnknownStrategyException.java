package com.example.hotswap.pricing.application;

public class UnknownStrategyException extends RuntimeException {

    public UnknownStrategyException(final String name) {
        super("Unknown pricing strategy: " + name);
    }
}
