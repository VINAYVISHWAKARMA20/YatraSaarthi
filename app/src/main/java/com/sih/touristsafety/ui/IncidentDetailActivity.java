package com.sih.touristsafety.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sih.touristsafety.R;
import com.sih.touristsafety.model.TimelineEvent;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioManager;

import java.util.ArrayList;
import java.util.List;

public class IncidentDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incident_detail);

        TouristSession session = ScenarioManager.getInstance().getSession();

        TextView tvStateBadge = findViewById(R.id.tv_detail_state_badge);
        TextView tvJriBadge = findViewById(R.id.tv_detail_jri_badge);
        RecyclerView rvTimeline = findViewById(R.id.rv_timeline);
        Button btnGeneratePacket = findViewById(R.id.btn_generate_packet);

        if (session != null) {
            tvStateBadge.setText(session.getCurrentState().getLabel());
            tvJriBadge.setText(String.format("JRI %02d", session.getJri()));
        }

        // Clean Vertical Timeline Setup
        List<TimelineEvent> events = new ArrayList<>();
        events.add(new TimelineEvent("09:00", "Safety Session started", "SAFE"));
        events.add(new TimelineEvent("11:42", "Checkpoint A verified", "SAFE"));
        events.add(new TimelineEvent("02:18", "Persistent route deviation detected", "WATCH"));
        events.add(new TimelineEvent("02:20", "State changed: SAFE → WATCH", "WATCH"));
        events.add(new TimelineEvent("02:47", "Prolonged inactivity detected", "ELEVATED RISK"));
        events.add(new TimelineEvent("03:02", "Checkpoint B missed", "ELEVATED RISK"));
        events.add(new TimelineEvent("03:04", "State changed: WATCH → ELEVATED RISK", "ELEVATED RISK"));
        events.add(new TimelineEvent("03:05", "Safety verification popup sent", "ELEVATED RISK"));
        events.add(new TimelineEvent("03:10", "No response received (Timeout)", "POTENTIAL INCIDENT"));
        events.add(new TimelineEvent("03:11", "State changed: ELEVATED → POTENTIAL INCIDENT", "POTENTIAL INCIDENT"));

        rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        rvTimeline.setAdapter(new TimelineAdapter(events));

        btnGeneratePacket.setOnClickListener(v -> {
            IncidentPacketDialog dialog = new IncidentPacketDialog(this);
            dialog.show();
        });
    }
}
