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

    private Button chipEnable;
    private Button chipSelect;
    // Settings accordion cards (v3.9): one open at a time.
    private final java.util.List<LinearLayout> cardBodies = new ArrayList<>();
    private final java.util.List<TextView> cardChevrons = new ArrayList<>();
    private final java.util.List<TextView> cardDots = new ArrayList<>();
    private final java.util.List<TextView> cardSummaries = new ArrayList<>();
    private TextView clipboardSummary;
    private int openCard = -1;
    // Live keyboard preview (v3.1), pinned under the settings
    // scroll so size changes are visible while dragging.
    // v3.5: it rises only while a Keyboard size slider is being
    // dragged (or Reset is tapped) and drops away a few seconds
    // after — scrolling past the section must not raise it
    // (Krishna was only scrolling down to Check for updates).
    private KeyboardView previewKeyboard;
    private LinearLayout previewHolder;
    private android.view.View previewRule;
    private ScrollView settingsScroll;
    private LinearLayout settingsRoot;
    private LinearLayout outerLayout;
    private android.view.View sizeSectionTitle;
    private android.view.View sizeSectionEnd;
    private final android.os.Handler previewHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable hidePreviewRunnable = this::hidePreview;
    static final long PREVIEW_HIDE_DELAY_MS = 4000;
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
        root.setPadding(dp(24), dp(40), dp(24), dp(32));
        scroll.addView(root);

        // Live preview (v3.1): Krishna asked to watch the keyboard
        // change while he drags the Keyboard size sliders, so the
        // preview is pinned below the scrolling settings. v3.5:
        // it rises only while a size slider is dragged and drops
        // away a few seconds later; scrolling alone never raises
        // it. Picture only — touches do nothing.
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

        // ----- onboarding, compact (v3.9, demo A) -----
        android.text.SpannableString logo =
                new android.text.SpannableString("K • BOARD");
        logo.setSpan(new android.text.style.ForegroundColorSpan(TEAL),
                0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView logoView = text("", 30, INK, true);
        logoView.setText(logo);
        root.addView(logoView);
        root.addView(text("Bengali • Avro • English keyboard", 14, GREY, false),
                lp(-1, -2, 4));
        // Time-of-day greeting (v3.0), phone clock, no name.
        root.addView(text(Core.greetingForHour(
                java.util.Calendar.getInstance()
                        .get(java.util.Calendar.HOUR_OF_DAY)),
                34, INK, true), lp(-1, -2, 16));
        android.view.View rule = new android.view.View(this);
        rule.setBackgroundColor(TEAL);
        root.addView(rule, lp(dp(36), dp(4), 10));

        // Three small step chips; 1 and 2 act, 3 opens the test box.
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chipEnable = stepChip("1  Enable");
        chipEnable.setOnClickListener(v -> openInputMethodSettings());
        chipSelect = stepChip("2  Select");
        chipSelect.setOnClickListener(v -> openInputMethodPicker());
        Button chipTry = stepChip("3  Try it out");
        chips.addView(chipEnable, chipLp());
        chips.addView(chipSelect, chipLp());
        chips.addView(chipTry, chipLp());
        root.addView(chips, lp(-1, -2, 22));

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
        test.setVisibility(android.view.View.GONE);
        chipTry.setOnClickListener(v -> {
            boolean show = test.getVisibility() != android.view.View.VISIBLE;
            test.setVisibility(show ? android.view.View.VISIBLE
                    : android.view.View.GONE);
            if (show) test.requestFocus();
        });
        root.addView(test, lp(-1, -2, 14));
        root.addView(text("🔒  Your typing never leaves your phone.", 13, GREY, false),
                lp(-1, -2, 16));

        // ----- settings as accordion cards (v3.9, demo A) -----
        // Six cards, one open at a time, so the whole page fits
        // about one screen. Every earlier option lives in a card;
        // nothing was dropped and values are unchanged.
        root.addView(text("Settings", 24, INK, true), lp(-1, -2, 26));
        cardBodies.clear(); cardChevrons.clear(); cardDots.clear();

        // Typing: default layout, autocorrect, touch sensitivity.
        LinearLayout typing = settingsCard(root, "Typing",
                "Layout, autocorrect, sensitivity");
        typing.addView(text("Default layout", 16, INK, true), lp(-1, -2, 6));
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
        typing.addView(group, lp(-1, -2, 2));
        typing.addView(settingSwitch("Autocorrect", "autocorrect", true),
                lp(-1, -2, 10));
        typing.addView(text("Fixes clear spelling mistakes when you press "
                + "space. Backspace right after a fix brings your word back.",
                13, GREY, false), lp(-1, -2, 2));
        typing.addView(text("Touch sensitivity: Low — High", 16, INK, false),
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
        typing.addView(sensitivity, lp(-1, -2, 4));

        // Look: theme, borders, vibration, sound.
        LinearLayout look = settingsCard(root, "Look",
                "Theme, borders, sound");
        look.addView(text("Theme", 16, INK, true), lp(-1, -2, 6));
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
        look.addView(themeGroup, lp(-1, -2, 2));
        look.addView(text("The theme recolours the whole keyboard: "
                + "keys, toolbar and panels.", 13, GREY, false),
                lp(-1, -2, 2));
        look.addView(settingSwitch("Key borders", "key_borders", true),
                lp(-1, -2, 8));
        look.addView(settingSwitch("Vibration on key press", "haptics", true),
                lp(-1, -2, 4));
        look.addView(settingSwitch("Key press sound", "key_sound", true),
                lp(-1, -2, 4));

        // Size: keyboard size sliders + reset + drag-only preview.
        LinearLayout size = settingsCard(root, "Size",
                "Keyboard height, letters");
        sizeSectionTitle = text("Keyboard size", 16, INK, true);
        size.addView(sizeSectionTitle, lp(-1, -2, 6));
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
            size.addView(text(sizeDefs[i][0], 16, INK, false), lp(-1, -2, 10));
            SeekBar bar = sizeSlider(sizeDefs[i][1], ranges[i][0], ranges[i][1]);
            sizeBars.add(bar);
            size.addView(bar, lp(-1, -2, 2));
        }
        Button resetSize = pillButton("Reset size", false);
        resetSize.setOnClickListener(v -> {
            SharedPreferences.Editor e = prefs().edit();
            for (String[] d : sizeDefs) e.putInt(d[1], 100);
            e.apply();
            for (int i = 0; i < sizeBars.size(); i++)
                sizeBars.get(i).setProgress(100 - sizeRanges[i][0]);
            showPreviewBriefly();
            toast("Keyboard size reset.");
        });
        size.addView(resetSize, lp(-1, -2, 12));
        sizeSectionEnd = text("Drag a slider and the live preview "
                + "appears below. Reset size brings back the default.",
                13, GREY, false);
        size.addView(sizeSectionEnd, lp(-1, -2, 4));

        // Clipboard: retention 1-24 hours, pinned never expire.
        int keepHours0 = Math.max(1, Math.min(24,
                prefs().getInt("clip_keep_hours", 24)));
        LinearLayout clipboard = settingsCard(root, "Clipboard",
                "Keep copies " + keepHours0
                        + (keepHours0 == 1 ? " hour" : " hours"));
        clipboardSummary = cardSummaries.get(cardSummaries.size() - 1);
        final TextView keepLabel = text("", 16, INK, false);
        clipboard.addView(keepLabel, lp(-1, -2, 6));
        SeekBar keepBar = new SeekBar(this);
        keepBar.setMax(23);
        keepBar.setProgressTintList(ColorStateList.valueOf(TEAL));
        keepBar.setThumbTintList(ColorStateList.valueOf(TEAL));
        keepBar.setProgress(keepHours0 - 1);
        keepLabel.setText("Keep copied items for: " + keepHours0
                + (keepHours0 == 1 ? " hour" : " hours"));
        keepBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int progress, boolean fromUser) {
                int h = progress + 1;
                String unit = h == 1 ? " hour" : " hours";
                keepLabel.setText("Keep copied items for: " + h + unit);
                if (clipboardSummary != null)
                    clipboardSummary.setText("Keep copies " + h + unit);
                if (fromUser)
                    prefs().edit().putInt("clip_keep_hours", h).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {}
            @Override public void onStopTrackingTouch(SeekBar b) {}
        });
        clipboard.addView(keepBar, lp(-1, -2, 2));
        clipboard.addView(text("Recent copied items older than this are "
                + "deleted by themselves. Pinned items are never "
                + "deleted.", 13, GREY, false), lp(-1, -2, 4));

        // Privacy: learning toggle + delete learned data.
        LinearLayout privacy = settingsCard(root, "Privacy",
                "Learning, delete data");
        privacy.addView(settingSwitch("Learn from typing",
                "learn_from_typing", true), lp(-1, -2, 6));
        privacy.addView(text("Learns the words you type so suggestions "
                + "match you. Turning this off stops new learning; "
                + "words already learned stay until you delete them.",
                13, GREY, false), lp(-1, -2, 2));
        Button deleteData = pillButton(
                "Delete learned words and data", false);
        deleteData.setTextColor(0xFFC62828);
        deleteData.setOnClickListener(v -> deleteLearnedData());
        privacy.addView(deleteData, lp(-1, -2, 12));
        privacy.addView(text("Deletes learned words, learned word pairs "
                + "and clipboard history. Pinned clips are kept.",
                13, GREY, false), lp(-1, -2, 6));
        privacy.addView(text("K Board never sends your typing anywhere.",
                14, INK, false), lp(-1, -2, 12));

        // Update: check button + version.
        LinearLayout updateCard = settingsCard(root, "Update",
                "Version " + Version.NAME + " · Check now");
        Button update = pillButton("Check for updates", true);
        update.setOnClickListener(v -> checkUpdate(true));
        updateCard.addView(update, lp(-1, -2, 6));
        updateCard.addView(text("Version " + Version.NAME
                + " · Internet is only used for updates, GIF search and voice typing.",
                13, GREY, false), lp(-1, -2, 10));

        root.addView(text("Tap a section to open it.", 13, GREY, false),
                lp(-1, -2, 16));
        openSettingsCard(0);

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
        refreshPreview();
        setContentView(outer);
        root.requestFocus();
        if (getIntent() != null && getIntent().getBooleanExtra("request_mic", false)
                && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 7);
        }
        checkUpdate(false);
    }


    private LinearLayout.LayoutParams chipLp() {
        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -2, 1f);
        p.rightMargin = dp(8);
        return p;
    }

    /** Small onboarding chip (v3.9): light teal pill, demo A. */
    private Button stepChip(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(TEAL);
        b.setBackground(pill(0xFFE3F2F3, 0, 0));
        b.setMinHeight(dp(44));
        b.setMinimumHeight(dp(44));
        b.setStateListAnimator(null);
        return b;
    }

    /** One settings card (v3.9): header with dot, title, summary
     *  and chevron; tapping opens this card and closes the rest.
     *  Returns the body to fill with the section's options. */
    private LinearLayout settingsCard(LinearLayout root, String title,
                                      String summary) {
        final int index = cardBodies.size();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(18));
        bg.setColor(Color.WHITE);
        bg.setStroke(dp(1), 0xFFDDDDDD);
        card.setBackground(bg);
        card.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView dot = text("●", 14, 0xFFBFDCDC, false);
        dot.setLayoutParams(new LinearLayout.LayoutParams(dp(26), -2));
        header.addView(dot);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(text(title, 19, INK, true));
        TextView sum = text(summary, 13, GREY, false);
        col.addView(sum);
        header.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView chevron = text("›", 22, GREY, false);
        header.addView(chevron);
        header.setOnClickListener(v -> openSettingsCard(index));
        card.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setVisibility(android.view.View.GONE);
        card.addView(body, lp(-1, -2, 8));

        cardBodies.add(body);
        cardChevrons.add(chevron);
        cardDots.add(dot);
        cardSummaries.add(sum);
        root.addView(card, lp(-1, -2, 12));
        return body;
    }

    /** Open one settings card, close the others (v3.9). Tapping
     *  the open card's header again closes it. */
    void openSettingsCard(int index) {
        openCard = (index == openCard) ? -1 : index;
        for (int i = 0; i < cardBodies.size(); i++) {
            boolean open = i == openCard;
            cardBodies.get(i).setVisibility(open
                    ? android.view.View.VISIBLE : android.view.View.GONE);
            cardChevrons.get(i).setText(open ? "⌄" : "›");
            cardDots.get(i).setTextColor(open ? TEAL : 0xFFBFDCDC);
        }
    }
    int openCardIndex() { return openCard; }
    int settingsCardCount() { return cardBodies.size(); }
    LinearLayout settingsCardBody(int i) { return cardBodies.get(i); }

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

    /** v3.5: raise the live preview while a Keyboard size
     *  slider is dragged (or Reset tapped); it drops away a few
     *  seconds after the last drag. Scrolling, theme, layout
     *  and key-borders changes never raise it. */
    void showPreviewBriefly() {
        if (previewHolder == null) return;
        refreshPreview();
        previewHolder.setVisibility(android.view.View.VISIBLE);
        if (previewRule != null)
            previewRule.setVisibility(android.view.View.VISIBLE);
        previewHandler.removeCallbacks(hidePreviewRunnable);
        previewHandler.postDelayed(hidePreviewRunnable,
                PREVIEW_HIDE_DELAY_MS);
    }
    void hidePreview() {
        if (previewHolder != null)
            previewHolder.setVisibility(android.view.View.GONE);
        if (previewRule != null)
            previewRule.setVisibility(android.view.View.GONE);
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
                // Save on drag and on Reset's programmatic move alike.
                prefs().edit().putInt(key, progress + min).apply();
                // Only a real drag raises the preview (v3.5);
                // Reset raises it from its own click handler.
                if (fromUser) showPreviewBriefly();
                else refreshPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar b) {
                showPreviewBriefly();
            }
            @Override public void onStopTrackingTouch(SeekBar b) {
                // Restart the hide timer from finger-up.
                showPreviewBriefly();
            }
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
        if (chipEnable != null)
            chipEnable.setText(enabled ? "1  Enable ✓" : "1  Enable");
        if (chipSelect != null)
            chipSelect.setText(selected ? "2  Select ✓" : "2  Select");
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
