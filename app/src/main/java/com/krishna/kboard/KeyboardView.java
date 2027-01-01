package com.krishna.kboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Custom-drawn keyboard: suggestion strip + keys, long-press alternates,
 *  delete repeat, spacebar swipe cursor + long-press layout switch. */
public class KeyboardView extends View {
    public static final int MODE_BN = 0, MODE_AVRO = 1, MODE_EN = 2;

    public interface Listener {
        void onChar(String text);
        void onDelete();
        void onSpace();
        void onEnter();
        void onGlobe();
        void onEmoji();
        void onClipboard();
        void onMenu();
        void onGif();
        void onSettings();
        void onVoice();
        void onSuggestion(String word);
        void onReplace(String oldText, String newText);
        void onCursorMove(int dir);
        void onPressFeedback();
        /** Key press sound kind (v3.6): 0 standard tick,
         *  1 delete "tuk", 2 spacebar. */
        default void onKeySound(int kind) {}
        /** English long-press edit action: Paste/Copy/Cut/Select all. */
        default void onEditAction(String action) {}
        /** Writing Tools (v3.0, English layout only). */
        default void onWritingTools() {}
        /** Any key pressed (v3.4): stops an active voice session
         *  before the key itself is handled. */
        default void onAnyKey() {}
    }

    static final int A_CHAR = 0, A_SHIFT = 1, A_DEL = 2, A_SPACE = 3, A_ENTER = 4,
            A_SYM = 5, A_GLOBE = 6, A_EMOJI = 7, A_CURSOR = 8, A_SYM2 = 9;

    static class Key {
        String label, output, sub;
        int action = A_CHAR;
        float weight = 1f;
        String[] alts = new String[0];
        boolean karForm = false;
        boolean dim = false; // Gboard-grey label (vowel row, ং, ক্ষ)
        RectF rect = new RectF();
        Key(String label) { this.label = label; this.output = label; }
        Key(String label, int action, float weight) {
            this.label = label; this.output = label; this.action = action; this.weight = weight;
        }
    }

    private Listener listener;
    private int mode = MODE_BN;
    private int symPage = 0; // 0 = letters, 1/2 = Gboard symbols pages
    private boolean shifted = false, capsLock = false;
    private final Core.BnKarState karState = new Core.BnKarState();
    private boolean dark = true;
    private Core.Theme theme = Core.THEMES[2]; // Classic Dark
    // Gboard "Key borders" (v2.0): ON = rounded box per key with gaps;
    // OFF = flat letters on the background (bottom-row pills stay,
    // like Gboard). Default ON so Krishna sees it after updating.
    private boolean keyBorders = true;
    private int sensitivity = 4; // 1..5, default middle-high
    // Keyboard size sliders (v3.0, Settings -> Keyboard size), all
    // in percent, 100 = the Gboard-proportioned default. Krishna
    // can tune height/spacing/letters/spacebar/corners himself.
    private int sizeHeight = 100, sizeSpacing = 100, sizeLetter = 100,
            sizeSpace = 100, sizeCorner = 100;
    private List<List<Key>> rows = new ArrayList<>();
    private List<Key> numpadLeftKeys = new ArrayList<>();
    private List<String> suggestions = new ArrayList<>();
    private boolean toolbarForced = false;
    // GIF search: keys type into the search box above, so the suggestion/
    // toolbar strip is hidden and only the key rows show.
    private boolean searchMode = false;
    private Key pressed;
    private String[] popupAlts;
    private int popupIndex = -1;
    private int popupDefaultIndex = -1;
    private RectF popupRect;
    private float downX, downY, lastSpaceX;
    private boolean longFired, spaceSwiped;
    private long lastShiftTap;
    private final Handler handler = new Handler(Looper.getMainLooper());
    // v3.6 mic animation: while voice typing listens, both mic
    // icons (toolbar and suggestion strip) pulse with expanding
    // rings in the theme accent colour. Light: only the strip
    // area redraws, ~20 times a second, and only while listening.
    private boolean voiceListening = false;
    private long voiceAnimStart = 0;
    private final Runnable voiceTicker = new Runnable() {
        @Override public void run() {
            if (!voiceListening) return;
            postInvalidate(0, 0, getWidth(), (int) stripH());
            handler.postDelayed(this, 50);
        }
    };
    public void setVoiceListening(boolean on) {
        if (voiceListening == on) return;
        voiceListening = on;
        handler.removeCallbacks(voiceTicker);
        if (on) {
            voiceAnimStart = android.os.SystemClock.uptimeMillis();
            handler.postDelayed(voiceTicker, 50);
        }
        postInvalidate(0, 0, getWidth(), (int) stripH());
    }
    public boolean isVoiceListening() { return voiceListening; }
    /** 0..1 pulse phase, for tests and drawing. */
    float voicePulsePhase() {
        long el = android.os.SystemClock.uptimeMillis() - voiceAnimStart;
        return (el % 1200) / 1200f;
    }

    private final Paint bg = new Paint(), keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG), subPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public KeyboardView(Context c) {
        super(c);
        textPaint.setTextAlign(Paint.Align.CENTER);
        subPaint.setTextAlign(Paint.Align.CENTER);
        // v2.2 approved demo: Medium-weight letters, Gboard-like
        // (not the old SemiBold, not thin Regular).
        textPaint.setTypeface(android.os.Build.VERSION.SDK_INT >= 28
                ? Typeface.create(Typeface.DEFAULT, 500, false)
                : Typeface.create("sans-serif-medium", Typeface.NORMAL));
        rebuild();
    }

    public void setListener(Listener l) { listener = l; }
    public int getMode() { return mode; }
    public void setDark(boolean d) {
        dark = d;
        theme = Core.themeById(null, d);
        invalidate();
    }
    /** v2.7 theme pack: recolours keys, toolbar, strip and popups. */
    public void setTheme(Core.Theme t) {
        if (t == null) return;
        theme = t;
        dark = t.dark;
        invalidate();
    }
    public Core.Theme getTheme() { return theme; }
    public void setKeyBorders(boolean b) { keyBorders = b; invalidate(); }
    public boolean isKeyBorders() { return keyBorders; }
    public void setSensitivity(int level) { sensitivity = Core.clampSensitivity(level); }
    public int getSensitivity() { return sensitivity; }
    /** v3.0 size sliders, percent values (clamped to safe ranges). */
    public void setSizePrefs(int height, int spacing, int letter,
                             int space, int corner) {
        sizeHeight = clamp(height, 70, 130);
        sizeSpacing = clamp(spacing, 0, 200);
        sizeLetter = clamp(letter, 70, 140);
        sizeSpace = clamp(space, 60, 160);
        sizeCorner = clamp(corner, 0, 200);
        if (getWidth() > 0) layoutKeys(getWidth());
        requestLayout(); invalidate();
    }
    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
    /** For tests: "height,spacing,letter,space,corner" percents. */
    public String debugSizePrefs() {
        return sizeHeight + "," + sizeSpacing + "," + sizeLetter
                + "," + sizeSpace + "," + sizeCorner;
    }
    /** For tests: width/height dp of the first key in a row. */
    public float[] debugKeySizeDp(int row) {
        if (row >= rows.size() || rows.get(row).isEmpty()) return null;
        RectF r = rows.get(row).get(0).rect;
        float d = getResources().getDisplayMetrics().density;
        return new float[]{r.width() / d, r.height() / d};
    }
    /** For tests: label of key hit at dp coordinates, or null. */
    public String debugKeyLabelAt(float xDp, float yDp) {
        Key k = keyAt(dp(xDp), dp(yDp));
        return k == null ? null : k.label;
    }

    public void setMode(int m) {
        mode = m; symPage = 0; shifted = false; capsLock = false; karState.reset();
        rebuild(); requestLayout(); invalidate();
    }
    public void setSuggestions(List<String> s) {
        suggestions = s == null ? new ArrayList<>() : s;
        if (!suggestions.isEmpty()) toolbarForced = false;
        invalidate();
    }
    /** For tests: current suggestion strip words. */
    public List<String> getSuggestions() { return new ArrayList<>(suggestions); }
    /** Toolbar icons: Writing Tools sparkle (3) only in English;
     *  Bengali/Avro toolbar stays as before (v3.0). */
    int[] toolbarIcons() {
        return mode == MODE_EN
                ? new int[]{0, 1, 2, 3, 4, 5, 6}
                : new int[]{0, 1, 2, 4, 5, 6};
    }
    public int debugToolbarIconCount() { return toolbarIcons().length; }
    public boolean toolbarVisible() {
        return !searchMode && Core.showToolbar(suggestions.size(), toolbarForced);
    }
    public void setSearchMode(boolean s) {
        searchMode = s;
        if (s) { toolbarForced = false; suggestions = new ArrayList<>(); }
        requestLayout(); invalidate();
    }
    public boolean isSearchMode() { return searchMode; }
    /** For tests/screenshots: force the Gboard-style toolbar row. */
    public void debugShowToolbar() { toolbarForced = true; invalidate(); }

    /** For tests/screenshots: show kar row for a base consonant. */
    public void debugShowKarRow(String base) {
        karState.reset(); karState.onTyped(base); rebuild(); invalidate();
    }
    public String debugKarBase() { return karState.base(); }
    /** For tests: label of the র key (row প ফ ব ভ ম য র ল শ ষ).
     *  Always র since v3.3. */
    public String debugRaKeyLabel() {
        return rows.size() > 3 && rows.get(3).size() > 6
                ? rows.get(3).get(6).label : null;
    }
    /** For tests: label of the ক্ষ/্য key (row 5, col 7). After a
     *  consonant it becomes ্য, like Gboard (v3.3). */
    public String debugKshaKeyLabel() {
        return rows.size() > 4 && rows.get(4).size() > 7
                ? rows.get(4).get(7).label : null;
    }
    /** For tests/screenshots: open a symbols page (1 or 2). */
    public void debugShowSymbols(int page) {
        symPage = page; rebuild(); requestLayout(); invalidate();
    }
    public int debugSymPage() { return symPage; }
    /** For tests: key labels per row, space-joined. */
    public java.util.List<String> debugRowLabels() {
        java.util.List<String> out = new ArrayList<>();
        for (List<Key> row : rows) {
            StringBuilder sb = new StringBuilder();
            for (Key k : row) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(k.label);
            }
            out.add(sb.toString());
        }
        return out;
    }
    /** For tests: small hint labels (number hints) of one row. */
    public String debugRowSubs(int row) {
        StringBuilder sb = new StringBuilder();
        if (row < rows.size()) for (Key k : rows.get(row)) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(k.sub == null ? "-" : k.sub);
        }
        return sb.toString();
    }
    /** For tests: labels drawn dim/grey, space-joined (v2.2 demo). */
    public String debugDimLabels() {
        StringBuilder sb = new StringBuilder();
        for (List<Key> row : rows) for (Key k : row) if (k.dim) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(k.output);
        }
        return sb.toString();
    }
    /** For tests: currently selected long-press alternate, or null. */
    public String debugPopupSelected() {
        return popupAlts != null && popupIndex >= 0 ? popupAlts[popupIndex] : null;
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }
    /** Spacebar width slider scales only the space key's weight. */
    private float effWeight(Key k) {
        return k.action == A_SPACE && symPage == 0
                ? k.weight * sizeSpace / 100f : k.weight;
    }
    private float stripH() { return searchMode ? 0 : dp(44); }
    /** Total keyboard height in dp (v3.0): Bengali 330, English
     *  and Avro 288. Measured from Krishna's screenshots, a Gboard
     *  English key is ~93x124px (width:height 0.75, near-square)
     *  while v2.8's 354dp board made ours ~89x167px (0.53, tall
     *  boxes). 60dp rows with 6dp vertical inset give a 36x48dp
     *  key (0.75) at 412dp width. Panels use the same height per
     *  layout so opening one does not make the keyboard jump. */
    public int totalHeightDp() {
        int base = mode == MODE_BN ? 330 : 288;
        return Math.round(48 + (base - 48) * sizeHeight / 100f);
    }
    private float rowH() {
        // Bengali letters: 44dp toolbar + 6 x 47dp rows + 4 = 330.
        // Bengali symbols/number pad: 4 x 70.5 = 330 total.
        // English/Avro (letters, symbols, number pad):
        // 4 x 60 + 44 + 4 = 288 total (v3.0 square keys).
        float base = mode == MODE_BN
                ? (symPage == 0 ? 47f : 70.5f) : 60f;
        return dp(base * sizeHeight / 100f);
    }

    @Override protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        int h = (int) (stripH() + rows.size() * rowH() + dp(4));
        setMeasuredDimension(w, h);
        layoutKeys(w);
    }

    private void layoutKeys(int w) {
        // Symmetric side padding (v2.1): edge keys sit fully inside
        // the screen with equal margins, never clipped/sticking out.
        float margin = dp(6);
        float y = stripH();
        if (symPage == 2) {
            // Number pad per approved demo: narrow tall left strip
            // (+ - * / stacked), wide digit keys, bottom row below.
            float stripW = dp(45);
            float stripTop = y + dp(3);
            float stripBottom = y + 3 * rowH() - dp(3);
            float segH = (stripBottom - stripTop) / 4f;
            for (int i = 0; i < numpadLeftKeys.size(); i++) {
                numpadLeftKeys.get(i).rect.set(margin, stripTop + i * segH,
                        margin + stripW, stripTop + (i + 1) * segH);
            }
            for (int r = 0; r < rows.size(); r++) {
                List<Key> row = rows.get(r);
                float total = 0;
                for (Key k : row) total += k.weight;
                float x = r < 3 ? margin + stripW + dp(4) : margin;
                float avail = w - x - margin;
                // v3.4: number-pad gaps follow the normalised
                // spacing band only, never squash the keys.
                float nHIn = dp(1.5f * clamp(sizeSpacing, 60, 100) / 100f);
                for (Key k : row) {
                    float kw = avail * k.weight / total;
                    k.rect.set(x + nHIn, y + dp(2.5f), x + kw - nHIn, y + rowH() - dp(2.5f));
                    x += kw;
                }
                y += rowH();
            }
            return;
        }
        // Gboard gaps (v2.8): English/Avro keys sit inside their
        // cells with clear space between rows; Bengali letters keep
        // the approved tight demo spacing.
        boolean spacious = !(mode == MODE_BN && symPage == 0);
        // Symbols/number pages (v3.4): the size sliders are tuned
        // for the letter rows. Applied raw here, a maxed spacing
        // slider doubled the deep vertical inset and squashed the
        // fewer-row symbols keys into flat ovals. Keep these pages
        // at their approved proportions at any slider setting:
        // spacing is normalised to a sane band, and the vertical
        // inset only follows the height slider, so the drawn key
        // height stays the default 46.5dp (Bengali) / 48dp
        // (English/Avro) scaled by height alone.
        int effSpacing = symPage > 0
                ? clamp(sizeSpacing, 60, 100) : sizeSpacing;
        float hIn = dp((spacious ? 2f : 1.5f) * effSpacing / 100f);
        float vIn;
        if (symPage > 0) {
            float keyH = dp(Math.max(38f,
                    (mode == MODE_BN ? 46.5f : 48f)
                            * sizeHeight / 100f));
            vIn = Math.max(dp(2), (rowH() - keyH) / 2);
        } else {
            vIn = Math.min(dp((!spacious ? 1.5f : 6f)
                    * sizeSpacing / 100f), rowH() / 2 - dp(2));
        }
        for (List<Key> row : rows) {
            float total = 0;
            for (Key k : row) total += effWeight(k);
            float x = margin;
            float avail = w - 2 * margin;
            for (Key k : row) {
                float kw = avail * effWeight(k) / total;
                k.rect.set(x + hIn, y + vIn, x + kw - hIn, y + rowH() - vIn);
                x += kw;
            }
            y += rowH();
        }
    }

    // ---------- layout construction ----------
    private Key ch(String label) {
        Key k = new Key(label);
        k.alts = Core.alternatesFor(label);
        return k;
    }
    private List<Key> rowOf(String... labels) {
        List<Key> r = new ArrayList<>();
        for (String s : labels) r.add(ch(s));
        return r;
    }
    /** Short name on the v3.8 language button, per layout. */
    String langButtonLabel() {
        return mode == MODE_BN ? "🌐বাং"
                : mode == MODE_AVRO ? "🌐অভ্র" : "🌐EN";
    }
    /** For tests: bottom-row language button label. */
    public String debugLangButtonLabel() {
        for (List<Key> row : rows)
            for (Key k : row)
                if (k.action == A_GLOBE) return k.label;
        return null;
    }
    private List<Key> bottomRow(String symLabel, String spaceLabel, String punct) {
        return bottomRow(symLabel, spaceLabel, punct, false);
    }
    private List<Key> bottomRow(String symLabel, String spaceLabel, String punct,
                                boolean cursorKey) {
        List<Key> r = new ArrayList<>();
        r.add(new Key(symLabel, A_SYM, 1.4f));
        r.add(ch(","));
        // Language button (v3.8, Krishna's approved demo): where
        // the bottom-row emoji key was, a globe + short name of
        // the current layout; one tap cycles Bengali -> Avro ->
        // English. Emoji stays on the toolbar. Spacebar
        // long-press still cycles too.
        r.add(new Key(langButtonLabel(), A_GLOBE, 1.35f));
        r.add(new Key(spaceLabel, A_SPACE, cursorKey ? 3.25f : 3.9f));
        if (cursorKey) r.add(new Key("◂┆▸", A_CURSOR, 1f));
        r.add(ch(punct));
        r.add(new Key("←", A_ENTER, 1.4f));
        return r;
    }

    private void rebuild() {
        rows = new ArrayList<>();
        numpadLeftKeys = new ArrayList<>();
        if (symPage > 0) { buildSymbols(); return; }
        if (mode == MODE_BN) {
            // Top row: vowels, or the just-typed consonant's kar forms.
            List<Key> top = new ArrayList<>();
            String[] topLabels = karState.topRow();
            for (int i = 0; i < topLabels.length; i++) {
                Key k = ch(topLabels[i]);
                // Gboard demo: the vowel row is dim grey; kar forms
                // (after a consonant) stay white.
                k.dim = !karState.karActive();
                if (karState.karActive()) {
                    k.karForm = true;
                    if (i == 0) {
                        // Long-press base: conjuncts + hasanta.
                        String[] alts = Core.alternatesFor(karState.base());
                        String[] withHasanta = new String[alts.length + 1];
                        System.arraycopy(alts, 0, withHasanta, 0, alts.length);
                        withHasanta[alts.length] = "্";
                        k.alts = withHasanta;
                    } else if (i == 4) {
                        k.alts = new String[]{Core.karRiForm(karState.base())}; // কৃ
                    } else {
                        k.alts = new String[0];
                    }
                }
                top.add(k);
            }
            rows.add(top);
            rows.add(rowOf("ক","খ","গ","ঘ","ঙ","চ","ছ","জ","ঝ","ঞ"));
            rows.add(rowOf("ট","ঠ","ড","ঢ","ণ","ত","থ","দ","ধ","ন"));
            // র always stays র (v3.3); its long-press popup stays as
            // fallback for fola (্য first, then ্র…).
            rows.add(rowOf("প","ফ","ব","ভ","ম","য","র","ল","শ","ষ"));
            List<Key> r5 = new ArrayList<>();
            for (String s : Core.BN_ROW5) {
                if (s.equals("্") || s.equals("ং")) {
                    // Dotted-circle label like Gboard (◌ং / ◌্);
                    // output stays the bare sign.
                    Key hk = new Key("◌" + s);
                    hk.output = s;
                    hk.alts = Core.alternatesFor(s);
                    hk.dim = s.equals("ং");
                    r5.add(hk);
                } else if (s.equals("ক্ষ")) {
                    // Gboard-style (v3.3): after a consonant (kar row
                    // showing) the ক্ষ key itself becomes ্য — one tap
                    // gives য-ফলা, no long-press. Otherwise it is the
                    // dim grey ক্ষ key; tap gives ক্ষ + its kar row.
                    Key k = new Key(karState.kshaKeyLabel());
                    k.alts = Core.alternatesFor("ক্ষ");
                    k.dim = k.label.equals("ক্ষ");
                    r5.add(k);
                } else {
                    r5.add(ch(s));
                }
            }
            r5.add(new Key("⌫", A_DEL, 1f));
            rows.add(r5);
            rows.add(bottomRow("?১২৩", "বাংলা", "।", true));
        } else {
            boolean up = shifted || capsLock;
            List<Key> topRow = letterRow("qwertyuiop", up);
            String digits = "1234567890";
            for (int i = 0; i < topRow.size(); i++) {
                Key k = topRow.get(i);
                k.sub = String.valueOf(digits.charAt(i));
                String[] alts = new String[k.alts.length + 1];
                alts[0] = k.sub;
                System.arraycopy(k.alts, 0, alts, 1, k.alts.length);
                k.alts = alts;
            }
            rows.add(topRow);
            List<Key> r2 = letterRow("asdfghjkl", up);
            r2.add(0, spacer()); r2.add(spacer());
            rows.add(r2);
            List<Key> r3 = new ArrayList<>();
            r3.add(new Key(capsLock ? "⇪" : "⇧", A_SHIFT, 1.5f));
            r3.addAll(letterRow("zxcvbnm", up));
            r3.add(new Key("⌫", A_DEL, 1.5f));
            rows.add(r3);
            rows.add(bottomRow("?123", mode == MODE_AVRO ? "অভ্র" : "English",
                    mode == MODE_AVRO ? "।" : "."));
        }
        if (getWidth() > 0) layoutKeys(getWidth());
    }
    private Key spacer() { Key k = new Key(""); k.weight = 0.5f; k.action = -1; return k; }
    private List<Key> letterRow(String letters, boolean up) {
        List<Key> r = new ArrayList<>();
        for (char c : letters.toCharArray()) {
            String s = String.valueOf(up ? Character.toUpperCase(c) : c);
            Key k = new Key(s);
            if (mode == MODE_EN) {
                String edit = Core.enLongPressAlt(c);
                if (edit != null) k.alts = new String[]{edit};
            }
            if (mode == MODE_AVRO && !up) {
                // Long-press hints for aspirates etc.
                switch (c) {
                    case 'k': k.alts = new String[]{"খ", "ক্ষ"}; break;
                    case 'g': k.alts = new String[]{"ঘ", "জ্ঞ"}; break;
                    case 'c': k.alts = new String[]{"ছ"}; break;
                    case 'j': k.alts = new String[]{"ঝ"}; break;
                    case 't': k.alts = new String[]{"থ", "ট", "ঠ"}; break;
                    case 'd': k.alts = new String[]{"ধ", "ড", "ঢ", "ড়"}; break;
                    case 'n': k.alts = new String[]{"ণ", "ং"}; break;
                    case 'p': k.alts = new String[]{"ফ"}; break;
                    case 'b': k.alts = new String[]{"ভ"}; break;
                    case 's': k.alts = new String[]{"শ", "ষ"}; break;
                    case 'r': k.alts = new String[]{"ড়", "ৃ"}; break;
                    case 'a': k.alts = new String[]{"আ", "া"}; break;
                    case 'i': k.alts = new String[]{"ই", "ি", "ঈ", "ী"}; break;
                    case 'u': k.alts = new String[]{"উ", "ু", "ঊ", "ূ"}; break;
                    case 'e': k.alts = new String[]{"এ", "ে", "ঐ", "ৈ"}; break;
                    case 'o': k.alts = new String[]{"অ", "ও", "ো", "ঔ", "ৌ"}; break;
                    case 'y': k.alts = new String[]{"য়", "য"}; break;
                    case 'z': k.alts = new String[]{"য"}; break;
                    default: break;
                }
            }
            r.add(k);
        }
        return r;
    }

    private void buildSymbols() {
        // Gboard symbols page 1 (v1.8): digits / @ # $ _ & - + ( ) / /
        // =\< * " ' : ; ! ? delete / ABC , 12/34 space . enter.
        // Page 2 (v1.9) is Gboard's number pad: left strip + - * /,
        // grid 1 2 3 % / 4 5 6 space-key / 7 8 9 delete, bottom
        // ABC , !?# 0 = . enter. !?# returns to page 1, ABC (কখগ in
        // Bengali) returns to the letters. =\< or 12/34 opens page 2.
        boolean bn = mode == MODE_BN;
        if (symPage == 2) { buildNumberPad(bn); return; }
        rows.add(rowOf(bn ? new String[]{"১","২","৩","৪","৫","৬","৭","৮","৯","০"}
                          : new String[]{"1","2","3","4","5","6","7","8","9","0"}));
        rows.add(rowOf(bn ? Core.SYM1_ROW2_BN : Core.SYM1_ROW2_EN));
        List<Key> r3 = new ArrayList<>();
        r3.add(new Key("=\\<", A_SYM2, 1.5f));
        for (String t : Core.SYM1_ROW3) r3.add(ch(t));
        r3.add(new Key("⌫", A_DEL, 1.5f));
        rows.add(r3);
        List<Key> bottom = new ArrayList<>();
        bottom.add(new Key(bn ? "কখগ" : "ABC", A_SYM, 1.4f));
        bottom.add(ch(","));
        bottom.add(new Key("12/34", A_SYM2, 1f));
        bottom.add(new Key(bn ? "বাংলা" : mode == MODE_AVRO ? "অভ্র" : "English",
                A_SPACE, 3.6f));
        bottom.add(ch(mode == MODE_AVRO ? "।" : "."));
        bottom.add(new Key("←", A_ENTER, 1.4f));
        rows.add(bottom);
        if (getWidth() > 0) layoutKeys(getWidth());
    }

    private void buildNumberPad(boolean bn) {
        // Approved demo (v2.1): left strip holds + - * / stacked in
        // one tall column; grid rows carry only digits + %/space/del;
        // bottom row is exactly ABC/কখগ , !?# 0/০ = ./। enter.
        for (String label : Core.NUMPAD_LEFT) numpadLeftKeys.add(ch(label));
        String[][] grid = bn ? Core.NUMPAD_GRID_BN : Core.NUMPAD_GRID_EN;
        for (int r = 0; r < 3; r++) {
            List<Key> row = new ArrayList<>();
            for (int c = 0; c < grid[r].length; c++) {
                String label = grid[r][c];
                Key k;
                float weight = c == 3 ? 0.8f : 1.15f;
                if (label.equals("⌫")) k = new Key("⌫", A_DEL, weight);
                else if (label.equals("␣")) k = new Key("␣", A_SPACE, weight);
                else { k = ch(label); k.weight = weight; }
                row.add(k);
            }
            rows.add(row);
        }
        List<Key> bottom = new ArrayList<>();
        bottom.add(new Key(bn ? "কখগ" : "ABC", A_SYM, 1.4f));
        Key comma = ch(","); comma.weight = 0.7f; bottom.add(comma);
        bottom.add(new Key("!?#", A_SYM2, 0.95f));
        Key zero = ch(bn ? "০" : "0"); zero.weight = 1.4f; bottom.add(zero);
        Key eq = ch("="); eq.weight = 0.7f; bottom.add(eq);
        Key punct = ch(bn || mode == MODE_AVRO ? "।" : ".");
        punct.weight = 0.7f; bottom.add(punct);
        bottom.add(new Key("←", A_ENTER, 1.4f));
        rows.add(bottom);
        if (getWidth() > 0) layoutKeys(getWidth());
    }

    /** Draw centred text at baseSize, shrinking only if it would clip. */
    private void drawFitted(Canvas canvas, String text, float cx, float cy,
                            float maxW, float baseSize) {
        textPaint.setTextSize(baseSize);
        float w = textPaint.measureText(text);
        if (w > maxW && w > 0) textPaint.setTextSize(baseSize * maxW / w);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        canvas.drawText(text, cx, cy - (fm.ascent + fm.descent) / 2, textPaint);
    }

    // ---------- drawing ----------
    /** Filled white toolbar icons like Gboard (v2.2 approved demo):
     *  4-square grid, sticker square, bold GIF, sparkle-pen,
     *  clipboard, filled gear, mic in a grey circle. */
    private void drawToolbarIcon(Canvas canvas, int idx, float cx, float cy, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        float u = dp(1);
        switch (idx) {
            case 0: // 2x2 filled grid
                p.setStyle(Paint.Style.FILL);
                float sq = 9 * u, g = 4 * u;
                for (int r = 0; r < 2; r++) for (int c = 0; c < 2; c++)
                    canvas.drawRoundRect(new RectF(cx - sq - g / 2 + c * (sq + g),
                            cy - sq - g / 2 + r * (sq + g),
                            cx - g / 2 + c * (sq + g), cy - g / 2 + r * (sq + g)),
                            2.5f * u, 2.5f * u, p);
                break;
            case 1: // sticker: thick square outline + smiley
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.6f * u);
                canvas.drawRoundRect(new RectF(cx - 11 * u, cy - 11 * u,
                        cx + 11 * u, cy + 11 * u), 3 * u, 3 * u, p);
                p.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx - 4 * u, cy - 3 * u, 1.8f * u, p);
                canvas.drawCircle(cx + 4 * u, cy - 3 * u, 1.8f * u, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f * u);
                p.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawArc(new RectF(cx - 6 * u, cy - 4 * u, cx + 6 * u, cy + 7 * u),
                        25, 130, false, p);
                break;
            case 2: // bold GIF
                textPaint.setColor(color);
                textPaint.setFakeBoldText(true);
                drawFitted(canvas, "GIF", cx, cy, dp(54), dp(17));
                textPaint.setFakeBoldText(false);
                break;
            case 3: // filled sparkle + pen
                p.setStyle(Paint.Style.FILL);
                android.graphics.Path star = new android.graphics.Path();
                float sx = cx - 6 * u, sy = cy - 5 * u, r1 = 10 * u, r2 = 3 * u;
                for (int i = 0; i < 8; i++) {
                    float ang = (float) (Math.PI / 4 * i - Math.PI / 2);
                    float rr = i % 2 == 0 ? r1 : r2;
                    float px = sx + rr * (float) Math.cos(ang);
                    float py = sy + rr * (float) Math.sin(ang);
                    if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
                }
                star.close();
                canvas.drawPath(star, p);
                android.graphics.Path pen = new android.graphics.Path();
                pen.moveTo(cx - 2 * u, cy + 13 * u);
                pen.lineTo(cx + 12 * u, cy - 3 * u);
                pen.lineTo(cx + 15 * u, cy);
                pen.lineTo(cx + 2 * u, cy + 14 * u);
                pen.close();
                canvas.drawPath(pen, p);
                break;
            case 4: // clipboard, thick outline + clip + lines
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.6f * u);
                canvas.drawRoundRect(new RectF(cx - 9 * u, cy - 10 * u, cx + 9 * u, cy + 13 * u),
                        2.5f * u, 2.5f * u, p);
                p.setStyle(Paint.Style.FILL);
                canvas.drawRoundRect(new RectF(cx - 5 * u, cy - 14 * u, cx + 5 * u, cy - 8 * u),
                        2 * u, 2 * u, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f * u);
                p.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawLine(cx - 4.5f * u, cy - 2 * u, cx + 4.5f * u, cy - 2 * u, p);
                canvas.drawLine(cx - 4.5f * u, cy + 3 * u, cx + 4.5f * u, cy + 3 * u, p);
                canvas.drawLine(cx - 4.5f * u, cy + 8 * u, cx + 4.5f * u, cy + 8 * u, p);
                break;
            case 5: { // filled gear: 8 teeth + ring + centre hole
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 8; i++) {
                    canvas.save();
                    canvas.rotate(i * 45f, cx, cy);
                    canvas.drawRoundRect(new RectF(cx - 3.2f * u, cy - 13.5f * u,
                            cx + 3.2f * u, cy - 7 * u), 1.6f * u, 1.6f * u, p);
                    canvas.restore();
                }
                canvas.drawCircle(cx, cy, 9.5f * u, p);
                p.setColor(theme.bg);
                canvas.drawCircle(cx, cy, 4.2f * u, p);
                break;
            }
            default: // mic in a circle; pulses in the theme accent
                // colour while voice typing listens (v3.6), so the
                // animation recolours with the theme (gold, teal…)
                if (voiceListening) {
                    float phase = voicePulsePhase();
                    for (int ring = 0; ring < 2; ring++) {
                        float f = (phase + ring * 0.5f) % 1f;
                        int alpha = (int) (170 * (1f - f));
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(2.4f * u);
                        p.setColor((alpha << 24)
                                | (theme.accent & 0x00FFFFFF));
                        canvas.drawCircle(cx, cy,
                                (16 + 7 * f) * u, p);
                    }
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(voiceListening ? theme.accentSoft
                        : theme.special);
                canvas.drawCircle(cx, cy, 16 * u, p);
                p.setColor(voiceListening ? theme.accent : color);
                canvas.drawRoundRect(new RectF(cx - 3.5f * u, cy - 10 * u, cx + 3.5f * u, cy + 3 * u),
                        3.5f * u, 3.5f * u, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.2f * u);
                p.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawArc(new RectF(cx - 7.5f * u, cy - 6 * u, cx + 7.5f * u, cy + 8 * u),
                        0, 180, false, p);
                canvas.drawLine(cx, cy + 8 * u, cx, cy + 12 * u, p);
                break;
        }
    }

    /** Outline backspace (pentagon + X) and cursor key (◂┆▸),
     *  drawn so the glyphs match the demo in every font. */
    private void drawKeyIcon(Canvas canvas, Key k, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        float cx = k.rect.centerX(), cy = k.rect.centerY(), u = dp(1);
        if (k.action == A_DEL) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2 * u);
            p.setStrokeJoin(Paint.Join.ROUND);
            android.graphics.Path box = new android.graphics.Path();
            box.moveTo(cx - 13 * u, cy);
            box.lineTo(cx - 6 * u, cy - 9 * u);
            box.lineTo(cx + 13 * u, cy - 9 * u);
            box.lineTo(cx + 13 * u, cy + 9 * u);
            box.lineTo(cx - 6 * u, cy + 9 * u);
            box.close();
            canvas.drawPath(box, p);
            p.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(cx - 2 * u, cy - 4 * u, cx + 6 * u, cy + 4 * u, p);
            canvas.drawLine(cx + 6 * u, cy - 4 * u, cx - 2 * u, cy + 4 * u, p);
        } else if (k.action == A_ENTER) {
            // Return arrow like Gboard: shaft + arrowhead, round caps.
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.6f * u);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            android.graphics.Path enter = new android.graphics.Path();
            enter.moveTo(cx + 12 * u, cy);
            enter.lineTo(cx - 11 * u, cy);
            enter.moveTo(cx - 4 * u, cy - 7 * u);
            enter.lineTo(cx - 11 * u, cy);
            enter.lineTo(cx - 4 * u, cy + 7 * u);
            canvas.drawPath(enter, p);
        } else if (k.action == A_SHIFT) {
            // Filled up arrow like Gboard; caps lock adds a bar.
            p.setStyle(Paint.Style.FILL);
            android.graphics.Path arrow = new android.graphics.Path();
            arrow.moveTo(cx, cy - 13 * u);
            arrow.lineTo(cx + 11 * u, cy - 2 * u);
            arrow.lineTo(cx + 5 * u, cy - 2 * u);
            arrow.lineTo(cx + 5 * u, cy + 10 * u);
            arrow.lineTo(cx - 5 * u, cy + 10 * u);
            arrow.lineTo(cx - 5 * u, cy - 2 * u);
            arrow.lineTo(cx - 11 * u, cy - 2 * u);
            arrow.close();
            canvas.drawPath(arrow, p);
            if (capsLock)
                canvas.drawRoundRect(new RectF(cx - 8 * u, cy + 13 * u,
                        cx + 8 * u, cy + 16 * u), 1.5f * u, 1.5f * u, p);
        } else if (k.action == A_CURSOR) {
            p.setStyle(Paint.Style.FILL);
            android.graphics.Path left = new android.graphics.Path();
            left.moveTo(cx - 13 * u, cy);
            left.lineTo(cx - 5 * u, cy - 6 * u);
            left.lineTo(cx - 5 * u, cy + 6 * u);
            left.close();
            canvas.drawPath(left, p);
            android.graphics.Path right = new android.graphics.Path();
            right.moveTo(cx + 13 * u, cy);
            right.lineTo(cx + 5 * u, cy - 6 * u);
            right.lineTo(cx + 5 * u, cy + 6 * u);
            right.close();
            canvas.drawPath(right, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2 * u);
            p.setStrokeCap(Paint.Cap.ROUND);
            for (int i = -1; i <= 1; i++)
                canvas.drawLine(cx, cy + i * 7 * u - 2 * u, cx, cy + i * 7 * u + 2 * u, p);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        // v2.7 theme pack palette (Classic Dark = v2.2 demo colours).
        int bgColor = theme.bg;
        int keyColor = theme.key;
        int specialColor = theme.special;
        int textColor = theme.text;
        int dimColor = theme.dim;
        int subColor = theme.sub;
        bg.setColor(bgColor);
        canvas.drawRect(0, 0, getWidth(), getHeight(), bg);

        // Top row: Gboard-style toolbar (menu/emoji/GIF/clipboard/
        // settings/voice), replaced by suggestion words while typing.
        // Hidden entirely in GIF search mode (search box sits above).
        if (searchMode) {
            // no strip
        } else if (toolbarVisible()) {
            int[] icons = toolbarIcons();
            float cell = getWidth() / (float) icons.length;
            for (int i = 0; i < icons.length; i++) {
                drawToolbarIcon(canvas, icons[i], cell * (i + 0.5f),
                        stripH() / 2, textColor);
            }
        } else {
            // Suggestion strip (v2.8, like Gboard): grid icon left,
            // three suggestions in the middle, mic in a circle right
            // — voice typing stays one tap away while typing, the
            // strip no longer fills the whole row with words.
            float menuW = dp(52);
            float micW = dp(52);
            textPaint.setColor(textColor);
            drawToolbarIcon(canvas, 0, menuW / 2, stripH() / 2, textColor);
            drawToolbarIcon(canvas, 6, getWidth() - micW / 2,
                    stripH() / 2, textColor);
            float stripW = getWidth() - menuW - micW;
            for (int i = 0; i < 3; i++) {
                float cx = menuW + stripW * (i + 0.5f) / 3f;
                if (i < suggestions.size()) {
                    textPaint.setColor(textColor);
                    drawFitted(canvas, suggestions.get(i), cx, stripH() / 2,
                            stripW / 3f - dp(10), dp(19));
                }
                if (i > 0) {
                    subPaint.setColor(subColor);
                    canvas.drawRect(menuW + stripW * i / 3f, dp(10),
                            menuW + stripW * i / 3f + 1, stripH() - dp(10), subPaint);
                }
            }
        }

        // Number-pad left strip: one tall rounded column with a
        // divider line, symbols stacked (approved demo).
        if (symPage == 2 && !numpadLeftKeys.isEmpty()) {
            RectF first = numpadLeftKeys.get(0).rect;
            RectF last = numpadLeftKeys.get(numpadLeftKeys.size() - 1).rect;
            RectF strip = new RectF(first.left, first.top, first.right, last.bottom);
            keyPaint.setStyle(Paint.Style.FILL);
            keyPaint.setColor(theme.key);
            canvas.drawRoundRect(strip, dp(7), dp(7), keyPaint);
            if (keyBorders) {
                keyPaint.setStyle(Paint.Style.STROKE);
                keyPaint.setStrokeWidth(dp(1));
                keyPaint.setColor(theme.border);
                canvas.drawRoundRect(strip, dp(7), dp(7), keyPaint);
                keyPaint.setStyle(Paint.Style.FILL);
            }
            subPaint.setColor(subColor);
            float divX = strip.right - dp(9);
            canvas.drawRect(divX, strip.top + dp(10), divX + dp(1),
                    strip.bottom - dp(10), subPaint);
            for (Key k : numpadLeftKeys) {
                if (k == pressed) {
                    keyPaint.setColor(theme.pressed);
                    canvas.drawRoundRect(k.rect, dp(7), dp(7), keyPaint);
                }
                textPaint.setColor(textColor);
                drawFitted(canvas, k.label, k.rect.centerX() - dp(5),
                        k.rect.centerY(), k.rect.width() - dp(14), dp(20));
            }
        }

        // Keys
        for (List<Key> row : rows) {
            for (Key k : row) {
                if (k.action == -1) continue;
                boolean special = k.action != A_CHAR;
                boolean active = (k.action == A_SHIFT && (shifted || capsLock));
                boolean bottomPill = k.action == A_SPACE || k.action == A_SYM
                        || k.action == A_ENTER || k.action == A_GLOBE;
                // English/Avro letters (v2.8, Gboard): shift and
                // backspace match the letter keys, ?123 sits darker,
                // enter is a round accent pill.
                boolean enLetters = mode != MODE_BN && symPage == 0;
                boolean accentEnter = enLetters && k.action == A_ENTER;
                if (keyBorders || bottomPill || k == pressed || active) {
                    keyPaint.setStyle(Paint.Style.FILL);
                    keyPaint.setColor(k == pressed ? theme.pressed
                            : active || accentEnter ? theme.accent
                            // v3.8 demo: language button highlighted
                            // in the theme accent-soft fill.
                            : k.action == A_GLOBE ? theme.accentSoft
                            : enLetters && k.action == A_SYM
                                    ? theme.accentSoft
                            : enLetters ? keyColor
                            : special ? specialColor : keyColor);
                    // Demo: ?১২৩/ABC and enter are round pills,
                    // other keys have lightly rounded corners.
                    // v3.4: corner slider is capped on the
                    // symbols/number pages so a maxed slider does
                    // not turn those keys into pills/ovals; letter
                    // rows keep the full slider range.
                    float radius = (k.action == A_SYM || k.action == A_ENTER)
                            ? Math.min(k.rect.width(), k.rect.height()) / 2
                            : dp(7f * (symPage > 0
                                    ? Math.min(sizeCorner, 140)
                                    : sizeCorner) / 100f);
                    canvas.drawRoundRect(k.rect, radius, radius, keyPaint);
                    if ((keyBorders || k.action == A_GLOBE)
                            && k != pressed && !active) {
                        keyPaint.setStyle(Paint.Style.STROKE);
                        keyPaint.setStrokeWidth(dp(k.action == A_GLOBE ? 1.5f : 1));
                        keyPaint.setColor(k.action == A_GLOBE
                                ? theme.accent : theme.border);
                        canvas.drawRoundRect(k.rect, radius, radius, keyPaint);
                        keyPaint.setStyle(Paint.Style.FILL);
                    }
                }
                textPaint.setTypeface(enLetters && k.action == A_CHAR
                        ? Typeface.DEFAULT
                        : android.os.Build.VERSION.SDK_INT >= 28
                                ? Typeface.create(Typeface.DEFAULT, 500, false)
                                : Typeface.create("sans-serif-medium",
                                        Typeface.NORMAL));
                int labelColor = accentEnter
                        ? ("midnight_gold".equals(theme.id)
                                ? 0xFF1A1405 : 0xFFFFFFFF)
                        : active ? (theme.dark && theme.accent != 0xFFE5252A ? 0xFF111111 : 0xFFFFFFFF)
                        : k.dim ? dimColor : textColor;
                if (enLetters && k.action == A_SPACE) labelColor = dimColor;
                textPaint.setColor(labelColor);
                if (k.action == A_DEL || k.action == A_CURSOR
                        || (enLetters && (k.action == A_SHIFT
                                || k.action == A_ENTER))) {
                    drawKeyIcon(canvas, k, labelColor);
                } else {
                    // v2.2 demo size: Medium letters ~23dp; wide
                    // labels (?১২৩, English) start smaller, then
                    // fit-shrink if needed so nothing clips. The
                    // dotted-circle signs (◌ং ◌্) draw a touch larger
                    // so the circle reads clearly like Gboard.
                    float base = enLetters && k.action == A_SPACE ? dp(14)
                            : enLetters && k.action == A_EMOJI ? dp(28)
                            : enLetters && k.action == A_SYM ? dp(19)
                            : k.label.length() > 3 ? dp(17)
                            : k.label.startsWith("◌") ? dp(26)
                            : enLetters ? dp(24) : dp(23);
                    base *= sizeLetter / 100f;
                    drawFitted(canvas, k.label, k.rect.centerX(), k.rect.centerY(),
                            k.rect.width() - dp(4), base);
                }
                if (k.sub != null) {
                    subPaint.setColor(subColor);
                    subPaint.setTextSize(dp(10.5f));
                    canvas.drawText(k.sub, k.rect.right - dp(7.5f),
                            k.rect.top + dp(12), subPaint);
                }
            }
        }
        // Press preview bubble
        if (pressed != null && pressed.action == A_CHAR && popupAlts == null) {
            float bw = Math.max(dp(52), pressed.rect.width());
            float bh = dp(58);
            float bx = Math.min(Math.max(pressed.rect.centerX() - bw / 2, dp(2)), getWidth() - bw - dp(2));
            float by = Math.max(dp(2), pressed.rect.top - bh - dp(4));
            keyPaint.setColor(theme.special);
            canvas.drawRoundRect(new RectF(bx, by, bx + bw, by + bh), dp(8), dp(8), keyPaint);
            accentPaint.setColor(theme.accent);
            canvas.drawCircle(bx + bw / 2, by + bh - dp(7), dp(3), accentPaint);
            textPaint.setColor(textColor);
            drawFitted(canvas, pressed.label, bx + bw / 2, by + bh / 2 - dp(3),
                    bw - dp(6), dp(32));
        }
        // Long-press alternates popup
        if (popupAlts != null && popupRect != null) {
            keyPaint.setColor(theme.special);
            canvas.drawRoundRect(popupRect, dp(8), dp(8), keyPaint);
            float cell = popupRect.width() / popupAlts.length;
            for (int i = 0; i < popupAlts.length; i++) {
                float cx = popupRect.left + cell * (i + 0.5f);
                if (i == popupIndex) {
                    accentPaint.setColor(theme.accent);
                    canvas.drawRoundRect(new RectF(popupRect.left + cell * i + dp(3),
                            popupRect.top + dp(3), popupRect.left + cell * (i + 1) - dp(3),
                            popupRect.bottom - dp(3)), dp(8), dp(8), accentPaint);
                }
                textPaint.setColor(i == popupIndex ? (theme.dark && theme.accent != 0xFFE5252A ? 0xFF111111 : 0xFFFFFFFF) : textColor);
                drawFitted(canvas, popupAlts[i], cx, popupRect.centerY(),
                        cell - dp(6), dp(23));
            }
        }
    }

    // ---------- touch ----------
    private Key keyAt(float x, float y) {
        // Sensitivity expands each key's effective touch area into
        // the gaps; overlaps resolve to the nearest key centre.
        float expand = dp(Core.hitExpandDp(sensitivity));
        Key best = null;
        float bestDist = Float.MAX_VALUE;
        java.util.List<Key> all = new ArrayList<>(numpadLeftKeys);
        for (List<Key> row : rows) all.addAll(row);
        for (Key k : all) {
            if (k.action == -1) continue;
            if (x >= k.rect.left - expand && x <= k.rect.right + expand
                    && y >= k.rect.top - expand && y <= k.rect.bottom + expand) {
                float dx = x - k.rect.centerX(), dy = y - k.rect.centerY();
                float dist = dx * dx + dy * dy;
                if (dist < bestDist) { bestDist = dist; best = k; }
            }
        }
        return best;
    }

    private final Runnable deleteRepeat = new Runnable() {
        @Override public void run() {
            if (pressed != null && pressed.action == A_DEL) {
                if (listener != null) {
                    listener.onKeySound(1);
                    listener.onDelete();
                }
                handler.postDelayed(this, 55);
            }
        }
    };

    private final Runnable longPressRunnable = () -> {
        if (pressed == null) return;
        longFired = true;
        if (pressed.action == A_DEL) {
            karState.reset(); rebuild();
            handler.post(deleteRepeat);
        } else if (pressed.action == A_SPACE) {
            if (listener != null) listener.onGlobe();
        } else if (pressed.action == A_CURSOR) {
            karState.reset(); rebuild();
            if (listener != null) listener.onCursorMove(1);
        } else if (pressed.alts.length > 0) {
            popupAlts = pressed.alts;
            float cell = dp(50);
            float w = cell * popupAlts.length;
            float x = Math.min(Math.max(pressed.rect.centerX() - w / 2, dp(2)), getWidth() - w - dp(2));
            float y = Math.max(dp(2), pressed.rect.top - dp(58));
            popupRect = new RectF(x, y, x + w, y + dp(52));
            // ্য (য-ফলা) is the default on র/য long-press, like Gboard:
            // long-press and release gives ্য without sliding.
            popupIndex = popupAlts.length / 2;
            for (int i = 0; i < popupAlts.length; i++)
                if (popupAlts[i].equals("্য")) popupIndex = i;
            popupDefaultIndex = popupIndex;
            if (listener != null) listener.onPressFeedback();
            invalidate();
        }
    };
    @Override public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                downX = x; downY = y; lastSpaceX = x;
                longFired = false; spaceSwiped = false;
                if (y < stripH()) {
                    if (listener != null) {
                        listener.onPressFeedback();
                        listener.onKeySound(0);
                    }
                    if (toolbarVisible()) {
                        int[] icons = toolbarIcons();
                        int idx = (int) (x / (getWidth() / (float) icons.length));
                        idx = icons[Math.max(0, Math.min(icons.length - 1, idx))];
                        if (listener != null) {
                            switch (idx) {
                                case 0: listener.onMenu(); break;
                                case 1: karState.reset(); rebuild(); listener.onEmoji(); break;
                                case 2: listener.onGif(); break;
                                case 3: listener.onWritingTools(); break;
                                case 4: karState.reset(); rebuild(); listener.onClipboard(); break;
                                case 5: listener.onSettings(); break;
                                default: listener.onVoice(); break;
                            }
                        }
                    } else if (x < dp(52)) {
                        toolbarForced = true; invalidate();
                    } else if (x >= getWidth() - dp(52)) {
                        // Mic at the right end of the suggestion
                        // strip (v2.8): voice typing, same as the
                        // toolbar mic.
                        if (listener != null) listener.onVoice();
                    } else {
                        karState.reset(); rebuild();
                        int idx = (int) ((x - dp(52))
                                / ((getWidth() - dp(104)) / 3f));
                        if (idx >= 0 && idx < suggestions.size() && listener != null)
                            listener.onSuggestion(suggestions.get(idx));
                    }
                    return true;
                }
                pressed = keyAt(x, y);
                if (pressed != null) {
                    if (listener != null) {
                        listener.onPressFeedback();
                        listener.onKeySound(pressed.action == A_DEL ? 1
                                : pressed.action == A_SPACE ? 2 : 0);
                    }
                    handler.postDelayed(longPressRunnable, Core.longPressDelayMs(sensitivity));
                }
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (popupAlts != null && popupRect != null) {
                    // Slide relative to where the finger went down, starting
                    // from the default alternate. Using the finger's absolute
                    // x over the popup geometry was the v1.3 bug: the finger
                    // rests on the key (e.g. র), which sits under the middle
                    // popup cells, so the slightest move jumped the selection
                    // off ্য (first cell) to a middle alternate and releasing
                    // inserted that instead. Relative sliding keeps ্য selected
                    // until the finger deliberately slides a full cell.
                    float cell = popupRect.width() / popupAlts.length;
                    int steps = Math.round((x - downX) / cell);
                    int idx = popupDefaultIndex + steps;
                    popupIndex = Math.max(0, Math.min(popupAlts.length - 1, idx));
                    invalidate();
                } else if (pressed != null && (pressed.action == A_SPACE
                        || pressed.action == A_CURSOR) && !longFired) {
                    float dx = x - lastSpaceX;
                    if (Math.abs(dx) > dp(Core.swipeThresholdDp(sensitivity))) {
                        spaceSwiped = true;
                        karState.reset(); rebuild();
                        handler.removeCallbacks(longPressRunnable);
                        if (listener != null) listener.onCursorMove(dx > 0 ? 1 : -1);
                        lastSpaceX = x;
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                handler.removeCallbacks(longPressRunnable);
                handler.removeCallbacks(deleteRepeat);
                boolean cancelled = e.getActionMasked() == MotionEvent.ACTION_CANCEL;
                if (!cancelled && pressed != null) {
                    if (popupAlts != null && popupIndex >= 0) {
                        handleAlt(popupAlts[popupIndex]);
                    } else if (!longFired && !spaceSwiped) {
                        handleTap(pressed);
                    }
                }
                pressed = null; popupAlts = null; popupRect = null;
                popupIndex = -1; popupDefaultIndex = -1;
                invalidate();
                return true;
            }
            default:
                return super.onTouchEvent(e);
        }
    }

    /** Long-press alternate chosen. */
    private void handleAlt(String alt) {
        if (listener == null) return;
        listener.onAnyKey();
        if (mode == MODE_EN && Core.isEditAction(alt)) {
            listener.onEditAction(alt);
            if (shifted && !capsLock) { shifted = false; rebuild(); }
            return;
        }
        if (mode == MODE_BN && symPage == 0) {
            if (alt.equals("্")) {
                listener.onChar(alt);
                karState.onHasanta();
            } else if (alt.length() > 1 && alt.startsWith("্")) {
                // Fola (্য ্র ্ল ্ব ্ম): appends to what is already typed,
                // e.g. জন + ্য = জন্য. Never replaces the previous letter.
                listener.onChar(alt);
                if (karState.karActive())
                    karState.onReplaced(karState.base() + alt);
                else
                    karState.reset();
            } else if (pressed != null && pressed.karForm && karState.karActive()) {
                // e.g. কৃ from long-press কু, or ক্ষ from long-press ক (kar row)
                listener.onReplace(karState.base(), alt);
                karState.onReplaced(alt);
            } else {
                listener.onChar(alt);
                karState.onTyped(alt);
            }
            rebuild(); requestLayout();
        } else {
            listener.onChar(alt);
            if (mode != MODE_BN && shifted && !capsLock) { shifted = false; rebuild(); }
        }
    }

    private void handleTap(Key k) {
        if (listener == null) return;
        listener.onAnyKey();
        switch (k.action) {
            case A_CHAR:
                if (mode == MODE_BN && symPage == 0 && k.output.equals("্")) {
                    // Dedicated hasanta key: next consonant forms a conjunct.
                    listener.onChar("্");
                    karState.onHasanta();
                    rebuild(); requestLayout();
                } else if (mode == MODE_BN && symPage == 0 && k.output.equals("্য")
                        && karState.karActive()) {
                    // ক্ষ key turned into ্য: appends like the fola alternate,
                    // e.g. জন + ্য = জন্য. Never replaces the previous letter.
                    listener.onChar("্য");
                    karState.onReplaced(karState.base() + "্য");
                    rebuild(); requestLayout();
                } else if (mode == MODE_BN && symPage == 0 && k.karForm && karState.karActive()) {
                    if (!k.output.equals(karState.base()))
                        listener.onReplace(karState.base(), k.output);
                    karState.reset();
                    rebuild(); requestLayout();
                } else {
                    listener.onChar(k.output);
                    if (mode == MODE_BN && symPage == 0) {
                        karState.onTyped(k.output);
                        rebuild(); requestLayout();
                    } else if (mode != MODE_BN && shifted && !capsLock) {
                        shifted = false; rebuild();
                    }
                }
                break;
            case A_SHIFT:
                if (mode != MODE_BN) {
                    long now = System.currentTimeMillis();
                    if (capsLock) { capsLock = false; shifted = false; }
                    else if (now - lastShiftTap < 350 && shifted) { capsLock = true; }
                    else shifted = !shifted;
                    lastShiftTap = now;
                    rebuild(); requestLayout();
                }
                break;
            case A_DEL:
                listener.onDelete();
                karState.reset(); rebuild(); requestLayout();
                break;
            case A_SPACE:
                karState.reset(); rebuild(); requestLayout();
                listener.onSpace();
                break;
            case A_ENTER:
                karState.reset(); rebuild(); requestLayout();
                listener.onEnter();
                break;
            case A_SYM:
                karState.reset();
                symPage = symPage == 0 ? 1 : 0; rebuild(); requestLayout();
                break;
            case A_SYM2:
                karState.reset();
                symPage = symPage == 1 ? 2 : 1; rebuild(); requestLayout();
                break;
            case A_GLOBE:
                karState.reset();
                listener.onGlobe();
                break;
            case A_EMOJI:
                karState.reset(); rebuild();
                listener.onEmoji();
                break;
            case A_CURSOR:
                karState.reset(); rebuild(); requestLayout();
                listener.onCursorMove(-1);
                break;
            default: break;
        }
        invalidate();
    }
}
