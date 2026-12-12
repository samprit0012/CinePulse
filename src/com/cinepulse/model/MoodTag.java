package com.cinepulse.model;

public enum MoodTag {
    ADRENALINE("Adrenaline", "#E63946"),
    CHILL("Chill", "#2A9D8F"),
    MIND_BENDING("Mind-Bending", "#8338EC"),
    NOSTALGIC("Nostalgic", "#F4A261"),
    FEEL_GOOD("Feel-Good", "#E9C46A");

    private final String displayName;
    private final String accentHex;

    MoodTag(String displayName, String accentHex) {
        this.displayName = displayName;
        this.accentHex = accentHex;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAccentHex() {
        return accentHex;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
