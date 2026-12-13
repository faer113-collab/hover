package com.hoverh2.obd;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class GraphView extends View {
    private static final int MAX_POINTS = 60;
    private Paint bgPaint;
    private int count;
    private Paint gridPaint;
    private String label;
    private Paint linePaint;
    private Path linePath;
    private float maxVal;
    private float minVal;
    private Paint textPaint;
    private String unit;
    private float[] values;

    public GraphView(Context c) {
        super(c);
        this.values = new float[MAX_POINTS];
        this.count = 0;
        this.minVal = 0.0f;
        this.maxVal = 100.0f;
        this.label = "";
        this.unit = "";
        init();
    }

    public GraphView(Context c, AttributeSet attrs) {
        super(c, attrs);
        this.values = new float[MAX_POINTS];
        this.count = 0;
        this.minVal = 0.0f;
        this.maxVal = 100.0f;
        this.label = "";
        this.unit = "";
        init();
    }

    void init() {
        this.linePaint = new Paint();
        this.linePaint.setColor(Color.parseColor("#00ff00"));
        this.linePaint.setStrokeWidth(3.0f);
        this.linePaint.setStyle(Paint.Style.STROKE);
        this.linePaint.setAntiAlias(true);
        this.bgPaint = new Paint();
        this.bgPaint.setColor(Color.parseColor("#1a1a1a"));
        this.gridPaint = new Paint();
        this.gridPaint.setColor(Color.parseColor("#333333"));
        this.gridPaint.setStrokeWidth(1.0f);
        this.textPaint = new Paint();
        this.textPaint.setColor(Color.parseColor("#FFD700"));
        this.textPaint.setTextSize(28.0f);
        this.textPaint.setAntiAlias(true);
        this.linePath = new Path();
    }

    public void setLabel(String l, String u) {
        this.label = l;
        this.unit = u;
        invalidate();
    }

    public void addValue(float v) {
        if (this.count < MAX_POINTS) {
            this.values[this.count] = v;
            this.count++;
        } else {
            for (int i = 0; i < 59; i++) {
                this.values[i] = this.values[i + 1];
            }
            this.values[59] = v;
        }
        if (v > this.maxVal) {
            this.maxVal = 1.1f * v;
        }
        if (v < this.minVal) {
            this.minVal = 0.9f * v;
        }
        invalidate();
    }

    public void reset() {
        this.count = 0;
        this.minVal = 0.0f;
        this.maxVal = 100.0f;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int ht = getHeight();
        canvas.drawRect(0.0f, 0.0f, w, ht, this.bgPaint);
        for (int i = 1; i < 5; i++) {
            float y = (ht * i) / 5.0f;
            canvas.drawLine(0.0f, y, w, y, this.gridPaint);
        }
        canvas.drawText(this.label + ": " + (this.count > 0 ? String.format("%.1f", Float.valueOf(this.values[this.count - 1])) : "-") + " " + this.unit, 10.0f, 30.0f, this.textPaint);
        if (this.count < 2) {
            return;
        }
        this.linePath.reset();
        float range = this.maxVal - this.minVal;
        if (range < 1.0f) {
            range = 1.0f;
        }
        for (int i2 = 0; i2 < this.count; i2++) {
            float x = (i2 / 59.0f) * w;
            float y2 = (ht - (((this.values[i2] - this.minVal) / range) * (ht - 40))) - 20.0f;
            if (i2 == 0) {
                this.linePath.moveTo(x, y2);
            } else {
                this.linePath.lineTo(x, y2);
            }
        }
        canvas.drawPath(this.linePath, this.linePaint);
    }
}
