package com.chuniex.anb.issue6.buildcheck;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Read-only build identity report for issue #6.
 *
 * Reads only public build properties and the kernel version string. No root, no shell command
 * beyond {@code getprop}, no network, no storage. Nothing here can modify the device.
 */
public final class MainActivity extends Activity {

    private static final String VERSION = "v0.2";

    private final List<String> labels = new ArrayList<>();
    private final List<String> values = new ArrayList<>();
    private final List<TextView> valueViews = new ArrayList<>();

    private LinearLayout column;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildLayout());
        refresh();
    }

    private View buildLayout() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.parseColor("#F5F6F8"));

        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        column.setPadding(pad, dp(24), pad, dp(24));
        scroll.addView(column, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("ANB 构建核对 #6");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#1B1D21"));
        column.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(VERSION + " · 只读，不改动任何分区");
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        subtitle.setTextColor(Color.parseColor("#6B7078"));
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = dp(4);
        subParams.bottomMargin = dp(16);
        column.addView(subtitle, subParams);

        Button copy = new Button(this);
        copy.setText("复制公开摘要");
        copy.setAllCaps(false);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copySummary();
            }
        });
        column.addView(copy, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView note = new TextView(this);
        note.setText("把摘要贴回 Issue #6 即可。摘要只含下列构建信息，不含 IMEI、序列号、账号或通知。");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(Color.parseColor("#6B7078"));
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(12);
        noteParams.bottomMargin = dp(8);
        column.addView(note, noteParams);

        return scroll;
    }

    private void refresh() {
        while (column.getChildCount() > 4) {
            column.removeViewAt(column.getChildCount() - 1);
        }
        labels.clear();
        values.clear();
        valueViews.clear();

        addRow("型号", android.os.Build.MODEL);
        addRow("Android 版本", android.os.Build.VERSION.RELEASE);
        addRow("Android SDK", String.valueOf(android.os.Build.VERSION.SDK_INT));
        addRow("完整固件", prop("ro.build.display.id"));
        addRow("内核", System.getProperty("os.version", "未知"));
        addRow("vbmeta 摘要", prop("ro.boot.vbmeta.digest"));
        addRow("系统指纹", prop("ro.build.fingerprint"));
        addRow("增量版本号", prop("ro.build.version.incremental"));
        addRow("系统安全补丁", prop("ro.build.version.security_patch"));
        addRow("vendor 安全补丁", prop("ro.vendor.build.security_patch"));
        addRow("系统编译时间 (UTC)", utc(prop("ro.build.date.utc")));
        addRow("构建号", android.os.Build.ID);
        addRow("启动校验", prop("ro.boot.verifiedbootstate") + " / 锁定 " + prop("ro.boot.flash.locked"));
    }

    private void addRow(String label, String value) {
        labels.add(label);
        values.add(value);

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        name.setTextColor(Color.parseColor("#6B7078"));
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameParams.topMargin = dp(14);
        column.addView(name, nameParams);

        TextView content = new TextView(this);
        content.setText(value);
        content.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        content.setTextColor(Color.parseColor("#1B1D21"));
        content.setTypeface(Typeface.MONOSPACE);
        content.setTextIsSelectable(true);
        content.setLineSpacing(dp(2), 1f);
        column.addView(content, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        valueViews.add(content);
    }

    private void copySummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("ANB 构建核对 #6 ").append(VERSION).append('\n');
        for (int i = 0; i < labels.size(); i++) {
            sb.append(labels.get(i)).append("：").append(values.get(i)).append('\n');
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) {
            Toast.makeText(this, "剪贴板不可用，请手动抄写", Toast.LENGTH_SHORT).show();
            return;
        }
        cm.setPrimaryClip(ClipData.newPlainText("ANB 构建核对 #6", sb.toString().trim()));
        Toast.makeText(this, "摘要已复制，可直接贴回 Issue", Toast.LENGTH_SHORT).show();
    }

    private static String prop(String key) {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"/system/bin/getprop", key});
            String out = readAll(process.getInputStream());
            int code = process.waitFor();
            out = out == null ? "" : out.trim();
            if (code == 0 && !TextUtils.isEmpty(out)) {
                return out;
            }
            return TextUtils.isEmpty(out) ? "（空）" : out;
        } catch (Throwable t) {
            return "（不可读）";
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
    }


    private static String readAll(InputStream in) {
        if (in == null) {
            return "";
        }
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (Throwable t) {
            return "";
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String utc(String epochSeconds) {
        try {
            long seconds = Long.parseLong(epochSeconds.trim());
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            return format.format(new Date(seconds * 1000L));
        } catch (Throwable t) {
            return epochSeconds == null || epochSeconds.isEmpty() ? "（空）" : epochSeconds;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
