package com.krishna.kboard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.TextView;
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
import java.util.Arrays;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w412dp-h915dp-xxhdpi",
        manifest = "/home/hatch/workspace/k-board-app/.build/build4/AndroidManifest.xml",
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
        kv.setSuggestions(Arrays.asList("আমি", "আমার", "আমাদের"));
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

    @Test public void avroThroughServiceBufferLogic() {
        assertEquals("আমি", Core.avro("ami"));
        assertEquals("কেমন", Core.avro("kemon"));
        assertTrue(KBoardService.EMOJIS.length >= 80);
    }
}
