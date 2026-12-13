package com.hoverh2.obd;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class ThanksActivity extends Activity {
    static final String TIP_URL = "https://tips.yandex.ru/guest/payment/3379606";

    @Override // android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_thanks);
        ImageView qrImage = (ImageView) findViewById(R.id.qrImage);
        Button btnOpenBrowser = (Button) findViewById(R.id.btnOpenBrowser);
        Button btnCopyLink = (Button) findViewById(R.id.btnCopyLink);
        Button btnBack = (Button) findViewById(R.id.btnBack);
        qrImage.setImageResource(R.drawable.qr_thanks);
        btnOpenBrowser.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.ThanksActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                try {
                    ThanksActivity.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(ThanksActivity.TIP_URL)));
                } catch (Exception e) {
                    Toast.makeText(ThanksActivity.this, "Браузер не найден", 0).show();
                }
            }
        });
        btnCopyLink.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.ThanksActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) ThanksActivity.this.getSystemService("clipboard");
                ClipData clip = ClipData.newPlainText("tip", ThanksActivity.TIP_URL);
                cm.setPrimaryClip(clip);
                Toast.makeText(ThanksActivity.this, "Ссылка скопирована", 0).show();
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.ThanksActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ThanksActivity.this.finish();
            }
        });
    }
}
