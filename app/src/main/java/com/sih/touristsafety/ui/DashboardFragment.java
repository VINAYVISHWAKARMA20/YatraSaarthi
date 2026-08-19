package com.sih.touristsafety.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sih.touristsafety.R;
import com.sih.touristsafety.model.JourneyState;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioListener;
import com.sih.touristsafety.state.ScenarioManager;

import java.util.List;

public class DashboardFragment extends Fragment implements ScenarioListener {

    private TextView tvDashTouristName;
    private TextView tvDashJourney;
    private TextView tvDashJri;
    private TextView tvDashState;
    private TextView tvDashSync;

    private View panelIncidentQueue;
    private TextView tvQueueStateBadge;
    private TextView tvQueueTourist;
    private TextView tvQueueJri;
    private TextView tvQueueReasons;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvDashTouristName = view.findViewById(R.id.tv_dash_tourist_name);
        tvDashJourney = view.findViewById(R.id.tv_dash_journey);
        tvDashJri = view.findViewById(R.id.tv_dash_jri);
        tvDashState = view.findViewById(R.id.tv_dash_state);
        tvDashSync = view.findViewById(R.id.tv_dash_sync);

        panelIncidentQueue = view.findViewById(R.id.panel_incident_queue);
        tvQueueStateBadge = view.findViewById(R.id.tv_queue_state_badge);
        tvQueueTourist = view.findViewById(R.id.tv_queue_tourist);
        tvQueueJri = view.findViewById(R.id.tv_queue_jri);
        tvQueueReasons = view.findViewById(R.id.tv_queue_reasons);
        Button btnViewIncident = view.findViewById(R.id.btn_view_incident);

        btnViewIncident.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), IncidentDetailActivity.class);
            startActivity(intent);
        });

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

        tvDashTouristName.setText(session.getTouristName());
        tvDashJourney.setText("Nongriat Trail");
        tvDashJri.setText(String.format("%02d", session.getJri()));

        JourneyState state = session.getCurrentState();
        tvDashState.setText(state.getLabel());
        tvDashState.setTextColor(Color.parseColor(state.getColorHex()));
        tvDashSync.setText("Now");

        panelIncidentQueue.setVisibility(View.VISIBLE);
        tvQueueStateBadge.setText(state.getLabel());
        tvQueueStateBadge.setTextColor(Color.parseColor(state.getColorHex()));

        if (state == JourneyState.SAFE) {
            tvQueueStateBadge.setBackgroundResource(R.drawable.bg_badge_safe);
        } else if (state == JourneyState.WATCH) {
            tvQueueStateBadge.setBackgroundResource(R.drawable.bg_badge_watch);
        } else if (state == JourneyState.ELEVATED_RISK) {
            tvQueueStateBadge.setBackgroundResource(R.drawable.bg_badge_elevated);
        } else if (state == JourneyState.POTENTIAL_INCIDENT) {
            tvQueueStateBadge.setBackgroundResource(R.drawable.bg_badge_potential);
        } else if (state == JourneyState.CONFIRMED_INCIDENT) {
            tvQueueStateBadge.setBackgroundResource(R.drawable.bg_badge_confirmed);
        }

        tvQueueTourist.setText("Tourist: " + session.getTouristName() + "  |  Credential: " + session.getCredentialStatus());
        tvQueueJri.setText("Journey Risk Index: " + String.format("%02d", session.getJri()) + " / 100");

        List<String> reasons = session.getRiskReasons();
        if (reasons.isEmpty()) {
            tvQueueReasons.setText("• Normal journey progress verified\n• All checkpoints on schedule");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String r : reasons) {
                sb.append("• ").append(r).append("\n");
            }
            tvQueueReasons.setText(sb.toString().trim());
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
