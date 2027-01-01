package com.krishna.kboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * First screen (v2.4, design B chosen by Krishna): white, minimal,
 * left-aligned onboarding — enable, select, try it out — with the
 * settings below it. All UI text is English; only the keyboard
 * letters themselves are Bengali.
 */
public class MainActivity extends Activity {
    static final int TEAL = 0xFF0E7C86;
    static final int INK = 0xFF111111;
    static final int GREY = 0xFF777777;

    private TextView tick1;
    private TextView tick2;
    // Live keyboard preview (v3.1), pinned under the settings
    // scroll so size/theme changes are visible while dragging.
    // v3.2: only while the Keyboard size section is on screen —
    // Krishna does not want it up all the time.
    private KeyboardView previewKeyboard;
    private LinearLayout previewHolder;
    private android.view.View previewRule;
    private ScrollView settingsScroll;
    private LinearLayout settingsRoot;
    private LinearLayout outerLayout;
    private android.view.View sizeSectionTitle;
    private android.view.View sizeSectionEnd;
    int pickerRequests;   // tests: Select button reached the picker call

    private SharedPreferences prefs() {
        return getSharedPreferences(KBoardService.PREFS, MODE_PRIVATE);
    }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h, int topMargin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.topMargin = dp(topMargin);
        return p;
    }

    private GradientDrawable pill(int fill, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(999));
        d.setColor(fill);
        if (strokeDp > 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    private Button pillButton(String label, boolean filled) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setTextColor(filled ? Color.WHITE : INK);
        b.setBackground(pill(filled ? INK : Color.WHITE, INK, filled ? 0 : 1));
        b.setMinHeight(dp(54));
        b.setMinimumHeight(dp(54));
        b.setStateListAnimator(null);
        return b;
    }

    /** One onboarding step: teal number, title + tick, subtitle, action. */
    private LinearLayout step(String number, String title, String subtitle,
                              android.view.View action, TextView[] tickOut) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView num = text(number, 24, TEAL, true);
        num.setLayoutParams(new LinearLayout.LayoutParams(dp(40), -2));
        row.addView(num);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = text(title, 25, INK, true);
        titleRow.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView tick = text("", 22, TEAL, true);
        tick.setGravity(Gravity.END);
        titleRow.addView(tick);
        col.addView(titleRow);
        if (subtitle != null) {
            TextView sub = text(subtitle, 15, GREY, false);
            col.addView(sub, lp(-1, -2, 2));
        }
        if (action != null) col.addView(action, lp(-1, -2, 14));
        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        if (tickOut != null) tickOut[0] = tick;
        return row;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        ScrollView scroll = new ScrollView(this);
        settingsScroll = scroll;
        scroll.setBackgroundColor(Color.WHITE);
        LinearLayout root = new LinearLayout(this);
        settingsRoot = root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(40), dp(64), dp(40), dp(40));
        scroll.addView(root);

        // Live preview (v3.1): Krishna asked to watch the keyboard
        // change while he drags the Keyboard size sliders, so the
        // preview is pinned below the scrolling settings. v3.2: it
        // only rises while the Keyboard size section is on screen
        // and goes away everywhere else. Picture only — touches
        // do nothing.
        previewHolder = new LinearLayout(this);
        previewHolder.setOrientation(LinearLayout.VERTICAL);
        previewHolder.setBackgroundColor(Color.WHITE);
        previewHolder.setPadding(dp(16), dp(6), dp(16), dp(10));
        TextView previewLabel = text("Live preview", 13, TEAL, true);
        previewHolder.addView(previewLabel);
        previewKeyboard = new KeyboardView(this);
        previewKeyboard.setContentDescription("Live keyboard preview");
        previewKeyboard.setFocusable(false);
        previewKeyboard.setOnTouchListener((v, e) -> true);
        previewHolder.addView(previewKeyboard,
                new LinearLayout.LayoutParams(-1, -2));
        previewHolder.setVisibility(android.view.View.GONE);

        // ----- onboarding (design B) -----
        root.addView(text("K • BOARD", 42, INK, true));
        root.addView(text("Bengali • Avro • English keyboard", 16, GREY, false),
                lp(-1, -2, 8));
        // Time-of-day greeting (v3.0), phone clock, no name.
        root.addView(text(Core.greetingForHour(
                java.util.Calendar.getInstance()
                        .get(java.util.Calendar.HOUR_OF_DAY)) + " 👋",
                18, TEAL, true), lp(-1, -2, 14));
        android.view.View rule = new android.view.View(this);
        rule.setBackgroundColor(TEAL);
        root.addView(rule, lp(dp(36), dp(4), 22));
        root.addView(text("Get started in three steps", 19, INK, false),
                lp(-1, -2, 26));

        Button enable = pillButton("Enable keyboard", true);
        enable.setOnClickListener(v -> openInputMethodSettings());
        TextView[] t1 = new TextView[1];
        root.addView(step("1", "Enable keyboard",
                "Turn on K Board in phone settings", enable, t1), lp(-1, -2, 44));
        tick1 = t1[0];

        Button select = pillButton("Select K Board", false);
        select.setOnClickListener(v -> openInputMethodPicker());
        TextView[] t2 = new TextView[1];
        root.addView(step("2", "Select K Board",
                "K Board will appear when you type", select, t2), lp(-1, -2, 40));
        tick2 = t2[0];

        EditText test = new EditText(this);
        test.setHint("Type here to test...");
        test.setTextSize(16);
        test.setTextColor(INK);
        test.setHintTextColor(0xFFAAAAAA);
        test.setPadding(dp(18), dp(14), dp(18), dp(14));
        test.setMinHeight(dp(56));
        GradientDrawable box = new GradientDrawable();
        box.setShape(GradientDrawable.RECTANGLE);
        box.setCornerRadius(dp(14));
        box.setColor(0xFFF7F7F7);
        box.setStroke(dp(1), 0xFFDDDDDD);
        test.setBackground(box);
        root.addView(step("3", "Try it out", null, test, null), lp(-1, -2, 40));

        root.addView(text("🔒  Your typing never leaves your phone.", 14, GREY, false),
                lp(-1, -2, 36));

        // ----- settings (English, same options/values as before) -----
        android.view.View divider = new android.view.View(this);
        divider.setBackgroundColor(0xFFE5E5E5);
        root.addView(divider, lp(-1, dp(1), 48));
        root.addView(text("Settings", 24, INK, true), lp(-1, -2, 28));

        root.addView(text("Default layout", 17, INK, true), lp(-1, -2, 20));
        RadioGroup group = new RadioGroup(this);
        String[] names = {"Bengali", "Avro phonetic", "English"};
        for (int i = 0; i < names.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(names[i]);
            rb.setTextColor(INK);
            rb.setTextSize(16);
            rb.setButtonTintList(ColorStateList.valueOf(TEAL));
            rb.setId(i + 100);
            group.addView(rb);
        }
        group.check(prefs().getInt("layout", 0) + 100);
        group.setOnCheckedChangeListener((g, id) -> {
            prefs().edit().putInt("layout", id - 100).apply();
            refreshPreview();
        });
        root.addView(group, lp(-1, -2, 6));

        root.addView(text("Typing", 17, INK, true), lp(-1, -2, 24));
        root.addView(settingSwitch("Autocorrect", "autocorrect", true),
                lp(-1, -2, 8));
        root.addView(text("Fixes clear spelling mistakes when you press "
                + "space. Backspace right after a fix brings your word back.",
                13, GREY, false), lp(-1, -2, 4));

        root.addView(text("Look and feel", 17, INK, true), lp(-1, -2, 24));
        root.addView(text("Theme", 16, INK, false), lp(-1, -2, 12));
        RadioGroup themeGroup = new RadioGroup(this);
        Core.Theme currentTheme = Core.themeById(
                prefs().getString("theme", null),
                prefs().getBoolean("dark", true));
        for (int i = 0; i < Core.THEMES.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(Core.THEMES[i].name);
            rb.setTextColor(INK);
            rb.setTextSize(16);
            rb.setButtonTintList(ColorStateList.valueOf(TEAL));
            rb.setId(i + 200);
            themeGroup.addView(rb);
            if (Core.THEMES[i] == currentTheme) themeGroup.check(i + 200);
        }
        themeGroup.setOnCheckedChangeListener((g, id) -> {
            Core.Theme chosen = Core.THEMES[id - 200];
            prefs().edit().putString("theme", chosen.id)
                    .putBoolean("dark", chosen.dark).apply();
            refreshPreview();
        });
        root.addView(themeGroup, lp(-1, -2, 4));
        root.addView(text("The theme recolours the whole keyboard: "
                + "keys, toolbar and panels.", 13, GREY, false),
                lp(-1, -2, 4));
        root.addView(settingSwitch("Vibration on key press", "haptics", true),
                lp(-1, -2, 4));
        root.addView(settingSwitch("Key borders", "key_borders", true), lp(-1, -2, 4));
        root.addView(text("Touch sensitivity: Low — High", 16, INK, false),
                lp(-1, -2, 16));
        SeekBar sensitivity = new SeekBar(this);
        sensitivity.setMax(4);
        sensitivity.setProgressTintList(ColorStateList.valueOf(TEAL));
        sensitivity.setThumbTintList(ColorStateList.valueOf(TEAL));
        sensitivity.setProgress(Core.clampSensitivity(
                prefs().getInt("touch_sensitivity", 4)) - 1);
        sensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                prefs().edit().putInt("touch_sensitivity", progress + 1).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        root.addView(sensitivity, lp(-1, -2, 6));

        // Keyboard size (v3.0): Krishna tunes the board himself.
        // Percent sliders, 100 = Gboard-proportioned default; the
        // keyboard picks them up next time it opens.
        sizeSectionTitle = text("Keyboard size", 17, INK, true);
        root.addView(sizeSectionTitle, lp(-1, -2, 24));
        final java.util.List<SeekBar> sizeBars = new ArrayList<>();
        final int[][] sizeRanges = new int[5][];
        String[][] sizeDefs = {
                {"Keyboard height", "kb_height"},
                {"Key spacing", "kb_spacing"},
                {"Letter size", "kb_letter"},
                {"Spacebar width", "kb_space"},
                {"Key corner roundness", "kb_corner"}};
        int[][] ranges = {{70, 130}, {0, 200}, {70, 140}, {60, 160}, {0, 200}};
        for (int i = 0; i < sizeDefs.length; i++) {
            sizeRanges[i] = ranges[i];
            root.addView(text(sizeDefs[i][0], 16, INK, false), lp(-1, -2, 12));
            SeekBar bar = sizeSlider(sizeDefs[i][1], ranges[i][0], ranges[i][1]);
            sizeBars.add(bar);
            root.addView(bar, lp(-1, -2, 2));
        }
        Button resetSize = pillButton("Reset size", false);
        resetSize.setOnClickListener(v -> {
            SharedPreferences.Editor e = prefs().edit();
            for (String[] d : sizeDefs) e.putInt(d[1], 100);
            e.apply();
            for (int i = 0; i < sizeBars.size(); i++)
                sizeBars.get(i).setProgress(100 - sizeRanges[i][0]);
            toast("Keyboard size reset.");
        });
        root.addView(resetSize, lp(-1, -2, 14));
        sizeSectionEnd = text("The live preview changes "
                + "as you drag. Reset size brings back the default.",
                13, GREY, false);
        root.addView(sizeSectionEnd, lp(-1, -2, 4));

        root.addView(text("Clipboard", 17, INK, true), lp(-1, -2, 24));
        final TextView keepLabel = text("", 16, INK, false);
        root.addView(keepLabel, lp(-1, -2, 12));
        SeekBar keepBar = new SeekBar(this);
        keepBar.setMax(23);
        keepBar.setProgressTintList(ColorStateList.valueOf(TEAL));
        keepBar.setThumbTintList(ColorStateList.valueOf(TEAL));
        int keepHours = Math.max(1, Math.min(24,
                prefs().getInt("clip_keep_hours", 24)));
        keepBar.setProgress(keepHours - 1);
        keepLabel.setText("Keep copied items for: " + keepHours
                + (keepHours == 1 ? " hour" : " hours"));
        keepBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int progress, boolean fromUser) {
                int h = progress + 1;
                keepLabel.setText("Keep copied items for: " + h
                        + (h == 1 ? " hour" : " hours"));
                if (fromUser)
                    prefs().edit().putInt("clip_keep_hours", h).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        root.addView(keepBar, lp(-1, -2, 2));
        root.addView(text("Recent copied items older than this are "
                + "deleted by themselves. Pinned items are never "
                + "deleted.", 13, GREY, false), lp(-1, -2, 4));

        root.addView(text("Privacy", 17, INK, true), lp(-1, -2, 24));
        root.addView(settingSwitch("Learn from typing",
                "learn_from_typing", true), lp(-1, -2, 8));
        root.addView(text("Learns the words you type so suggestions "
                + "match you. Turning this off stops new learning; "
                + "words already learned stay until you delete them.",
                13, GREY, false), lp(-1, -2, 4));
        Button deleteData = pillButton(
                "Delete learned words and data", false);
        deleteData.setTextColor(0xFFC62828);
        deleteData.setOnClickListener(v -> deleteLearnedData());
        root.addView(deleteData, lp(-1, -2, 14));
        root.addView(text("Deletes learned words, learned word pairs "
                + "and clipboard history. Pinned clips are kept.",
                13, GREY, false), lp(-1, -2, 6));
        root.addView(text("K Board never sends your typing anywhere.",
                14, INK, false), lp(-1, -2, 14));

        root.addView(text("Update", 17, INK, true), lp(-1, -2, 24));
        Button update = pillButton("Check for updates", true);
        update.setOnClickListener(v -> checkUpdate(true));
        root.addView(update, lp(-1, -2, 12));
        root.addView(text("Version " + Version.NAME
                + " · Internet is only used for updates, GIF search and voice typing.",
                13, GREY, false), lp(-1, -2, 14));

        // Do not auto-focus the test box: the keyboard should only
        // appear when the user taps it (step 3), not on app open.
        root.setFocusableInTouchMode(true);
        LinearLayout outer = new LinearLayout(this);
        outerLayout = outer;
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(Color.WHITE);
        outer.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        previewRule = new android.view.View(this);
        previewRule.setBackgroundColor(0xFFE5E5E5);
        previewRule.setVisibility(android.view.View.GONE);
        outer.addView(previewRule, new LinearLayout.LayoutParams(-1, dp(1)));
        outer.addView(previewHolder,
                new LinearLayout.LayoutParams(-1, -2));
        scroll.setOnScrollChangeListener(
                (v, x, y, oldX, oldY) -> updatePreviewVisibility());
        root.addOnLayoutChangeListener((v, l, t, r, b,
                ol, ot, orr, ob) -> updatePreviewVisibility());
        refreshPreview();
        scroll.post(this::updatePreviewVisibility);
        setContentView(outer);
        root.requestFocus();
        if (getIntent() != null && getIntent().getBooleanExtra("request_mic", false)
                && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 7);
        }
        checkUpdate(false);
    }

    /** Live preview (v3.1): mirror the saved layout, theme, key
     *  borders and Keyboard size percents in the pinned preview
     *  keyboard, resizing its holder to the previewed height. */
    void refreshPreview() {
        if (previewKeyboard == null) return;
        SharedPreferences p = prefs();
        int layout = Math.max(0, Math.min(2, p.getInt("layout", 0)));
        previewKeyboard.setMode(layout);
        previewKeyboard.setTheme(Core.themeById(
                p.getString("theme", null), p.getBoolean("dark", true)));
        previewKeyboard.setKeyBorders(p.getBoolean("key_borders", true));
        previewKeyboard.setSizePrefs(
                p.getInt("kb_height", 100), p.getInt("kb_spacing", 100),
                p.getInt("kb_letter", 100), p.getInt("kb_space", 100),
                p.getInt("kb_corner", 100));
        previewKeyboard.setSuggestions(new ArrayList<String>());
        previewKeyboard.setLayoutParams(new LinearLayout.LayoutParams(
                -1, dp(previewKeyboard.totalHeightDp())));
        previewKeyboard.requestLayout();
        previewKeyboard.invalidate();
        if (previewHolder != null) previewHolder.requestLayout();
    }
    KeyboardView previewKeyboard() { return previewKeyboard; }
    LinearLayout previewHolder() { return previewHolder; }
    ScrollView settingsScroll() { return settingsScroll; }
    android.view.View sizeSectionTitle() { return sizeSectionTitle; }
    android.view.View sizeSectionEnd() { return sizeSectionEnd; }

    /** Top of a settings view in root (scroll content) coordinates. */
    private int topInRoot(android.view.View v) {
        int top = 0;
        android.view.View cur = v;
        while (cur != null && cur != settingsRoot) {
            top += cur.getTop();
            android.view.ViewParent parent = cur.getParent();
            cur = parent instanceof android.view.View
                    ? (android.view.View) parent : null;
        }
        return top;
    }

    /** v3.2: the live preview rises only while the Keyboard size
     *  section is in the visible window and goes away elsewhere.
     *  The window is the area above where the preview sits
     *  (outer height minus preview height), computed the same
     *  whether the preview is shown or hidden, so toggling it
     *  cannot flip the decision back and forth. */
    void updatePreviewVisibility() {
        if (previewHolder == null || settingsScroll == null
                || sizeSectionTitle == null || sizeSectionEnd == null)
            return;
        int secTop = topInRoot(sizeSectionTitle);
        int secBottom = topInRoot(sizeSectionEnd)
                + sizeSectionEnd.getHeight();
        if (secBottom <= secTop) return;
        int winTop = settingsScroll.getScrollY();
        int outerH = outerLayout != null && outerLayout.getHeight() > 0
                ? outerLayout.getHeight() : settingsScroll.getHeight();
        if (outerH <= 0) return;
        int previewH = previewHolder.getHeight() > 0
                ? previewHolder.getHeight()
                : dp(previewKeyboard.totalHeightDp() + 28);
        int winH = outerH - previewH;
        if (winH < outerH / 3) winH = outerH / 2;
        // The Keyboard size title itself must be in the window
        // (with room for the first sliders under it). The whole
        // section is shorter than the window, so every slider is
        // reachable with the title on screen; once the title
        // scrolls away — Clipboard, Privacy and beyond — the
        // preview goes away too.
        boolean show = secTop >= winTop - dp(24)
                && secTop + dp(120) < winTop + winH;
        int vis = show ? android.view.View.VISIBLE
                : android.view.View.GONE;
        if (previewHolder.getVisibility() != vis)
            previewHolder.setVisibility(vis);
        if (previewRule != null && previewRule.getVisibility() != vis)
            previewRule.setVisibility(vis);
    }

    /** Privacy (v2.7): wipe learned words/pairs and clipboard
     *  history. Pinned clips are kept, as the note under the
     *  button says. */
    void deleteLearnedData() {
        Core.ClipboardStore clips = new Core.ClipboardStore(
                prefs().getString("clips", ""));
        clips.clear(); // recent only; pinned stay
        prefs().edit()
                .remove("user_dict_bn")
                .remove("user_dict_en")
                .putString("clips", clips.serialize())
                .apply();
        toast("Learned words and clipboard history deleted.");
    }

    /** Percent slider (v3.0 Keyboard size), saved on every drag. */
    private SeekBar sizeSlider(final String key, final int min, int max) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgressTintList(ColorStateList.valueOf(TEAL));
        bar.setThumbTintList(ColorStateList.valueOf(TEAL));
        int cur = prefs().getInt(key, 100);
        bar.setProgress(Math.max(min, Math.min(max, cur)) - min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int progress, boolean fromUser) {
                // Save on drag and on Reset's programmatic move alike;
                // the live preview follows either way (v3.1).
                prefs().edit().putInt(key, progress + min).apply();
                refreshPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        return bar;
    }

    private Switch settingSwitch(String label, String key, boolean def) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextColor(INK);
        s.setTextSize(16);
        s.setChecked(prefs().getBoolean(key, def));
        s.setOnCheckedChangeListener((b, checked) -> {
            prefs().edit().putBoolean(key, checked).apply();
            if ("key_borders".equals(key)) refreshPreview();
        });
        return s;
    }

    // ---------- onboarding actions / step state ----------
    void openInputMethodSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        } catch (Exception e) {
            toast("Could not open keyboard settings.");
        }
    }

    void openInputMethodPicker() {
        pickerRequests++;
        try {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        } catch (Exception e) {
            toast("Could not open the keyboard picker.");
        }
    }

    /** IME ids look like "com.krishna.kboard/.KBoardService". */
    static boolean isOurIme(String id, String pkg) {
        return id != null && (id.equals(pkg) || id.startsWith(pkg + "/"));
    }
    static boolean isEnabledIn(Collection<String> enabledIds, String pkg) {
        if (enabledIds == null) return false;
        for (String id : enabledIds) if (isOurIme(id, pkg)) return true;
        return false;
    }
    static boolean isSelectedId(String defaultImeId, String pkg) {
        return isOurIme(defaultImeId, pkg);
    }

    void refreshStepState(boolean enabled, boolean selected) {
        if (tick1 != null) tick1.setText(enabled ? "✓" : "");
        if (tick2 != null) tick2.setText(selected ? "✓" : "");
    }

    private void refreshStepStateFromSystem() {
        boolean enabled = false;
        try {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                List<String> ids = new ArrayList<>();
                for (InputMethodInfo info : imm.getEnabledInputMethodList())
                    ids.add(info.getId());
                enabled = isEnabledIn(ids, getPackageName());
            }
        } catch (Exception ignored) {}
        String def = null;
        try {
            def = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.DEFAULT_INPUT_METHOD);
        } catch (Exception ignored) {}
        refreshStepState(enabled, isSelectedId(def, getPackageName()));
    }

    @Override protected void onResume() {
        super.onResume();
        // Coming back from system settings / the picker: re-check ticks.
        refreshStepStateFromSystem();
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
                            .setTitle("Update available")
                            .setMessage("K Board " + result.newer.version
                                    + " is out. Download and install it now?")
                            .setNegativeButton("Later", null)
                            .setPositiveButton("Update",
                                    (d, w) -> downloadUpdate(result.newer.apkUrl))
                            .show();
                } else if (manual) {
                    toast(result.reached
                            ? "You are on the latest version (" + Version.NAME + ")."
                            : "Could not check for updates. Check your internet and try again.");
                }
            });
        }).start();
    }

    private void downloadUpdate(String apkUrl) {
        toast("Downloading update…");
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
                    catch (Exception e) { toast("Could not start the install."); }
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast(
                        "Could not download the update. Check your internet and try again."));
            }
        }).start();
    }
}
