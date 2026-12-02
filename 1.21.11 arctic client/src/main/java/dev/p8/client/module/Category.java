package dev.p8.client.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    UTILITY("Utility"),
    VISUAL("Visual"),
    HUD("HUD"),
    CLIENT("Client");

    public final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }
}
