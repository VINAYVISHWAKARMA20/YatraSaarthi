package com.sih.touristsafety.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.annotation.NonNull;

import com.sih.touristsafety.R;
import com.sih.touristsafety.model.TouristSession;
import com.sih.touristsafety.state.ScenarioManager;
import com.sih.touristsafety.view.QrCodeView;

public class EmergencyQrDialog extends Dialog {

    public EmergencyQrDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_emergency_qr);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnClose = findViewById(R.id.btn_qr_close);
        Button btnDone = findViewById(R.id.btn_qr_done);
        QrCodeView qrCodeView = findViewById(R.id.qr_code_view);

        TouristSession session = ScenarioManager.getInstance().getSession();
        if (qrCodeView != null && session != null) {
            String payload = "YATRASAARTHI_PASSPORT\n" +
                    "Name: " + session.getTouristName() + "\n" +
                    "ID: " + session.getTouristId() + "\n" +
                    "Blood: O+ Positive\n" +
                    "Allergies: None\n" +
                    "Emergency: " + session.getEmergencyContact() + "\n" +
                    "Route: " + session.getRoute();
            qrCodeView.setQrData(payload);
        }

        if (btnClose != null) btnClose.setOnClickListener(v -> dismiss());
        if (btnDone != null) btnDone.setOnClickListener(v -> dismiss());
    }
}
