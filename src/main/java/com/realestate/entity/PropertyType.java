package com.realestate.entity;

/**
 * Типы недвижимости.
 */
public enum PropertyType {
    APARTMENT("Квартира"),
    HOUSE("Дом"),
    LAND("Участок");

    private final String displayName;

    PropertyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
