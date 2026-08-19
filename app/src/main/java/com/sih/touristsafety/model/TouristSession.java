package com.sih.touristsafety.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TouristSession {
    private String sessionId = "SES-8271";
    private String touristName = "Code Catalysts";
    private String touristId = "TCRED-8893";
    private String credentialStatus = "VERIFIED";
    private String emergencyContact = "+91 98765 43210";

    private String route = "Shillong → Nongriat";
    private String startTime = "09:00 AM";
    private String expectedArrival = "05:30 PM";
    private String nextCheckpoint = "Checkpoint B";
    private String nextCheckpointEta = "02:30 PM";

    private String lastSafePoint = "Checkpoint A";
    private String lastSafeTime = "11:42 AM";

    private int batteryPercent = 72;
    private String networkState = "4G";
    private String gpsAccuracy = "12 m";

    private JourneyState currentState = JourneyState.SAFE;
    private int jri = 8;
    private boolean isDeviated = false;
    private boolean isGeoFenceBreached = false;
    private String weatherAlert = "Normal";
    private double weatherMultiplier = 1.0;
    private String statusReasonNote = "";

    private final List<String> riskReasons = new ArrayList<>();
    private final List<TimelineEvent> timeline = new ArrayList<>();
    private final List<String> checkpointsList = new ArrayList<>();

    public TouristSession() {
        resetToNormal();
    }

    public void resetToNormal() {
        this.touristName = "Code Catalysts";
        this.currentState = JourneyState.SAFE;
        this.jri = 8;
        this.isDeviated = false;
        this.isGeoFenceBreached = false;
        this.batteryPercent = 72;
        this.networkState = "4G";
        this.gpsAccuracy = "12 m";
        this.weatherAlert = "Normal";
        this.weatherMultiplier = 1.0;
        this.statusReasonNote = "";

        this.riskReasons.clear();
        this.timeline.clear();
        this.timeline.add(new TimelineEvent("09:00 AM", "Safety Session started", "SAFE"));
        this.timeline.add(new TimelineEvent("11:42 AM", "Checkpoint A verified", "SAFE"));

        this.checkpointsList.clear();
        this.checkpointsList.add("Checkpoint A");
        this.checkpointsList.add("Checkpoint B");
        this.checkpointsList.add("Checkpoint C");
    }

    public void addTimelineRecord(String description, String stateLabel) {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        this.timeline.add(0, new TimelineEvent(currentTime, description, stateLabel));
    }

    public String generateSmsBackupPayload() {
        return "YATRA_SOS|" + touristId + "|" + touristName.replaceAll(" ", "_") + "|LAT:25.2754,LON:91.6842|JRI:" + jri + "|BATT:" + batteryPercent + "%|HELP:112";
    }

    // Getters and Setters
    public String getSessionId() { return sessionId; }
    public String getTouristName() { return touristName; }
    public void setTouristName(String name) { this.touristName = name; }

    public String getTouristId() { return touristId; }
    public String getCredentialStatus() { return credentialStatus; }
    public String getEmergencyContact() { return emergencyContact; }
    
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getExpectedArrival() { return expectedArrival; }
    public void setExpectedArrival(String expectedArrival) { this.expectedArrival = expectedArrival; }

    public String getNextCheckpoint() { return nextCheckpoint; }
    public void setNextCheckpoint(String nextCheckpoint) { this.nextCheckpoint = nextCheckpoint; }

    public String getNextCheckpointEta() { return nextCheckpointEta; }
    public void setNextCheckpointEta(String nextCheckpointEta) { this.nextCheckpointEta = nextCheckpointEta; }

    public String getLastSafePoint() { return lastSafePoint; }
    public String getLastSafeTime() { return lastSafeTime; }

    public int getBatteryPercent() { return batteryPercent; }
    public void setBatteryPercent(int batteryPercent) { this.batteryPercent = batteryPercent; }

    public String getNetworkState() { return networkState; }
    public void setNetworkState(String networkState) { this.networkState = networkState; }

    public String getGpsAccuracy() { return gpsAccuracy; }
    public void setGpsAccuracy(String gpsAccuracy) { this.gpsAccuracy = gpsAccuracy; }

    public JourneyState getCurrentState() { return currentState; }
    public void setCurrentState(JourneyState currentState) { this.currentState = currentState; }

    public int getJri() { return jri; }
    public void setJri(int jri) { this.jri = jri; }

    public boolean isDeviated() { return isDeviated; }
    public void setDeviated(boolean deviated) { isDeviated = deviated; }

    public boolean isGeoFenceBreached() { return isGeoFenceBreached; }
    public void setGeoFenceBreached(boolean geoFenceBreached) { isGeoFenceBreached = geoFenceBreached; }

    public String getWeatherAlert() { return weatherAlert; }
    public void setWeatherAlert(String weatherAlert) { this.weatherAlert = weatherAlert; }

    public double getWeatherMultiplier() { return weatherMultiplier; }
    public void setWeatherMultiplier(double weatherMultiplier) { this.weatherMultiplier = weatherMultiplier; }

    public String getStatusReasonNote() { return statusReasonNote; }
    public void setStatusReasonNote(String statusReasonNote) { this.statusReasonNote = statusReasonNote; }

    public List<String> getRiskReasons() { return riskReasons; }
    public List<TimelineEvent> getTimeline() { return timeline; }

    public List<String> getCheckpointsList() { return checkpointsList; }
    public void addCheckpoint(String checkpoint) {
        if (checkpoint != null && !checkpoint.trim().isEmpty() && !checkpointsList.contains(checkpoint.trim())) {
            checkpointsList.add(checkpoint.trim());
        }
    }
}
