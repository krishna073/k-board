package com.krishna.kboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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

/** K Board input method: Bengali / Avro / English. Typing is offline;
 *  network only for user-opened GIF search; voice via Android recognizer. */
public class KBoardService extends InputMethodService implements KeyboardView.Listener {
    static final String PREFS = "kboard";
    private KeyboardView keyboard;
    private LinearLayout container;
    // v2.9: the panel header (back button + title) is FIXED above
    // the scrolling content. Before, the header lived inside the
    // ScrollView, so scrolling the emoji grid carried the back
    // button off-screen and there was no visible way back or to
    // delete a wrong emoji (Krishna's screenshot, 1 Jan 2027).
    private LinearLayout panel;
    private LinearLayout panelHeaderHolder;
    // v3.8: fixed footer below the scrolling panel content, so
    // Emoji Kitchen's Send button stays visible while its
    // 60-emoji grid scrolls.
    private LinearLayout panelFooterHolder;
    private ScrollView panelScroll;
    private LinearLayout panelContent;
    private TextView panelTitle;
    private int mode = KeyboardView.MODE_BN;
    private final StringBuilder avroBuffer = new StringBuilder();
    private Core.ClipboardStore clipStore;
    // v2.5: bundled dictionary + next-word prediction + learning.
    // Learned words/pairs live only in SharedPreferences on the phone.
    private Core.Dict dictBn;
    private Core.Dict dictEn;
    private Core.Bigrams bigramsBn;
    private Core.UserDict userBn;
    private Core.UserDict userEn;
    private ClipboardManager clipboard;
    private boolean passwordField = false;
    // v2.6 autocorrect: the last correction made, so the strip can
    // show fixed + original and an immediate backspace can undo it.
    private String lastCorrectionOriginal;
    private String lastCorrectionFixed;
    private String lastCorrectionSep;
    // GIF search state. v3.2 (Krishna: the results grid stayed
    // above the keyboard eating space): the panel takes the whole
    // keyboard area like Gboard — back arrow + search on top,
    // results grid below. Tapping the search box raises the
    // English keyboard (compact panel above it) and key presses
    // go into the search box, not the host app; searching drops
    // the keyboard again so results get the full area.
    private boolean gifMode = false;
    private boolean gifKeyboardUp = false;
    private int gifFullHeightDp = 330;
    private int modeBeforeGif = KeyboardView.MODE_BN;
    private final StringBuilder gifQuery = new StringBuilder();
    private TextView gifQueryView;
    private TextView gifStatus;
    private GridLayout gifGrid;
    InputConnection testConnection;   // tests inject a recording connection
    String lastGifSearchUrl;          // for tests: last built search URL
    boolean gifFetchEnabled = true;   // tests disable the network fetch

    static final String[] EMOJIS = {
        "😀","😁","😂","🤣","😊","😍","😘","😎","🤔","😴","😢","😭","😡","🥰","😇","🙂",
        "🙃","😉","😌","😋","🤤","😜","🤪","🫠","🤗","🤫","🤭","🙄","😬","🥹","😱","🥳",
        "👍","👎","👏","🙏","💪","✌️","🤞","👌","🤲","🤝","❤️","💔","💖","💯","🔥","✨",
        "⭐","🌙","☀️","🌧️","🌈","🌸","🌺","🍀","🌴","🍎","🍌","🍇","🍉","🍓","🥭","🍍",
        "🍚","🍛","🍔","🍕","🍟","🍰","🍫","☕","🍵","🥤","⚽","🏏","🏸","🚲","🚗","✈️",
        "🏠","🕌","🛕","📱","💻","📚","✏️","💰","💎","👑","🎂","🎁","🎉","🎵","📷","👀",
        "🐶","🐱","🐦","🐟","🦋","🌹","🪔","🕉️","☪️","🇧🇩","🇮🇳","✅","❌","⏰","📍","💡"
    };

    // v3.8: newest Unicode emojis first (Krishna: "new emojis
    // should be on my keyboard before anyone else's"). Unicode
    // 16.0 (2024) then 15.1/15.0 (2023/2022). Filtered at
    // runtime with Paint.hasGlyph, so any the phone font cannot
    // draw (tofu boxes) are simply not shown.
    static final String[] NEW_EMOJIS = {
        "🫩","🫆","🫟","🪉","🪏","🪾","🫜",
        "🫨","🩷","🩵","🩶","🫎","🫏","🪽","🪿","🪼","🪻",
        "🫛","🫚","🪭","🪮","🪇","🪈","🪯",
        "🫠","🫡","🫥","🫢","🫣","🫦","🫧","🥹","🫶","🪩","🪫","🛝"
    };
    /** New emojis this phone's font can actually draw. */
    java.util.List<String> newEmojisShown() {
        android.graphics.Paint paint = new android.graphics.Paint();
        java.util.List<String> out = new java.util.ArrayList<>();
        for (String e : NEW_EMOJIS)
            if (paint.hasGlyph(e)) out.add(e);
        return out;
    }

    private SharedPreferences prefs() { return getSharedPreferences(PREFS, MODE_PRIVATE); }

    /** Bundled dictionary asset lines; empty if unreadable (the
     *  curated Words lists still work on their own). */
    private List<String> assetLines(String name) {
        List<String> out = new ArrayList<>();
        try (java.io.BufferedReader r = new java.io.BufferedReader(
                new java.io.InputStreamReader(
                        getAssets().open(name),
                        java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null)
                if (!line.trim().isEmpty()) out.add(line.trim());
        } catch (Exception ignored) {}
        return out;
    }
    private Core.UserDict userDict() {
        return mode == KeyboardView.MODE_EN ? userEn : userBn;
    }
    private void saveUserDict() {
        prefs().edit()
            .putString("user_dict_bn", userBn.serialize())
            .putString("user_dict_en", userEn.serialize())
            .apply();
    }
    /** Learn a finished word and the pair before it (v2.5). Never in
     *  password fields; stored only on this phone. */
    void learnWord(String prev, String word) {
        // Privacy (v2.7): "Learn from typing" off stops all new
        // learning; words learned before stay until deleted.
        if (!prefs().getBoolean("learn_from_typing", true)) return;
        if (passwordField || gifMode || word == null) return;
        String w = mode == KeyboardView.MODE_EN
                ? word.trim().toLowerCase() : word.trim();
        String p = prev == null ? null
                : (mode == KeyboardView.MODE_EN
                        ? prev.trim().toLowerCase() : prev.trim());
        userDict().learn(p, w);
        saveUserDict();
    }
    private boolean autocorrectEnabled() {
        return prefs().getBoolean("autocorrect", true);
    }
    private void clearCorrection() {
        lastCorrectionOriginal = null;
        lastCorrectionFixed = null;
        lastCorrectionSep = null;
    }
    private boolean darkTheme() { return theme().dark; }
    /** v2.7 theme pack: stored theme id, falling back to the old
     *  dark/light preference for existing users. */
    Core.Theme theme() {
        return Core.themeById(prefs().getString("theme", null),
                prefs().getBoolean("dark", true));
    }
    void applyTheme() {
        Core.Theme t = theme();
        if (container != null) container.setBackgroundColor(t.bg);
        if (panel != null) panel.setBackgroundColor(t.bg);
        if (panelHeaderHolder != null)
            panelHeaderHolder.setBackgroundColor(t.bg);
        if (keyboard != null) keyboard.setTheme(t);
    }
    private GradientDrawable rounded(int fill, int stroke, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(radiusDp));
        d.setColor(fill);
        if (stroke != 0) d.setStroke(Math.max(1, dp(1)), stroke);
        return d;
    }
    private void stylePanelButton(Button b, boolean accent) {
        Core.Theme t = theme();
        b.setAllCaps(false);
        b.setTextColor(accent ? t.accent : t.text);
        b.setBackground(rounded(accent ? t.accentSoft : t.card,
                accent ? t.accent : t.cardStroke, 14));
        b.setStateListAnimator(null);
    }
    private boolean keyBorders() { return prefs().getBoolean("key_borders", true); }
    private int touchSensitivity() {
        return Core.clampSensitivity(prefs().getInt("touch_sensitivity", 4));
    }
    /** v3.0 Keyboard size sliders (percent, 100 = default). */
    private void applySizePrefs() {
        if (keyboard == null) return;
        keyboard.setSizePrefs(
                prefs().getInt("kb_height", 100),
                prefs().getInt("kb_spacing", 100),
                prefs().getInt("kb_letter", 100),
                prefs().getInt("kb_space", 100),
                prefs().getInt("kb_corner", 100));
    }

    private final SharedPreferences.OnSharedPreferenceChangeListener
            sizeListener = (sp, key) -> {
        if (key != null && key.startsWith("kb_")) applySizePrefs();
    };

    @Override public void onCreate() {
        super.onCreate();
        prefs().registerOnSharedPreferenceChangeListener(sizeListener);
        mode = prefs().getInt("layout", KeyboardView.MODE_BN);
        clipStore = new Core.ClipboardStore(prefs().getString("clips", ""));
        pruneClips();
        dictBn = new Core.Dict(Words.BENGALI, assetLines("dict_bn.txt"));
        dictEn = new Core.Dict(Words.ENGLISH, assetLines("dict_en.txt"));
        bigramsBn = new Core.Bigrams(assetLines("bigram_bn.txt"));
        userBn = new Core.UserDict(prefs().getString("user_dict_bn", ""));
        userEn = new Core.UserDict(prefs().getString("user_dict_en", ""));
        clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.addPrimaryClipChangedListener(this::captureCurrentClip);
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
    /** Clipboard retention (v3.0): recent clips older than the
     *  chosen hours (1-24, default 24) are deleted; pinned stay. */
    private void pruneClips() {
        if (clipStore == null) return;
        int hours = Math.max(1, Math.min(24,
                prefs().getInt("clip_keep_hours", 24)));
        if (clipStore.pruneExpired(System.currentTimeMillis(), hours) > 0)
            saveClips();
    }
    private void saveClips() {
        prefs().edit().putString("clips", clipStore.serialize()).apply();
    }

    /** Read the system clipboard into history if possible (v2.3).
     *  Android 10+ only lets the focused app or the default IME read the
     *  clipboard, and the change listener is not delivered while the
     *  keyboard is hidden — so copies made in other apps often never
     *  reached history and "paste" had nothing to paste. Capture is
     *  therefore retried every time the keyboard starts/shows/opens the
     *  clipboard panel, not only on the listener. */
    String captureCurrentClip() {
        String t = currentClipText();
        if (t != null && !t.trim().isEmpty()) { clipStore.add(t); saveClips(); }
        return t;
    }

    /** Paste known text at the cursor (v2.3). commitText's result was
     *  previously ignored, so a refused commit failed silently. If the
     *  editor refuses direct commit, put the text on the system
     *  clipboard and ask the editor itself to paste — that path also
     *  works where the IME may not read the clipboard directly. */
    boolean pasteText(String text) {
        if (text == null || text.isEmpty()) return false;
        InputConnection c = ic();
        if (c == null) return false;
        commitAvro();
        boolean done = false;
        try {
            c.beginBatchEdit();
            done = c.commitText(text, 1);
        } catch (Exception ignored) {
        } finally {
            try { c.endBatchEdit(); } catch (Exception ignored) {}
        }
        if (done) { updateSuggestions(); return true; }
        try {
            if (clipboard != null)
                clipboard.setPrimaryClip(ClipData.newPlainText("K Board", text));
            if (c.performContextMenuAction(android.R.id.paste)) {
                updateSuggestions();
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    /** One-tap paste of the latest copy (v2.3), for when long-press
     *  paste in the host field does nothing. Order: text we can read
     *  ourselves, then the editor's own paste action (the host app
     *  reads the system clipboard itself, bypassing IME clipboard
     *  restrictions), then the newest history item. */
    boolean pasteLatest() {
        InputConnection c = ic();
        if (c == null) return false;
        String t = captureCurrentClip();
        if (t != null && !t.trim().isEmpty()) return pasteText(t);
        commitAvro();
        try {
            if (c.performContextMenuAction(android.R.id.paste)) {
                updateSuggestions();
                return true;
            }
        } catch (Exception ignored) {}
        java.util.List<String> items = clipStore.items();
        return !items.isEmpty() && pasteText(items.get(0));
    }

    @Override public View onCreateInputView() {
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(theme().bg);

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(theme().bg);
        panelHeaderHolder = new LinearLayout(this);
        panelHeaderHolder.setOrientation(LinearLayout.VERTICAL);
        panelScroll = new ScrollView(this);
        panelContent = new LinearLayout(this);
        panelContent.setOrientation(LinearLayout.VERTICAL);
        panelScroll.addView(panelContent);
        panel.addView(panelHeaderHolder,
                new LinearLayout.LayoutParams(-1, -2));
        panel.addView(panelScroll,
                new LinearLayout.LayoutParams(-1, 0, 1f));
        panelFooterHolder = new LinearLayout(this);
        panelFooterHolder.setOrientation(LinearLayout.VERTICAL);
        panel.addView(panelFooterHolder,
                new LinearLayout.LayoutParams(-1, -2));
        panel.setVisibility(View.GONE);

        keyboard = new KeyboardView(this);
        keyboard.setListener(this);
        keyboard.setTheme(theme());
        keyboard.setKeyBorders(keyBorders());
        keyboard.setSensitivity(touchSensitivity());
        applySizePrefs();
        keyboard.setMode(mode);

        container.addView(panel, new LinearLayout.LayoutParams(-1, dp(330)));
        container.addView(keyboard, new LinearLayout.LayoutParams(-1, -2));
        updateSuggestions();
        return container;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override public void onWindowShown() {
        super.onWindowShown();
        captureCurrentClip();
    }

    @Override public void onWindowHidden() {
        if (voiceSession.isActive()) stopVoice();
        super.onWindowHidden();
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        captureCurrentClip();
        avroBuffer.setLength(0);
        int type = info.inputType & InputType.TYPE_MASK_CLASS;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        passwordField = type == InputType.TYPE_CLASS_TEXT &&
                (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                 variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                 variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        if (keyboard != null) {
            applyTheme();
            keyboard.setKeyBorders(keyBorders());
            keyboard.setSensitivity(touchSensitivity());
            applySizePrefs();
            keyboard.setMode(mode);
            updateSuggestions();
        }
        hidePanel();
    }

    @Override public void onFinishInput() {
        if (voiceSession.isActive()) stopVoice();
        commitAvro();
        super.onFinishInput();
    }

    // ---------- composing / suggestions ----------
    private InputConnection ic() {
        return testConnection != null ? testConnection
                : getCurrentInputConnection();
    }

    private void commitAvro() {
        if (avroBuffer.length() == 0) return;
        InputConnection c = ic();
        if (c != null) c.commitText(Core.avro(avroBuffer.toString()), 1);
        avroBuffer.setLength(0);
    }

    private String wordBeforeCursor() {
        List<String> toks = tokensBeforeCursor();
        InputConnection c = ic();
        if (c == null) return "";
        CharSequence before = c.getTextBeforeCursor(96, 0);
        if (before == null || before.length() == 0) return "";
        char last = before.charAt(before.length() - 1);
        if (Character.isWhitespace(last)
                || "।,.!?;:()[]{}\"'".indexOf(last) >= 0) return "";
        return toks.isEmpty() ? "" : toks.get(toks.size() - 1);
    }

    /** Word tokens before the cursor, oldest first. */
    private List<String> tokensBeforeCursor() {
        List<String> out = new ArrayList<>();
        InputConnection c = ic();
        if (c == null) return out;
        CharSequence before = c.getTextBeforeCursor(160, 0);
        if (before == null) return out;
        for (String t : before.toString().split("[\\s।,.!?;:()\\[\\]{}\"']+"))
            if (!t.isEmpty()) out.add(t);
        return out;
    }
    /** The finished word before the current prefix, for prediction. */
    private String prevWord() {
        List<String> toks = tokensBeforeCursor();
        if (toks.isEmpty()) return null;
        String cur = wordBeforeCursor();
        if (!cur.isEmpty())
            return toks.size() >= 2 ? toks.get(toks.size() - 2) : null;
        return toks.get(toks.size() - 1);
    }
    /** Finish the current word with a separator (space/punctuation):
     *  autocorrect it if clearly wrong (v2.6), learn the final form,
     *  then commit separator. Known/learned words are never changed;
     *  password fields are never corrected or learned. */
    private void finishWordWithSeparator(String sep) {
        InputConnection c = ic();
        if (c == null) return;
        boolean avroComposing = mode == KeyboardView.MODE_AVRO
                && avroBuffer.length() > 0;
        String word;
        String prev;
        if (avroComposing) {
            word = Core.avro(avroBuffer.toString());
            List<String> toks = tokensBeforeCursor();
            prev = toks.size() >= 2 ? toks.get(toks.size() - 2) : null;
        } else {
            word = wordBeforeCursor();
            prev = prevWord();
        }
        String fixed = null;
        if (autocorrectEnabled() && !passwordField && !gifMode
                && word != null && word.length() >= 3) {
            fixed = mode == KeyboardView.MODE_EN
                    ? Core.autocorrect(word, dictEn, userEn)
                    : Core.autocorrect(word, dictBn, userBn);
        }
        if (word != null && word.length() >= 2)
            learnWord(prev, fixed != null ? fixed : word);
        if (avroComposing) {
            avroBuffer.setLength(0);
            c.commitText((fixed != null ? fixed : word) + sep, 1);
        } else if (fixed != null) {
            c.deleteSurroundingText(word.length(), 0);
            c.commitText(fixed + sep, 1);
        } else {
            c.commitText(sep, 1);
        }
        if (fixed != null) {
            lastCorrectionOriginal = word;
            lastCorrectionFixed = fixed;
            lastCorrectionSep = sep;
        } else {
            clearCorrection();
        }
        updateSuggestions();
    }

    private void updateSuggestions() {
        if (keyboard == null) return;
        if (gifMode || passwordField) {
            keyboard.setSuggestions(new ArrayList<>());
            return;
        }
        List<String> out = new ArrayList<>();
        if (lastCorrectionFixed != null) {
            // Show what changed: fixed word, original as alternative,
            // then next-word prediction. Only while the correction is
            // still right before the cursor.
            InputConnection c = ic();
            CharSequence before = c == null ? null
                    : c.getTextBeforeCursor(96, 0);
            String tail = lastCorrectionFixed + lastCorrectionSep;
            if (before != null && before.toString().endsWith(tail)) {
                out.add(lastCorrectionFixed);
                out.add(lastCorrectionOriginal);
                List<String> next = mode == KeyboardView.MODE_EN
                        ? Core.predictNext(
                                lastCorrectionFixed.toLowerCase(),
                                dictEn, null, userEn, 3)
                        : Core.predictNext(lastCorrectionFixed,
                                dictBn, bigramsBn, userBn, 3);
                for (String w : next)
                    if (!out.contains(w)) out.add(w);
                while (out.size() > 3) out.remove(out.size() - 1);
                keyboard.setSuggestions(out);
                return;
            }
            clearCorrection();
        }
        if (mode == KeyboardView.MODE_AVRO && avroBuffer.length() > 0) {
            String bn = Core.avro(avroBuffer.toString());
            out.add(bn);
            for (String s : dictBn.suggest(bn, userBn, 4))
                if (!out.contains(s)) out.add(s);
        } else if (mode == KeyboardView.MODE_BN
                || mode == KeyboardView.MODE_AVRO) {
            String cur = wordBeforeCursor();
            if (!cur.isEmpty()) out = dictBn.suggest(cur, userBn, 3);
            else out = Core.predictNext(prevWord(), dictBn, bigramsBn,
                    userBn, 3);
        } else if (mode == KeyboardView.MODE_EN) {
            String cur = wordBeforeCursor();
            if (!cur.isEmpty()) out = dictEn.suggest(cur, userEn, 3);
            else out = Core.predictNext(
                    prevWord() == null ? null
                            : prevWord().toLowerCase(),
                    dictEn, null, userEn, 3);
        }
        while (out.size() > 3) out.remove(out.size() - 1);
        keyboard.setSuggestions(out);
    }

    // ---------- KeyboardView.Listener ----------
    @Override public void onChar(String text) {
        if (gifMode) {
            if (text != null && !text.isEmpty() && gifQuery.length() < 60)
                gifQuery.append(text);
            refreshGifQueryView();
            return;
        }
        InputConnection c = ic();
        if (c == null) return;
        if (mode == KeyboardView.MODE_AVRO && text.length() == 1 &&
                ((text.charAt(0) >= 'a' && text.charAt(0) <= 'z') ||
                 (text.charAt(0) >= 'A' && text.charAt(0) <= 'Z'))) {
            avroBuffer.append(text);
            c.setComposingText(Core.avro(avroBuffer.toString()), 1);
        } else if (text.length() == 1
                && "।,.!?;:".indexOf(text.charAt(0)) >= 0) {
            finishWordWithSeparator(text);
            return;
        } else {
            clearCorrection();
            commitAvro();
            c.commitText(text, 1);
        }
        updateSuggestions();
    }

    /** Kar form chosen: replace just-typed consonant (ক → কা). Bengali only;
     *  the IME never touches the network. */
    @Override public void onReplace(String oldText, String newText) {
        if (gifMode) { onChar(newText); return; }
        clearCorrection();
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        if (oldText != null && !oldText.isEmpty())
            c.deleteSurroundingText(oldText.length(), 0);
        c.commitText(newText, 1);
        updateSuggestions();
    }

    @Override public void onDelete() {
        if (gifMode) {
            if (gifQuery.length() > 0) gifQuery.deleteCharAt(gifQuery.length() - 1);
            refreshGifQueryView();
            return;
        }
        InputConnection c = ic();
        if (c == null) return;
        if (lastCorrectionFixed != null && avroBuffer.length() == 0) {
            // Immediate backspace after a correction undoes it and
            // teaches the keyboard that Krishna meant his own word.
            CharSequence before = c.getTextBeforeCursor(96, 0);
            String tail = lastCorrectionFixed + lastCorrectionSep;
            if (before != null && before.toString().endsWith(tail)) {
                String original = lastCorrectionOriginal;
                clearCorrection();
                c.deleteSurroundingText(tail.length(), 0);
                c.commitText(original, 1);
                learnWord(null, original);
                updateSuggestions();
                return;
            }
            clearCorrection();
        }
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
        if (gifMode) {
            if (gifQuery.length() > 0
                    && gifQuery.charAt(gifQuery.length() - 1) != ' ')
                gifQuery.append(' ');
            refreshGifQueryView();
            return;
        }
        if (ic() == null) return;
        finishWordWithSeparator(" ");
    }

    @Override public void onEnter() {
        if (gifMode) { runGifSearch(); return; }
        InputConnection c = ic();
        if (c == null) return;
        clearCorrection();
        learnWord(prevWord(), wordBeforeCursor());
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
        if (gifMode) { hidePanel(); return; }
        clearCorrection();
        commitAvro();
        mode = (mode + 1) % 3;
        prefs().edit().putInt("layout", mode).apply();
        if (keyboard != null) { keyboard.setMode(mode); keyboard.requestLayout(); }
        hidePanel();
        updateSuggestions();
    }

    @Override public void onSuggestion(String word) {
        stopVoiceForKey();
        if (gifMode) return;
        InputConnection c = ic();
        if (c == null) return;
        if (lastCorrectionFixed != null
                && (word.equals(lastCorrectionOriginal)
                    || word.equals(lastCorrectionFixed))) {
            // Tapping the original in the correction strip reverts;
            // tapping the fixed word just accepts it. Either way the
            // separator stays and nothing extra is typed.
            String original = lastCorrectionOriginal;
            String tail = lastCorrectionFixed + lastCorrectionSep;
            String sep = lastCorrectionSep;
            boolean revert = word.equals(original);
            clearCorrection();
            if (revert) {
                CharSequence before = c.getTextBeforeCursor(96, 0);
                if (before != null && before.toString().endsWith(tail)) {
                    c.deleteSurroundingText(tail.length(), 0);
                    c.commitText(original + sep, 1);
                }
                learnWord(null, original);
            }
            updateSuggestions();
            return;
        }
        clearCorrection();
        learnWord(prevWord(), word);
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

    /** English long-press V/C/X/A (v2.5): paste latest copy, copy,
     *  cut, select all — through the editor's own actions, so they
     *  work in any app that supports them. */
    @Override public void onEditAction(String action) {
        if (gifMode || action == null) return;
        clearCorrection();
        InputConnection c = ic();
        if (c == null) return;
        commitAvro();
        try {
            if ("Paste".equals(action)) {
                pasteLatest();
                return;
            } else if ("Copy".equals(action)) {
                if (c.performContextMenuAction(android.R.id.copy))
                    captureCurrentClip();
            } else if ("Cut".equals(action)) {
                if (c.performContextMenuAction(android.R.id.cut))
                    captureCurrentClip();
            } else if ("Select all".equals(action)) {
                c.performContextMenuAction(android.R.id.selectAll);
            }
        } catch (Exception ignored) {}
        updateSuggestions();
    }

    @Override public void onCursorMove(int dir) {
        if (gifMode) return;
        clearCorrection();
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

    /** v3.6 key press sound (Krishna likes Gboard's delete
     *  "tuk"): Android's own keyboard sound effects, no audio
     *  files bundled. Silent/vibrate ringer stays silent. */
    @Override public void onKeySound(int kind) {
        if (!prefs().getBoolean("key_sound", true)) return;
        try {
            android.media.AudioManager am = (android.media.AudioManager)
                    getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            if (am.getRingerMode()
                    != android.media.AudioManager.RINGER_MODE_NORMAL)
                return;
            int fx = kind == 1
                    ? android.media.AudioManager.FX_KEYPRESS_DELETE
                    : kind == 2
                    ? android.media.AudioManager.FX_KEYPRESS_SPACEBAR
                    : android.media.AudioManager.FX_KEYPRESS_STANDARD;
            am.playSoundEffect(fx);
        } catch (Exception ignored) {}
    }

    // ---------- panels ----------
    private void setPanelHeight(int heightDp) {
        if (panel == null) return;
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(heightDp));
        panel.setLayoutParams(lp);
    }
    private void hidePanel() {
        stopRepeatDelete();
        clipEditMode = false;
        clipMenuItem = null;
        exitGifMode();
        if (panelFooterHolder != null) panelFooterHolder.removeAllViews();
        if (panel != null) panel.setVisibility(View.GONE);
        if (keyboard != null) keyboard.setVisibility(View.VISIBLE);
    }
    /** Emoji/clipboard/menu panels replace the keyboard (tap-to-pick,
     *  no typing needed inside them). */
    private void showPanel() {
        exitGifMode();
        // Panel matches the current layout's keyboard height
        // (per layout and the Keyboard size height slider).
        setPanelHeight(keyboard != null
                ? keyboard.totalHeightDp() : 330);
        if (panel != null) panel.setVisibility(View.VISIBLE);
        if (panelScroll != null) panelScroll.scrollTo(0, 0);
        if (keyboard != null) keyboard.setVisibility(View.GONE);
    }
    /** Leave GIF search: restore the layout the user was on. */
    private void exitGifMode() {
        if (!gifMode) return;
        gifMode = false;
        gifKeyboardUp = false;
        gifQuery.setLength(0);
        gifQueryView = null; gifStatus = null; gifGrid = null;
        if (keyboard != null) {
            keyboard.setSearchMode(false);
            keyboard.setMode(modeBeforeGif);
            keyboard.requestLayout();
        }
        updateSuggestions();
    }
    boolean gifModeActive() { return gifMode; }
    boolean gifKeyboardUp() { return gifKeyboardUp; }
    TextView gifQueryView() { return gifQueryView; }

    /** GIF typing state: compact panel above the English keyboard. */
    private void gifShowKeyboard() {
        gifKeyboardUp = true;
        setPanelHeight(248);
        if (keyboard != null) {
            keyboard.setVisibility(View.VISIBLE);
            keyboard.setSearchMode(true);
            keyboard.setMode(KeyboardView.MODE_EN);
            keyboard.requestLayout();
        }
    }
    /** GIF results state: panel takes the whole keyboard area. */
    private void gifShowResults() {
        gifKeyboardUp = false;
        setPanelHeight(gifFullHeightDp);
        if (keyboard != null) keyboard.setVisibility(View.GONE);
    }
    String gifQueryText() { return gifQuery.toString(); }

    private TextView panelHeader(String title) {
        return panelHeader(title, null, false);
    }
    private TextView panelHeader(String title, Runnable editAction) {
        return panelHeader(title, editAction, false);
    }
    /** Fixed header above the scrolling panel content (v2.9): the
     *  back arrow never scrolls away. The emoji panel also gets a
     *  backspace button so a wrong emoji can be deleted in place. */
    private TextView panelHeader(String title, Runnable editAction,
                                 boolean showBackspace) {
        Core.Theme t = theme();
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(8), dp(8), dp(4));
        bar.setBackgroundColor(t.bg);
        Button back = new Button(this);
        back.setText("\u2190");
        back.setTextSize(22);
        back.setTextColor(t.text);
        back.setAllCaps(false);
        back.setBackground(rounded(t.card, t.cardStroke, 999));
        back.setMinWidth(dp(48));
        back.setMinimumWidth(dp(48));
        back.setMinHeight(dp(48));
        back.setMinimumHeight(dp(48));
        back.setPadding(0, 0, 0, dp(2));
        back.setStateListAnimator(null);
        back.setContentDescription("Back to keyboard");
        back.setOnClickListener(v -> hidePanel());
        panelTitle = new TextView(this);
        panelTitle.setText(title);
        panelTitle.setTextSize(21);
        panelTitle.setTypeface(android.graphics.Typeface.create(
                "sans-serif-light", android.graphics.Typeface.NORMAL));
        panelTitle.setTextColor(t.text);
        panelTitle.setPadding(dp(14), 0, 0, 0);
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        bar.addView(panelTitle, new LinearLayout.LayoutParams(0, -2, 1f));
        if (showBackspace) bar.addView(panelBackspaceButton(t),
                new LinearLayout.LayoutParams(dp(56), dp(48)));
        if (editAction != null) {
            Button edit = new Button(this);
            edit.setText("\u270E");
            edit.setTextSize(19);
            edit.setTextColor(t.accent);
            edit.setAllCaps(false);
            edit.setBackground(rounded(t.bg, t.accent, 999));
            edit.setMinWidth(dp(44));
            edit.setMinimumWidth(dp(44));
            edit.setMinHeight(dp(44));
            edit.setMinimumHeight(dp(44));
            edit.setPadding(0, 0, 0, dp(2));
            edit.setStateListAnimator(null);
            edit.setContentDescription("Edit clips");
            edit.setOnClickListener(v -> editAction.run());
            bar.addView(edit, new LinearLayout.LayoutParams(dp(48), dp(48)));
        }
        if (panel != null) panel.setBackgroundColor(t.bg);
        if (panelFooterHolder != null) panelFooterHolder.removeAllViews();
        if (panelHeaderHolder != null) {
            panelHeaderHolder.removeAllViews();
            panelHeaderHolder.setBackgroundColor(t.bg);
            panelHeaderHolder.addView(bar);
        } else {
            panelContent.addView(bar);
        }
        return panelTitle;
    }

    private final android.os.Handler repeatHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable repeatDelete;

    /** Backspace for the emoji panel (v2.9): tap deletes the last
     *  character/emoji, holding keeps deleting. */
    private Button panelBackspaceButton(Core.Theme t) {
        Button del = new Button(this);
        del.setText("\u232B");
        del.setTextSize(22);
        del.setTextColor(t.text);
        del.setAllCaps(false);
        del.setBackground(rounded(t.card, t.cardStroke, 999));
        del.setMinWidth(dp(56));
        del.setMinimumWidth(dp(56));
        del.setMinHeight(dp(48));
        del.setMinimumHeight(dp(48));
        del.setPadding(0, 0, 0, dp(2));
        del.setStateListAnimator(null);
        del.setContentDescription("Delete");
        del.setOnClickListener(v -> deleteGrapheme());
        del.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    deleteGrapheme();
                    stopRepeatDelete();
                    repeatDelete = new Runnable() {
                        @Override public void run() {
                            deleteGrapheme();
                            repeatHandler.postDelayed(this, 60);
                        }
                    };
                    repeatHandler.postDelayed(repeatDelete, 380);
                    return true;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    stopRepeatDelete();
                    return true;
                default:
                    return true;
            }
        });
        return del;
    }
    private void stopRepeatDelete() {
        if (repeatDelete != null) {
            repeatHandler.removeCallbacks(repeatDelete);
            repeatDelete = null;
        }
    }

    /** Delete one whole character before the cursor — an emoji is
     *  several UTF-16 units (surrogate pair, variation selector,
     *  ZWJ sequence, flag), so deleting a single unit would leave
     *  half an emoji behind. Uses grapheme-cluster boundaries. */
    void deleteGrapheme() {
        InputConnection c = ic();
        if (c == null) return;
        clearCorrection();
        CharSequence sel = c.getSelectedText(0);
        if (sel != null && sel.length() > 0) {
            c.commitText("", 1);
            return;
        }
        CharSequence before = c.getTextBeforeCursor(64, 0);
        if (before == null || before.length() == 0) {
            // Host gave no text: a real DEL key event lets the host
            // delete one character its own way.
            c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,
                    KeyEvent.KEYCODE_DEL));
            c.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,
                    KeyEvent.KEYCODE_DEL));
            return;
        }
        String text = before.toString();
        java.text.BreakIterator it =
                java.text.BreakIterator.getCharacterInstance();
        it.setText(text);
        int end = it.last();
        int start = it.previous();
        int len = start == java.text.BreakIterator.DONE
                ? text.length() : end - start;
        if (len <= 0) len = 1;
        c.deleteSurroundingText(len, 0);
    }

    @Override public void onEmoji() {
        stopVoiceForKey();
        if (panelContent == null) return;
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(theme().bg);
        panelHeader("Emoji", null, true);
        // Emoji Kitchen entry (v2.8): mix two emojis into a sticker.
        LinearLayout kitchenRow = new LinearLayout(this);
        kitchenRow.setGravity(Gravity.CENTER);
        kitchenRow.setPadding(0, dp(4), 0, dp(8));
        Button kitchenBtn = new Button(this);
        kitchenBtn.setText("Emoji Kitchen");
        kitchenBtn.setTextSize(15);
        stylePanelButton(kitchenBtn, true);
        kitchenBtn.setBackground(rounded(theme().accentSoft,
                theme().accent, 999));
        kitchenBtn.setMinHeight(dp(42));
        kitchenBtn.setMinimumHeight(dp(42));
        kitchenBtn.setOnClickListener(v -> onEmojiKitchen());
        kitchenRow.addView(kitchenBtn,
                new LinearLayout.LayoutParams(dp(220), dp(42)));
        panelContent.addView(kitchenRow);
        // v3.8: "New" section first — latest Unicode emojis the
        // phone font can draw, then the regular grid below.
        java.util.List<String> fresh = newEmojisShown();
        if (!fresh.isEmpty()) {
            TextView newLabel = new TextView(this);
            newLabel.setText("New");
            newLabel.setTextSize(14);
            newLabel.setTextColor(theme().accent);
            newLabel.setPadding(dp(12), dp(2), 0, 0);
            panelContent.addView(newLabel);
            GridLayout newGrid = new GridLayout(this);
            newGrid.setColumnCount(8);
            for (String e : fresh) {
                TextView cell = new TextView(this);
                cell.setText(e);
                cell.setTextSize(26);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(0, dp(8), 0, dp(8));
                cell.setOnClickListener(v -> {
                    commitAvro();
                    InputConnection c = ic();
                    if (c != null) c.commitText(e, 1);
                });
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = 0; lp.height = -2;
                lp.columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED, 1f);
                newGrid.addView(cell, lp);
            }
            panelContent.addView(newGrid);
            TextView allLabel = new TextView(this);
            allLabel.setText("All emojis");
            allLabel.setTextSize(14);
            allLabel.setTextColor(theme().sub);
            allLabel.setPadding(dp(12), dp(6), 0, 0);
            panelContent.addView(allLabel);
        }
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

    // ---------- Emoji Kitchen (v2.8) ----------
    // Pick two of 60 emojis (v3.8, grown from 24); Google's
    // published mix (if any) loads from gstatic and can be sent
    // as a PNG sticker. Pair table and URLs live in Core
    // (1794 of 1830 pairs mix). The grid scrolls; Send is pinned
    // in the panel footer so it is always visible. Images are cached
    // in memory and on disk so a repeated pair is instant.
    private int kitchenFirst = 0;
    private int kitchenSecond = 1;
    private int kitchenState = 0; // 0 pick, 1 loading, 2 loaded, 3 no mix, 4 error
    private String kitchenStatusText = "";
    private byte[] kitchenBytes;
    private android.graphics.Bitmap kitchenBitmap;
    private int kitchenToken = 0;
    private final java.util.Map<String, byte[]> kitchenCache =
            new java.util.HashMap<>();
    boolean kitchenFetchEnabled = true; // tests disable network
    String lastKitchenUrl;              // for tests

    void onEmojiKitchen() {
        if (panelContent == null) return;
        refreshKitchen();
        loadKitchenPair();
    }
    int kitchenFirstIndex() { return kitchenFirst; }
    int kitchenSecondIndex() { return kitchenSecond; }
    String kitchenStatus() { return kitchenStatusText; }
    boolean kitchenSendReady() {
        return kitchenState == 2 && kitchenBytes != null;
    }

    /** Tap a grid emoji: fills the pair, oldest pick drops off.
     *  Tapping the same emoji twice mixes it with itself. */
    void selectKitchen(int idx) {
        kitchenFirst = kitchenSecond;
        kitchenSecond = idx;
        refreshKitchen();
        loadKitchenPair();
    }

    private void refreshKitchen() {
        if (panelContent == null) return;
        Core.Theme t = theme();
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(t.bg);
        panelContent.setPadding(dp(10), dp(2), dp(10), dp(6));
        panelHeader("Emoji Kitchen");

        // Preview card: mixed sticker in a ring, chosen pair below.
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(rounded(t.card, t.cardStroke, 20));
        card.setPadding(dp(8), dp(4), dp(8), dp(4));
        android.widget.FrameLayout ring = new android.widget.FrameLayout(this);
        ring.setBackground(rounded(t.accentSoft, t.accent, 999));
        android.widget.ImageView preview = new android.widget.ImageView(this);
        preview.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        if (kitchenBitmap != null) preview.setImageBitmap(kitchenBitmap);
        android.widget.FrameLayout.LayoutParams plp =
                new android.widget.FrameLayout.LayoutParams(dp(46), dp(46));
        plp.gravity = Gravity.CENTER;
        ring.addView(preview, plp);
        if (kitchenBitmap == null) {
            TextView placeholder = new TextView(this);
            placeholder.setText(Core.KITCHEN_EMOJIS[kitchenFirst]
                    + Core.KITCHEN_EMOJIS[kitchenSecond]);
            placeholder.setTextSize(20);
            placeholder.setGravity(Gravity.CENTER);
            android.widget.FrameLayout.LayoutParams tlp =
                    new android.widget.FrameLayout.LayoutParams(-1, -1);
            tlp.gravity = Gravity.CENTER;
            ring.addView(placeholder, tlp);
        }
        if (kitchenState == 1) {
            android.widget.ProgressBar spin =
                    new android.widget.ProgressBar(this);
            android.widget.FrameLayout.LayoutParams slp =
                    new android.widget.FrameLayout.LayoutParams(dp(28), dp(28));
            slp.gravity = Gravity.CENTER;
            ring.addView(spin, slp);
        }
        card.addView(ring, new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER);
        chips.setPadding(0, dp(3), 0, 0);
        chips.addView(kitchenChip(Core.KITCHEN_EMOJIS[kitchenFirst]));
        TextView plus = new TextView(this);
        plus.setText("+");
        plus.setTextSize(17);
        plus.setTextColor(t.accent);
        plus.setPadding(dp(12), 0, dp(12), 0);
        chips.addView(plus);
        chips.addView(kitchenChip(Core.KITCHEN_EMOJIS[kitchenSecond]));
        card.addView(chips);
        if (!kitchenStatusText.isEmpty()) {
            TextView status = new TextView(this);
            status.setText(kitchenStatusText);
            status.setTextSize(13);
            status.setTextColor(t.sub);
            status.setGravity(Gravity.CENTER);
            status.setPadding(dp(8), dp(3), dp(8), 0);
            card.addView(status);
        }
        panelContent.addView(card,
                new LinearLayout.LayoutParams(-1, -2));

        TextView label = new TextView(this);
        label.setText("Pick two emojis");
        label.setTextSize(13);
        label.setTextColor(t.sub);
        label.setPadding(dp(4), dp(4), 0, 0);
        panelContent.addView(label);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(8);
        grid.setBackground(rounded(t.card, t.cardStroke, 16));
        grid.setPadding(dp(4), dp(2), dp(4), dp(2));
        for (int i = 0; i < Core.KITCHEN_EMOJIS.length; i++) {
            final int idx = i;
            TextView cell = new TextView(this);
            cell.setText(Core.KITCHEN_EMOJIS[i]);
            cell.setTextSize(19);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(0, dp(1), 0, dp(1));
            if (i == kitchenFirst || i == kitchenSecond)
                cell.setBackground(rounded(t.accentSoft, t.accent, 999));
            cell.setOnClickListener(v -> selectKitchen(idx));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0; lp.height = -2;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(cell, lp);
        }
        panelContent.addView(grid);

        Button send = new Button(this);
        send.setText("Send");
        send.setTextSize(17);
        send.setAllCaps(false);
        send.setTextColor(kitchenSendReady() ? t.bg : t.sub);
        send.setBackground(rounded(
                kitchenSendReady() ? t.accent : t.card,
                kitchenSendReady() ? t.accent : t.cardStroke, 999));
        send.setStateListAnimator(null);
        send.setEnabled(kitchenSendReady());
        send.setOnClickListener(v -> sendKitchen());
        LinearLayout.LayoutParams sendLp =
                new LinearLayout.LayoutParams(-1, dp(40));
        sendLp.topMargin = dp(5);
        sendLp.leftMargin = dp(10); sendLp.rightMargin = dp(10);
        if (panelFooterHolder != null) {
            panelFooterHolder.setBackgroundColor(t.bg);
            panelFooterHolder.addView(send, sendLp);
        } else {
            panelContent.addView(send, sendLp);
        }

        TextView note = new TextView(this);
        note.setText("Not every pair mixes. "
                + "Mixed stickers load from the internet.");
        note.setTextSize(10);
        note.setTextColor(t.sub);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(3), 0, dp(4));
        if (panelFooterHolder != null) panelFooterHolder.addView(note);
        else panelContent.addView(note);
        showPanel();
    }

    private TextView kitchenChip(String emoji) {
        Core.Theme t = theme();
        TextView chip = new TextView(this);
        chip.setText(emoji);
        chip.setTextSize(17);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(rounded(t.bg, t.accent, 999));
        chip.setPadding(dp(14), dp(1), dp(14), dp(1));
        return chip;
    }

    private java.io.File kitchenCacheFile(int i, int j) {
        java.io.File dir = new java.io.File(getCacheDir(), "kitchen-cache");
        if (!dir.exists()) dir.mkdirs();
        return new java.io.File(dir,
                Math.min(i, j) + "_" + Math.max(i, j) + ".png");
    }

    private void loadKitchenPair() {
        final int i = kitchenFirst, j = kitchenSecond;
        final String url = Core.kitchenUrl(i, j);
        lastKitchenUrl = url;
        kitchenBytes = null;
        kitchenBitmap = null;
        if (url == null) {
            kitchenState = 3;
            kitchenStatusText = "This pair does not mix. Try another two.";
            refreshKitchen();
            return;
        }
        byte[] cached = kitchenCache.get(url);
        if (cached == null) {
            try {
                java.io.File f = kitchenCacheFile(i, j);
                if (f.exists() && f.length() > 0) {
                    java.io.FileInputStream fis =
                            new java.io.FileInputStream(f);
                    java.io.ByteArrayOutputStream bos =
                            new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
                    fis.close();
                    cached = bos.toByteArray();
                    kitchenCache.put(url, cached);
                }
            } catch (Exception ignored) {}
        }
        if (cached != null) {
            kitchenPreviewLoaded(cached);
            return;
        }
        kitchenState = 1;
        kitchenStatusText = "Loading…";
        refreshKitchen();
        if (!kitchenFetchEnabled) return; // tests: no network
        final int token = ++kitchenToken;
        new Thread(() -> {
            try {
                byte[] bytes = httpBytes(url);
                kitchenCache.put(url, bytes);
                try {
                    java.io.FileOutputStream fos =
                            new java.io.FileOutputStream(
                                    kitchenCacheFile(i, j));
                    fos.write(bytes); fos.close();
                } catch (Exception ignored) {}
                runOnUiThread(() -> {
                    if (token == kitchenToken
                            && i == kitchenFirst && j == kitchenSecond)
                        kitchenPreviewLoaded(bytes);
                });
            } catch (Exception e) {
                final boolean noNet =
                        e instanceof java.net.UnknownHostException
                        || e instanceof java.net.ConnectException
                        || e instanceof java.net.SocketTimeoutException;
                runOnUiThread(() -> {
                    if (token != kitchenToken) return;
                    kitchenState = 4;
                    kitchenStatusText = noNet
                            ? "No internet. Turn on data or Wi-Fi "
                                    + "and try again."
                            : "Could not load this mix. Try again.";
                    refreshKitchen();
                });
            }
        }).start();
    }

    /** A mix image arrived (network, cache, or test injection). */
    void kitchenPreviewLoaded(byte[] bytes) {
        kitchenBytes = bytes;
        kitchenBitmap = android.graphics.BitmapFactory
                .decodeByteArray(bytes, 0, bytes.length);
        kitchenState = 2;
        kitchenStatusText = "";
        refreshKitchen();
    }

    /** Send the loaded sticker: insert as PNG where the editor
     *  accepts it, otherwise the Android share sheet (like GIF). */
    boolean sendKitchen() {
        if (!kitchenSendReady()) return false;
        try {
            java.io.File dest = ApkProvider.kitchenFile(this);
            java.io.FileOutputStream fos =
                    new java.io.FileOutputStream(dest);
            fos.write(kitchenBytes); fos.close();
        } catch (Exception e) {
            toast("Could not send the sticker.");
            return false;
        }
        boolean inserted = false;
        try {
            InputConnection c = ic();
            EditorInfo info = getCurrentInputEditorInfo();
            if (c != null && info != null
                    && android.os.Build.VERSION.SDK_INT >= 25
                    && info.contentMimeTypes != null) {
                for (String mime : info.contentMimeTypes) {
                    if (mime != null && (mime.equals("image/png")
                            || mime.equals("image/*"))) {
                        android.view.inputmethod.InputContentInfo content =
                                new android.view.inputmethod.InputContentInfo(
                                        ApkProvider.kitchenUri(),
                                        new android.content.ClipDescription(
                                                "Emoji Kitchen",
                                                new String[]{"image/png"}),
                                        null);
                        inserted = c.commitContent(content,
                                InputConnection
                                    .INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                                null);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
        if (inserted) {
            hidePanel();
            return true;
        }
        try {
            android.content.Intent share = new android.content.Intent(
                    android.content.Intent.ACTION_SEND);
            share.setType("image/png");
            share.putExtra(android.content.Intent.EXTRA_STREAM,
                    ApkProvider.kitchenUri());
            share.addFlags(
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            android.content.Intent chooser =
                    android.content.Intent.createChooser(
                            share, "Send sticker");
            chooser.addFlags(
                    android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(chooser);
            hidePanel();
            return true;
        } catch (Exception e) {
            toast("Could not send the sticker.");
            return false;
        }
    }

    // v2.7 clipboard panel state: edit mode shows delete marks;
    // long-pressing a card opens its Pin/Delete menu at the top.
    private boolean clipEditMode = false;
    private String clipMenuItem = null;

    private TextView clipSectionHeader(String label) {
        Core.Theme t = theme();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(6), dp(14), dp(6), dp(8));
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(12);
        tv.setLetterSpacing(0.18f);
        tv.setTextColor(t.sub);
        row.addView(tv);
        View line = new View(this);
        line.setBackgroundColor(t.cardStroke);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(1), 1f);
        lp.leftMargin = dp(12);
        row.addView(line, lp);
        panelContent.addView(row);
        return tv;
    }

    private void addClipGrid(List<String> clips, boolean pinnedSection) {
        Core.Theme t = theme();
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        for (String item : clips) {
            android.widget.FrameLayout card = new android.widget.FrameLayout(this);
            card.setBackground(rounded(t.card, t.cardStroke, 16));
            TextView tv = new TextView(this);
            tv.setText(item.length() > 140 ? item.substring(0, 140) + "\u2026" : item);
            tv.setTextColor(t.text);
            tv.setTextSize(15);
            tv.setMaxLines(3);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tv.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.addView(tv, new android.widget.FrameLayout.LayoutParams(-1, -1));
            if (pinnedSection && !clipEditMode) {
                TextView pin = new TextView(this);
                pin.setText("\uD83D\uDCCC");
                pin.setTextSize(13);
                pin.setPadding(0, dp(8), dp(10), 0);
                android.widget.FrameLayout.LayoutParams plp =
                        new android.widget.FrameLayout.LayoutParams(-2, -2);
                plp.gravity = Gravity.TOP | Gravity.END;
                card.addView(pin, plp);
            }
            if (clipEditMode) {
                Button del = new Button(this);
                del.setText("\u2715");
                del.setTextSize(14);
                del.setTextColor(0xFFE57373);
                del.setAllCaps(false);
                del.setBackground(rounded(t.card, t.cardStroke, 999));
                del.setMinWidth(dp(36));
                del.setMinimumWidth(dp(36));
                del.setMinHeight(dp(36));
                del.setMinimumHeight(dp(36));
                del.setPadding(0, 0, 0, 0);
                del.setStateListAnimator(null);
                del.setContentDescription("Delete clip");
                del.setOnClickListener(v -> {
                    clipStore.remove(item); saveClips(); onClipboard();
                });
                android.widget.FrameLayout.LayoutParams dlp =
                        new android.widget.FrameLayout.LayoutParams(dp(36), dp(36));
                dlp.gravity = Gravity.TOP | Gravity.END;
                dlp.topMargin = dp(6); dlp.rightMargin = dp(6);
                card.addView(del, dlp);
            }
            card.setClickable(true);
            card.setOnClickListener(v -> {
                if (clipEditMode) return;
                if (pasteText(item)) hidePanel();
                else toast("Paste is not allowed here.");
            });
            card.setOnLongClickListener(v -> {
                clipMenuItem = item;
                onClipboard();
                return true;
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            int screenDp = (int) (getResources().getDisplayMetrics().widthPixels
                    / getResources().getDisplayMetrics().density);
            lp.width = dp(Math.max(120, screenDp / 2 - 21));
            lp.height = dp(80);
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            grid.addView(card, lp);
        }
        panelContent.addView(grid);
    }

    @Override public void onClipboard() {
        stopVoiceForKey();
        pruneClips();
        if (panelContent == null) return;
        captureCurrentClip();
        refreshClipboard();
    }
    private void refreshClipboard() {
        if (panelContent == null) return;
        Core.Theme t = theme();
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(t.bg);
        panelContent.setPadding(dp(10), dp(4), dp(10), dp(12));
        panelHeader("Clipboard", () -> {
            clipEditMode = !clipEditMode;
            clipMenuItem = null;
            refreshClipboard();
        });
        // Direct paste pill (demo): works even when long-press paste
        // in the host field does nothing.
        LinearLayout pasteRow = new LinearLayout(this);
        pasteRow.setGravity(Gravity.CENTER);
        pasteRow.setPadding(0, dp(8), 0, dp(4));
        Button paste = new Button(this);
        paste.setText("Paste latest copy");
        paste.setTextSize(15);
        stylePanelButton(paste, true);
        paste.setBackground(rounded(t.accentSoft, t.accent, 999));
        paste.setMinHeight(dp(44));
        paste.setMinimumHeight(dp(44));
        paste.setOnClickListener(v -> {
            if (pasteLatest()) hidePanel();
            else toast("Nothing to paste yet. Copy some text first.");
        });
        pasteRow.addView(paste, new LinearLayout.LayoutParams(dp(240), dp(44)));
        panelContent.addView(pasteRow);

        // Long-press menu for one card: Pin/Unpin + Delete.
        if (clipMenuItem != null) {
            final String item = clipMenuItem;
            LinearLayout menu = new LinearLayout(this);
            menu.setOrientation(LinearLayout.VERTICAL);
            menu.setBackground(rounded(t.card, t.accent, 16));
            menu.setPadding(dp(8), dp(6), dp(8), dp(6));
            Button pinBtn = new Button(this);
            pinBtn.setText(clipStore.isPinned(item) ? "Unpin" : "Pin");
            pinBtn.setTextSize(16);
            stylePanelButton(pinBtn, false);
            pinBtn.setBackground(rounded(t.card, 0, 10));
            pinBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            pinBtn.setOnClickListener(v -> {
                if (clipStore.isPinned(item)) clipStore.unpin(item);
                else clipStore.pin(item);
                saveClips(); clipMenuItem = null; refreshClipboard();
            });
            Button delBtn = new Button(this);
            delBtn.setText("Delete");
            delBtn.setTextSize(16);
            stylePanelButton(delBtn, false);
            delBtn.setTextColor(0xFFE57373);
            delBtn.setBackground(rounded(t.card, 0, 10));
            delBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            delBtn.setOnClickListener(v -> {
                clipStore.remove(item);
                saveClips(); clipMenuItem = null; refreshClipboard();
            });
            Button cancelBtn = new Button(this);
            cancelBtn.setText("Cancel");
            cancelBtn.setTextSize(16);
            stylePanelButton(cancelBtn, false);
            cancelBtn.setBackground(rounded(t.card, 0, 10));
            cancelBtn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            cancelBtn.setOnClickListener(v -> {
                clipMenuItem = null; refreshClipboard();
            });
            menu.addView(pinBtn);
            menu.addView(delBtn);
            menu.addView(cancelBtn);
            LinearLayout.LayoutParams mlp =
                    new LinearLayout.LayoutParams(dp(220), -2);
            mlp.gravity = Gravity.END;
            mlp.topMargin = dp(6);
            mlp.rightMargin = dp(6);
            panelContent.addView(menu, mlp);
        }

        List<String> recent = clipStore.items();
        List<String> pinned = clipStore.pinnedItems();
        if (recent.isEmpty() && pinned.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No clips yet \u2014 copied text will appear here.");
            empty.setTextColor(t.sub);
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(28), dp(16), dp(16));
            panelContent.addView(empty);
        }
        if (!recent.isEmpty()) {
            clipSectionHeader("RECENT");
            addClipGrid(recent, false);
            TextView hint = new TextView(this);
            hint.setText("Tap to paste \u00B7 Long-press for options");
            hint.setTextColor(t.sub);
            hint.setTextSize(12);
            hint.setPadding(dp(6), dp(6), dp(6), 0);
            panelContent.addView(hint);
        }
        if (!pinned.isEmpty()) {
            clipSectionHeader("PINNED");
            addClipGrid(pinned, true);
        }
        if (!recent.isEmpty()) {
            Button clear = new Button(this);
            clear.setText("Clear recent");
            clear.setTextSize(14);
            stylePanelButton(clear, false);
            clear.setBackground(rounded(t.bg, 0, 10));
            clear.setTextColor(t.sub);
            clear.setOnClickListener(v -> {
                clipStore.clear(); saveClips(); refreshClipboard();
            });
            LinearLayout.LayoutParams clp =
                    new LinearLayout.LayoutParams(-2, -2);
            clp.gravity = Gravity.CENTER_HORIZONTAL;
            clp.topMargin = dp(10);
            panelContent.addView(clear, clp);
        }
        showPanel();
    }

    // ---------- Writing Tools (v3.0, offline, English only) ----------
    private String writingOriginal;
    private int writingBeforeLen, writingAfterLen;
    private boolean writingSelection;

    @Override public void onWritingTools() {
        stopVoiceForKey();
        if (panelContent == null || mode != KeyboardView.MODE_EN) return;
        InputConnection c = ic();
        String selected = null, before = "", after = "";
        if (c != null) {
            CharSequence sel = c.getSelectedText(0);
            if (sel != null && sel.length() > 0) selected = sel.toString();
            CharSequence b = c.getTextBeforeCursor(2000, 0);
            CharSequence a = c.getTextAfterCursor(2000, 0);
            before = b == null ? "" : b.toString();
            after = a == null ? "" : a.toString();
        }
        writingSelection = selected != null;
        writingOriginal = writingSelection ? selected : before + after;
        writingBeforeLen = before.length();
        writingAfterLen = after.length();
        showWritingTools();
    }

    private void showWritingTools() {
        Core.Theme t = theme();
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(t.bg);
        panelContent.setPadding(dp(16), dp(4), dp(16), dp(12));
        panelHeader("Writing Tools");
        if (writingOriginal == null || writingOriginal.trim().isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Type something to get started");
            empty.setTextColor(t.sub);
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(36), dp(16), dp(16));
            panelContent.addView(empty);
            showPanel();
            return;
        }
        String[] names = {"Fix mistakes", "Capitalize sentences",
                "Title Case", "UPPER CASE", "lower case",
                "Remove extra spaces"};
        for (int i = 0; i < names.length; i++) {
            final int tool = i;
            Button b = new Button(this);
            b.setText(names[i]);
            b.setTextSize(16);
            stylePanelButton(b, false);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setMinHeight(dp(52));
            b.setOnClickListener(v -> showWritingPreview(tool, names[tool]));
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            panelContent.addView(b, lp);
        }
        showPanel();
    }

    private String applyWritingTool(int tool, String s) {
        switch (tool) {
            case 0: return Core.fixMistakes(s, dictEn, userEn);
            case 1: return Core.capitalizeSentences(s);
            case 2: return Core.titleCase(s);
            case 3: return s.toUpperCase(java.util.Locale.ENGLISH);
            case 4: return s.toLowerCase(java.util.Locale.ENGLISH);
            default: return Core.removeExtraSpaces(s);
        }
    }

    private void showWritingPreview(int tool, String name) {
        Core.Theme t = theme();
        final String result = applyWritingTool(tool, writingOriginal);
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(t.bg);
        panelContent.setPadding(dp(16), dp(4), dp(16), dp(12));
        panelHeader("Writing Tools");
        TextView beforeLabel = new TextView(this);
        beforeLabel.setText("Before");
        beforeLabel.setTextColor(t.sub);
        beforeLabel.setTextSize(13);
        panelContent.addView(beforeLabel);
        TextView before = new TextView(this);
        before.setText(writingOriginal);
        before.setTextColor(t.text);
        before.setTextSize(16);
        before.setPadding(dp(12), dp(10), dp(12), dp(10));
        before.setBackground(rounded(t.card, t.cardStroke, 14));
        panelContent.addView(before);
        TextView afterLabel = new TextView(this);
        afterLabel.setText(name);
        afterLabel.setTextColor(t.sub);
        afterLabel.setTextSize(13);
        afterLabel.setPadding(0, dp(14), 0, 0);
        panelContent.addView(afterLabel);
        TextView after = new TextView(this);
        after.setText(result);
        after.setTextColor(t.text);
        after.setTextSize(16);
        after.setPadding(dp(12), dp(10), dp(12), dp(10));
        after.setBackground(rounded(t.card, t.accent, 14));
        panelContent.addView(after);
        Button apply = new Button(this);
        apply.setText("Apply");
        apply.setTextSize(16);
        stylePanelButton(apply, true);
        apply.setMinHeight(dp(52));
        apply.setOnClickListener(v -> {
            InputConnection c = ic();
            if (c != null) {
                if (!writingSelection)
                    c.deleteSurroundingText(writingBeforeLen, writingAfterLen);
                c.commitText(result, 1);
            }
            hidePanel();
            updateSuggestions();
        });
        LinearLayout.LayoutParams alp =
                new LinearLayout.LayoutParams(-1, -2);
        alp.topMargin = dp(16);
        panelContent.addView(apply, alp);
        Button back = new Button(this);
        back.setText("Back to tools");
        back.setTextSize(15);
        stylePanelButton(back, false);
        back.setOnClickListener(v -> showWritingTools());
        LinearLayout.LayoutParams blp =
                new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(8);
        panelContent.addView(back, blp);
        showPanel();
    }

    // ---------- toolbar: menu / settings / voice / GIF (v1.5) ----------
    private android.speech.SpeechRecognizer recognizer;

    @Override public void onMenu() {
        stopVoiceForKey();
        if (panelContent == null) return;
        Core.Theme t = theme();
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(t.bg);
        panelContent.setPadding(dp(12), dp(4), dp(12), dp(12));
        panelHeader("Menu");
        String[] names = {"Bengali layout", "Avro phonetic", "English"};
        for (int i = 0; i < names.length; i++) {
            final int m = i;
            Button b = new Button(this);
            b.setText((mode == m ? "\u2713 " : "") + names[i]);
            b.setTextSize(16);
            stylePanelButton(b, false);
            b.setOnClickListener(v -> {
                commitAvro();
                mode = m;
                prefs().edit().putInt("layout", mode).apply();
                if (keyboard != null) { keyboard.setMode(mode); keyboard.requestLayout(); }
                hidePanel(); updateSuggestions();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            panelContent.addView(b, lp);
        }
        Button themeBtn = new Button(this);
        themeBtn.setText("Theme: " + t.name);
        themeBtn.setTextSize(16);
        stylePanelButton(themeBtn, true);
        themeBtn.setOnClickListener(v -> {
            Core.Theme next = Core.nextTheme(
                    prefs().getString("theme", null),
                    prefs().getBoolean("dark", true));
            prefs().edit().putString("theme", next.id)
                    .putBoolean("dark", next.dark).apply();
            applyTheme();
            onMenu();
        });
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, -2);
        tlp.topMargin = dp(8);
        panelContent.addView(themeBtn, tlp);
        Button borders = new Button(this);
        borders.setText(keyBorders() ? "Key borders: On" : "Key borders: Off");
        borders.setTextSize(16);
        stylePanelButton(borders, false);
        borders.setOnClickListener(v -> {
            boolean b = !keyBorders();
            prefs().edit().putBoolean("key_borders", b).apply();
            if (keyboard != null) keyboard.setKeyBorders(b);
            onMenu();
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = dp(8);
        panelContent.addView(borders, blp);
        Button settings = new Button(this);
        settings.setText("K Board settings");
        settings.setTextSize(16);
        stylePanelButton(settings, false);
        settings.setOnClickListener(v -> onSettings());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.topMargin = dp(8);
        panelContent.addView(settings, slp);
        showPanel();
    }

    @Override public void onSettings() {
        stopVoiceForKey();
        try {
            android.content.Intent i = new android.content.Intent(this, MainActivity.class);
            i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) { toast("Could not open settings."); }
    }

    private void toast(String msg) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show();
    }

    // Voice (v3.4, Krishna's rule): one mic tap opens a window
    // of at most 7 seconds. Inside it the mic stays on, the
    // recognizer restarts itself if it stops early, and partial
    // words type live. Any other key, a second mic tap, the
    // 7 seconds running out, or the keyboard closing ends it.
    private final Core.VoiceSession voiceSession = new Core.VoiceSession();
    private final android.os.Handler voiceHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());

    /** Any other key/button pressed while listening: mic off,
     *  keeping whatever partial words already typed live. */
    @Override public void onAnyKey() { stopVoiceForKey(); }
    /** v3.6: mic pulse animation follows the voice session. */
    private void syncVoiceAnimation() {
        if (keyboard != null)
            keyboard.setVoiceListening(voiceSession.isActive());
    }
    private void stopVoiceForKey() {
        if (!voiceSession.isActive()) return;
        voiceSession.onKeyPress();
        syncVoiceAnimation();
        voiceHandler.removeCallbacksAndMessages(null);
        if (recognizer != null) {
            try { recognizer.cancel(); } catch (Exception ignored) {}
        }
        InputConnection c = ic();
        if (c != null) c.finishComposingText();
    }

    private void stopVoice() {
        voiceSession.stop();
        syncVoiceAnimation();
        voiceHandler.removeCallbacksAndMessages(null);
        if (recognizer != null) {
            try { recognizer.cancel(); } catch (Exception ignored) {}
        }
        InputConnection c = ic();
        if (c != null) c.finishComposingText();
    }

    private void startListeningOnce() {
        if (recognizer == null || !voiceSession.isActive()) return;
        android.content.Intent i = new android.content.Intent(
                android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,
                Core.voiceLanguage(mode));
        i.putExtra(android.speech.RecognizerIntent
                .EXTRA_LANGUAGE_PREFERENCE, Core.voiceLanguage(mode));
        i.putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        // Accuracy (v3.8): online recognition (not offline-first,
        // Krishna is online all day and the online model hears
        // Bengali far better), several alternatives so the most
        // confident one can be picked, and biasing hints with
        // common names/places plus his most-learned words.
        i.putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE,
                false);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        try {
            i.putStringArrayListExtra(
                    "android.speech.extra.BIASING_STRINGS",
                    new java.util.ArrayList<>(Core.voiceBiasWords(
                            mode, userDict().counts())));
        } catch (Exception ignored) {}
        // Keep listening through the 7-second window instead of
        // giving up after a short silence; partial results above
        // type live while Krishna speaks.
        i.putExtra(android.speech.RecognizerIntent
                .EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                Core.VoiceSession.WINDOW_MS);
        i.putExtra(android.speech.RecognizerIntent
                .EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                Core.VoiceSession.WINDOW_MS);
        i.putExtra(android.speech.RecognizerIntent
                .EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS,
                Core.VoiceSession.WINDOW_MS);
        try { recognizer.startListening(i); }
        catch (Exception e) {
            voiceSession.stop();
            syncVoiceAnimation();
            toast("Could not start voice typing.");
        }
    }

    private void voiceRoundDone(int decision) {
        if (decision == Core.VoiceSession.RESTART) {
            voiceHandler.postDelayed(this::startListeningOnce, 250);
        } else {
            stopVoice();
        }
    }

    @Override public void onVoice() {
        if (voiceSession.isActive()) { // tap again = stop
            stopVoice();
            toast("Voice typing stopped.");
            return;
        }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            toast("Allow microphone access for voice typing, then tap \uD83C\uDFA4 again.");
            try {
                android.content.Intent i = new android.content.Intent(this, MainActivity.class);
                i.putExtra("request_mic", true);
                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception ignored) {}
            return;
        }
        if (!android.speech.SpeechRecognizer.isRecognitionAvailable(this)) {
            toast("No voice typing service on this phone.");
            return;
        }
        try {
            if (recognizer != null) recognizer.destroy();
            recognizer = android.speech.SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
                public void onReadyForSpeech(android.os.Bundle p) {}
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onError(int error) {
                    int d = voiceSession.onError(error,
                            System.currentTimeMillis());
                    if (d == Core.VoiceSession.STOP && error != 6 && error != 7)
                        toast("Voice typing stopped. Tap \uD83C\uDFA4 to try again.");
                    voiceRoundDone(d);
                }
                public void onResults(android.os.Bundle results) {
                    java.util.ArrayList<String> list = results.getStringArrayList(
                            android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
                    float[] scores = results.getFloatArray(
                            android.speech.SpeechRecognizer
                                    .CONFIDENCE_SCORES);
                    String best = Core.bestVoiceResult(list, scores);
                    boolean has = best != null && !best.trim().isEmpty();
                    if (has) {
                        commitAvro();
                        InputConnection c = ic();
                        if (c != null) {
                            CharSequence before =
                                    c.getTextBeforeCursor(2, 0);
                            String b = before == null ? ""
                                    : before.toString().trim();
                            boolean sentenceStart = b.isEmpty()
                                    || b.endsWith(".") || b.endsWith("!")
                                    || b.endsWith("?") || b.endsWith("।");
                            c.commitText(Core.cleanVoiceResult(
                                    best, mode, sentenceStart) + " ", 1);
                        }
                        updateSuggestions();
                    }
                    voiceRoundDone(voiceSession.onResult(has,
                            System.currentTimeMillis()));
                }
                public void onPartialResults(android.os.Bundle p) {
                    java.util.ArrayList<String> list = p.getStringArrayList(
                            android.speech.SpeechRecognizer.RESULTS_RECOGNITION);
                    // Live typing: partial words appear at once
                    // as composing text and update as he speaks;
                    // the final result replaces them in onResults.
                    if (list != null && !list.isEmpty()
                            && voiceSession.onPartial(
                                    System.currentTimeMillis())) {
                        InputConnection c = ic();
                        if (c != null) c.setComposingText(list.get(0), 1);
                    }
                }
                public void onEvent(int t, android.os.Bundle p) {}
            });
            voiceSession.start(System.currentTimeMillis());
            syncVoiceAnimation();
            // Hard stop when the 7-second window runs out, even
            // if the recognizer is still mid-phrase; partial
            // words already typed live are kept.
            voiceHandler.postDelayed(this::stopVoice,
                    Core.VoiceSession.WINDOW_MS);
            toast("Speak\u2026 listening \uD83C\uDFA4");
            startListeningOnce();
        } catch (Exception e) {
            voiceSession.stop();
            syncVoiceAnimation();
            toast("Could not start voice typing.");
        }
    }

    @Override public void onDestroy() {
        voiceSession.stop();
        voiceHandler.removeCallbacksAndMessages(null);
        if (recognizer != null) { recognizer.destroy(); recognizer = null; }
        prefs().unregisterOnSharedPreferenceChangeListener(sizeListener);
        super.onDestroy();
    }

    // ---------- GIF panel (GifSnap public API, no key) ----------
    // v3.2: full keyboard area (header + search + results grid);
    // tapping the search box raises the English keyboard and key
    // presses route into the query (onChar/onDelete/onSpace/onEnter).
    @Override public void onGif() {
        stopVoiceForKey();
        if (panelContent == null || keyboard == null) return;
        commitAvro();
        if (!gifMode) {
            modeBeforeGif = mode;
            gifFullHeightDp = keyboard.totalHeightDp();
        }
        gifMode = true;
        gifQuery.setLength(0);
        panelContent.removeAllViews();
        panelContent.setBackgroundColor(theme().bg);
        panelHeader("GIF");
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(4), dp(8), dp(4));
        gifQueryView = new TextView(this);
        gifQueryView.setTextSize(17);
        gifQueryView.setSingleLine(true);
        gifQueryView.setPadding(dp(12), dp(12), dp(12), dp(12));
        gifQueryView.setBackgroundColor(theme().card);
        // Tapping the search box raises the English keyboard;
        // typing lands in the query while it is up.
        gifQueryView.setOnClickListener(v -> {
            gifShowKeyboard();
            refreshGifQueryView();
        });
        Button go = new Button(this);
        go.setText("Search");
        go.setOnClickListener(v -> runGifSearch());
        bar.addView(gifQueryView, new LinearLayout.LayoutParams(0, -2, 1f));
        bar.addView(go);
        panelContent.addView(bar);
        gifStatus = new TextView(this);
        gifStatus.setText("Tap the search box and type in English "
                + "(for example cat, happy). Internet needed.");
        gifStatus.setTextColor(theme().sub);
        gifStatus.setPadding(dp(16), dp(6), dp(16), dp(6));
        panelContent.addView(gifStatus);
        gifGrid = new GridLayout(this);
        gifGrid.setColumnCount(3);
        panelContent.addView(gifGrid);
        refreshGifQueryView();
        if (panel != null) panel.setVisibility(View.VISIBLE);
        if (panelScroll != null) panelScroll.scrollTo(0, 0);
        gifShowResults();
    }

    private void refreshGifQueryView() {
        if (gifQueryView == null) return;
        if (gifQuery.length() == 0) {
            gifQueryView.setText("Search GIFs… e.g. cat, happy ▏");
            gifQueryView.setTextColor(theme().sub);
        } else {
            gifQueryView.setText(gifQuery.toString() + "▏");
            gifQueryView.setTextColor(theme().text);
        }
    }

    private void runGifSearch() {
        if (gifStatus == null || gifGrid == null) return;
        // Searching drops the keyboard: results get the full area.
        gifShowResults();
        searchGifs(gifQuery.toString(), gifStatus, gifGrid);
    }

    private String httpGet(String url) throws Exception {
        java.net.HttpURLConnection conn =
                (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(20000);
        conn.setRequestProperty("User-Agent", "KBoard/" + Version.NAME);
        int code = conn.getResponseCode();
        java.io.InputStream in = code >= 200 && code < 300
                ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (in != null) {
            java.io.BufferedReader r = new java.io.BufferedReader(
                    new java.io.InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
        }
        conn.disconnect();
        if (code == 429) throw new Exception("rate");
        if (code < 200 || code >= 300) throw new Exception("http" + code);
        return sb.toString();
    }

    private byte[] httpBytes(String url) throws Exception {
        java.net.HttpURLConnection conn =
                (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("User-Agent", "KBoard/" + Version.NAME);
        if (conn.getResponseCode() != 200) throw new Exception("http");
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        java.io.InputStream in = conn.getInputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
            if (out.size() > 8 * 1024 * 1024) throw new Exception("big");
        }
        in.close(); conn.disconnect();
        return out.toByteArray();
    }

    private void searchGifs(final String q, final TextView status, final GridLayout grid) {
        if (q == null || q.trim().isEmpty()) { status.setText("Type something first, then search."); return; }
        status.setText("Searching…");
        grid.removeAllViews();
        lastGifSearchUrl = Core.gifSearchUrl(q);
        if (!gifFetchEnabled) return; // tests: URL built, no network
        new Thread(() -> {
            try {
                String json = httpGet(lastGifSearchUrl);
                final List<String> urls = Core.parseGifUrls(json);
                runOnUiThread(() -> {
                    if (urls.isEmpty()) {
                        status.setText("No GIFs found. Try another word.");
                        return;
                    }
                    status.setText(urls.size() + " GIFs found — tap the one you want.");
                    for (String url : urls) addGifCell(url, grid, status);
                });
            } catch (Exception e) {
                final String msg;
                if ("rate".equals(e.getMessage()))
                    msg = "GIF service is busy right now (limit reached). Try again in a bit.";
                else if (e instanceof java.net.UnknownHostException
                        || e instanceof java.net.ConnectException
                        || e instanceof java.net.SocketTimeoutException)
                    msg = "No internet. Turn on data or Wi-Fi and try again.";
                else
                    msg = "No answer from the GIF service. Try again.";
                runOnUiThread(() -> status.setText(msg));
            }
        }).start();
    }

    private void runOnUiThread(Runnable r) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(r);
    }

    private void addGifCell(final String url, GridLayout grid, final TextView status) {
        final android.widget.ImageView iv = new android.widget.ImageView(this);
        iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(theme().card);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0; lp.height = dp(76);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        grid.addView(iv, lp);
        iv.setOnClickListener(v -> sendGif(url, status));
        new Thread(() -> {
            try {
                byte[] bytes = httpBytes(url);
                runOnUiThread(() -> {
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= 28) {
                            android.graphics.drawable.AnimatedImageDrawable d =
                                    (android.graphics.drawable.AnimatedImageDrawable)
                                    android.graphics.ImageDecoder.decodeDrawable(
                                            android.graphics.ImageDecoder.createSource(
                                                    java.nio.ByteBuffer.wrap(bytes)));
                            iv.setImageDrawable(d);
                            d.start();
                        } else {
                            iv.setImageBitmap(android.graphics.BitmapFactory
                                    .decodeByteArray(bytes, 0, bytes.length));
                        }
                    } catch (Exception ignored) {}
                });
            } catch (Exception ignored) {}
        }).start();
    }

    /** Tap GIF: insert into the editor if it accepts image/gif,
     *  otherwise open the Android share sheet with the GIF file.
     *  Either way the panel closes once the GIF is on its way
     *  (v3.1: Krishna found it stayed open after sending). */
    private void sendGif(final String url, final TextView status) {
        status.setText("Sending GIF…");
        new Thread(() -> {
            try {
                final byte[] bytes = httpBytes(url);
                runOnUiThread(() -> deliverGifBytes(bytes, status));
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Could not download the GIF. Try again."));
            }
        }).start();
    }

    /** Write + insert/share a downloaded GIF, then close the panel
     *  and return to the layout the user was on. Package-private so
     *  tests can drive the exact send path without the network. */
    boolean deliverGifBytes(byte[] bytes, TextView status) {
        try {
            java.io.File dest = ApkProvider.gifFile(this);
            java.io.FileOutputStream fos = new java.io.FileOutputStream(dest);
            fos.write(bytes); fos.close();
        } catch (Exception e) {
            if (status != null) status.setText("Could not send the GIF.");
            return false;
        }
        boolean inserted = false;
        try {
            InputConnection c = ic();
            EditorInfo info = getCurrentInputEditorInfo();
            if (c != null && info != null
                    && android.os.Build.VERSION.SDK_INT >= 25
                    && info.contentMimeTypes != null) {
                for (String mime : info.contentMimeTypes) {
                    if (mime != null && (mime.equals("image/gif")
                            || mime.equals("image/*"))) {
                        android.view.inputmethod.InputContentInfo content =
                                new android.view.inputmethod.InputContentInfo(
                                        ApkProvider.gifUri(),
                                        new android.content.ClipDescription(
                                                "GIF", new String[]{"image/gif"}),
                                        null);
                        inserted = c.commitContent(content,
                                InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                                null);
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
        if (inserted) {
            hidePanel();
            return true;
        }
        try {
            android.content.Intent share = new android.content.Intent(
                    android.content.Intent.ACTION_SEND);
            share.setType("image/gif");
            share.putExtra(android.content.Intent.EXTRA_STREAM,
                    ApkProvider.gifUri());
            share.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            android.content.Intent chooser = android.content.Intent
                    .createChooser(share, "Send GIF");
            chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(chooser);
            hidePanel();
            return true;
        } catch (Exception e) {
            if (status != null) status.setText("Could not send the GIF.");
            return false;
        }
    }
}
