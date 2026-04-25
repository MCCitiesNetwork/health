package com.minecraftcitiesnetwork.health.utils.model;

import javax.annotation.Nonnull;

public enum ComparisonOperator {

    GREATER_THAN(">"),
    GREATER_THAN_OR_EQUAL(">="),
    EQUAL("="),
    LESS_THAN("<"),
    LESS_THAN_OR_EQUAL("<");
    private final String operator;

    ComparisonOperator(String operator) {
        this.operator = operator;
    }

    public @Nonnull String operator() {
        return this.operator;
    }

}
