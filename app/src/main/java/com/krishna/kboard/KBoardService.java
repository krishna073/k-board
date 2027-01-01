package com.krishna.kboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Vibrator;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** K Board input method: Bengali / Avro phonetic / English, 100% offline. */
public class KBoardService extends InputMethodService implements KeyboardView.Listener {
    static final String PREFS = "kboard";
    private KeyboardView keyboard;
    private LinearLayout container;
    private ScrollView panel;
    private LinearLayout panelContent;
    private TextView panelTitle;
    private int mode = KeyboardView.MODE_BN;
    private final StringBuilder avroBuffer = new StringBuilder();
    private Core.ClipboardStore clipStore;
    private ClipboardManager clipboard;
    private boolean passwordField = false;

    static final String[] EMOJIS = {
        "😀","😁","😂","🤣","😊","😍","😘","😎","🤔","😴","😢","😭","😡","🥰","😇","🙂",
        "🙃","😉","😌","😋","🤤","😜","🤪","🫠","🤗","🤫","🤭","🙄","😬","🥹","😱","🥳",
        "👍","👎","👏","🙏","💪","✌️","🤞","👌","🤲","🤝","❤️","💔","💖","💯","🔥","✨",
        "⭐","🌙","☀️","🌧️","🌈","🌸","🌺","🍀","🌴","🍎","🍌","🍇","🍉","🍓","🥭","🍍",
        "🍚","🍛","🍔","🍕","🍟","🍰","🍫","☕","🍵","🥤","⚽","🏏","🏸","🚲","🚗","✈️",
        "🏠","🕌","🛕","📱","💻","📚","✏️","💰","💎","👑","🎂","🎁","🎉","🎵","📷","👀",
        "🐶","🐱","🐦","🐟","🦋","🌹","🪔","🕉️","☪️","🇧🇩","🇮🇳","✅","❌","⏰","📍","💡"
    };

    private SharedPreferences prefs() { return getSharedPreferences(PREFS, MODE_PRIVATE); }
    private boolean darkTheme() { return prefs().getBoolean("dark", true); }

    @Override public void onCreate() {
        super.onCreate();
        mode = prefs().getInt("layout", KeyboardView.MODE_BN);
        clipStore = new Core.ClipboardStore(prefs().getString("clips", ""));
        clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.addPrimaryClipChangedListener(() -> {
                String t = currentClipText();
                if (t != null) { clipStore.add(t); saveClips(); }
            });
        }
    }

    private String currentClipText() {
        try {
            if (clipboard != null && clipboard.hasPrimaryClip()) {
                ClipData cd = clipboard.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0) {
                    CharSequence cs = cd.getItemAt(0).coerceToText(this);
                    if (cs != null) return cs.toString();
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
    private void saveClips() {
        prefs().edit().putString("clips", clipStore.serialize()).apply();
    }

    @Override public View onCreateInputView() {
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(darkTheme() ? 0xFF0A0A0A : 0xFFF2F2F2);

        panel = new ScrollView(this);
        panelContent = new LinearLayout(this);
        panelContent.setOrientation(LinearLayout.VERTICAL);
        panel.addView(panelContent);
        panel.setVisibility(View.GONE);

        keyboard = new KeyboardView(this);
        keyboard.setListener(this);
        keyboard.setDark(darkTheme());
        keyboard.setMode(mode);

        container.addView(panel, new LinearLayout.LayoutParams(-1, dp(334)));
        container.addView(keyboard, new LinearLayout.LayoutParams(-1, -2));
        updateSuggestions();
        return container;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        avroBuffer.setLength(0);
        int type = info.inputType & InputType.TYPE_MASK_CLASS;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        passwordField = type == InputType.TYPE_CLASS_TEXT &&
                (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                 variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                 variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        if (keyboard != null) {
            keyboard.setDark(darkTheme());
            keyboard.setMode(mode);
            updateSuggestions();
        }
        hidePanel();
    }

    @Override public void onFinishInput() {
        commitAvro();
        super.onFinishInput();
    }

    // ---------- composing / suggestions ----------
    private InputConnection ic() { return getCurrentInputConnection(); }

    private void commitAvro() {
        if (avroBuffer.length() == 0) return;
        InputConnection c = ic();
        if (c != null) c.commitText(Core.avro(avroBuffer.toString()), 1);
        avroBuffer.setLength(0);
    }

    private String wordBeforeCursor() {
        InputConnection c = ic();
        if (c == null) return "";
        CharSequence before = c.getTextBeforeCursor(48, 0);
        if (before == null) return "";
        String s = before.toString();
        int i = s.length();
        while (i > 0) {
            char ch = s.charAt(i - 1);
            if (Character.isWhitespace(ch) || "।,.!?;:()[]{}\"'".indexOf(ch) >= 0) break;
            i--;
        }
        return s.substring(i);
    }

    private void updateSuggestions() {
        if (keyboard == null) return;
        if (passwordField) { keyboard.setSuggestions(new ArrayList<>()); return; }
        List<String> out = new ArrayList<>();
        if (mode == KeyboardView.MODE_AVRO && avroBuffer.length() > 0) {
            String bn = Core.avro(avroBuffer.toString());
            out.add(bn);
            for (String s : Core.suggest(Words.BENGALI, bn, 4))
                if (!out.contains(s)) out.add(s);
        } else if (mode == KeyboardView.MODE_BN) {
            out = Core.suggest(Words.BENGALI, wordBeforeCursor(), 3);
        } else if (mode == KeyboardView.MODE_EN) {
            out = Core.suggest(Words.ENGLISH, wordBeforeCursor(), 3);
        }
        while (out.size() > 3) out.remove(out.size() - 1);
        keyboard.setSuggestions(out);
    }

    // ---------- KeyboardView.Listener ----------
    @Override public void onChar(String text) {
        InputConnection c = ic();
        if (c == null) return;
        if (mode == KeyboardView.MODE_AVRO && text.length() == 1 &&
                ((text.charAt(0) >= 'a' && text.charAt(0) <= 'z') ||
                 (text.charAt(0) >= 'A' && text.charAt(0) <= 'Z'))) {
            avroBuffer.append(text);
            c.setComposingText(Core.avro(avroBuffer.toString()), 1);
        } else {
            commitAvro();
            c.commitText(text, 1);
        }
        updateSuggestions();
    }

    /** Kar form chosen: replace just-typed consonant (ক → কা). Bengali only;
     *  the IME never touches the network. */
    @Override public void onReplace(String oldText, String newText) {
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        if (oldText != null && !oldText.isEmpty())
            c.deleteSurroundingText(oldText.length(), 0);
        c.commitText(newText, 1);
        updateSuggestions();
    }

    @Override public void onDelete() {
        InputConnection c = ic();
        if (c == null) return;
        if (avroBuffer.length() > 0) {
            avroBuffer.deleteCharAt(avroBuffer.length() - 1);
            if (avroBuffer.length() == 0) c.finishComposingText();
            else c.setComposingText(Core.avro(avroBuffer.toString()), 1);
            // If buffer emptied after composing, clear composing region.
            if (avroBuffer.length() == 0) c.setComposingText("", 1);
        } else {
            CharSequence sel = c.getSelectedText(0);
            if (sel != null && sel.length() > 0) c.commitText("", 1);
            else c.deleteSurroundingText(1, 0);
        }
        updateSuggestions();
    }

    @Override public void onSpace() {
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        c.commitText(" ", 1);
        updateSuggestions();
    }

    @Override public void onEnter() {
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        EditorInfo info = getCurrentInputEditorInfo();
        int action = info != null ? info.imeOptions & EditorInfo.IME_MASK_ACTION : 0;
        if (info != null && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            c.performEditorAction(action);
        } else {
            c.commitText("\n", 1);
        }
        updateSuggestions();
    }

    @Override public void onGlobe() {
        commitAvro();
        mode = (mode + 1) % 3;
        prefs().edit().putInt("layout", mode).apply();
        if (keyboard != null) { keyboard.setMode(mode); keyboard.requestLayout(); }
        hidePanel();
        updateSuggestions();
    }

    @Override public void onSuggestion(String word) {
        InputConnection c = ic();
        if (c == null) return;
        if (mode == KeyboardView.MODE_AVRO && avroBuffer.length() > 0) {
            avroBuffer.setLength(0);
            c.commitText(word + " ", 1);
        } else {
            String cur = wordBeforeCursor();
            if (!cur.isEmpty()) c.deleteSurroundingText(cur.length(), 0);
            c.commitText(word + " ", 1);
        }
        updateSuggestions();
    }

    @Override public void onCursorMove(int dir) {
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        int code = dir > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
        c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
    }

    @Override public void onPressFeedback() {
        if (!prefs().getBoolean("haptics", true)) return;
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) v.vibrate(12);
        } catch (Exception ignored) {}
    }

    // ---------- panels ----------
    private void hidePanel() {
        if (panel != null) panel.setVisibility(View.GONE);
        if (keyboard != null) keyboard.setVisibility(View.VISIBLE);
    }
    private void showPanel() {
        if (panel != null) panel.setVisibility(View.VISIBLE);
        if (keyboard != null) keyboard.setVisibility(View.GONE);
    }

    private TextView panelHeader(String title) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button back = new Button(this);
        back.setText("← ফিরে যাও");
        back.setOnClickListener(v -> hidePanel());
        panelTitle = new TextView(this);
        panelTitle.setText(title);
        panelTitle.setTextSize(17);
        panelTitle.setTextColor(darkTheme() ? Color.WHITE : Color.BLACK);
        panelTitle.setPadding(dp(12), 0, 0, 0);
        bar.addView(back);
        bar.addView(panelTitle);
        panelContent.addView(bar);
        return panelTitle;
    }

    @Override public void onEmoji() {
        if (panelContent == null) return;
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(darkTheme() ? 0xFF0A0A0A : 0xFFF2F2F2);
        panelHeader("ইমোজি");
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(8);
        for (String e : EMOJIS) {
            TextView t = new TextView(this);
            t.setText(e);
            t.setTextSize(26);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(6), dp(8), dp(6), dp(8));
            t.setOnClickListener(v -> {
                commitAvro();
                InputConnection c = ic();
                if (c != null) c.commitText(e, 1);
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0; lp.height = -2;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(t, lp);
        }
        panelContent.addView(grid);
        showPanel();
    }

    @Override public void onClipboard() {
        if (panelContent == null) return;
        String cur = currentClipText();
        if (cur != null) { clipStore.add(cur); saveClips(); }
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(darkTheme() ? 0xFF0A0A0A : 0xFFF2F2F2);
        panelHeader("ক্লিপবোর্ড");
        List<String> items = clipStore.items();
        if (items.isEmpty()) {
            TextView t = new TextView(this);
            t.setText("কিছু কপি করা নেই। কোথাও লেখা কপি করলে এখানে আসবে।");
            t.setTextColor(darkTheme() ? 0xFFAAAAAA : 0xFF555555);
            t.setPadding(dp(16), dp(16), dp(16), dp(16));
            panelContent.addView(t);
        }
        for (String item : items) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView t = new TextView(this);
            t.setText(item.length() > 120 ? item.substring(0, 120) + "…" : item);
            t.setTextColor(darkTheme() ? Color.WHITE : Color.BLACK);
            t.setTextSize(15);
            t.setPadding(dp(16), dp(12), dp(8), dp(12));
            t.setOnClickListener(v -> {
                commitAvro();
                InputConnection c = ic();
                if (c != null) c.commitText(item, 1);
                hidePanel();
            });
            Button del = new Button(this);
            del.setText("✕");
            del.setOnClickListener(v -> {
                clipStore.remove(item); saveClips(); onClipboard();
            });
            row.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
            row.addView(del);
            panelContent.addView(row);
        }
        if (!items.isEmpty()) {
            Button clear = new Button(this);
            clear.setText("সব মুছে ফেলো");
            clear.setOnClickListener(v -> { clipStore.clear(); saveClips(); onClipboard(); });
            panelContent.addView(clear);
        }
        showPanel();
    }
}
