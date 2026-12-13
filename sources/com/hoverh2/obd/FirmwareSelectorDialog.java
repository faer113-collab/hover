package com.hoverh2.obd;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FirmwareSelectorDialog {
    private Context context;
    private FirmwareDatabase.FirmwareInfo detected;
    private List<FirmwareDatabase.FirmwareInfo> firmwares;
    private OnFirmwareSelectedListener listener;

    public interface OnFirmwareSelectedListener {
        void onFirmwareSelected(FirmwareDatabase.FirmwareInfo firmwareInfo);
    }

    public FirmwareSelectorDialog(Context context, List<FirmwareDatabase.FirmwareInfo> firmwares, FirmwareDatabase.FirmwareInfo detected, OnFirmwareSelectedListener listener) {
        this.context = context;
        this.firmwares = firmwares;
        this.detected = detected;
        this.listener = listener;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v1 */
    /* JADX WARN: Type inference failed for: r3v19 */
    /* JADX WARN: Type inference failed for: r3v2, types: [boolean, int] */
    public void show() {
        ScrollView scrollView = new ScrollView(this.context);
        LinearLayout linearLayout = new LinearLayout(this.context);
        ?? r3 = 1;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 40, 40, 40);
        TextView title = new TextView(this.context);
        title.setText("Выбор прошивки MT20U/MT20U2");
        title.setTextSize(36.0f);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setPadding(0, 0, 0, 30);
        linearLayout.addView(title);
        float f = 28.0f;
        int i = 10;
        if (this.detected != null) {
            TextView detectedInfo = new TextView(this.context);
            detectedInfo.setText("✓ Обнаружена прошивка: " + this.detected.version + "\nАвтомобиль: " + this.detected.carModel + "\nДвигатель: " + this.detected.engine);
            detectedInfo.setTextSize(28.0f);
            detectedInfo.setTextColor(Color.parseColor("#00FF00"));
            detectedInfo.setBackgroundColor(Color.parseColor("#1a3a1a"));
            detectedInfo.setPadding(20, 20, 20, 20);
            linearLayout.addView(detectedInfo);
            TextView recText = new TextView(this.context);
            recText.setText("\nРекомендуется использовать эту прошивку");
            recText.setTextSize(26.0f);
            recText.setTextColor(Color.parseColor("#FFD700"));
            recText.setPadding(0, 10, 0, 20);
            linearLayout.addView(recText);
        } else {
            TextView noDetect = new TextView(this.context);
            noDetect.setText("⚠ Прошивка не определена автоматически\nВыберите вручную из списка ниже");
            noDetect.setTextSize(28.0f);
            noDetect.setTextColor(Color.parseColor("#FF6B6B"));
            noDetect.setBackgroundColor(Color.parseColor("#3a1a1a"));
            noDetect.setPadding(20, 20, 20, 20);
            linearLayout.addView(noDetect);
        }
        TextView listTitle = new TextView(this.context);
        listTitle.setText("\nДоступные прошивки:");
        listTitle.setTextSize(30.0f);
        listTitle.setTextColor(-1);
        listTitle.setPadding(0, 20, 0, 10);
        linearLayout.addView(listTitle);
        for (final FirmwareDatabase.FirmwareInfo fw : this.firmwares) {
            LinearLayout linearLayout2 = new LinearLayout(this.context);
            linearLayout2.setOrientation(r3);
            linearLayout2.setPadding(i, i, i, i);
            if (this.detected != null && fw.version.equals(this.detected.version)) {
                linearLayout2.setBackgroundColor(Color.parseColor("#1a4a1a"));
            } else {
                linearLayout2.setBackgroundColor(Color.parseColor("#2a2a2a"));
            }
            final CheckBox checkBox = new CheckBox(this.context);
            checkBox.setText(fw.version + " - " + fw.carModel);
            checkBox.setTextSize(f);
            if (this.detected != null && fw.version.equals(this.detected.version)) {
                checkBox.setTextColor(Color.parseColor("#00FF00"));
                checkBox.setChecked(r3);
            } else {
                checkBox.setTextColor(Color.parseColor("#FFD700"));
            }
            checkBox.setPadding(20, 15, 20, 15);
            checkBox.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.FirmwareSelectorDialog.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (!checkBox.isChecked() || FirmwareSelectorDialog.this.listener == null) {
                        return;
                    }
                    FirmwareSelectorDialog.this.listener.onFirmwareSelected(fw);
                }
            });
            linearLayout2.addView(checkBox);
            TextView fwDetails = new TextView(this.context);
            fwDetails.setText("Двигатель: " + fw.engine + "\nГод: " + fw.year + "\nПротокол: " + fw.protocol + "\nHeader: " + fw.header);
            fwDetails.setTextSize(22.0f);
            fwDetails.setTextColor(Color.parseColor("#aaaaaa"));
            fwDetails.setPadding(40, 0, 40, 10);
            linearLayout2.addView(fwDetails);
            TextView fwNotes = new TextView(this.context);
            fwNotes.setText(fw.notes);
            fwNotes.setTextSize(20.0f);
            fwNotes.setTextColor(Color.parseColor("#888888"));
            fwNotes.setPadding(40, 0, 40, 20);
            linearLayout2.addView(fwNotes);
            linearLayout.addView(linearLayout2);
            r3 = 1;
            f = 28.0f;
            i = 10;
        }
        scrollView.addView(linearLayout);
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setView(scrollView);
        builder.setNegativeButton("Закрыть", (DialogInterface.OnClickListener) null);
        builder.show();
    }
}
