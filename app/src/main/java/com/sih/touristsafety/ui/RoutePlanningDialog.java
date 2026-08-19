package com.sih.touristsafety.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.sih.touristsafety.R;
import com.sih.touristsafety.db.SafetyDbHelper;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioManager;

import java.util.ArrayList;
import java.util.List;

public class RoutePlanningDialog extends Dialog {

    private final List<String> tempCheckpoints = new ArrayList<>();
    private TextView tvActiveCheckpoints;

    public RoutePlanningDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_route_planning);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnClose = findViewById(R.id.btn_route_close);
        EditText etOrigin = findViewById(R.id.et_origin);
        EditText etDestination = findViewById(R.id.et_destination);
        EditText etStartTime = findViewById(R.id.et_start_time);
        EditText etExpectedArrival = findViewById(R.id.et_expected_arrival);
        EditText etNewCheckpoint = findViewById(R.id.et_new_checkpoint);
        Button btnAddCheckpoint = findViewById(R.id.btn_add_checkpoint);
        tvActiveCheckpoints = findViewById(R.id.tv_active_checkpoints);
        Button btnSave = findViewById(R.id.btn_save_route);

        TouristSession session = ScenarioManager.getInstance().getSession();
        if (session != null) {
            String[] parts = session.getRoute().split("→");
            if (parts.length == 2) {
                if (etOrigin != null) etOrigin.setText(parts[0].trim());
                if (etDestination != null) etDestination.setText(parts[1].trim());
            }
            if (etStartTime != null) etStartTime.setText(session.getStartTime());
            if (etExpectedArrival != null) etExpectedArrival.setText(session.getExpectedArrival());

            tempCheckpoints.clear();
            tempCheckpoints.addAll(session.getCheckpointsList());
            updateCheckpointsSummary();
        }

        if (btnClose != null) btnClose.setOnClickListener(v -> dismiss());

        if (btnAddCheckpoint != null) {
            btnAddCheckpoint.setOnClickListener(v -> {
                String chkName = etNewCheckpoint != null ? etNewCheckpoint.getText().toString().trim() : "";
                if (chkName.isEmpty()) {
                    Toast.makeText(getContext(), "Enter a checkpoint name", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!tempCheckpoints.contains(chkName)) {
                    tempCheckpoints.add(chkName);
                    updateCheckpointsSummary();
                    if (etNewCheckpoint != null) etNewCheckpoint.setText("");
                    Toast.makeText(getContext(), "Added: " + chkName, Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String origin = etOrigin != null ? etOrigin.getText().toString().trim() : "Shillong";
                String destination = etDestination != null ? etDestination.getText().toString().trim() : "Nongriat";
                String startTime = etStartTime != null ? etStartTime.getText().toString().trim() : "09:00 AM";
                String arrival = etExpectedArrival != null ? etExpectedArrival.getText().toString().trim() : "05:30 PM";

                if (origin.isEmpty() || destination.isEmpty()) {
                    Toast.makeText(getContext(), "Please enter origin and destination", Toast.LENGTH_SHORT).show();
                    return;
                }

                String newRoute = origin + " → " + destination;
                session.setRoute(newRoute);
                session.setStartTime(startTime);
                session.setExpectedArrival(arrival);

                if (!tempCheckpoints.isEmpty()) {
                    session.setNextCheckpoint(tempCheckpoints.get(tempCheckpoints.size() - 1));
                    session.getCheckpointsList().clear();
                    session.getCheckpointsList().addAll(tempCheckpoints);
                }

                // Save to SQLite
                SafetyDbHelper.getInstance(getContext()).updateActiveRoute(origin, destination, startTime, arrival, session.getNextCheckpoint());
                SafetyDbHelper.getInstance(getContext()).insertRecord("NOW", "Route Plan Updated: " + newRoute, session.getCurrentState().getLabel(), session.getJri(), "Checkpoints: " + tempCheckpoints.size());

                session.addTimelineRecord("Route Plan Updated: " + newRoute + " (" + tempCheckpoints.size() + " Checkpoints)", session.getCurrentState().getLabel());
                ScenarioManager.getInstance().notifyRouteUpdated();

                Toast.makeText(getContext(), "Route & Checkpoints Applied & Saved to Map!", Toast.LENGTH_SHORT).show();
                dismiss();
            });
        }
    }

    private void updateCheckpointsSummary() {
        if (tvActiveCheckpoints != null) {
            if (tempCheckpoints.isEmpty()) {
                tvActiveCheckpoints.setText("Active Checkpoints: None");
            } else {
                StringBuilder sb = new StringBuilder("Active Checkpoints: ");
                for (int i = 0; i < tempCheckpoints.size(); i++) {
                    sb.append(tempCheckpoints.get(i));
                    if (i < tempCheckpoints.size() - 1) sb.append(", ");
                }
                tvActiveCheckpoints.setText(sb.toString());
            }
        }
    }
}
