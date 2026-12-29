package com.tuankiet.myapplication.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.tuankiet.myapplication.model.AnalyticsData;

import java.util.ArrayList;
import java.util.List;

public class CustomAnalyticsChartView extends View {

    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private List<AnalyticsData.DayMetric> data = new ArrayList<>();
    private int maxVal = 1000;
    private int selectedIndex = -1;

    public CustomAnalyticsChartView(Context context) {
        super(context);
        init();
    }

    public CustomAnalyticsChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CustomAnalyticsChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {


        labelPaint.setColor(Color.parseColor("#78716C"));
        labelPaint.setTextSize(spToPx(11));
        labelPaint.setTextAlign(Paint.Align.CENTER);




        pointPaint.setColor(Color.parseColor("#0284C7"));
        pointPaint.setStyle(Paint.Style.FILL);
    }

    public void setData(List<AnalyticsData.DayMetric> metrics) {
        if (metrics == null || metrics.isEmpty()) {
            this.data = new java.util.ArrayList<>();
            invalidate();
            return;
        }
        this.data = metrics;
        maxVal = 1;
        for (AnalyticsData.DayMetric m : metrics) {
            int top = m.getTotal();
            if (top > maxVal) {
                maxVal = top;
            }
        }
        maxVal = (int) (maxVal * 1.25); // headroom for clean top
        StringBuilder description = new StringBuilder();
        for (AnalyticsData.DayMetric metric : data) {
            description.append(metric.getDayLabel()).append(": ").append(metric.isKnown() ?
                    String.valueOf(metric.getTotal()) : getContext().getString(com.tuankiet.myapplication.R.string.redesign_unknown)).append(". ");
        }
        setContentDescription(description);
        setFocusable(true);
        labelPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(), com.tuankiet.myapplication.R.color.text_secondary));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0 || data.isEmpty()) return;

        float paddingLeft = dpToPx(28);
        float paddingRight = dpToPx(28);
        float paddingTop = dpToPx(12);
        float paddingBottom = dpToPx(28);

        float chartWidth = width - paddingLeft - paddingRight;
        float chartHeight = height - paddingTop - paddingBottom;

        int count = data.size();
        float slot = chartWidth / count;
        for (int i = 0; i < count; i++) {
            AnalyticsData.DayMetric metric = data.get(i);
            float x = paddingLeft + (i + 0.5f) * slot;
            if (metric.isKnown()) {
                float barHeight = chartHeight * metric.getTotal() / Math.max(1, maxVal);
                pointPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                        i == selectedIndex ? com.tuankiet.myapplication.R.color.primary :
                                com.tuankiet.myapplication.R.color.primary_light));
                canvas.drawRoundRect(x - slot * .35f, paddingTop + chartHeight - barHeight,
                        x + slot * .35f, paddingTop + chartHeight, dpToPx(3), dpToPx(3), pointPaint);
                canvas.drawText(String.valueOf(metric.getTotal()), x,
                        Math.max(paddingTop + spToPx(12), paddingTop + chartHeight - barHeight - dpToPx(6)), labelPaint);
            }
            canvas.drawText(metric.getDayLabel(), x, height - dpToPx(8), labelPaint);
        }
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        if (data.isEmpty()) return false;
        if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
            float slot = (getWidth() - dpToPx(56)) / data.size();
            selectedIndex = Math.max(0, Math.min(data.size() - 1, (int)((event.getX() - dpToPx(28)) / slot)));
            AnalyticsData.DayMetric metric = data.get(selectedIndex);
            String description = metric.getDayLabel() + ": " + (metric.isKnown() ?
                    String.valueOf(metric.getTotal()) : getContext().getString(com.tuankiet.myapplication.R.string.redesign_unknown));
            setContentDescription(description);
            announceForAccessibility(description);
            performClick();
            invalidate();
        }
        return true;
    }

    @Override public boolean performClick() { super.performClick(); return true; }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}

