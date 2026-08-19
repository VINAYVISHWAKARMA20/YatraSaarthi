package com.sih.touristsafety.model;

public class TimelineEvent {
    private final String time;
    private final String description;
    private final String stateLabel;

    public TimelineEvent(String time, String description, String stateLabel) {
        this.time = time;
        this.description = description;
        this.stateLabel = stateLabel;
    }

    public String getTime() {
        return time;
    }

    public String getDescription() {
        return description;
    }

    public String getStateLabel() {
        return stateLabel;
    }
}
