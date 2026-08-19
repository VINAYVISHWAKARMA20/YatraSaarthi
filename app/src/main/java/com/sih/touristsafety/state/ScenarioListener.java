package com.sih.touristsafety.state;

import com.sih.touristsafety.model.TouristSession;

public interface ScenarioListener {
    void onScenarioChanged(TouristSession session, String scenarioAction);
    void onRequestSafetyPopup();
}
