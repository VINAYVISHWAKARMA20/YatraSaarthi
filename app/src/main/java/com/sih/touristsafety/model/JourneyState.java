package com.sih.touristsafety.model;

public enum JourneyState {
    SAFE("SAFE", "#059669", "#D1FAE5"),
    WATCH("WATCH", "#D97706", "#FEF3C7"),
    ELEVATED_RISK("ELEVATED RISK", "#EA580C", "#FFEDD5"),
    POTENTIAL_INCIDENT("POTENTIAL INCIDENT", "#DC2626", "#FEE2E2"),
    CONFIRMED_INCIDENT("CONFIRMED INCIDENT", "#B91C1C", "#FCA5A5");

    private final String label;
    private final String colorHex;
    private final String bgHex;

    JourneyState(String label, String colorHex, String bgHex) {
        this.label = label;
        this.colorHex = colorHex;
        this.bgHex = bgHex;
    }

    public String getLabel() {
        return label;
    }

    public String getColorHex() {
        return colorHex;
    }

    public String getBgHex() {
        return bgHex;
    }
}
