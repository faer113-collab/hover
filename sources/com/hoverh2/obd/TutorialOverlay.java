package com.hoverh2.obd;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class TutorialOverlay extends FrameLayout {
    private Activity activity;
    private Paint arrowPaint;
    private Paint bgPaint;
    private Button btnClose;
    private Button btnNext;
    private Button btnPrev;
    private CheckBox cbDontShow;
    private Paint circlePaint;
    private int currentStep;
    private String[] descriptions;
    private boolean dontShowAgain;
    private Paint highlightPaint;
    private LinearLayout panel;
    private View[] targetViews;
    private Paint textPaint;
    private String tutorialId;
    private TextView tvDescription;
    private TextView tvStep;

    public TutorialOverlay(Activity activity, String tutorialId, View[] targets, String[] descriptions) {
        super(activity);
        this.currentStep = 0;
        this.dontShowAgain = false;
        this.activity = activity;
        this.tutorialId = tutorialId;
        this.targetViews = targets;
        this.descriptions = descriptions;
        SharedPreferences prefs = activity.getSharedPreferences("tutorial_prefs", 0);
        if (prefs.getBoolean("dont_show_" + tutorialId, false)) {
            return;
        }
        initPaints();
        setupUI();
        setBackgroundColor(0);
        setClickable(true);
        setFocusable(true);
    }

    void initPaints() {
        this.bgPaint = new Paint();
        this.bgPaint.setColor(Color.parseColor("#CC000000"));
        this.arrowPaint = new Paint();
        this.arrowPaint.setColor(Color.parseColor("#FFD700"));
        this.arrowPaint.setStrokeWidth(5.0f);
        this.arrowPaint.setStyle(Paint.Style.STROKE);
        this.arrowPaint.setAntiAlias(true);
        this.highlightPaint = new Paint();
        this.highlightPaint.setColor(Color.parseColor("#FFD700"));
        this.highlightPaint.setStyle(Paint.Style.STROKE);
        this.highlightPaint.setStrokeWidth(5.0f);
        this.highlightPaint.setAntiAlias(true);
        this.textPaint = new Paint();
        this.textPaint.setColor(-1);
        this.textPaint.setTextSize(32.0f);
        this.textPaint.setAntiAlias(true);
        this.circlePaint = new Paint();
        this.circlePaint.setColor(Color.parseColor("#FFD700"));
        this.circlePaint.setAntiAlias(true);
    }

    void setupUI() {
        this.panel = new LinearLayout(this.activity);
        this.panel.setOrientation(1);
        this.panel.setBackgroundColor(Color.parseColor("#CC1a237e"));
        this.panel.setPadding(30, 30, 30, 30);
        this.tvStep = new TextView(this.activity);
        this.tvStep.setTextColor(Color.parseColor("#FFD700"));
        this.tvStep.setTextSize(36.0f);
        this.tvStep.setText("Шаг 1 из " + this.descriptions.length);
        this.tvDescription = new TextView(this.activity);
        this.tvDescription.setTextColor(-1);
        this.tvDescription.setTextSize(30.0f);
        this.tvDescription.setPadding(0, 20, 0, 20);
        this.tvDescription.setText(this.descriptions[0]);
        this.cbDontShow = new CheckBox(this.activity);
        this.cbDontShow.setText("Больше не показывать этот гид");
        this.cbDontShow.setTextColor(Color.parseColor("#aaaaaa"));
        this.cbDontShow.setTextSize(26.0f);
        this.cbDontShow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hoverh2.obd.TutorialOverlay$$ExternalSyntheticLambda0
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                this.f$0.lambda$setupUI$0(compoundButton, z);
            }
        });
        LinearLayout btnRow = new LinearLayout(this.activity);
        btnRow.setOrientation(0);
        this.btnPrev = new Button(this.activity);
        this.btnPrev.setText("Назад");
        this.btnPrev.setTextSize(28.0f);
        this.btnPrev.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.TutorialOverlay$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$setupUI$1(view);
            }
        });
        this.btnNext = new Button(this.activity);
        this.btnNext.setText("Далее");
        this.btnNext.setTextSize(28.0f);
        this.btnNext.setBackgroundColor(Color.parseColor("#4CAF50"));
        this.btnNext.setTextColor(-1);
        this.btnNext.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.TutorialOverlay$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$setupUI$2(view);
            }
        });
        this.btnClose = new Button(this.activity);
        this.btnClose.setText("Закрыть");
        this.btnClose.setTextSize(28.0f);
        this.btnClose.setBackgroundColor(Color.parseColor("#F44336"));
        this.btnClose.setTextColor(-1);
        this.btnClose.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.TutorialOverlay$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.lambda$setupUI$3(view);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        this.btnPrev.setLayoutParams(lp);
        this.btnNext.setLayoutParams(lp);
        this.btnClose.setLayoutParams(lp);
        btnRow.addView(this.btnPrev);
        btnRow.addView(this.btnNext);
        btnRow.addView(this.btnClose);
        this.panel.addView(this.tvStep);
        this.panel.addView(this.tvDescription);
        this.panel.addView(this.cbDontShow);
        this.panel.addView(btnRow);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2);
        params.gravity = 80;
        addView(this.panel, params);
        invalidate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setupUI$0(CompoundButton b, boolean checked) {
        this.dontShowAgain = checked;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setupUI$1(View v) {
        goToStep(this.currentStep - 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setupUI$2(View v) {
        if (this.currentStep >= this.descriptions.length - 1) {
            dismiss();
        } else {
            goToStep(this.currentStep + 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setupUI$3(View v) {
        dismiss();
    }

    void goToStep(int step) {
        if (step < 0 || step >= this.descriptions.length) {
            return;
        }
        this.currentStep = step;
        this.tvStep.setText("Шаг " + (step + 1) + " из " + this.descriptions.length);
        this.tvDescription.setText(this.descriptions[step]);
        this.btnPrev.setEnabled(step > 0);
        this.btnPrev.setAlpha(step > 0 ? 1.0f : 0.4f);
        this.btnNext.setText(step == this.descriptions.length - 1 ? "Завершить" : "Далее");
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        View target;
        super.onDraw(canvas);
        if (this.currentStep < this.targetViews.length && (target = this.targetViews[this.currentStep]) != null) {
            int[] loc = new int[2];
            target.getLocationInWindow(loc);
            Rect r = new Rect(loc[0], loc[1], loc[0] + target.getWidth(), loc[1] + target.getHeight());
            canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.bgPaint);
            Paint clearPaint = new Paint();
            clearPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            canvas.drawRect(r.left - 15, r.top - 15, r.right + 15, r.bottom + 15, clearPaint);
            canvas.drawRect(r.left - 15, r.top - 15, r.right + 15, r.bottom + 15, this.highlightPaint);
            float panelTop = (getHeight() - this.panel.getHeight()) - 20;
            float arrowStartX = getWidth() / 2.0f;
            float arrowEndX = (r.left + r.right) / 2.0f;
            float arrowEndY = (r.top - 15) - 10;
            Path arrowPath = new Path();
            arrowPath.moveTo(arrowStartX, panelTop);
            arrowPath.lineTo(arrowEndX, arrowEndY);
            canvas.drawPath(arrowPath, this.arrowPaint);
            double angle = Math.atan2(arrowEndY - panelTop, arrowEndX - arrowStartX);
            Path head = new Path();
            head.moveTo(arrowEndX, arrowEndY);
            head.lineTo((float) (((double) arrowEndX) - (((double) 30.0f) * Math.cos(angle - 0.5235987755982988d))), (float) (((double) arrowEndY) - (((double) 30.0f) * Math.sin(angle - 0.5235987755982988d))));
            head.lineTo((float) (((double) arrowEndX) - (((double) 30.0f) * Math.cos(angle + 0.5235987755982988d))), (float) (((double) arrowEndY) - (((double) 30.0f) * Math.sin(angle + 0.5235987755982988d))));
            head.close();
            canvas.drawPath(head, this.arrowPaint);
            float cx = (r.left + r.right) / 2.0f;
            float cy = (r.top + r.bottom) / 2.0f;
            canvas.drawCircle(cx, cy, 20.0f, this.circlePaint);
        }
    }

    void dismiss() {
        SharedPreferences prefs = this.activity.getSharedPreferences("tutorial_prefs", 0);
        if (this.dontShowAgain) {
            prefs.edit().putBoolean("dont_show_" + this.tutorialId, true).apply();
        }
        if (getParent() != null) {
            ((ViewGroup) getParent()).removeView(this);
        }
    }
}
