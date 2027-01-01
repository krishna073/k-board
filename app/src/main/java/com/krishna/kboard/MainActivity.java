package com.krishna.kboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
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
        root.addView(text("বাংলা · অভ্র · English — টাইপিং সম্পূর্ণ অফলাইন",
                14, 0xFFE5252A, false));

        root.addView(text("কিবোর্ড চালু করা", 18, fg, true));
        root.addView(text("১) নিচের বাটনে চাপ দিয়ে সেটিংসে K Board চালু করো।\n"
                + "২) তারপর \"কিবোর্ড বেছে নাও\" চাপ দিয়ে K Board সিলেক্ট করো।", 15, muted, false));
        Button enable = new Button(this);
        enable.setText("সেটিংসে K Board চালু করো");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable);
        Button pick = new Button(this);
        pick.setText("কিবোর্ড বেছে নাও");
        pick.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(pick);

        root.addView(text("ডিফল্ট লেআউট", 18, fg, true));
        RadioGroup group = new RadioGroup(this);
        String[] names = {"বাংলা (Gboard-এর মতো)", "অভ্র ফোনেটিক", "English"};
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
        root.addView(text("বাংলা লেআউটে স্পেসবার চেপে ধরে লেআউট বদলানো যায়; "
                + "অভ্র/English-এ 🌐 বাটনও আছে।", 13, muted, false));

        root.addView(text("সাজ ও অনুভূতি", 18, fg, true));
        Switch darkSwitch = new Switch(this);
        darkSwitch.setText("কালো-লাল থিম (বন্ধ করলে সাদা থিম)");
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

        root.addView(text("কীভাবে টাইপ করবে", 18, fg, true));
        root.addView(text(
                "বাংলা লেআউটে কার: ব্যঞ্জন চাপলেই উপরের সারি বদলে কার-এর সারি হবে।\n"
                + "যেমন ক চাপলে উপরে আসবে ক কা কি কী কু কূ কে কৈ কো কৌ — যেটা চাই চাপলেই বসবে।\n"
                + "কৃ পেতে কু চেপে ধরো। স্পেস বা যতিচিহ্ন দিলে স্বরবর্ণের সারি ফিরে আসবে।\n"
                + "যুক্তবর্ণ: যেকোনো ব্যঞ্জন চেপে ধরলেই তার যুক্তবর্ণ আসবে — স চেপে ধরলে স্ত স্থ স্ন স্ম স্ব স্র, ক চেপে ধরলে ক্ষ ক্ক ক্ত ক্র।\n"
                + "অবস্থা লিখতে: অ ব স লিখে শ-এর নিচের ্ বাটন চাপো, তারপর থ, তারপর কার-সারি থেকে স্থা। অথবা অ ব লিখে স চেপে ধরে সরাসরি স্থ নাও। ক্ষ পাবে ক চেপে ধরলে, বা ক ্ ষ লিখলে।\n"
                + "জন্য লিখতে জন লিখলেই র বাটন ্য হয়ে যাবে, এক চাপেই বসবে। য/ল/ব/ম চেপে ধরলেও ্য/্ল/্ব/্ম পাবে।\n"
                + "অভ্রতে: ami = আমি, kemon = কেমন, bhalo = ভালো, bangla = বাংলা।\n"
                + "উপরে Gboard-এর মতো টুলবার: ▦ মেনু, 😊 ইমোজি, GIF, 📋 ক্লিপবোর্ড, ⚙️ সেটিংস, 🎤 ভয়েস। টাইপ করার সময় ওই সারিতে সাজেশন শব্দ আসবে; ▦ চাপলেই টুলবার ফিরবে।\n"
                + "🎤 ভয়েস: বাংলা লেআউটে বাংলায়, English-এ ইংরেজিতে শুনবে। প্রথমবার মাইক্রোফোনের অনুমতি লাগবে। তোমার গলা Android-এর ভয়েস সার্ভিসে যায় লেখা বানাতে — K Board নিজে কোথাও পাঠায় বা জমায় না।\n"
                + "GIF: প্যানেল খুললে নিচে English কিবোর্ড আসবে, সার্চ বাক্সে লিখে খুঁজো বা ⏎ চাপো। ইন্টারনেট লাগবে, GIF আসে Openverse থেকে; দিনে কয়েকবারের বেশি খোঁজা নাও যেতে পারে।\n"
                + "স্পেসবার বা ⇤⇥ বাটনে আঙুল স্লাইড করলে কার্সর সরবে; ⇤⇥ চাপলে বামে, চেপে ধরলে ডানে।",
                15, muted, false));

        root.addView(text("পরীক্ষা করে দেখো", 18, fg, true));
        EditText test = new EditText(this);
        test.setHint("এখানে টাইপ করে দেখো…");
        test.setTextColor(fg);
        test.setHintTextColor(muted);
        test.setMinLines(2);
        root.addView(test);

        root.addView(text("আপডেট", 18, fg, true));
        Button update = new Button(this);
        update.setText("আপডেট দেখো");
        update.setOnClickListener(v -> checkUpdate(true));
        root.addView(update);

        root.addView(text("সম্পর্কে", 18, fg, true));
        root.addView(text("K Board সংস্করণ " + Version.NAME
                + " — তুমি যা টাইপ করো তা কখনোই ইন্টারনেটে যায় না। "
                + "ইন্টারনেট শুধু দুই কাজে: এই সেটিংস অ্যাপে আপডেট দেখা, আর তুমি "
                + "GIF প্যানেল খুলে খুঁজলে। 🎤 ভয়েসে গলা যায় Android-এর ভয়েস "
                + "সার্ভিসে লেখা বানাতে; K Board নিজে গলা জমায় না। "
                + "ক্লিপবোর্ডের লেখা শুধু এই ফোনেই থাকে।", 14, muted, false));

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
