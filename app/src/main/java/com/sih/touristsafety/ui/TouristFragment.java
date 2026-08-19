package com.sih.touristsafety.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sih.touristsafety.R;
import com.sih.touristsafety.db.SafetyDbHelper;
import com.sih.touristsafety.model.JourneyState;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioListener;
import com.sih.touristsafety.state.ScenarioManager;
import com.sih.touristsafety.view.RouteMapView;

public class TouristFragment extends Fragment implements ScenarioListener {

    private TextView tvSessionId;
    private TextView tvStatusBadge;
    private TextView tvJriLabel;
    private ProgressBar pbJri;

    private TextView tvJourneyTitle;
    private TextView tvStartedTime;
    private TextView tvExpectedArrival;
    private TextView tvNextCheckpoint;
    private TextView tvNextEta;

    private TextView tvLastSafePoint;
    private TextView tvLastSafeTime;

    private TextView tvBattery;
    private TextView tvNetwork;
    private TextView tvGps;

    private RouteMapView mapView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tourist, container, false);

        tvSessionId = view.findViewById(R.id.tv_session_id);
        tvStatusBadge = view.findViewById(R.id.tv_status_badge);
        tvJriLabel = view.findViewById(R.id.tv_jri_label);
        pbJri = view.findViewById(R.id.pb_jri);

        tvJourneyTitle = view.findViewById(R.id.tv_journey_title);
        tvStartedTime = view.findViewById(R.id.tv_started_time);
        tvExpectedArrival = view.findViewById(R.id.tv_expected_arrival);
        tvNextCheckpoint = view.findViewById(R.id.tv_next_checkpoint);
        tvNextEta = view.findViewById(R.id.tv_next_eta);

        tvLastSafePoint = view.findViewById(R.id.tv_last_safe_point);
        tvLastSafeTime = view.findViewById(R.id.tv_last_safe_time);

        tvBattery = view.findViewById(R.id.tv_battery);
        tvNetwork = view.findViewById(R.id.tv_network);
        tvGps = view.findViewById(R.id.tv_gps);

        mapView = view.findViewById(R.id.map_view);

        Button btnChangeRoute = view.findViewById(R.id.btn_change_route);
        if (btnChangeRoute != null) {
            btnChangeRoute.setOnClickListener(v -> {
                RoutePlanningDialog dialog = new RoutePlanningDialog(requireContext());
                dialog.show();
            });
        }

        Button btnEmergencyQr = view.findViewById(R.id.btn_emergency_qr);
        if (btnEmergencyQr != null) {
            btnEmergencyQr.setOnClickListener(v -> {
                EmergencyQrDialog dialog = new EmergencyQrDialog(requireContext());
                dialog.show();
            });
        }

        Button btnCall112 = view.findViewById(R.id.btn_call_112);
        if (btnCall112 != null) {
            btnCall112.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:112"));
                startActivity(intent);
            });
        }

        Button btnCall108 = view.findViewById(R.id.btn_call_108);
        if (btnCall108 != null) {
            btnCall108.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:108"));
                startActivity(intent);
            });
        }

        Button btnSos = view.findViewById(R.id.btn_sos);
        if (btnSos != null) {
            btnSos.setOnClickListener(v -> {
                ScenarioManager.getInstance().triggerSOS();
                if (getContext() != null) {
                    SafetyDbHelper.getInstance(getContext()).insertRecord("NOW", "🚨 SOS BUTTON PRESSED BY TOURIST", "CONFIRMED INCIDENT", 95, "Direct Tourist SOS Trigger");
                }
                Toast.makeText(getContext(), "🚨 EMERGENCY SOS ALERT DISPATCHED TO COMMAND CENTER!", Toast.LENGTH_LONG).show();
            });
        }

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

        tvSessionId.setText("Session ID: " + session.getSessionId());

        JourneyState state = session.getCurrentState();
        tvStatusBadge.setText(state.getLabel());
        tvStatusBadge.setTextColor(Color.parseColor(state.getColorHex()));

        if (state == JourneyState.SAFE) {
            tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_safe);
        } else if (state == JourneyState.WATCH) {
            tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_watch);
        } else if (state == JourneyState.ELEVATED_RISK) {
            tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_elevated);
        } else if (state == JourneyState.POTENTIAL_INCIDENT) {
            tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_potential);
        } else if (state == JourneyState.CONFIRMED_INCIDENT) {
            tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_confirmed);
        }

        tvJriLabel.setText(String.format("Journey Risk Index: %02d / 100", session.getJri()));
        pbJri.setProgress(session.getJri());

        tvJourneyTitle.setText("Journey: " + session.getRoute());
        tvStartedTime.setText(session.getStartTime());
        tvExpectedArrival.setText(session.getExpectedArrival());
        tvNextCheckpoint.setText(session.getNextCheckpoint());
        tvNextEta.setText(session.getNextCheckpointEta());

        tvLastSafePoint.setText(session.getLastSafePoint());
        tvLastSafeTime.setText("Reached at " + session.getLastSafeTime());

        tvBattery.setText("Battery: " + session.getBatteryPercent() + "%");
        tvNetwork.setText("Network: " + session.getNetworkState());
        tvGps.setText("GPS Accuracy: " + session.getGpsAccuracy());

        if (mapView != null) {
            mapView.updateState(session);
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
