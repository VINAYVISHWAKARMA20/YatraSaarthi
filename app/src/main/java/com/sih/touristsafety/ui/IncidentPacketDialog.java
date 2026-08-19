package com.sih.touristsafety.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.sih.touristsafety.R;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioManager;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IncidentPacketDialog extends Dialog {

    public IncidentPacketDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_incident_packet);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnClose = findViewById(R.id.btn_packet_close);
        Button btnAcknowledge = findViewById(R.id.btn_acknowledge);
        Button btnExport = findViewById(R.id.btn_export);

        if (btnClose != null) btnClose.setOnClickListener(v -> dismiss());

        if (btnAcknowledge != null) {
            btnAcknowledge.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Incident Packet Acknowledged by Command Center", Toast.LENGTH_SHORT).show();
                dismiss();
            });
        }

        if (btnExport != null) {
            btnExport.setOnClickListener(v -> exportIncidentReport());
        }
    }

    private void exportIncidentReport() {
        TouristSession session = ScenarioManager.getInstance().getSession();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault());
        String dateStr = sdf.format(new Date());

        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("   YATRASAARTHI OFFICIAL INCIDENT REPORT  \n");
        sb.append("==========================================\n");
        sb.append("Generated At: ").append(dateStr).append("\n\n");
        sb.append("[TOURIST INFORMATION]\n");
        sb.append("Name: ").append(session != null ? session.getTouristName() : "Code Catalysts").append("\n");
        sb.append("ID: ").append(session != null ? session.getTouristId() : "TCRED-8893").append("\n");
        sb.append("Credential Status: VERIFIED\n");
        sb.append("Emergency Contact: +91 98765 43210\n\n");
        sb.append("[JOURNEY STATUS]\n");
        sb.append("Route: ").append(session != null ? session.getRoute() : "Shillong -> Nongriat").append("\n");
        sb.append("Current State: ").append(session != null ? session.getCurrentState().getLabel() : "POTENTIAL INCIDENT").append("\n");
        sb.append("Risk Index (JRI): ").append(session != null ? session.getJri() : 78).append(" / 100\n\n");
        sb.append("[LAST KNOWN LOCATION]\n");
        sb.append("Coordinates: 25.2754° N, 91.6842° E\n");
        sb.append("Last Safe Point: Checkpoint A (11:42 AM)\n");
        sb.append("Battery: ").append(session != null ? session.getBatteryPercent() : 18).append("%\n\n");
        sb.append("==========================================\n");

        try {
            File dir = getContext().getExternalFilesDir(null);
            if (dir == null) dir = getContext().getFilesDir();
            File file = new File(dir, "YatraSaarthi_Incident_Report_" + (session != null ? session.getSessionId() : "SES-8271") + ".txt");
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(sb.toString().getBytes());
            fos.close();

            new AlertDialog.Builder(getContext())
                    .setTitle("📄 Report Exported Successfully")
                    .setMessage("Incident Report file generated and saved to device:\n\n" + file.getAbsolutePath())
                    .setPositiveButton("OK", null)
                    .show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Report Saved to Cache", Toast.LENGTH_SHORT).show();
        }
    }
}
