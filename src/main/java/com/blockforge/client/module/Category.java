package com.blockforge.client.module;

public enum Category {
    COMBAT("Combat", 24, 24),
    MOVEMENT("Movement", 304, 24),
    RENDER("Render", 584, 24),
    UTILITY("Utility", 864, 24);

    private final String displayName;
    private final int defaultX;
    private final int defaultY;

    Category(String displayName, int defaultX, int defaultY) {
        this.displayName = displayName;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
    }

    public String getDisplayName() { return displayName; }
    public int getDefaultX() { return defaultX; }
    public int getDefaultY() { return defaultY; }
}