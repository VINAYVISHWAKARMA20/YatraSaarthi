package com.sih.touristsafety.ui;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sih.touristsafety.R;
import com.sih.touristsafety.db.SafetyDbHelper;
import com.sih.touristsafety.model.JourneyState;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioListener;
import com.sih.touristsafety.state.ScenarioManager;

public class SimulatorFragment extends Fragment implements ScenarioListener {

    private TextView tvSimLiveState;
    private TextView tvSimNote;
    private RecyclerView rvSimRecords;
    private TimelineAdapter timelineAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_simulator, container, false);

        tvSimLiveState = view.findViewById(R.id.tv_sim_live_state);
        tvSimNote = view.findViewById(R.id.tv_sim_note);
        rvSimRecords = view.findViewById(R.id.rv_sim_records);

        if (rvSimRecords != null) {
            rvSimRecords.setLayoutManager(new LinearLayoutManager(getContext()));
            timelineAdapter = new TimelineAdapter(ScenarioManager.getInstance().getSession().getTimeline());
            rvSimRecords.setAdapter(timelineAdapter);
        }

        // Safety Check Quick Action Buttons
        Button btnActSafe = view.findViewById(R.id.btn_sim_act_safe);
        Button btnActPlans = view.findViewById(R.id.btn_sim_act_plans);
        Button btnActHelp = view.findViewById(R.id.btn_sim_act_help);

        if (btnActSafe != null) {
            btnActSafe.setOnClickListener(v -> {
                ScenarioManager.getInstance().respondSafeFromPopup();
                if (getContext() != null) {
                    SafetyDbHelper.getInstance(getContext()).insertRecord("NOW", "Tourist confirmed I'M SAFE", "WATCH", 32, "Safety Check Response");
                }
                Toast.makeText(getContext(), "Record Saved in SQLite: Tourist confirmed I'M SAFE", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnActPlans != null) {
            btnActPlans.setOnClickListener(v -> {
                RoutePlanningDialog dialog = new RoutePlanningDialog(requireContext());
                dialog.show();
            });
        }

        if (btnActHelp != null) {
            btnActHelp.setOnClickListener(v -> {
                ScenarioManager.getInstance().respondNeedHelpFromPopup();
                if (getContext() != null) {
                    SafetyDbHelper.getInstance(getContext()).insertRecord("NOW", "🚨 EMERGENCY SOS DISPATCHED", "CONFIRMED INCIDENT", 95, "SOS Alert from Simulator");
                }
                Toast.makeText(getContext(), "🚨 EMERGENCY SOS RECORD SAVED & DISPATCHED!", Toast.LENGTH_LONG).show();
            });
        }

        // Scenario Trigger Buttons
        Button btnNormal = view.findViewById(R.id.btn_sim_normal);
        Button btnDeviation = view.findViewById(R.id.btn_sim_deviation);
        Button btnGeoFence = view.findViewById(R.id.btn_sim_geofence);
        Button btnInactivity = view.findViewById(R.id.btn_sim_inactivity);
        Button btnMissCheckpoint = view.findViewById(R.id.btn_sim_miss_checkpoint);
        Button btnWeather = view.findViewById(R.id.btn_sim_weather);
        Button btnNoResponse = view.findViewById(R.id.btn_sim_no_response);
        Button btnSmsBackup = view.findViewById(R.id.btn_sim_sms_backup);
        Button btnSos = view.findViewById(R.id.btn_sim_sos);
        Button btnReset = view.findViewById(R.id.btn_sim_reset);

        if (btnNormal != null) btnNormal.setOnClickListener(v -> ScenarioManager.getInstance().triggerNormalJourney());
        if (btnDeviation != null) btnDeviation.setOnClickListener(v -> ScenarioManager.getInstance().triggerRouteDeviation());
        if (btnGeoFence != null) btnGeoFence.setOnClickListener(v -> ScenarioManager.getInstance().triggerGeoFenceBreach());
        if (btnInactivity != null) btnInactivity.setOnClickListener(v -> ScenarioManager.getInstance().triggerInactivity());
        if (btnMissCheckpoint != null) btnMissCheckpoint.setOnClickListener(v -> ScenarioManager.getInstance().triggerMissCheckpoint());
        if (btnWeather != null) btnWeather.setOnClickListener(v -> ScenarioManager.getInstance().triggerSevereWeather());
        if (btnNoResponse != null) btnNoResponse.setOnClickListener(v -> ScenarioManager.getInstance().triggerNoResponse());

        if (btnSmsBackup != null) {
            btnSmsBackup.setOnClickListener(v -> {
                TouristSession session = ScenarioManager.getInstance().getSession();
                String payload = session.generateSmsBackupPayload();
                new AlertDialog.Builder(requireContext())
                        .setTitle("📶 Offline Low-Network SMS Payload")
                        .setMessage("Compressed SMS Payload for Zero-Internet Emergency Response:\n\n" + payload + "\n\nAuto-sent to Emergency Helpline 112.")
                        .setPositiveButton("COPY PAYLOAD", (d, w) -> Toast.makeText(getContext(), "SMS Payload Copied!", Toast.LENGTH_SHORT).show())
                        .setNegativeButton("CLOSE", null)
                        .show();
            });
        }

        if (btnSos != null) btnSos.setOnClickListener(v -> ScenarioManager.getInstance().triggerSOS());
        if (btnReset != null) btnReset.setOnClickListener(v -> ScenarioManager.getInstance().triggerNormalJourney());

        ScenarioManager.getInstance().addListener(this);
        updateUi(ScenarioManager.getInstance().getSession());

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ScenarioManager.getInstance().removeListener(this);
    }

    private void updateUi(TouristSession session) {
        if (session == null || getContext() == null) return;

        JourneyState state = session.getCurrentState();
        tvSimLiveState.setText("State: " + state.getLabel() + " | JRI: " + String.format("%02d", session.getJri()));
        tvSimLiveState.setTextColor(Color.parseColor(state.getColorHex()));

        String note = session.getStatusReasonNote();
        tvSimNote.setText(note != null && !note.isEmpty() ? note : "Normal journey tracking active");

        if (timelineAdapter != null) {
            timelineAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onScenarioChanged(TouristSession session, String scenarioAction) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> updateUi(session));
        }
    }

    @Override
    public void onRequestSafetyPopup() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                SafetyPopupDialog dialog = new SafetyPopupDialog(requireContext());
                dialog.show();
            });
        }
    }
}
