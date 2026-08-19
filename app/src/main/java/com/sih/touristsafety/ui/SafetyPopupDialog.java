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
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.sih.touristsafety.R;
import com.sih.touristsafety.state.ScenarioManager;

public class SafetyPopupDialog extends Dialog {

    public SafetyPopupDialog(@NonNull Context context) {
        super(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_safety_popup);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnClose = findViewById(R.id.btn_popup_close);
        Button btnImSafe = findViewById(R.id.btn_popup_im_safe);
        Button btnPlansChanged = findViewById(R.id.btn_popup_plans_changed);
        Button btnNeedHelp = findViewById(R.id.btn_popup_need_help);

        if (btnClose != null) btnClose.setOnClickListener(v -> dismiss());

        if (btnImSafe != null) {
            btnImSafe.setOnClickListener(v -> {
                ScenarioManager.getInstance().respondSafeFromPopup();
                Toast.makeText(getContext(), "Safety confirmed", Toast.LENGTH_SHORT).show();
                dismiss();
            });
        }

        if (btnPlansChanged != null) {
            btnPlansChanged.setOnClickListener(v -> {
                ScenarioManager.getInstance().respondPlansChangedFromPopup();
                Toast.makeText(getContext(), "Journey update requested", Toast.LENGTH_SHORT).show();
                dismiss();
            });
        }

        if (btnNeedHelp != null) {
            btnNeedHelp.setOnClickListener(v -> {
                ScenarioManager.getInstance().respondNeedHelpFromPopup();
                Toast.makeText(getContext(), "ALERT: Incident confirmed & dispatched!", Toast.LENGTH_LONG).show();
                dismiss();
            });
        }
    }
}
