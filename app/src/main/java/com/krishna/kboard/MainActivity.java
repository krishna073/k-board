package com.krishna.kboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Settings / launcher screen (Bengali). */
public class MainActivity extends Activity {
    private SharedPreferences prefs() {
        return getSharedPreferences(KBoardService.PREFS, MODE_PRIVATE);
    }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(6), 0, dp(6));
        return t;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean dark = prefs().getBoolean("dark", true);
        int bg = dark ? 0xFF0A0A0A : 0xFFF2F2F2;
        int fg = dark ? 0xFFEEEEEE : 0xFF111111;
        int muted = dark ? 0xFFAAAAAA : 0xFF555555;

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(root);

        TextView title = text("K ● BOARD", 30, fg, true);
        root.addView(title);

        root.addView(text("ডিফল্ট লেআউট", 18, fg, true));
        RadioGroup group = new RadioGroup(this);
        String[] names = {"বাংলা", "অভ্র ফোনেটিক", "English"};
        for (int i = 0; i < names.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(names[i]);
            rb.setTextColor(fg);
            rb.setId(i + 100);
            group.addView(rb);
        }
        group.check(prefs().getInt("layout", 0) + 100);
        group.setOnCheckedChangeListener((g, id) ->
                prefs().edit().putInt("layout", id - 100).apply());
        root.addView(group);

        root.addView(text("সাজ ও অনুভূতি", 18, fg, true));
        Switch darkSwitch = new Switch(this);
        darkSwitch.setText("কালো-লাল থিম");
        darkSwitch.setTextColor(fg);
        darkSwitch.setChecked(dark);
        darkSwitch.setOnCheckedChangeListener((b, checked) -> {
            prefs().edit().putBoolean("dark", checked).apply();
            recreate();
        });
        root.addView(darkSwitch);
        Switch haptics = new Switch(this);
        haptics.setText("কী চাপলে হালকা ভাইব্রেশন");
        haptics.setTextColor(fg);
        haptics.setChecked(prefs().getBoolean("haptics", true));
        haptics.setOnCheckedChangeListener((b, checked) ->
                prefs().edit().putBoolean("haptics", checked).apply());
        root.addView(haptics);
        Switch borders = new Switch(this);
        borders.setText("কী বর্ডার");
        borders.setTextColor(fg);
        borders.setChecked(prefs().getBoolean("key_borders", true));
        borders.setOnCheckedChangeListener((b, checked) ->
                prefs().edit().putBoolean("key_borders", checked).apply());
        root.addView(borders);
        root.addView(text("টাচ সেনসিটিভিটি: কম — বেশি", 16, fg, false));
        SeekBar sensitivity = new SeekBar(this);
        sensitivity.setMax(4);
        sensitivity.setProgress(Core.clampSensitivity(
                prefs().getInt("touch_sensitivity", 4)) - 1);
        sensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                prefs().edit().putInt("touch_sensitivity", progress + 1).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        root.addView(sensitivity);

        root.addView(text("আপডেট", 18, fg, true));
        Button update = new Button(this);
        update.setText("আপডেট দেখো");
        update.setOnClickListener(v -> checkUpdate(true));
        root.addView(update);
        root.addView(text("সংস্করণ " + Version.NAME
                + " · ইন্টারনেট শুধু আপডেট, GIF আর ভয়েসের জন্য।",
                14, muted, false));

        setContentView(scroll);
        if (getIntent() != null && getIntent().getBooleanExtra("request_mic", false)
                && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 7);
        }
        checkUpdate(false);
    }

    // ---------- update (settings app only; IME never networks) ----------
    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void checkUpdate(final boolean manual) {
        new Thread(() -> {
            UpdateCheck.Result result = UpdateCheck.checkDetailed(Version.NAME);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (result.newer != null) {
                    new AlertDialog.Builder(this)
                            .setTitle("নতুন আপডেট আছে")
                            .setMessage("K Board " + result.newer.version
                                    + " এসেছে। এখনই নামিয়ে ইনস্টল করবে?")
                            .setNegativeButton("পরে", null)
                            .setPositiveButton("আপডেট করো",
                                    (d, w) -> downloadUpdate(result.newer.apkUrl))
                            .show();
                } else if (manual) {
                    toast(result.reached
                            ? "তুমি সর্বশেষ সংস্করণেই আছো (" + Version.NAME + ")।"
                            : "আপডেট দেখা যায়নি। ইন্টারনেট চেক করে আবার চেষ্টা করো।");
                }
            });
        }).start();
    }

    private void downloadUpdate(String apkUrl) {
        toast("আপডেট নামছে…");
        new Thread(() -> {
            try {
                HttpURLConnection conn =
                        (HttpURLConnection) new URL(apkUrl).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(30000);
                conn.setRequestProperty("User-Agent", "KBoard/" + Version.NAME);
                if (conn.getResponseCode() != 200) throw new Exception("http");
                File dest = ApkProvider.updateFile(this);
                try (InputStream in = conn.getInputStream();
                     OutputStream out = new FileOutputStream(dest)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                }
                conn.disconnect();
                runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(ApkProvider.updateUri(),
                            "application/vnd.android.package-archive");
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { startActivity(i); }
                    catch (Exception e) { toast("ইনস্টল শুরু করা যায়নি।"); }
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast(
                        "আপডেট নামানো যায়নি। ইন্টারনেট চেক করে আবার চেষ্টা করো।"));
            }
        }).start();
    }
}
