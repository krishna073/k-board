package com.krishna.kboard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.SeekBar;
import android.view.ViewGroup;
import android.content.SharedPreferences;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h915dp-xxhdpi",
        manifest = "/home/hatch/workspace/k-board-app/.build/build15/AndroidManifest.xml",
        resourceDir = "/home/hatch/workspace/k-board-app/app/src/main/res")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class RenderTest {
    static final String OUT = "/home/hatch/workspace/your_files/";

    static void renderView(View v, int wDp, String fileName) throws Exception {
        int w = wDp * 3;
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int h = v.getMeasuredHeight();
        v.layout(0, 0, w, h);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bmp));
        try (FileOutputStream fos = new FileOutputStream(new File(OUT + fileName))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        java.util.Set<Integer> colors = new java.util.HashSet<>();
        for (int y = 0; y < h; y += 3) for (int x = 0; x < w; x += 3)
            colors.add(bmp.getPixel(x, y));
        System.out.println("RENDER " + fileName + " " + w + "x" + h + " colors=" + colors.size());
        assertTrue("blank: " + fileName, colors.size() > 8);
    }

    @Test public void settingsActivityCreates() throws Exception {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).create().get();
        ShadowLooper.idleMainLooper();
        assertNotNull(a.getWindow().getDecorView());
        View decor = a.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        a.openSettingsCard(2); // Size card
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        a.settingsScroll().scrollTo(0, a.sizeSectionTitle().getTop());
        ShadowLooper.idleMainLooper();
        a.showPreviewBriefly();
        assertEquals("preview visible for render", View.VISIBLE,
                a.previewHolder().getVisibility());
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        Bitmap bmp = Bitmap.createBitmap(412 * 3, 915 * 3, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(bmp));
        try (FileOutputStream fos = new FileOutputStream(new File(OUT + "kboard-settings.png"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        System.out.println("RENDER kboard-settings.png");
    }

    @Test public void keyboardLayoutsRender() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        kv.setSuggestions(new ArrayList<String>()); // toolbar, like the demo
        renderView(kv, 412, "kboard-bengali.png");

        kv.debugShowKarRow("ক");
        assertEquals("ক", kv.debugKarBase());
        kv.setSuggestions(Arrays.asList("কোন", "কে", "কী"));
        renderView(kv, 412, "kboard-kar.png");

        kv.setMode(KeyboardView.MODE_AVRO);
        kv.setSuggestions(Arrays.asList("আমি", "আমার", "আমাদের"));
        renderView(kv, 412, "kboard-avro.png");

        kv.setMode(KeyboardView.MODE_EN);
        kv.setSuggestions(Arrays.asList("the", "thank", "that"));
        renderView(kv, 412, "kboard-english.png");
    }

    @Test public void imeServiceCreatesInputViewAndEmojiPanel() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        assertNotNull(input);
        renderView(input, 412, "kboard-ime.png");
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        // Panel is first child of container; render whole input view again.
        renderView(input, 412, "kboard-emoji.png");
        svc.onClipboard();
        ShadowLooper.idleMainLooper();
        renderView(input, 412, "kboard-clipboard.png");
    }

    /** Regression (v1.3): long-press র, finger jitter, release must give ্য.
     *  Absolute-x popup selection jumped off ্য to a middle alternate. */
    @Test public void longPressRaReleaseGivesYaFola() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        final List<String> typed = new ArrayList<>();
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) { typed.add(t); }
            public void onDelete() {}
            public void onSpace() {}
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) { typed.add(n); }
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
        });
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());

        // র key: row প ফ ব ভ ম য র (col 6), y = strip 44 + 3 rows * 47 + 23.
        float raX = 267 * d, raY = 208 * d;
        long t = 1000;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, raX, raY, 0));
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS);
        assertEquals("্য", kv.debugPopupSelected());
        renderView(kv, 412, "kboard-popup.png");
        // Natural finger jitter while holding must not change selection.
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 450, MotionEvent.ACTION_MOVE,
                raX + 4 * d, raY + 2 * d, 0));
        assertEquals("্য", kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 500, MotionEvent.ACTION_UP,
                raX + 4 * d, raY, 0));
        assertEquals(Arrays.asList("্য"), typed);
        assertEquals("জন্য", "জন" + typed.get(0));

        // Deliberate slide one cell (50dp) right from র gives ্র instead.
        typed.clear();
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, raX, raY, 0));
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS);
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 450, MotionEvent.ACTION_MOVE,
                raX + 50 * d, raY, 0));
        assertEquals("্র", kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 500, MotionEvent.ACTION_UP,
                raX + 50 * d, raY, 0));
        assertEquals(Arrays.asList("্র"), typed);

        // Conjunct popup: long-press স (row 5 col 0), jitter keeps default,
        // slide two cells left reaches স্থ.
        typed.clear();
        float saX = 24 * d, saY = 255 * d;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, saX, saY, 0));
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS);
        String def = kv.debugPopupSelected();
        assertNotNull(def);
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 450, MotionEvent.ACTION_MOVE,
                saX + 3 * d, saY, 0));
        assertEquals(def, kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 480, MotionEvent.ACTION_MOVE,
                saX - 100 * d, saY, 0));
        assertEquals("স্থ", kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 500, MotionEvent.ACTION_UP,
                saX - 100 * d, saY, 0));
        assertEquals(Arrays.asList("স্থ"), typed);
    }

    /** v3.3: after a consonant the ক্ষ key itself becomes ্য (Gboard-style);
     *  one tap inserts য-ফলা. জন + tap = জন্য; space returns key to ক্ষ.
     *  The র key always stays র, so জুম types normally. */
    @Test public void kshaKeyBecomesYaFolaAfterConsonant() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        final List<String> typed = new ArrayList<>();
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) { typed.add(t); }
            public void onDelete() {}
            public void onSpace() { typed.add(" "); }
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) { typed.add(n); }
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
        });
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("র", kv.debugRaKeyLabel());
        assertEquals("ক্ষ", kv.debugKshaKeyLabel());

        // জন typed: kar row for ন shows, ক্ষ key is now ্য, র stays র.
        kv.debugShowKarRow("ন");
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("র", kv.debugRaKeyLabel());
        assertEquals("্য", kv.debugKshaKeyLabel());
        kv.setSuggestions(Arrays.asList("জন্য", "জন্মদিন"));
        renderView(kv, 412, "kboard-ya.png");

        // Single tap on the ্য key (row 5 স হ ড় ঢ় য় ৎ ং [্য] ্ ⌫, col 7).
        float yaX = 306 * d, yaY = 255 * d;
        long t = 2000;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, yaX, yaY, 0));
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP, yaX, yaY, 0));
        assertEquals(Arrays.asList("্য"), typed);
        assertEquals("জন্য", "জন" + typed.get(0));

        // Space resets: ক্ষ key returns, র untouched.
        float spX = 206 * d, spY = 302 * d;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, spX, spY, 0));
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP, spX, spY, 0));
        assertEquals("ক্ষ", kv.debugKshaKeyLabel());
        assertEquals("র", kv.debugRaKeyLabel());

        // জুম: after জ the র key still types র (row প ফ ব ভ ম য র, col 6).
        typed.clear();
        kv.debugShowKarRow("জ");
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("র", kv.debugRaKeyLabel());
        float raX = 267 * d, raY = 208 * d;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, raX, raY, 0));
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP, raX, raY, 0));
        assertEquals(Arrays.asList("র"), typed);
    }

    @Test public void toolbarRowRendersAndSuggestionsReplaceIt() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        kv.setSuggestions(new ArrayList<String>());
        assertTrue(kv.toolbarVisible());
        // v1.7: Gboard proportions — 44dp toolbar + 6x47dp rows + 4 = 330dp.
        float d = kv.getResources().getDisplayMetrics().density;
        kv.measure(View.MeasureSpec.makeMeasureSpec((int) (412 * d),
                        View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        assertEquals("Bengali keyboard height dp", 330,
                Math.round(kv.getMeasuredHeight() / d));
        renderView(kv, 412, "kboard-toolbar.png");
        kv.setSuggestions(Arrays.asList("জন্য", "জন্মদিন"));
        assertFalse(kv.toolbarVisible());
        kv.debugShowToolbar();
        assertTrue(kv.toolbarVisible());
    }

    static android.widget.Button findButton(View v, String text) {
        if (v instanceof android.widget.Button
                && text.equals(((android.widget.Button) v).getText().toString()))
            return (android.widget.Button) v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.Button b = findButton(g.getChildAt(i), text);
                if (b != null) return b;
            }
        }
        return null;
    }
    static boolean findText(View v, String needle) {
        if (v instanceof TextView
                && ((TextView) v).getText().toString().contains(needle)) return true;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                if (findText(g.getChildAt(i), needle)) return true;
        }
        return false;
    }
    static void tapKey(KeyboardView kv, float xDp, float yDp, long t) {
        float d = kv.getResources().getDisplayMetrics().density;
        float top = kv.getTop();
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN,
                xDp * d, yDp * d - top, 0));
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 80, MotionEvent.ACTION_UP,
                xDp * d, yDp * d - top, 0));
    }

    /** v3.2: GIF panel takes the whole keyboard area (header +
     *  search + results grid); tapping the search box raises the
     *  English keyboard and routes key presses into the query;
     *  searching drops the keyboard so results get full area. */
    @Test public void gifPanelIsTypeable() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        svc.gifFetchEnabled = false; // build the search URL, no network
        View input = svc.onCreateInputView();
        android.view.ViewGroup container = (android.view.ViewGroup) input;
        View panel = container.getChildAt(0);
        KeyboardView kv = (KeyboardView) container.getChildAt(1);

        svc.onGif();
        ShadowLooper.idleMainLooper();
        assertTrue(svc.gifModeActive());
        assertEquals(View.VISIBLE, panel.getVisibility());
        float d0 = kv.getResources().getDisplayMetrics().density;
        assertEquals("GIF panel takes the whole keyboard area",
                330, Math.round(panel.getLayoutParams().height / d0));
        assertEquals("keyboard hidden until search box tapped",
                View.GONE, kv.getVisibility());
        assertFalse(svc.gifKeyboardUp());
        assertTrue(findText(input, "Search GIFs"));

        // Tap the search box: English keyboard rises for typing.
        assertNotNull(svc.gifQueryView());
        svc.gifQueryView().performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(svc.gifKeyboardUp());
        assertEquals(View.VISIBLE, kv.getVisibility());
        assertEquals(KeyboardView.MODE_EN, kv.getMode());
        assertTrue(kv.isSearchMode());

        // Tap the search box (must not break anything), then type "cat"
        // with real touches on the English keys below the panel.
        renderView(input, 412, "kboard-gif-empty.png");
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        input.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        input.layout(0, 0, w, input.getMeasuredHeight());
        float kbTopDp = kv.getTop() / d;
        long t = 3000;
        tapKey(kv, 164, kbTopDp + 150, t);        // c (row ⇧ z x c)
        tapKey(kv, 44, kbTopDp + 90, t + 200);    // a (row a s d…)
        tapKey(kv, 185, kbTopDp + 30, t + 400);   // t (row q w e r t)
        assertEquals("cat", svc.gifQueryText());
        assertTrue("search box shows typed query", findText(input, "cat▏"));
        renderView(input, 412, "kboard-gif.png");

        // Delete + space route to the query too.
        svc.onDelete();
        assertEquals("ca", svc.gifQueryText());
        svc.onChar("t");
        svc.onSpace();
        svc.onChar("happy");
        assertEquals("cat happy", svc.gifQueryText());
        svc.onDelete(); svc.onDelete(); svc.onDelete();
        svc.onDelete(); svc.onDelete(); svc.onDelete();
        assertEquals("cat", svc.gifQueryText());

        // Search button builds the GifSnap search request.
        android.widget.Button go = findButton(input, "Search");
        assertNotNull(go);
        go.performClick();
        ShadowLooper.idleMainLooper();
        assertNotNull(svc.lastGifSearchUrl);
        assertTrue(svc.lastGifSearchUrl.contains("q=cat"));
        assertTrue(svc.lastGifSearchUrl.contains("gifsnap.com/api/v1/gifs/search"));
        assertTrue(findText(input, "Searching"));
        // Results get the full area: keyboard down, panel full height.
        assertFalse(svc.gifKeyboardUp());
        assertEquals(View.GONE, kv.getVisibility());
        assertEquals(330, Math.round(panel.getLayoutParams().height / d0));
        renderView(input, 412, "kboard-gif-v32.png");
        // Tapping the search box again raises the keyboard to edit.
        svc.gifQueryView().performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, kv.getVisibility());

        // Enter also searches.
        svc.lastGifSearchUrl = null;
        svc.onEnter();
        assertNotNull(svc.lastGifSearchUrl);
        assertTrue(svc.lastGifSearchUrl.contains("q=cat"));

        // Back returns to the Bengali keyboard, panel gone.
        android.widget.Button back = findButton(input, "\u2190");
        assertNotNull(back);
        back.performClick();
        ShadowLooper.idleMainLooper();
        assertFalse(svc.gifModeActive());
        assertEquals(View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());
        assertEquals(KeyboardView.MODE_BN, kv.getMode());
        assertFalse(kv.isSearchMode());

        // Other panels have no text field (tap-to-pick), so no focus issue:
        // emoji/clipboard/menu replace the keyboard and back restores it.
        svc.onGif();
        assertTrue(svc.gifModeActive());
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        assertFalse(svc.gifModeActive());
        assertEquals(View.VISIBLE, panel.getVisibility());
        assertEquals(View.GONE, kv.getVisibility());
        findButton(input, "\u2190").performClick();
        assertEquals(View.VISIBLE, kv.getVisibility());
        svc.onClipboard();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, panel.getVisibility());
        findButton(input, "\u2190").performClick();
        svc.onMenu();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, panel.getVisibility());
        assertTrue(findText(input, "Bengali layout"));
        findButton(input, "\u2190").performClick();
        assertEquals(View.VISIBLE, kv.getVisibility());
        assertEquals(KeyboardView.MODE_BN, kv.getMode());
    }

    /** v1.8: symbols pages match Gboard (Krishna's screenshot):
     *  1-0 / @ # $ _ & - + ( ) / / =\< * " ' : ; ! ? ⌫ /
     *  ABC , 12/34 English . ← — and page 2 via =\< or 12/34. */
    @Test public void symbolsPagesMatchGboard() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_EN);
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) {}
            public void onDelete() {}
            public void onSpace() {}
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) {}
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
        });
        kv.debugShowSymbols(1);
        assertEquals(Arrays.asList(
                "1 2 3 4 5 6 7 8 9 0",
                "@ # $ _ & - + ( ) /",
                "=\\< * \" ' : ; ! ? ⌫",
                "ABC , 12/34 English . ←"), kv.debugRowLabels());
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-symbols.png");

        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        long t = 4000;
        // Tap =\< (row 3 first key, y = 44 + 2*60 + 30) -> number pad.
        tapKey(kv, 30, 194, t);
        assertEquals(2, kv.debugSymPage());
        assertEquals(Arrays.asList(
                "1 2 3 %",
                "4 5 6 ␣",
                "7 8 9 ⌫",
                "ABC , !?# 0 = . ←"), kv.debugRowLabels());
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        // English number pad keeps the 288dp English height.
        assertEquals(288, Math.round(kv.getMeasuredHeight() / d));
        renderView(kv, 412, "kboard-symbols2.png");
        // Tap !?# (bottom row) -> back to symbols page 1.
        tapKey(kv, 148, 254, t + 200);
        assertEquals(1, kv.debugSymPage());
        // Tap 12/34 (bottom) -> number pad again.
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 118, 254, t + 400);
        assertEquals(2, kv.debugSymPage());
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        // Tap ABC (bottom row) -> back to letters.
        tapKey(kv, 44, 254, t + 600);
        assertEquals(0, kv.debugSymPage());

        // Bengali symbols mirror the structure with Bengali digits + ৳.
        kv.setMode(KeyboardView.MODE_BN);
        kv.debugShowSymbols(1);
        assertEquals(Arrays.asList(
                "১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯ ০",
                "@ # ৳ _ & - + ( ) /",
                "=\\< * \" ' : ; ! ? ⌫",
                "কখগ , 12/34 বাংলা . ←"), kv.debugRowLabels());
        kv.debugShowSymbols(2);
        assertEquals(Arrays.asList(
                "১ ২ ৩ %",
                "৪ ৫ ৬ ␣",
                "৭ ৮ ৯ ⌫",
                "কখগ , !?# ০ = । ←"), kv.debugRowLabels());
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-numpad-bn.png");
        kv.setMode(KeyboardView.MODE_EN);
        kv.debugShowSymbols(2);
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-numpad-en.png");
    }

    @Test public void avroThroughServiceBufferLogic() {
        assertEquals("আমি", Core.avro("ami"));
        assertEquals("কেমন", Core.avro("kemon"));
        assertTrue(KBoardService.EMOJIS.length >= 80);
    }

    static Switch findSwitch(View v, String text) {
        if (v instanceof Switch && text.equals(((Switch) v).getText().toString()))
            return (Switch) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                Switch r = findSwitch(g.getChildAt(i), text);
                if (r != null) return r;
            }
        }
        return null;
    }

    static Bitmap drawKv(KeyboardView kv) {
        int w = 412 * 3;
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        Bitmap bmp = Bitmap.createBitmap(w, kv.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        kv.draw(new Canvas(bmp));
        return bmp;
    }

    /** v2.0: Gboard-style Key borders toggle, default ON, persisted. */
    @Test public void keyBordersToggleRendersAndPersists() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        kv.debugShowToolbar();
        assertTrue("default ON", kv.isKeyBorders());
        renderView(kv, 412, "kboard-borders-on.png");
        Bitmap on = drawKv(kv);
        // Inside first key box, away from glyph: strip 44dp + 6dp, x 12dp (inside side padding).
        int onPixel = on.getPixel(12 * 3, 50 * 3);
        assertEquals(0xFF393939, onPixel);

        kv.setKeyBorders(false);
        assertFalse(kv.isKeyBorders());
        renderView(kv, 412, "kboard-borders-off.png");
        Bitmap off = drawKv(kv);
        assertEquals("flat: background shows through", 0xFF1E1E1E,
                off.getPixel(12 * 3, 50 * 3));

        // Settings switch reflects + writes the persisted pref.
        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().remove("key_borders").commit();
        MainActivity a = Robolectric.buildActivity(MainActivity.class).create().get();
        Switch sw = findSwitch(a.getWindow().getDecorView(), "Key borders");
        assertNotNull(sw);
        assertTrue("settings default ON", sw.isChecked());
        sw.setChecked(false);
        assertFalse(prefs.getBoolean("key_borders", true));
        sw.setChecked(true);
        assertTrue(prefs.getBoolean("key_borders", false));

        // Service applies pref to the keyboard it creates.
        prefs.edit().putBoolean("key_borders", false).commit();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        KeyboardView svcKv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        assertFalse(svcKv.isKeyBorders());
        prefs.edit().putBoolean("key_borders", true).commit();
        View input2 = svc.onCreateInputView();
        KeyboardView svcKv2 = (KeyboardView) ((ViewGroup) input2).getChildAt(1);
        assertTrue(svcKv2.isKeyBorders());
    }

    /** v2.1: touch sensitivity slider persists; hit area expands. */
    @Test public void touchSensitivitySliderAndHitArea() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setMode(KeyboardView.MODE_BN);
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        // Point in the left side padding (x=2dp, first row centre):
        // level 1 (no expansion) misses, level 5 hits first key.
        kv.setSensitivity(1);
        assertEquals(null, kv.debugKeyLabelAt(2, 67));
        kv.setSensitivity(5);
        assertEquals("অ", kv.debugKeyLabelAt(2, 67));
        assertEquals(5, kv.getSensitivity());
        kv.setSensitivity(99);
        assertEquals(5, kv.getSensitivity());

        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().remove("touch_sensitivity").commit();
        MainActivity act = Robolectric.buildActivity(MainActivity.class).setup().get();
        SeekBar bar = findSeekBar(act.getWindow().getDecorView());
        assertTrue("slider present", bar != null);
        assertEquals("default middle-high (level 4)", 3, bar.getProgress());
        bar.setProgress(4);
        assertEquals(5, prefs.getInt("touch_sensitivity", 0));
        prefs.edit().remove("touch_sensitivity").commit();
    }

    /** v2.2 approved demo: Medium letters, dim vowel row, row 5
     *  স হ ড় ঢ় য় ৎ ং ক্ষ ্ delete with ং/ক্ষ dim, ঃ on ং long-press,
     *  filled toolbar, pill ?১২৩/enter, 330dp, permission allowlist. */
    @Test public void v22DemoLayoutAndTyping() throws Exception {
        KeyboardView kv = new KeyboardView(RuntimeEnvironment.getApplication());
        kv.setDark(true);
        kv.setMode(KeyboardView.MODE_BN);
        final List<String> typed = new ArrayList<>();
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) { typed.add(t); }
            public void onDelete() {}
            public void onSpace() { typed.add(" "); }
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) { typed.add(n); }
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
        });
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("height 330dp", 330, Math.round(kv.getMeasuredHeight() / d));
        assertEquals(Arrays.asList(
                "অ আ ই ঈ উ ঊ এ ঐ ও ঔ",
                "ক খ গ ঘ ঙ চ ছ জ ঝ ঞ",
                "ট ঠ ড ঢ ণ ত থ দ ধ ন",
                "প ফ ব ভ ম য র ল শ ষ",
                "স হ ড় ঢ় য় ৎ ◌ং ক্ষ ◌্ ⌫",
                "?১২৩ , 🌐বাং বাংলা ◂┆▸ । ←"), kv.debugRowLabels());
        assertEquals("dim vowels + ং + ক্ষ",
                "অ আ ই ঈ উ ঊ এ ঐ ও ঔ ং ক্ষ", kv.debugDimLabels());
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-bengali.png");

        long t = 5000;
        // Tap ক্ষ (row 5 col 7): types ক্ষ, kar row shows its forms,
        // vowel-row dimming lifts (kar forms white). The ক্ষ key itself
        // is now ্য (v3.3, after a consonant), so only ং stays dim.
        tapKey(kv, 306, 255, t);
        assertEquals(Arrays.asList("ক্ষ"), typed);
        assertEquals("ক্ষ", kv.debugKarBase());
        assertEquals("ক্ষ ক্ষা ক্ষি ক্ষী ক্ষু ক্ষূ ক্ষে ক্ষৈ ক্ষো ক্ষৌ",
                kv.debugRowLabels().get(0));
        assertEquals("্য", kv.debugKshaKeyLabel());
        assertEquals("ং", kv.debugDimLabels());
        // Tap ক্ষা (kar row col 1) replaces ক্ষ.
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 66, 67, t + 200);
        assertEquals(Arrays.asList("ক্ষ", "ক্ষা"), typed);
        assertEquals("পরীক্ষা", "পরী" + typed.get(1));

        // Long-press ং (row 5 col 6): default alternate ঃ, release types it.
        typed.clear();
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN,
                266 * d, 255 * d, 0));
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS);
        assertEquals("ঃ", kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 500, MotionEvent.ACTION_UP,
                266 * d, 255 * d, 0));
        assertEquals(Arrays.asList("ঃ"), typed);
        assertEquals("দুঃখ", "দু" + typed.get(0) + "খ");

        // Hasanta key still builds conjuncts: স ্ থ -> স্থ kar base.
        typed.clear();
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 26, 255, t + 700);   // স
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 346, 255, t + 900);  // ্
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 266, 161, t + 1100); // থ (row ট ঠ ড ঢ ণ ত থ, col 6)
        assertEquals(Arrays.asList("স", "্", "থ"), typed);
        assertEquals("স্থ", kv.debugKarBase());

        // Permission allowlist: exactly the four approved permissions.
        String manifest = new String(java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get(
                "/home/hatch/workspace/k-board-app/app/src/main/AndroidManifest.xml")),
                java.nio.charset.StandardCharsets.UTF_8);
        java.util.Set<String> perms = new java.util.TreeSet<>();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("uses-permission[^>]*android:name=\"([^\"]+)\"")
                .matcher(manifest);
        while (m.find()) perms.add(m.group(1));
        assertEquals(new java.util.TreeSet<>(Arrays.asList(
                "android.permission.VIBRATE",
                "android.permission.INTERNET",
                "android.permission.REQUEST_INSTALL_PACKAGES",
                "android.permission.RECORD_AUDIO")), perms);
    }

    static TextView findTextView(View v, String exact) {
        if (v instanceof TextView
                && exact.equals(((TextView) v).getText().toString()))
            return (TextView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                TextView r = findTextView(g.getChildAt(i), exact);
                if (r != null) return r;
            }
        }
        return null;
    }

    /** v2.3 regression: clipboard paste. Krishna: copied text would not
     *  paste from the panel, and long-press paste did nothing either.
     *  Panel item tap must commit, the direct paste button must paste
     *  the latest system copy, and a refused commit must fall back to
     *  the editor's own paste action. */
    @Test public void clipboardPasteWorks() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        ViewGroup container = (ViewGroup) input;
        View panel = container.getChildAt(0);
        KeyboardView kv = (KeyboardView) container.getChildAt(1);

        final List<String> committed = new ArrayList<>();
        final List<Integer> contextActions = new ArrayList<>();
        final boolean[] commitOk = {true};
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commitText":
                            if (commitOk[0]) committed.add(String.valueOf(args[0]));
                            return commitOk[0];
                        case "performContextMenuAction":
                            contextActions.add((Integer) args[0]);
                            return true;
                        case "beginBatchEdit": case "endBatchEdit":
                            return true;
                        case "getTextBeforeCursor": return "";
                        case "getSelectedText": return null;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });

        android.content.ClipboardManager cm = (android.content.ClipboardManager)
            RuntimeEnvironment.getApplication()
                .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(android.content.ClipData.newPlainText(
                "test", "কপি করা লেখা"));
        ShadowLooper.idleMainLooper();

        // Copy is captured and shown; tapping the item pastes it and
        // the keyboard comes back.
        svc.onClipboard();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, panel.getVisibility());
        TextView item = findTextView(input, "কপি করা লেখা");
        assertNotNull("copied text in clipboard panel", item);
        renderView(input, 412, "kboard-clipboard.png");
        ((View) item.getParent()).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("item tap commits text", committed.contains("কপি করা লেখা"));
        assertEquals(View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());

        // Direct paste button pastes the newest system copy.
        cm.setPrimaryClip(android.content.ClipData.newPlainText(
                "test", "সর্বশেষ কপি"));
        ShadowLooper.idleMainLooper();
        committed.clear();
        svc.onClipboard();
        android.widget.Button paste =
            findButton(input, "Paste latest copy");
        assertNotNull("paste button", paste);
        paste.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("paste button commits latest copy",
                committed.contains("সর্বশেষ কপি"));
        assertEquals(View.VISIBLE, kv.getVisibility());

        // Refused direct commit falls back to editor paste action,
        // with the item placed on the system clipboard first.
        commitOk[0] = false;
        committed.clear(); contextActions.clear();
        svc.onClipboard();
        TextView item2 = findTextView(input, "সর্বশেষ কপি");
        assertNotNull(item2);
        ((View) item2.getParent()).performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("fallback uses editor paste",
                contextActions.contains(android.R.id.paste));
        assertEquals("সর্বশেষ কপি",
                cm.getPrimaryClip().getItemAt(0).getText().toString());
        assertEquals(View.VISIBLE, kv.getVisibility());
    }

    static void collectSeekBars(View v, java.util.List<SeekBar> out) {
        if (v instanceof SeekBar) out.add((SeekBar) v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                collectSeekBars(g.getChildAt(i), out);
        }
    }
    static SeekBar findSeekBar(View v) {
        if (v instanceof SeekBar) return (SeekBar) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                SeekBar r = findSeekBar(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    /** v2.5: next-word prediction + learning in the real service.
     *  Typing a word after আমি and pressing space learns the pair;
     *  next time আমি + space predicts the learned word first, and
     *  the learned store persists in SharedPreferences. */
    @Test public void predictionAndLearning() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        KeyboardView kv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        final StringBuilder text = new StringBuilder();
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commitText":
                            text.append(String.valueOf(args[0]));
                            return true;
                        case "getTextBeforeCursor": {
                            int n = (Integer) args[0];
                            int from = Math.max(0, text.length() - n);
                            return text.substring(from);
                        }
                        case "deleteSurroundingText": {
                            int n = (Integer) args[0];
                            text.setLength(Math.max(0, text.length() - n));
                            return true;
                        }
                        case "getSelectedText": return null;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });

        // Learn আমি -> খাগড়াছড়ি by finishing the word with space.
        text.append("আমি খাগড়াছড়ি");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        String stored = RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0)
                .getString("user_dict_bn", "");
        assertTrue("learned word persisted", stored.contains("খাগড়াছড়ি"));

        // আমি + space now predicts the learned word first.
        text.setLength(0);
        text.append("আমি");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertFalse("prediction strip not empty",
                kv.getSuggestions().isEmpty());
        assertEquals("learned next word first", "খাগড়াছড়ি",
                kv.getSuggestions().get(0));
        renderView(input, 412, "kboard-predict.png");

        // Prefix suggestions still work while typing a word.
        text.setLength(0);
        text.append("আম");
        svc.onChar("া");
        ShadowLooper.idleMainLooper();
        assertTrue("prefix suggestions", kv.getSuggestions().size() >= 1);
    }

    /** v2.5: English long-press V = paste latest copy, C/X/A =
     *  copy/cut/select-all editor actions. */
    @Test public void englishLongPressEditActions() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        final List<String> committed = new ArrayList<>();
        final List<Integer> contextActions = new ArrayList<>();
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commitText":
                            committed.add(String.valueOf(args[0]));
                            return true;
                        case "performContextMenuAction":
                            contextActions.add((Integer) args[0]);
                            return true;
                        case "beginBatchEdit": case "endBatchEdit":
                            return true;
                        case "getTextBeforeCursor": return "";
                        case "getSelectedText": return null;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });
        android.content.ClipboardManager cm = (android.content.ClipboardManager)
            RuntimeEnvironment.getApplication()
                .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(android.content.ClipData.newPlainText(
                "test", "V দিয়ে পেস্ট"));
        ShadowLooper.idleMainLooper();

        svc.onEditAction("Paste");
        ShadowLooper.idleMainLooper();
        assertTrue("V long-press pastes latest copy",
                committed.contains("V দিয়ে পেস্ট"));

        svc.onEditAction("Copy");
        svc.onEditAction("Cut");
        svc.onEditAction("Select all");
        ShadowLooper.idleMainLooper();
        assertTrue("copy action", contextActions.contains(android.R.id.copy));
        assertTrue("cut action", contextActions.contains(android.R.id.cut));
        assertTrue("select all action",
                contextActions.contains(android.R.id.selectAll));
    }


    /** v2.6: autocorrect in the real service — space fixes a clear
     *  typo, strip shows fixed + original, immediate backspace
     *  undoes (and the word is learned, so it stays next time),
     *  tapping the original reverts, toggle off disables, and
     *  punctuation finishes a word the same way. */
    @Test public void autocorrectFlow() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        KeyboardView kv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        final StringBuilder text = new StringBuilder();
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commitText":
                            text.append(String.valueOf(args[0]));
                            return true;
                        case "getTextBeforeCursor": {
                            int n = (Integer) args[0];
                            int from = Math.max(0, text.length() - n);
                            return text.substring(from);
                        }
                        case "deleteSurroundingText": {
                            int n = (Integer) args[0];
                            text.setLength(Math.max(0, text.length() - n));
                            return true;
                        }
                        case "getSelectedText": return null;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });

        // Space fixes কেমোন -> কেমন; strip shows fixed + original.
        text.append("কেমোন");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertEquals("space autocorrects", "কেমন ", text.toString());
        assertEquals("strip fixed first", "কেমন",
                kv.getSuggestions().get(0));
        assertEquals("strip original second", "কেমোন",
                kv.getSuggestions().get(1));
        renderView(input, 412, "kboard-autocorrect.png");

        // Immediate backspace undoes the correction.
        svc.onDelete();
        ShadowLooper.idleMainLooper();
        assertEquals("backspace undoes correction", "কেমোন",
                text.toString());

        // The undone word was learned: space no longer changes it.
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertEquals("learned word stays", "কেমোন ", text.toString());

        // Tapping the original in the strip reverts.
        text.setLength(0);
        text.append("বন্দু");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertEquals("বন্ধু fixed", "বন্ধু ", text.toString());
        svc.onSuggestion("বন্দু");
        ShadowLooper.idleMainLooper();
        assertEquals("tap original reverts", "বন্দু ", text.toString());

        // Punctuation finishes and fixes the word too.
        text.setLength(0);
        text.append("সিক্ষা");
        svc.onChar("।");
        ShadowLooper.idleMainLooper();
        assertEquals("punctuation autocorrects", "শিক্ষা।",
                text.toString());

        // Toggle off: nothing is changed.
        RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0)
                .edit().putBoolean("autocorrect", false).apply();
        text.setLength(0);
        text.append("ডাকতার");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertEquals("toggle off keeps word", "ডাকতার ",
                text.toString());
        RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0)
                .edit().putBoolean("autocorrect", true).apply();

        // English layout: teh -> the.
        svc.onGlobe();
        svc.onGlobe();
        text.setLength(0);
        text.append("teh");
        svc.onSpace();
        ShadowLooper.idleMainLooper();
        assertEquals("english autocorrect", "the ", text.toString());
    }

    /** v2.7: theme pack + clipboard cards with pin. Both new
     *  themes recolour keyboard and clipboard panel; the choice
     *  persists in preferences; long-press Pin/Delete works and
     *  pinned clips survive clearing recent. */
    @Test public void themePackAndClipboardPin() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putString("theme", "midnight_gold")
                .putBoolean("dark", true).remove("clips").apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        KeyboardView kv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        assertEquals("gold theme applied", "midnight_gold",
                kv.getTheme().id);
        kv.setSuggestions(new ArrayList<String>());
        renderView(input, 412, "kboard-theme-gold.png");
        Bitmap gold = drawKv(kv);
        assertEquals("gold bg pixel", Core.THEMES[0].bg,
                gold.getPixel(6, 6));

        android.content.ClipboardManager cm = (android.content.ClipboardManager)
            RuntimeEnvironment.getApplication()
                .getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        for (String clip : new String[]{"কি অবস্থা", "Hello, how are you?",
                "ধন্যবাদ বন্ধু"}) {
            cm.setPrimaryClip(android.content.ClipData.newPlainText("t", clip));
            svc.captureCurrentClip();
        }
        ShadowLooper.idleMainLooper();
        svc.onClipboard();
        ShadowLooper.idleMainLooper();
        assertTrue("recent header", findText(input, "RECENT"));
        assertNotNull("paste pill", findButton(input, "Paste latest copy"));
        renderView(input, 412, "kboard-clipboard-gold.png");

        // Long-press a card -> Pin menu -> pinned section appears.
        TextView card = findTextView(input, "কি অবস্থা");
        assertNotNull(card);
        ((View) card.getParent()).performLongClick();
        ShadowLooper.idleMainLooper();
        android.widget.Button pinBtn = findButton(input, "Pin");
        assertNotNull("pin menu", pinBtn);
        pinBtn.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("pinned header", findText(input, "PINNED"));
        assertNotNull("pinned card shown",
                findTextView(input, "কি অবস্থা"));
        String stored = prefs.getString("clips", "");
        assertTrue("pin persisted",
                new Core.ClipboardStore(stored).isPinned("কি অবস্থা"));

        // Clear recent keeps the pinned clip. Empty the system
        // clipboard first so its change listener cannot re-add the
        // latest copy after the clear.
        cm.setPrimaryClip(android.content.ClipData.newPlainText("t", ""));
        ShadowLooper.idleMainLooper();
        android.widget.Button clear = findButton(input, "Clear recent");
        assertNotNull(clear);
        clear.performClick();
        ShadowLooper.idleMainLooper();
        assertNotNull("pinned survives clear",
                findTextView(input, "কি অবস্থা"));
        assertNull("recent cleared",
                findTextView(input, "ধন্যবাদ বন্ধু"));

        // Long-press pinned card -> Delete removes it.
        TextView pinnedCard = findTextView(input, "কি অবস্থা");
        ((View) pinnedCard.getParent()).performLongClick();
        ShadowLooper.idleMainLooper();
        android.widget.Button delBtn = findButton(input, "Delete");
        assertNotNull(delBtn);
        delBtn.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("empty state", findText(input,
                "No clips yet \u2014 copied text will appear here."));

        // Switch theme in preferences: new service picks it up.
        prefs.edit().putString("theme", "dark_glass_teal").apply();
        KBoardService svc2 = Robolectric.buildService(KBoardService.class).create().get();
        View input2 = svc2.onCreateInputView();
        KeyboardView kv2 = (KeyboardView) ((ViewGroup) input2).getChildAt(1);
        assertEquals("teal theme persisted", "dark_glass_teal",
                kv2.getTheme().id);
        kv2.setSuggestions(new ArrayList<String>());
        renderView(input2, 412, "kboard-theme-teal.png");
        Bitmap teal = drawKv(kv2);
        assertEquals("teal bg pixel", Core.THEMES[1].bg,
                teal.getPixel(6, 6));
        cm.setPrimaryClip(android.content.ClipData.newPlainText(
                "t", "কি অবস্থা"));
        svc2.captureCurrentClip();
        svc2.onClipboard();
        ShadowLooper.idleMainLooper();
        renderView(input2, 412, "kboard-clipboard-teal.png");
        // Borders off still renders in theme colours.
        kv2.setKeyBorders(false);
        renderView(kv2, 412, "kboard-theme-teal-noborders.png");
        kv2.setKeyBorders(true);
        prefs.edit().remove("theme").apply();
    }

    /** v2.7 Privacy: Learn-from-typing off stops new learning;
     *  Delete learned words and data wipes learned words/pairs and
     *  clipboard history but keeps pinned clips. */
    @Test public void privacySettings() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        // Seed learned data + clips (one pinned, one recent).
        Core.ClipboardStore seed = new Core.ClipboardStore();
        seed.add("recent clip");
        seed.add("pinned clip");
        seed.pin("pinned clip");
        prefs.edit()
                .putString("user_dict_bn", "শেখাশব্দ")
                .putString("user_dict_en", "learnedword")
                .putString("clips", seed.serialize())
                .putBoolean("learn_from_typing", false)
                .apply();

        // Learning off: service learns nothing new.
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        svc.onCreateInputView();
        svc.learnWord("আমি", "নতুনশব্দ");
        ShadowLooper.idleMainLooper();
        assertFalse("no learning while off",
                prefs.getString("user_dict_bn", "").contains("নতুনশব্দ"));

        // Delete button wipes learned data + recent, keeps pinned.
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        View decor = a.getWindow().getDecorView();
        assertTrue(findText(decor, "Privacy"));
        assertTrue(findText(decor,
                "Deletes learned words, learned word pairs "
                + "and clipboard history. Pinned clips are kept."));
        android.widget.Button del =
                findButton(decor, "Delete learned words and data");
        assertNotNull(del);
        del.performClick();
        ShadowLooper.idleMainLooper();
        assertNull("bn learned deleted",
                prefs.getString("user_dict_bn", null));
        assertNull("en learned deleted",
                prefs.getString("user_dict_en", null));
        Core.ClipboardStore after =
                new Core.ClipboardStore(prefs.getString("clips", ""));
        assertTrue("recent history deleted", after.items().isEmpty());
        assertTrue("pinned clip kept", after.isPinned("pinned clip"));
        prefs.edit().putBoolean("learn_from_typing", true).apply();
    }

    /** v2.4: onboarding design B (white minimal, English UI) with
     *  Enable / Select / Try steps, tick state, English settings. */
    @Test public void onboardingDesignBAndEnglishSettings() throws Exception {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        View decor = a.getWindow().getDecorView();
        for (String label : new String[]{
                "K • BOARD", "Bengali • Avro • English keyboard",
                "1  Enable", "2  Select", "3  Try it out",
                "Your typing never leaves your phone.",
                "Settings", "Typing", "Layout, autocorrect, sensitivity",
                "Default layout", "Bengali", "Avro phonetic", "English",
                "Autocorrect", "Touch sensitivity: Low — High",
                "Look", "Theme, borders, sound", "Theme",
                "Midnight Gold", "Dark Glass Teal",
                "Classic Dark", "Light", "Key borders",
                "Vibration on key press", "Key press sound",
                "Size", "Keyboard height, letters", "Keyboard size",
                "Keyboard height", "Key spacing", "Letter size",
                "Spacebar width", "Key corner roundness", "Reset size",
                "Clipboard", "Keep copied items for:",
                "Privacy", "Learning, delete data", "Learn from typing",
                "Delete learned words and data",
                "K Board never sends your typing anywhere.",
                "Update", "Check for updates",
                "Tap a section to open it."}) {
            assertTrue("missing label: " + label, findText(decor, label));
        }
        // Test box present with English hint.
        android.widget.EditText testBox = findEditText(decor);
        assertNotNull(testBox);
        assertEquals("Type here to test...", testBox.getHint().toString());

        // Step 1 button opens system input-method settings.
        android.widget.Button enable = findButton(decor, "1  Enable");
        assertNotNull(enable);
        enable.performClick();
        android.content.Intent started =
                org.robolectric.Shadows.shadowOf(a).getNextStartedActivity();
        assertNotNull("enable opens settings", started);
        assertEquals(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS,
                started.getAction());

        // Step 2 button reaches the input-method picker call.
        android.widget.Button select = findButton(decor, "2  Select");
        assertNotNull(select);
        int before = a.pickerRequests;
        select.performClick();
        assertEquals(before + 1, a.pickerRequests);

        // Tick logic: ids in system format, other keyboards don't count.
        String pkg = "com.krishna.kboard";
        assertTrue(MainActivity.isEnabledIn(
                Arrays.asList("com.other/.Ime", pkg + "/.KBoardService"), pkg));
        assertFalse(MainActivity.isEnabledIn(
                Arrays.asList("com.other/.Ime"), pkg));
        assertFalse(MainActivity.isEnabledIn(null, pkg));
        assertTrue(MainActivity.isSelectedId(pkg + "/.KBoardService", pkg));
        assertFalse(MainActivity.isSelectedId("com.google/.LatinIME", pkg));
        assertFalse(MainActivity.isSelectedId(null, pkg));

        // Ticks show only for finished steps.
        a.refreshStepState(true, false);
        assertNotNull(findButton(decor, "1  Enable ✓"));
        assertNotNull(findButton(decor, "2  Select"));
        a.refreshStepState(true, true);
        assertNotNull(findButton(decor, "1  Enable ✓"));
        assertNotNull(findButton(decor, "2  Select ✓"));
        a.refreshStepState(false, false);
        assertNotNull(findButton(decor, "1  Enable"));
        assertNotNull(findButton(decor, "2  Select"));

        // Render first screen for visual check against design B.
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        Bitmap bmp = Bitmap.createBitmap(412 * 3, 915 * 3, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(bmp));
        try (FileOutputStream fos = new FileOutputStream(
                new File(OUT + "kboard-onboarding.png"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        System.out.println("RENDER kboard-onboarding.png");
    }

    static android.widget.EditText findEditText(View v) {
        if (v instanceof android.widget.EditText)
            return (android.widget.EditText) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.EditText r = findEditText(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }
    static int countText(View v, String exact) {
        int n = 0;
        if (v instanceof TextView
                && exact.equals(((TextView) v).getText().toString())) n++;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++)
                n += countText(g.getChildAt(i), exact);
        }
        return n;
    }

    /** v2.8: Emoji Kitchen panel + mic at the right end of the
     *  suggestion strip (Gboard layout Krishna asked for). */
    @Test public void emojiKitchenAndStripMic() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putString("theme", "dark_glass_teal")
                .putBoolean("dark", true).apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        svc.kitchenFetchEnabled = false;

        // Emoji panel -> Emoji Kitchen entry button.
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        android.widget.Button entry = findButton(input, "Emoji Kitchen");
        assertNotNull("kitchen entry in emoji panel", entry);
        entry.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue(findText(input, "Pick two emojis"));
        assertTrue(findText(input,
                "Not every pair mixes. Mixed stickers load "
                + "from the internet."));
        assertEquals(0, svc.kitchenFirstIndex());
        assertEquals(1, svc.kitchenSecondIndex());
        assertEquals(Core.kitchenUrl(0, 1), svc.lastKitchenUrl);
        assertEquals("Loading\u2026", svc.kitchenStatus());
        android.widget.Button send = findButton(input, "Send");
        assertNotNull(send);
        assertFalse("send disabled while loading", send.isEnabled());

        // A real downloaded mix, when present, for the render;
        // otherwise a generated placeholder PNG.
        byte[] png = null;
        java.io.File real = new java.io.File("/tmp/ek-0-1.png");
        if (real.exists()) {
            png = new byte[(int) real.length()];
            java.io.FileInputStream fis = new java.io.FileInputStream(real);
            int off = 0, n;
            while ((n = fis.read(png, off, png.length - off)) > 0) off += n;
            fis.close();
        } else {
            Bitmap b = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.drawColor(0xFFFFC93C);
            java.io.ByteArrayOutputStream bos =
                    new java.io.ByteArrayOutputStream();
            b.compress(Bitmap.CompressFormat.PNG, 100, bos);
            png = bos.toByteArray();
        }
        svc.kitchenPreviewLoaded(png);
        ShadowLooper.idleMainLooper();
        assertTrue("send ready after load", svc.kitchenSendReady());
        send = findButton(input, "Send");
        assertTrue(send.isEnabled());
        renderView(input, 412, "kboard-kitchen-teal.png");

        // Heart + cake never mixes: clear message, send off.
        svc.selectKitchen(17);
        ShadowLooper.idleMainLooper();
        assertEquals(1, svc.kitchenFirstIndex());
        assertEquals(17, svc.kitchenSecondIndex());
        assertNull(svc.lastKitchenUrl);
        assertTrue(svc.kitchenStatus().contains("does not mix"));
        assertFalse(findButton(input, "Send").isEnabled());
        renderView(input, 412, "kboard-kitchen-nomix.png");

        // Cake + grin mixes again; inject and send via share sheet
        // (no editor in the test, so commitContent cannot apply).
        svc.selectKitchen(0);
        ShadowLooper.idleMainLooper();
        assertNotNull(svc.lastKitchenUrl);
        svc.kitchenPreviewLoaded(png);
        ShadowLooper.idleMainLooper();
        findButton(input, "Send").performClick();
        ShadowLooper.idleMainLooper();
        java.io.File sent = ApkProvider.kitchenFile(svc);
        assertTrue("sticker file written", sent.exists()
                && sent.length() == png.length);
        android.content.Intent started =
                org.robolectric.Shadows.shadowOf(svc)
                        .getNextStartedActivity();
        assertNotNull("share sheet started", started);
        prefs.edit().remove("theme").apply();

        // Suggestion strip: grid left, words middle, mic right.
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setTheme(Core.THEMES[1]);
        kv.setMode(KeyboardView.MODE_BN);
        final List<String> events = new ArrayList<>();
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) {}
            public void onDelete() {}
            public void onSpace() {}
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() { events.add("voice"); }
            public void onSuggestion(String w) { events.add("sug:" + w); }
            public void onReplace(String o, String n) {}
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
            public void onEditAction(String a) {}
        });
        kv.setSuggestions(Arrays.asList("কেমন", "আছেন", "ভালো"));
        renderView(kv, 412, "kboard-strip-mic.png");
        int w = kv.getWidth();
        // Mic tap at the right end of the strip.
        kv.onTouchEvent(MotionEvent.obtain(0, 0,
                MotionEvent.ACTION_DOWN, w - 78, 66, 0));
        assertEquals(Arrays.asList("voice"), events);
        // Middle suggestion still tappable.
        kv.onTouchEvent(MotionEvent.obtain(0, 0,
                MotionEvent.ACTION_DOWN, w / 2, 66, 0));
        assertEquals("sug:আছেন", events.get(1));
        // Grid icon at the left still opens the toolbar.
        kv.onTouchEvent(MotionEvent.obtain(0, 0,
                MotionEvent.ACTION_DOWN, 78, 66, 0));
        assertTrue("toolbar forced by grid tap", kv.toolbarVisible());
    }

    /** v2.8: English/Avro layout tidied like Gboard — number hints
     *  on the top row (long-press gives the digit), inset second
     *  row, wide shift/backspace, lowercase by default, no extra
     *  globe key, accent enter, square-key 288dp board (Bengali stays
     *  330dp) and panels matching the layout height. */
    @Test public void englishLayoutGboardStyle() throws Exception {
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setTheme(Core.THEMES[1]); // Dark Glass Teal, like the shot
        kv.setMode(KeyboardView.MODE_EN);
        final List<String> typed = new ArrayList<>();
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) { typed.add(t); }
            public void onDelete() {}
            public void onSpace() { typed.add(" "); }
            public void onEnter() { typed.add("ENTER"); }
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) {}
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
            public void onEditAction(String a) { typed.add(a); }
        });
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("English height 288dp", 288,
                Math.round(kv.getMeasuredHeight() / d));
        assertEquals(Arrays.asList(
                "q w e r t y u i o p",
                "a s d f g h j k l ",
                "⇧ z x c v b n m ⌫",
                "?123 , 🌐EN English . ←"), kv.debugRowLabels());
        assertEquals("number hints", "1 2 3 4 5 6 7 8 9 0",
                kv.debugRowSubs(0));
        kv.setSuggestions(new ArrayList<String>()); // toolbar, like Gboard shot
        renderView(kv, 412, "kboard-english-teal.png");

        // Long-press q gives 1.
        long t = 9000;
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t,
                MotionEvent.ACTION_DOWN, 26 * d, 82 * d, 0));
        ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS);
        assertEquals("1", kv.debugPopupSelected());
        kv.dispatchTouchEvent(MotionEvent.obtain(t, t + 500,
                MotionEvent.ACTION_UP, 26 * d, 82 * d, 0));
        assertEquals(Arrays.asList("1"), typed);

        // Shift tap: uppercase labels, typing gives capital.
        tapKey(kv, 36, 194, t + 1000);
        assertEquals("Q W E R T Y U I O P",
                kv.debugRowLabels().get(0));
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        kv.setSuggestions(Arrays.asList("Hello", "Hi", "Hey"));
        renderView(kv, 412, "kboard-english-shift.png");

        // Avro: same tidy board and height, অভ্র space label.
        kv.setMode(KeyboardView.MODE_AVRO);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("Avro height 288dp", 288,
                Math.round(kv.getMeasuredHeight() / d));
        assertEquals("?123 , 🌐অভ্র অভ্র । ←",
                kv.debugRowLabels().get(3));
        assertEquals("1 2 3 4 5 6 7 8 9 0", kv.debugRowSubs(0));
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-avro-teal.png");

        // Bengali height unchanged, and panels match layout height.
        kv.setMode(KeyboardView.MODE_BN);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        assertEquals("Bengali height 330dp", 330,
                Math.round(kv.getMeasuredHeight() / d));

        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putInt("layout", KeyboardView.MODE_EN).apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        View panel = ((ViewGroup) input).getChildAt(0);
        assertEquals("panel height matches English board", 288,
                Math.round(panel.getLayoutParams().height / d));
        prefs.edit().putInt("layout", KeyboardView.MODE_BN).apply();
        KBoardService svc2 = Robolectric.buildService(KBoardService.class).create().get();
        View input2 = svc2.onCreateInputView();
        svc2.onEmoji();
        ShadowLooper.idleMainLooper();
        View panel2 = ((ViewGroup) input2).getChildAt(0);
        assertEquals("panel height matches Bengali board", 330,
                Math.round(panel2.getLayoutParams().height / d));
    }

    /** v3.0: square English keys (measured Gboard 93x124px =
     *  0.75 width:height; ours was 89x167 = 0.53) and the
     *  Keyboard size sliders (height/spacing/letter/space/corner
     *  percents, saved in prefs, applied live). */
    @Test public void squareKeysAndSizeSliders() throws Exception {
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setTheme(Core.THEMES[1]);
        kv.setMode(KeyboardView.MODE_EN);
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        float[] ks = kv.debugKeySizeDp(0);
        float ratio = ks[0] / ks[1];
        assertTrue("English key near-square ratio " + ratio
                + " (" + ks[0] + "x" + ks[1] + "dp)",
                ratio > 0.70f && ratio < 0.80f);
        assertEquals("default size prefs", "100,100,100,100,100",
                kv.debugSizePrefs());
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-english-square.png");

        // Height slider: 120% makes the board taller.
        kv.setSizePrefs(120, 100, 100, 100, 100);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("height 120% total dp", 336,
                Math.round(kv.getMeasuredHeight() / d));
        assertEquals("totalHeightDp 120%", 336, kv.totalHeightDp());

        // Spacing slider: 200% shrinks the drawn key inside its cell.
        kv.setSizePrefs(100, 200, 100, 100, 100);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        float[] wide = kv.debugKeySizeDp(0);
        assertTrue("spacing 200% narrower key", wide[0] < ks[0] - 2);

        // Spacebar slider: 160% widens only the space key.
        kv.setSizePrefs(100, 100, 100, 160, 100);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        float[] spaceWide = kv.debugKeySizeDp(3);
        kv.setSizePrefs(100, 100, 100, 100, 100);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        assertEquals("reset size prefs", "100,100,100,100,100",
                kv.debugSizePrefs());
        assertEquals("back to 288dp", 288,
                Math.round(kv.getMeasuredHeight() / d));

        // Prefs reach the keyboard through the service.
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putInt("layout", KeyboardView.MODE_EN)
                .putInt("kb_height", 110).putInt("kb_letter", 120)
                .apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        KeyboardView skv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        assertEquals("110,100,120,100,100", skv.debugSizePrefs());
        prefs.edit().remove("kb_height").remove("kb_letter").apply();
    }

    /** v3.4: symbols/number-pad keys keep their approved
     *  proportions at extreme size-slider settings. Krishna's
     *  maxed spacing slider used to double the deep vertical
     *  inset on the fewer-row symbols page and squash its keys
     *  into flat ovals, while the letter rows looked right. */
    @Test public void symbolsKeysKeepShapeAtExtremeSliders()
            throws Exception {
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setTheme(Core.THEMES[1]);
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        int[] modes = {KeyboardView.MODE_BN, KeyboardView.MODE_EN,
                KeyboardView.MODE_AVRO};
        String[] names = {"Bengali", "English", "Avro"};
        for (int i = 0; i < modes.length; i++) {
            kv.setMode(modes[i]);
            // Krishna's near-maxed sliders, then the opposite end.
            int[][] extremes = {{130, 200, 140, 160, 200},
                    {100, 200, 100, 100, 200},
                    {70, 0, 70, 60, 0}};
            for (int[] p : extremes) {
                kv.setSizePrefs(p[0], p[1], p[2], p[3], p[4]);
                kv.debugShowSymbols(1);
                kv.measure(View.MeasureSpec.makeMeasureSpec(
                                w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(
                                0, View.MeasureSpec.UNSPECIFIED));
                kv.layout(0, 0, w, kv.getMeasuredHeight());
                float[] ks = kv.debugKeySizeDp(0);
                float ratio = ks[0] / ks[1];
                assertTrue(names[i] + " symbols key not flat at "
                        + java.util.Arrays.toString(p) + ": "
                        + ks[0] + "x" + ks[1] + "dp ratio " + ratio,
                        ratio > 0.55f && ratio < 1.15f && ks[1] > 30f);
                // Number pad digit keys stay tall enough too.
                kv.debugShowSymbols(2);
                kv.measure(View.MeasureSpec.makeMeasureSpec(
                                w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(
                                0, View.MeasureSpec.UNSPECIFIED));
                kv.layout(0, 0, w, kv.getMeasuredHeight());
                float[] np = kv.debugKeySizeDp(0);
                assertTrue(names[i] + " numpad key height at "
                        + java.util.Arrays.toString(p) + ": "
                        + np[0] + "x" + np[1] + "dp", np[1] > 35f);
            }
        }
        // Renders at Krishna's slider settings for eyeball check:
        // Bengali letters beside Bengali symbols.
        kv.setMode(KeyboardView.MODE_BN);
        kv.setSizePrefs(130, 200, 140, 160, 200);
        kv.setSuggestions(new ArrayList<String>());
        renderView(kv, 412, "kboard-letters-maxsliders.png");
        kv.debugShowSymbols(1);
        renderView(kv, 412, "kboard-symbols-maxsliders.png");
        kv.debugShowSymbols(2);
        renderView(kv, 412, "kboard-numpad-maxsliders.png");
        kv.setSizePrefs(100, 100, 100, 100, 100);
    }

    /** v3.0 Writing Tools: English only (sparkle hidden in
     *  Bengali/Avro), empty state, preview + Apply replaces text. */
    @Test public void writingToolsPanel() throws Exception {
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setMode(KeyboardView.MODE_BN);
        assertEquals("Bengali toolbar no sparkle", 6,
                kv.debugToolbarIconCount());
        kv.setMode(KeyboardView.MODE_AVRO);
        assertEquals("Avro toolbar no sparkle", 6,
                kv.debugToolbarIconCount());
        kv.setMode(KeyboardView.MODE_EN);
        assertEquals("English toolbar with sparkle", 7,
                kv.debugToolbarIconCount());

        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putInt("layout", KeyboardView.MODE_EN).apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        final StringBuilder field = new StringBuilder("helllo   freind .");
        final int[] cursor = {field.length()};
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getTextBeforeCursor":
                            return field.substring(0, cursor[0]);
                        case "getTextAfterCursor":
                            return field.substring(cursor[0]);
                        case "getSelectedText": return null;
                        case "deleteSurroundingText": {
                            int b = (Integer) args[0], a = (Integer) args[1];
                            field.delete(cursor[0] - b, cursor[0] + a);
                            cursor[0] -= b;
                            return true;
                        }
                        case "commitText":
                            field.insert(cursor[0], String.valueOf(args[0]));
                            cursor[0] += String.valueOf(args[0]).length();
                            return true;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });
        svc.onWritingTools();
        ShadowLooper.idleMainLooper();
        assertTrue(findText(input, "Writing Tools"));
        android.widget.Button fix = findButton(input, "Fix mistakes");
        assertNotNull(fix);
        fix.performClick();
        ShadowLooper.idleMainLooper();
        assertTrue("preview shows fixed",
                findText(input, "Hello friend."));
        renderView(input, 412, "kboard-writing-tools.png");
        android.widget.Button apply = findButton(input, "Apply");
        assertNotNull(apply);
        apply.performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("Hello friend.", field.toString());

        // Empty field: friendly empty state, no tools.
        field.setLength(0); cursor[0] = 0;
        svc.onWritingTools();
        ShadowLooper.idleMainLooper();
        assertTrue(findText(input, "Type something to get started"));
        assertNull(findButton(input, "Fix mistakes"));
    }

    /** v2.9 regression: Krishna's screenshot showed the emoji panel
     *  with no visible back/cross button — the header lived inside
     *  the ScrollView and scrolled away — and no way to delete a
     *  wrong emoji. The header (back arrow + title) is now fixed
     *  above the scrolling content on every panel, and the emoji
     *  panel has a backspace button that deletes a whole emoji. */
    @Test public void panelBackAndEmojiDeleteAlwaysVisible() throws Exception {
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        svc.gifFetchEnabled = false;
        View input = svc.onCreateInputView();
        ViewGroup container = (ViewGroup) input;
        View panel = container.getChildAt(0);
        KeyboardView kv = (KeyboardView) container.getChildAt(1);

        final StringBuilder text = new StringBuilder();
        svc.testConnection = (android.view.inputmethod.InputConnection)
            java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{android.view.inputmethod.InputConnection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "commitText":
                            text.append(String.valueOf(args[0]));
                            return true;
                        case "deleteSurroundingText": {
                            int n = Math.min((Integer) args[0], text.length());
                            text.delete(text.length() - n, text.length());
                            return true;
                        }
                        case "getTextBeforeCursor": {
                            int n = Math.min((Integer) args[0], text.length());
                            return text.substring(text.length() - n);
                        }
                        case "getSelectedText": return null;
                        case "beginBatchEdit": case "endBatchEdit":
                            return true;
                        default:
                            Class<?> r = method.getReturnType();
                            if (r == boolean.class) return false;
                            if (r == int.class) return 0;
                            return null;
                    }
                });

        // Emoji panel: back arrow, title and backspace all present,
        // and the header is NOT inside the scrolling area.
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, panel.getVisibility());
        assertEquals(View.GONE, kv.getVisibility());
        android.widget.Button back = findButton(input, "\u2190");
        assertNotNull("back arrow on emoji panel", back);
        assertTrue("Emoji title", findText(input, "Emoji"));
        android.widget.Button del = findButton(input, "\u232B");
        assertNotNull("backspace on emoji panel", del);
        for (View v = back; v != null; v = (View) v.getParent())
            assertFalse("header must not scroll away",
                    v instanceof android.widget.ScrollView);
        renderView(input, 412, "kboard-emoji-v29.png");

        // Tap an emoji, delete it in place: the whole emoji goes,
        // not half of a surrogate pair.
        TextView laugh = findTextView(input, "\uD83D\uDE02");
        assertNotNull(laugh);
        laugh.performClick();
        assertEquals("\uD83D\uDE02", text.toString());
        del.performClick();
        assertEquals("whole emoji deleted", "", text.toString());
        // Heart + variation selector is one grapheme too.
        TextView heart = findTextView(input, "\u2764\uFE0F");
        assertNotNull(heart);
        heart.performClick();
        assertEquals(2, text.length());
        del.performClick();
        assertEquals("", text.toString());

        // Scroll the grid down: back arrow is still there and works.
        android.widget.ScrollView scroll = null;
        java.util.ArrayDeque<View> stack = new java.util.ArrayDeque<>();
        stack.push(input);
        while (!stack.isEmpty()) {
            View v = stack.pop();
            if (v instanceof android.widget.ScrollView)
                scroll = (android.widget.ScrollView) v;
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++)
                    stack.push(g.getChildAt(i));
            }
        }
        assertNotNull(scroll);
        scroll.scrollTo(0, 600);
        assertEquals(View.VISIBLE, back.getVisibility());
        back.performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());

        // Every other panel has the same fixed back arrow.
        svc.onEmojiKitchen();
        ShadowLooper.idleMainLooper();
        assertNotNull("kitchen back", findButton(input, "\u2190"));
        findButton(input, "\u2190").performClick();
        assertEquals(View.VISIBLE, kv.getVisibility());

        svc.onClipboard();
        ShadowLooper.idleMainLooper();
        assertNotNull("clipboard back", findButton(input, "\u2190"));
        findButton(input, "\u2190").performClick();
        assertEquals(View.VISIBLE, kv.getVisibility());

        svc.onMenu();
        ShadowLooper.idleMainLooper();
        assertNotNull("menu back", findButton(input, "\u2190"));
        findButton(input, "\u2190").performClick();
        assertEquals(View.VISIBLE, kv.getVisibility());

        svc.onGif();
        ShadowLooper.idleMainLooper();
        assertNotNull("gif back", findButton(input, "\u2190"));
        renderView(input, 412, "kboard-gif-v29.png");
        findButton(input, "\u2190").performClick();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());
    }

    /** v3.1: sending a GIF (share-sheet path, no editor) closes
     *  the panel and returns to the previous layout; the results
     *  panel is tall enough that a full row shows. Emoji Kitchen
     *  Send via the share sheet closes its panel the same way. */
    @Test public void gifSendClosesPanel() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putInt("layout", KeyboardView.MODE_BN).apply();
        KBoardService svc = Robolectric.buildService(KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        View panel = ((ViewGroup) input).getChildAt(0);
        KeyboardView kv = (KeyboardView) ((ViewGroup) input).getChildAt(1);
        float d = kv.getResources().getDisplayMetrics().density;

        svc.onGif();
        ShadowLooper.idleMainLooper();
        assertTrue(svc.gifModeActive());
        assertEquals(View.VISIBLE, panel.getVisibility());
        assertEquals("GIF panel takes the whole keyboard area",
                330, Math.round(panel.getLayoutParams().height / d));
        assertEquals(View.GONE, kv.getVisibility());
        renderView(input, 412, "kboard-gif-v32.png");

        byte[] gif = new byte[]{'G','I','F','8','9','a',1,0,1,0,0,0,0,';'};
        assertTrue(svc.deliverGifBytes(gif, null));
        ShadowLooper.idleMainLooper();
        assertNotNull("share sheet started",
                org.robolectric.Shadows.shadowOf(svc)
                        .getNextStartedActivity());
        assertFalse("gif mode off after send", svc.gifModeActive());
        assertEquals(View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());
        assertEquals("back on the previous layout",
                KeyboardView.MODE_BN, kv.getMode());

        // Emoji Kitchen Send (share sheet) also closes the panel.
        svc.kitchenFetchEnabled = false;
        svc.onEmojiKitchen();
        ShadowLooper.idleMainLooper();
        assertEquals(View.VISIBLE, panel.getVisibility());
        Bitmap b = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        new Canvas(b).drawColor(0xFFFFC93C);
        java.io.ByteArrayOutputStream bos =
                new java.io.ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.PNG, 100, bos);
        svc.kitchenPreviewLoaded(bos.toByteArray());
        ShadowLooper.idleMainLooper();
        assertTrue(svc.sendKitchen());
        ShadowLooper.idleMainLooper();
        assertEquals("kitchen panel closed after send",
                View.GONE, panel.getVisibility());
        assertEquals(View.VISIBLE, kv.getVisibility());
    }


    /** v3.9: Settings is six accordion cards, one open at a
     *  time, every earlier option still present. */
    @Test public void settingsAccordionCards() throws Exception {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        assertEquals(6, a.settingsCardCount());
        assertEquals("Typing open first", 0, a.openCardIndex());
        assertEquals(View.VISIBLE, a.settingsCardBody(0).getVisibility());
        for (int i = 1; i < 6; i++)
            assertEquals("card " + i + " closed", View.GONE,
                    a.settingsCardBody(i).getVisibility());
        a.openSettingsCard(3); // Clipboard
        assertEquals(3, a.openCardIndex());
        assertEquals(View.GONE, a.settingsCardBody(0).getVisibility());
        assertEquals(View.VISIBLE, a.settingsCardBody(3).getVisibility());
        a.openSettingsCard(3); // tap again closes
        assertEquals(-1, a.openCardIndex());
        assertEquals(View.GONE, a.settingsCardBody(3).getVisibility());
        // Render the folded page for visual check against demo A.
        a.openSettingsCard(0);
        View decor = a.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        Bitmap bmp = Bitmap.createBitmap(412 * 3, 915 * 3, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(bmp));
        try (FileOutputStream fos = new FileOutputStream(
                new File(OUT + "kboard-settings-cards.png"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        System.out.println("RENDER kboard-settings-cards.png");
    }

    /** v3.1: Settings live preview pinned below the scroll;
     *  dragging a Keyboard size slider and changing the theme
     *  update the preview immediately. */
    @Test public void settingsLivePreview() throws Exception {
        android.content.SharedPreferences prefs =
                RuntimeEnvironment.getApplication()
                        .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().putInt("layout", KeyboardView.MODE_EN)
                .putString("theme", "dark_glass_teal")
                .putBoolean("dark", true)
                .putBoolean("key_borders", true)
                .putInt("kb_height", 100).putInt("kb_spacing", 100)
                .putInt("kb_letter", 100).putInt("kb_space", 100)
                .putInt("kb_corner", 100).apply();
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        View decor = a.getWindow().getDecorView();
        assertTrue(findText(decor, "Live preview"));
        KeyboardView preview = a.previewKeyboard();
        assertNotNull("preview keyboard", preview);
        assertNotNull("preview holder", a.previewHolder());
        a.openSettingsCard(2); // Size card open for the section
        // v3.5: scrolling never raises the preview — not at the
        // top, not at the Keyboard size section, not past it.
        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        ShadowLooper.idleMainLooper();
        assertEquals("preview hidden at top", View.GONE,
                a.previewHolder().getVisibility());
        int sizeTop = a.sizeSectionTitle().getTop();
        assertTrue("size section laid out", sizeTop > 0);
        a.settingsScroll().scrollTo(0, sizeTop);
        ShadowLooper.idleMainLooper();
        assertEquals("scroll to size section does not raise preview",
                View.GONE, a.previewHolder().getVisibility());
        a.settingsScroll().scrollTo(0,
                a.sizeSectionEnd().getTop()
                        + a.sizeSectionEnd().getHeight() + 30);
        ShadowLooper.idleMainLooper();
        assertEquals("preview hidden past size section", View.GONE,
                a.previewHolder().getVisibility());
        a.settingsScroll().scrollTo(0, sizeTop);
        ShadowLooper.idleMainLooper();
        assertEquals("scroll back does not raise preview", View.GONE,
                a.previewHolder().getVisibility());
        // Dragging a size slider raises it; a few seconds after
        // the drag it drops away by itself.
        java.util.List<SeekBar> bars0 = new ArrayList<>();
        collectSeekBars(decor, bars0);
        SeekBar heightBar0 = bars0.get(1);
        // Simulate the drag callbacks a real finger produces
        // (Robolectric touch dispatch does not reach SeekBar's
        // tracking listener reliably).
        java.lang.reflect.Field lf = SeekBar.class
                .getDeclaredField("mOnSeekBarChangeListener");
        lf.setAccessible(true);
        SeekBar.OnSeekBarChangeListener listener =
                (SeekBar.OnSeekBarChangeListener) lf.get(heightBar0);
        assertNotNull(listener);
        listener.onStartTrackingTouch(heightBar0);
        listener.onProgressChanged(heightBar0,
                heightBar0.getProgress(), true);
        ShadowLooper.idleMainLooper();
        assertEquals("slider drag raises preview", View.VISIBLE,
                a.previewHolder().getVisibility());
        listener.onStopTrackingTouch(heightBar0);
        ShadowLooper.idleMainLooper();
        ShadowLooper.idleMainLooper(
                MainActivity.PREVIEW_HIDE_DELAY_MS + 100,
                java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("preview drops away after the drag", View.GONE,
                a.previewHolder().getVisibility());
        // Reset the height the touch may have changed, then raise
        // the preview for the render below.
        prefs.edit().putInt("kb_height", 100).apply();
        a.showPreviewBriefly();
        assertEquals("preview shown for render", View.VISIBLE,
                a.previewHolder().getVisibility());
        assertEquals(KeyboardView.MODE_EN, preview.getMode());
        assertEquals("dark_glass_teal", preview.getTheme().id);
        assertEquals("100,100,100,100,100", preview.debugSizePrefs());
        int heightBefore = preview.totalHeightDp();

        // Collect the SeekBars in order: sensitivity, then the five
        // Keyboard size sliders, then clipboard keep-hours.
        java.util.List<SeekBar> bars = new ArrayList<>();
        collectSeekBars(decor, bars);
        java.util.ArrayDeque<View> stack = new java.util.ArrayDeque<>();
        assertTrue("seekbars found: " + bars.size(), bars.size() >= 7);
        SeekBar heightBar = bars.get(1); // after touch sensitivity
        heightBar.setProgress(50); // 70 + 50 = 120 percent
        ShadowLooper.idleMainLooper();
        assertEquals(120, prefs.getInt("kb_height", 100));
        assertEquals("preview follows height slider",
                "120,100,100,100,100", preview.debugSizePrefs());
        assertTrue("preview taller", preview.totalHeightDp() > heightBefore);
        float d = preview.getResources().getDisplayMetrics().density;
        assertEquals("preview holder height follows",
                preview.totalHeightDp(),
                Math.round(preview.getLayoutParams().height / d));

        // Theme change recolours the preview at once.
        android.widget.RadioButton gold = null;
        stack.push(decor);
        while (!stack.isEmpty()) {
            View v = stack.pop();
            if (v instanceof android.widget.RadioButton
                    && "Midnight Gold".equals(
                            ((android.widget.RadioButton) v).getText().toString()))
                gold = (android.widget.RadioButton) v;
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++)
                    stack.push(g.getChildAt(i));
            }
        }
        assertNotNull(gold);
        gold.performClick();
        ShadowLooper.idleMainLooper();
        assertEquals("preview theme follows",
                "midnight_gold", preview.getTheme().id);

        decor.measure(View.MeasureSpec.makeMeasureSpec(412 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(915 * 3, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 412 * 3, 915 * 3);
        Bitmap bmp = Bitmap.createBitmap(412 * 3, 915 * 3, Bitmap.Config.ARGB_8888);
        decor.draw(new Canvas(bmp));
        try (FileOutputStream fos = new FileOutputStream(
                new File(OUT + "kboard-settings-preview.png"))) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        System.out.println("RENDER kboard-settings-preview.png");
        prefs.edit().putInt("kb_height", 100)
                .putString("theme", "dark_glass_teal").apply();
    }

    @Test public void micPulseAnimation() throws Exception {
        // v3.6: while listening, both mic icons pulse in the
        // theme accent colour; colour follows the theme.
        for (int ti = 0; ti < 2; ti++) {
            KeyboardView kv = new KeyboardView(
                    RuntimeEnvironment.getApplication());
            kv.setTheme(Core.THEMES[ti]); // gold, then teal
            assertFalse(kv.isVoiceListening());
            kv.setVoiceListening(true);
            assertTrue(kv.isVoiceListening());
            float ph = kv.voicePulsePhase();
            assertTrue("phase in range", ph >= 0f && ph < 1f);
            int w = 412 * 3;
            kv.measure(View.MeasureSpec.makeMeasureSpec(w,
                    View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0,
                            View.MeasureSpec.UNSPECIFIED));
            int h = kv.getMeasuredHeight();
            kv.layout(0, 0, w, h);
            Bitmap bmp = Bitmap.createBitmap(w, h,
                    Bitmap.Config.ARGB_8888);
            kv.draw(new Canvas(bmp));
            // Accent colour present in the strip (mic + rings).
            int accent = Core.THEMES[ti].accent;
            boolean found = false;
            for (int y = 0; y < 44 * 3 && !found; y++)
                for (int x = 0; x < w; x++)
                    if (bmp.getPixel(x, y) == accent) { found = true; break; }
            assertTrue("accent mic theme " + ti, found);
            try (FileOutputStream fos = new FileOutputStream(new File(
                    OUT + (ti == 0 ? "kboard-mic-gold.png"
                            : "kboard-mic-teal.png")))) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            kv.setVoiceListening(false);
            assertFalse(kv.isVoiceListening());
        }
        System.out.println("RENDER kboard-mic-gold.png kboard-mic-teal.png");
    }

    @Test public void keyPressSoundKinds() throws Exception {
        // v3.6: delete = "tuk" kind, space = spacebar kind,
        // letters = standard tick; Settings toggle default ON.
        final java.util.List<Integer> kinds = new ArrayList<>();
        KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setMode(KeyboardView.MODE_EN);
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) {}
            public void onDelete() {}
            public void onSpace() {}
            public void onEnter() {}
            public void onGlobe() {}
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) {}
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
            public void onKeySound(int kind) { kinds.add(kind); }
        });
        kv.setSuggestions(new ArrayList<String>());
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        kv.measure(View.MeasureSpec.makeMeasureSpec(w,
                View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0,
                        View.MeasureSpec.UNSPECIFIED));
        kv.layout(0, 0, w, kv.getMeasuredHeight());
        tapKey(kv, 20, 74, 5000);    // q letter
        tapKey(kv, 392, 194, 5400);  // delete
        tapKey(kv, 206, 254, 5800);  // spacebar
        assertEquals(Arrays.asList(0, 1, 2), kinds);

        SharedPreferences prefs = RuntimeEnvironment.getApplication()
                .getSharedPreferences(KBoardService.PREFS, 0);
        prefs.edit().remove("key_sound").apply();
        MainActivity a = Robolectric.buildActivity(MainActivity.class)
                .create().get();
        ShadowLooper.idleMainLooper();
        Switch sound = null;
        java.util.ArrayDeque<View> stack = new java.util.ArrayDeque<>();
        stack.push(a.getWindow().getDecorView());
        while (!stack.isEmpty()) {
            View v = stack.pop();
            if (v instanceof Switch
                    && "Key press sound".equals(
                            ((Switch) v).getText().toString()))
                sound = (Switch) v;
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++)
                    stack.push(g.getChildAt(i));
            }
        }
        assertNotNull("Key press sound switch", sound);
        assertTrue("sound default ON", sound.isChecked());
        sound.setChecked(false);
        assertFalse(prefs.getBoolean("key_sound", true));
        prefs.edit().remove("key_sound").apply();
    }

    @Test public void languageButtonCyclesLayouts() throws Exception {
        // v3.8: bottom-row language button (globe + short name)
        // where the emoji key was; one tap cycles Bengali ->
        // Avro -> English -> Bengali (service onGlobe does the
        // same setMode, mirrored here).
        final KeyboardView kv = new KeyboardView(
                RuntimeEnvironment.getApplication());
        kv.setMode(KeyboardView.MODE_BN);
        kv.setListener(new KeyboardView.Listener() {
            public void onChar(String t) {}
            public void onDelete() {}
            public void onSpace() {}
            public void onEnter() {}
            public void onGlobe() {
                kv.setMode((kv.getMode() + 1) % 3);
            }
            public void onEmoji() {}
            public void onClipboard() {}
            public void onMenu() {}
            public void onGif() {}
            public void onSettings() {}
            public void onVoice() {}
            public void onSuggestion(String w) {}
            public void onReplace(String o, String n) {}
            public void onCursorMove(int d) {}
            public void onPressFeedback() {}
        });
        kv.setSuggestions(new ArrayList<String>());
        float d = kv.getResources().getDisplayMetrics().density;
        int w = (int) (412 * d);
        String[] labels = {"🌐বাং", "🌐অভ্র", "🌐EN", "🌐বাং"};
        long t = 7000;
        for (int i = 0; i < labels.length; i++) {
            kv.measure(View.MeasureSpec.makeMeasureSpec(w,
                    View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0,
                            View.MeasureSpec.UNSPECIFIED));
            kv.layout(0, 0, w, kv.getMeasuredHeight());
            assertEquals("lang label " + i, labels[i],
                    kv.debugLangButtonLabel());
            // Find the button centre by hit-testing, then tap it.
            float cx = -1, cy = -1;
            for (float y = 200; y < 330 && cx < 0; y += 4)
                for (float x = 60; x < 200; x += 4)
                    if (labels[i].equals(kv.debugKeyLabelAt(x, y))) {
                        cx = x; cy = y; break;
                    }
            assertTrue("lang button found " + i, cx > 0);
            if (i == 0) renderView(kv, 412, "kboard-lang-button.png");
            tapKey(kv, cx, cy, t + i * 400);
            assertEquals("mode after tap " + i, (i + 1) % 3,
                    kv.getMode());
        }
    }

    @Test public void kitchenSixtyAndNewEmojiSection() throws Exception {
        // v3.8: Emoji Kitchen grown 24 -> 60 emojis, catalogue-
        // verified pairs; emoji panel shows a "New" section of
        // latest Unicode emojis first (font-filtered).
        assertEquals(60, Core.KITCHEN_EMOJIS.length);
        assertEquals(1794, Core.kitchenMixablePairs());
        assertNotNull("new pair mixes", Core.kitchenUrl(24, 24));
        assertNotNull("new+old pair mixes", Core.kitchenUrl(59, 0));
        assertEquals(Core.kitchenUrl(59, 0), Core.kitchenUrl(0, 59));

        KBoardService svc = Robolectric.buildService(
                KBoardService.class).create().get();
        View input = svc.onCreateInputView();
        svc.kitchenFetchEnabled = false;
        svc.onEmoji();
        ShadowLooper.idleMainLooper();
        // Robolectric's font reports no glyphs, so the New
        // section may be filtered out here; on a real phone
        // Paint.hasGlyph keeps whatever the font can draw.
        assertTrue("new emoji candidates",
                KBoardService.NEW_EMOJIS.length >= 24);
        if (!svc.newEmojisShown().isEmpty()) {
            assertTrue("New section first", findText(input, "New"));
            assertTrue("regular grid after",
                    findText(input, "All emojis"));
        }
        renderView(input, 412, "kboard-emoji-new.png");

        // Kitchen: 60-cell grid scrolls, Send pinned visible.
        svc.onEmojiKitchen();
        ShadowLooper.idleMainLooper();
        assertNotNull("send pinned", findButton(input, "Send"));
        svc.selectKitchen(0);
        svc.selectKitchen(59);
        ShadowLooper.idleMainLooper();
        assertEquals(59, svc.kitchenSecondIndex());
        assertNotNull("new emoji pair url", svc.lastKitchenUrl);
        assertNotNull("send still there", findButton(input, "Send"));
        renderView(input, 412, "kboard-kitchen-60.png");
    }
}
