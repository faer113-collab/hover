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
public class BlockSelectorDialog {
    private String aiRecommendation;
    private List<BlockInfo> blocks;
    private Context context;
    private OnBlockSelectedListener listener;

    public interface OnBlockSelectedListener {
        void onBlockSelected(BlockInfo blockInfo);
    }

    public BlockSelectorDialog(Context context, List<BlockInfo> blocks, OnBlockSelectedListener listener) {
        this.context = context;
        this.blocks = blocks;
        this.listener = listener;
    }

    public void setAiRecommendation(String rec) {
        this.aiRecommendation = rec;
    }

    public void show() {
        ScrollView scrollView = new ScrollView(this.context);
        LinearLayout linearLayout = new LinearLayout(this.context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 40, 40, 40);
        TextView title = new TextView(this.context);
        title.setText("Выберите блок для подключения");
        title.setTextSize(36.0f);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setPadding(0, 0, 0, 30);
        linearLayout.addView(title);
        if (this.aiRecommendation != null && !this.aiRecommendation.isEmpty()) {
            TextView aiText = new TextView(this.context);
            aiText.setText("🤖 AI рекомендует: " + this.aiRecommendation);
            aiText.setTextSize(28.0f);
            aiText.setTextColor(Color.parseColor("#00BFFF"));
            aiText.setPadding(0, 0, 0, 30);
            linearLayout.addView(aiText);
        }
        for (final BlockInfo block : this.blocks) {
            LinearLayout blockLayout = new LinearLayout(this.context);
            blockLayout.setOrientation(1);
            blockLayout.setPadding(10, 10, 10, 10);
            if (block.connected) {
                blockLayout.setBackgroundColor(Color.parseColor("#1a4a1a"));
            } else if (block.found) {
                blockLayout.setBackgroundColor(Color.parseColor("#1a2a4a"));
            } else {
                blockLayout.setBackgroundColor(Color.parseColor("#2a2a2a"));
            }
            final CheckBox checkBox = new CheckBox(this.context);
            checkBox.setText(block.getDisplayName());
            checkBox.setTextSize(28.0f);
            if (block.connected) {
                checkBox.setTextColor(Color.parseColor("#00FF00"));
            } else if (block.found) {
                checkBox.setTextColor(Color.parseColor("#42A5F5"));
            } else {
                checkBox.setTextColor(Color.parseColor("#aaaaaa"));
            }
            checkBox.setPadding(20, 15, 20, 15);
            checkBox.setChecked(block.connected || block.found);
            checkBox.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.BlockSelectorDialog.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (!checkBox.isChecked() || BlockSelectorDialog.this.listener == null) {
                        return;
                    }
                    BlockSelectorDialog.this.listener.onBlockSelected(block);
                }
            });
            blockLayout.addView(checkBox);
            TextView descView = new TextView(this.context);
            descView.setText(block.description);
            descView.setTextSize(22.0f);
            descView.setTextColor(Color.parseColor("#888888"));
            descView.setPadding(40, 0, 40, 20);
            blockLayout.addView(descView);
            linearLayout.addView(blockLayout);
        }
        scrollView.addView(linearLayout);
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setView(scrollView);
        builder.setNegativeButton("Закрыть", (DialogInterface.OnClickListener) null);
        builder.show();
    }
}
