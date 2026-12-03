package com.example.autoclicker.client;

import java.util.Locale;

/** The mouse button the autoclicker emulates. */
public enum ClickButton {
    LEFT,
    RIGHT;

    /** Lower-case name used by the command and the config file. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** @return the matching button, or {@code null} if the name is unknown. */
    public static ClickButton byName(String name) {
        if (name == null) {
            return null;
        }
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "left" -> LEFT;
            case "right" -> RIGHT;
            default -> null;
        };
    }
}
