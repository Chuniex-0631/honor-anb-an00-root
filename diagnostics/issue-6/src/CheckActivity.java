package com.chuniex.anb.issue6.versioncheck;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class CheckActivity extends Activity {
    private LinearLayout content;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getActionBar() != null) getActionBar().hide();
        VersionReport report = new VersionReport(Build.MODEL, Build.VERSION.SDK_INT,
                Build.DISPLAY, System.getProperty("os.version"));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(20);
        content.setPadding(margin, margin, margin, margin);
        scroll.addView(content);
        setContentView(scroll);
        scroll.requestApplyInsets();

        line(report.matches() ? "已匹配 #6 测试固件" : "未完全匹配 #6 测试固件", 24, true);
        line("本页只核对手机报告的版本信息。R4P5FE55 的 Root 兼容性仍待验证。", 16, false);
        for (VersionReport.Field field : VersionReport.Field.values()) {
            VersionReport.Status status = report.status(field);
            TextView label = line(field.label + "　" + status.label, 16, true);
            label.setPadding(0, dp(14), 0, 0);
            if (status != VersionReport.Status.MISSING) line(report.value(field), 16, false);
            if (status != VersionReport.Status.MATCH) line("预期　" + field.expected, 14, false);
        }

        Button copy = new Button(this);
        copy.setText("复制公开摘要");
        copy.setAllCaps(false);
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        layout.topMargin = dp(20);
        content.addView(copy, layout);
        copy.setOnClickListener(view -> {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("ANB 版本核对 #6", report.publicSummary()));
                if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, "已复制摘要", Toast.LENGTH_SHORT).show();
            }
        });
        line("摘要只含四项核对结果。与预期不同的实测值仅在本机显示。", 14, false);
    }

    private TextView line(String text, int size, boolean bold) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(size);
        if (bold) label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(label);
        return label;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
