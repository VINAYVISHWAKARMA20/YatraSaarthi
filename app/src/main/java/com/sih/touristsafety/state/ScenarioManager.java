package com.sih.touristsafety.state;

import com.sih.touristsafety.model.JourneyState;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.util.SirenSoundManager;

import java.util.ArrayList;
import java.util.List;

public class ScenarioManager {

    private static ScenarioManager instance;
    private final TouristSession session;
    private final List<ScenarioListener> listeners;

    private ScenarioManager() {
        session = new TouristSession();
        listeners = new ArrayList<>();
    }

    public static synchronized ScenarioManager getInstance() {
        if (instance == null) {
            instance = new ScenarioManager();
        }
        return instance;
    }

    public TouristSession getSession() {
        return session;
    }

    public void addListener(ScenarioListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(ScenarioListener listener) {
        listeners.remove(listener);
    }

    public void notifyListeners(String scenarioAction) {
        for (ScenarioListener listener : new ArrayList<>(listeners)) {
            listener.onScenarioChanged(session, scenarioAction);
        }
    }

    public void notifyRouteUpdated() {
        notifyListeners("Route Updated");
    }

    private void notifyPopupRequested() {
        for (ScenarioListener listener : new ArrayList<>(listeners)) {
            listener.onRequestSafetyPopup();
        }
    }

    // --- SCENARIOS & RECORD KEEPING ---

    public void triggerNormalJourney() {
        SirenSoundManager.stopSiren();
        session.resetToNormal();
        session.addTimelineRecord("Normal Journey verified - Safe progress", "SAFE");
        notifyListeners("Normal Journey");
    }

    public void triggerRouteDeviation() {
        SirenSoundManager.stopSiren();
        session.setCurrentState(JourneyState.WATCH);
        session.setJri(32);
        session.setDeviated(true);
        session.getRiskReasons().clear();
        session.getRiskReasons().add("Persistent Route Deviation +24");
        session.setStatusReasonNote("Deviation confirmed across 3 valid GPS samples");
        session.addTimelineRecord("GPS Alert: Route deviation detected (+24 JRI)", "WATCH");
        notifyListeners("Route Deviation");
    }

    public void triggerGeoFenceBreach() {
        SirenSoundManager.stopSiren();
        session.setCurrentState(JourneyState.ELEVATED_RISK);
        session.setJri(84);
        session.setDeviated(true);
        session.setGeoFenceBreached(true);
        session.getRiskReasons().clear();
        session.getRiskReasons().add("Geo-Fence Breach: Entered Restricted Landslide Danger Zone (+28 JRI)");
        session.getRiskReasons().add("Persistent Route Deviation (+24 JRI)");
        session.setStatusReasonNote("⚠️ WARNING: Tourist breached geo-fence into high-risk landslide zone!");
        session.addTimelineRecord("⚠️ Geo-Fence Breach Alert: Entered restricted hazard zone (+28 JRI)", "ELEVATED RISK");
        notifyListeners("Geo-Fence Breach");
    }

    public void triggerInactivity() {
        SirenSoundManager.stopSiren();
        session.setCurrentState(JourneyState.ELEVATED_RISK);
        session.setJri(47);
        session.setDeviated(true);
        session.getRiskReasons().clear();
        session.getRiskReasons().add("Persistent Route Deviation +24");
        session.getRiskReasons().add("Prolonged Inactivity +15");
        session.setStatusReasonNote("Prolonged inactivity detected for over 45 minutes");
        session.addTimelineRecord("Inactivity Alert: Motionless > 45 mins (+15 JRI)", "ELEVATED RISK");
        notifyListeners("Inactivity");
    }

    public void triggerMissCheckpoint() {
        SirenSoundManager.stopSiren();
        session.setCurrentState(JourneyState.ELEVATED_RISK);
        session.setJri(63);
        session.setDeviated(true);
        session.getRiskReasons().clear();
        session.getRiskReasons().add("Persistent Route Deviation +24");
        session.getRiskReasons().add("Prolonged Inactivity +15");
        session.getRiskReasons().add("Checkpoint Delay +16");
        session.setStatusReasonNote("Checkpoint B missed at expected arrival window");
        session.addTimelineRecord("Checkpoint Alert: Missed Checkpoint B window (+16 JRI)", "ELEVATED RISK");
        
        notifyListeners("Miss Checkpoint");
        notifyPopupRequested();
    }

    public void triggerSevereWeather() {
        session.setWeatherMultiplier(1.15);
        session.setWeatherAlert("Severe Weather Alert: Heavy Rainfall");
        
        if (session.getJri() < 70) {
            session.setJri(70);
        }
        session.setStatusReasonNote("Regional Weather Alert: Severe (Context Multiplier ×1.15)");
        session.addTimelineRecord("Weather Alert: Regional Heavy Rainfall multiplier applied (×1.15)", "ELEVATED RISK");
        notifyListeners("Severe Weather");
    }

    public void triggerNoResponse() {
        session.setCurrentState(JourneyState.POTENTIAL_INCIDENT);
        session.setJri(78);
        session.setDeviated(true);
        session.setBatteryPercent(18);
        session.setNetworkState("Weak / SMS Fallback");
        session.getRiskReasons().clear();
        session.getRiskReasons().add("Persistent Route Deviation +24");
        session.getRiskReasons().add("Prolonged Inactivity +15");
        session.getRiskReasons().add("Missed Checkpoint +16");
        session.getRiskReasons().add("Connectivity / device concern +8");
        session.getRiskReasons().add("Weather Context ×1.15");
        session.getRiskReasons().add("Safety verification unanswered");
        session.setStatusReasonNote("Safety verification unanswered - Low network SMS backup active");
        session.addTimelineRecord("Safety Check Timeout: Unanswered - Offline SMS payload ready", "POTENTIAL INCIDENT");
        notifyListeners("No Response");
    }

    public void triggerSOS() {
        SirenSoundManager.playEmergencySiren();
        session.setCurrentState(JourneyState.CONFIRMED_INCIDENT);
        session.setJri(95);
        session.setStatusReasonNote("EVENT ALERT: High priority tourist SOS triggered!");
        session.addTimelineRecord("🚨 EMERGENCY SOS DISPATCHED BY TOURIST!", "CONFIRMED INCIDENT");
        notifyListeners("SOS");
    }

    // Modal responses with persistent record saving
    public void respondSafeFromPopup() {
        SirenSoundManager.stopSiren();
        session.setCurrentState(JourneyState.WATCH);
        session.setJri(32);
        session.setStatusReasonNote("Tourist responded: I'M SAFE");
        session.addTimelineRecord("Safety Response: Tourist confirmed I'M SAFE - Status reset to WATCH", "WATCH");
        notifyListeners("Popup Response Safe");
    }

    public void respondPlansChangedFromPopup() {
        SirenSoundManager.stopSiren();
        session.setStatusReasonNote("Tourist responded: PLANS CHANGED");
        session.addTimelineRecord("Safety Response: Tourist reported PLANS CHANGED - Route updated", "WATCH");
        notifyListeners("Popup Response Plans Changed");
    }

    public void respondNeedHelpFromPopup() {
        session.addTimelineRecord("Safety Response: Tourist tapped NEED HELP from Safety Verification", "CONFIRMED INCIDENT");
        triggerSOS();
    }
}
