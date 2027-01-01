package com.krishna.kboard;

import java.util.List;

public class TestMain {
    static int pass = 0, fail = 0;
    static void eq(String name, String expected, String actual) {
        if (expected.equals(actual)) { pass++; }
        else { fail++; System.out.println("FAIL " + name + ": expected [" + expected
                + "] got [" + actual + "]"); }
    }
    static void ok(String name, boolean cond) {
        if (cond) pass++; else { fail++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) {
        // Avro transliteration (40+ cases)
        String[][] cases = {
            {"ami", "আমি"}, {"tumi", "তুমি"}, {"apni", "আপনি"}, {"kemon", "কেমন"},
            {"acho", "আছো"}, {"bhalo", "ভালো"}, {"bangla", "বাংলা"},
            {"dhonnobad", "ধন্যবাদ"}, {"bangladesh", "বাংলাদেশ"}, {"dhaka", "ঢাকা"},
            {"krishna", "কৃষ্ণ"}, {"bondhu", "বন্ধু"}, {"shokal", "সকাল"},
            {"raat", "রাত"}, {"din", "দিন"}, {"bari", "বাড়ি"}, {"ghor", "ঘর"},
            {"bazar", "বাজার"}, {"dokan", "দোকান"}, {"taka", "টাকা"},
            {"sona", "সোনা"}, {"bhai", "ভাই"}, {"bon", "বন"}, {"ma", "মা"},
            {"baba", "বাবা"}, {"chele", "ছেলে"}, {"meye", "মেয়ে"},
            {"khabar", "খাবার"}, {"bhaat", "ভাত"}, {"mach", "মাছ"},
            {"pani", "পানি"}, {"cha", "চা"}, {"boi", "বই"}, {"school", "স্কুল"},
            {"khela", "খেলা"}, {"gaan", "গান"}, {"chobi", "ছবি"},
            {"kotha", "কথা"}, {"kaj", "কাজ"}, {"shomoy", "সময়"},
            {"ekhon", "এখন"}, {"tokhon", "তখন"}, {"kokhon", "কখন"},
            {"kothay", "কোথায়"}, {"keno", "কেন"}, {"kivabe", "কিভাবে"},
            {"jabo", "যাবো"}, {"ashbo", "আসবো"}, {"korbo", "করবো"},
            {"dekhbo", "দেখবো"}, {"shunbo", "শুনবো"}, {"parbo", "পারবো"},
            {"lagbe", "লাগবে"}, {"hobe", "হবে"}, {"ache", "আছে"},
            {"chilo", "ছিলো"}, {"holo", "হলো"}, {"gelo", "গেলো"},
            {"shundor", "সুন্দর"}, {"shanti", "শান্তি"}, {"shohor", "শহর"},
            {"gram", "গ্রাম"}, {"nodi", "নদী"}, {"pahad", "পাহাড়"},
            {"akash", "আকাশ"}, {"brishti", "বৃষ্টি"}, {"rod", "রোদ"},
            {"batas", "বাতাস"}, {"phul", "ফুল"}, {"pakhi", "পাখি"},
            {"kukur", "কুকুর"}, {"biral", "বিড়াল"}, {"gadi", "গাড়ি"},
            {"train", "ট্রেন"}, {"biman", "বিমান"}, {"nouka", "নৌকা"},
            {"rastay", "রাস্তায়"}, {"basa", "বাসা"}, {"khata", "খাতা"},
            {"kolom", "কলম"}, {"porikkha", "পরীক্ষা"}, {"shikkha", "শিক্ষা"},
            {"bissho", "বিশ্ব"}, {"kshoma", "ক্ষমা"}, {"gyan", "জ্ঞান"},
            {"ongko", "অংক"}, {"rong", "রং"}, {"shongbad", "সংবাদ"},
            {"dukkho", "দুঃখ"}, {"sukh", "সুখ"}, {"mukh", "মুখ"},
            {"chokh", "চোখ"}, {"haat", "হাত"}, {"matha", "মাথা"},
            {"shorir", "শরীর"}, {"jibon", "জীবন"}, {"mon", "মন"},
            {"bhalobasha", "ভালোবাসা"}, {"bhalobashi", "ভালোবাসি"},
            {"notun", "নতুন"}, {"purono", "পুরনো"}, {"bodo", "বড়"},
            {"choto", "ছোট"}, {"thik", "ঠিক"}, {"bhul", "ভুল"},
            {"sotti", "সত্যি"}, {"mithya", "মিথ্যা"}, {"onek", "অনেক"},
            {"olpo", "অল্প"}, {"beshi", "বেশি"}, {"kom", "কম"},
            {"shob", "সব"}, {"shobai", "সবাই"}, {"kichu", "কিছু"},
            {"aaj", "আজ"}, {"kaal", "কাল"}, {"gotokal", "গতকাল"},
            {"shondhya", "সন্ধ্যা"}, {"dupur", "দুপুর"}, {"bikel", "বিকেল"},
            {"shoptaho", "সপ্তাহ"}, {"bochor", "বছর"}, {"ghonta", "ঘণ্টা"},
            {"minute", "মিনিট"}, {"visa", "ভিসা"}, {"passport", "পাসপোর্ট"},
            {"kagoj", "কাগজ"}, {"form", "ফর্ম"}, {"slot", "স্লট"},
            {"tarikh", "তারিখ"}, {"shona", "সোনা"}, {"rupa", "রুপা"},
            {"gohona", "গহনা"}, {"angti", "আংটি"}, {"khagrachari", "খাগড়াছড়ি"},
            {"rangamati", "রাঙামাটি"}, {"kolkata", "কলকাতা"}, {"bharat", "ভারত"},
            {"allah", "আল্লাহ"}, {"namaskar", "নমস্কার"}, {"shubho", "শুভ"},
            {"123", "১২৩"}, {"2027", "২০২৭"}, {"ka", "কা"}, {"ki", "কি"},
            {"kii", "কী"}, {"ku", "কু"}, {"ke", "কে"}, {"koi", "কৈ"},
            {"kou", "কৌ"}, {"kO", "কো"}, {"krri", "কৃ"}, {"ksha", "ক্ষা"},
            {"kta", "ক্তা"}, {"stra", "স্ত্রা"}, {"chandra", "চন্দ্র"},
            {"shundor", "সুন্দর"}, {"bondho", "বন্ধ"}, {"shongge", "সঙ্গে"},
            {"zodi", "যদি"}, {"zokhon", "যখন"}, {"zay", "যায়"},
            {"hoy", "হয়"}, {"noy", "নয়"}, {"koy", "কয়"}, {"dey", "দেয়"},
            {"ney", "নেয়"}, {"khay", "খায়"}, {"chay", "চায়"},
        };
        for (String[] c : cases) eq("avro " + c[0], c[1], Core.avro(c[0]));
        ok("avro empty", Core.avro("").isEmpty());
        ok("avro null", Core.avro(null).isEmpty());

        // Bengali layout kar / conjunct composition
        eq("ka", "কা", Core.composeBn("ক", "আ"));
        eq("ki", "কি", Core.composeBn("ক", "ই"));
        eq("kii", "কী", Core.composeBn("ক", "ঈ"));
        eq("ku", "কু", Core.composeBn("ক", "উ"));
        eq("kuu", "কূ", Core.composeBn("ক", "ঊ"));
        eq("ke", "কে", Core.composeBn("ক", "এ"));
        eq("koi", "কৈ", Core.composeBn("ক", "ঐ"));
        eq("ko", "কো", Core.composeBn("ক", "ও"));
        eq("kou", "কৌ", Core.composeBn("ক", "ঔ"));
        eq("krri", "কৃ", Core.composeBn("ক", "ঋ"));
        eq("ksha conjunct", "ক্ষ", Core.conjunct("ক", "ষ"));
        eq("kta conjunct", "ক্ত", Core.conjunct("ক", "ত"));
        eq("kar আ", "া", Core.karFor("আ"));
        eq("kar অ empty", "", Core.karFor("অ"));
        ok("alts ক has ক্ষ", contains(Core.alternatesFor("ক"), "ক্ষ"));
        ok("alts অ has hasanta", contains(Core.alternatesFor("অ"), "্"));
        ok("alts আ kar", contains(Core.alternatesFor("আ"), "া"));
        ok("alts ড ড়", contains(Core.alternatesFor("ড"), "ড়"));
        ok("alts unknown empty", Core.alternatesFor("X").length == 0);

        // Fola forms (v1.2): র long-press gives ্য first, like Gboard
        eq("alts র first ্য", "্য", Core.alternatesFor("র")[0]);
        ok("alts র has ্র", contains(Core.alternatesFor("র"), "্র"));
        eq("alts য first ্য", "্য", Core.alternatesFor("য")[0]);
        ok("alts য has য়", contains(Core.alternatesFor("য"), "য়"));
        eq("alts ল first ্ল", "্ল", Core.alternatesFor("ল")[0]);
        eq("alts ব first ্ব", "্ব", Core.alternatesFor("ব")[0]);
        eq("alts ম first ্ম", "্ম", Core.alternatesFor("ম")[0]);
        eq("জন+্য=জন্য", "জন্য", "জন" + Core.alternatesFor("র")[0]);
        eq("ক+্য=ক্য", "ক্য", "ক" + Core.alternatesFor("য")[0]);
        eq("ক+্র=ক্র", "ক্র", "ক" + Core.alternatesFor("র")[1]);
        eq("ক+্ল=ক্ল", "ক্ল", "ক" + Core.alternatesFor("ল")[0]);
        eq("স+্ব=স্ব", "স্ব", "স" + Core.alternatesFor("ব")[0]);
        eq("আ+্ম=আত্ম-like ম্ম", "ম্ম", "ম" + Core.alternatesFor("ম")[0]);
        // Conjunct popups (v1.2): common যুক্তবর্ণ per consonant
        for (String c : new String[]{"স্ত", "স্থ", "স্ন", "স্ম", "স্ব", "স্র"})
            ok("alts স has " + c, contains(Core.alternatesFor("স"), c));
        for (String c : new String[]{"ক্ষ", "ক্ক", "ক্ত", "ক্র", "ক্ল"})
            ok("alts ক has " + c, contains(Core.alternatesFor("ক"), c));
        for (String c : new String[]{"ত্ত", "ত্র"})
            ok("alts ত has " + c, contains(Core.alternatesFor("ত"), c));
        for (String c : new String[]{"ন্ত", "ন্দ", "ন্ন"})
            ok("alts ন has " + c, contains(Core.alternatesFor("ন"), c));
        for (String c : new String[]{"ম্প", "ম্ব"})
            ok("alts ম has " + c, contains(Core.alternatesFor("ম"), c));
        for (String c : new String[]{"র্ক", "র্গ", "র্ত", "র্ম"})
            ok("alts র has " + c, contains(Core.alternatesFor("র"), c));
        eq("স+্+থ=স্থ", "স্থ", Core.conjunct("স", "থ"));
        eq("row5 Gboard v2.2", "স হ ড় ঢ় য় ৎ ং ক্ষ ্",
                String.join(" ", Core.BN_ROW5));
        ok("row5 has ক্ষ key", contains(Core.BN_ROW5, "ক্ষ"));
        ok("row5 no ঃ key", !contains(Core.BN_ROW5, "ঃ"));
        ok("ক্ষ via ক long-press too", contains(Core.alternatesFor("ক"), "ক্ষ"));
        // ঃ not lost: ং long-press, ঃ is the default (middle) alternate.
        eq("alts ং default ঃ", "ঃ", Core.alternatesFor("ং")[1]);
        ok("alts ং has ঁ", contains(Core.alternatesFor("ং"), "ঁ"));
        ok("alts ং has ঙ", contains(Core.alternatesFor("ং"), "ঙ"));
        eq("দুঃখ via ং long-press ঃ", "দুঃখ", "দু" + Core.alternatesFor("ং")[1] + "খ");
        // ক্ষ key tap: kar row shows ক্ষ forms (ক্ষা ক্ষি …).
        Core.BnKarState kxs = new Core.BnKarState();
        kxs.onTyped("ক্ষ");
        eq("ক্ষ key kar base", "ক্ষ", kxs.base());
        eq("ক্ষ key kar row", "ক্ষ ক্ষা ক্ষি ক্ষী ক্ষু ক্ষূ ক্ষে ক্ষৈ ক্ষো ক্ষৌ",
                String.join(" ", kxs.topRow()));
        kxs.reset();
        // অবস্থা via dedicated ্ key: অ ব স ্ থ, then kar row স্থা
        Core.BnKarState hs = new Core.BnKarState();
        hs.onTyped("অ"); hs.onTyped("ব"); hs.onTyped("স");
        hs.onHasanta(); hs.onTyped("থ");
        eq("অবস্‌থ base স্থ", "স্থ", hs.base());
        eq("অবস্থা via ্ key", "অবস্থা", "অ" + "ব" + hs.topRow()[1]);
        hs.reset();
        // ক্ষ via ক ্ ষ
        Core.BnKarState xs = new Core.BnKarState();
        xs.onTyped("ক"); xs.onHasanta(); xs.onTyped("ষ");
        eq("ক+্+ষ base ক্ষ", "ক্ষ", xs.base());
        xs.reset();
        // অবস্থা sequence: অ ব স, hasanta, থ -> স্থ base, kar row স্থা
        Core.BnKarState os = new Core.BnKarState();
        os.onTyped("অ"); os.onTyped("ব"); os.onTyped("স");
        eq("অবস kar base স", "স", os.base());
        os.onHasanta(); os.onTyped("থ");
        eq("স্থ kar base", "স্থ", os.base());
        eq("স্থা kar form", "স্থা", os.topRow()[1]);
        eq("অবস্থা composed", "অবস্থা", "অ" + "ব" + os.topRow()[1]);
        os.reset();
        // অবস্থা via long-press স -> স্থ insert, then kar row
        Core.BnKarState os2 = new Core.BnKarState();
        os2.onTyped("ব");
        os2.onTyped("স্থ");
        eq("স্থ insert kar base", "স্থ", os2.base());
        eq("অবস্থা via স্থ", "অবস্থা", "অ" + "ব" + os2.topRow()[1]);
        os2.reset();

        // v3.3: ক্ষ key becomes ্য while kar row shows (Gboard-style);
        // র always stays র (v1.5 turned র into ্য, breaking জুম).
        Core.BnKarState ys = new Core.BnKarState();
        eq("র key at start", "র", ys.raKeyLabel());
        eq("ক্ষ key at start", "ক্ষ", ys.kshaKeyLabel());
        ys.onTyped("জ"); ys.onTyped("ন");
        eq("র key stays র after জন", "র", ys.raKeyLabel());
        eq("ক্ষ key becomes ্য after জন", "্য", ys.kshaKeyLabel());
        eq("জন + tap ্য key = জন্য", "জন্য", "জন" + ys.kshaKeyLabel());
        ys.onReplaced("ন" + ys.kshaKeyLabel());
        eq("ন্য base after ্য tap", "ন্য", ys.base());
        ys.reset();  // space path
        eq("ক্ষ key back after space", "ক্ষ", ys.kshaKeyLabel());
        eq("র key still র after space", "র", ys.raKeyLabel());
        ys.onTyped("ক"); ys.onTyped("।");
        eq("ক্ষ key back after punct", "ক্ষ", ys.kshaKeyLabel());
        ys.onTyped("অ");
        eq("ক্ষ key stays ক্ষ after vowel", "ক্ষ", ys.kshaKeyLabel());
        eq("র key stays র after vowel", "র", ys.raKeyLabel());
        // জুম types with র untouched: জ ু ম, র label never changes.
        Core.BnKarState js = new Core.BnKarState();
        js.onTyped("জ");
        eq("র key stays র after জ", "র", js.raKeyLabel());
        js.onReplaced("জু");  // kar form chosen
        js.onTyped("ম");
        eq("র key stays র typing জুম", "র", js.raKeyLabel());
        eq("জুম composed", "জুম", "জু" + "ম");
        js.reset();

        Core.BnKarState fs = new Core.BnKarState();
        fs.onTyped("ন");
        fs.onReplaced("ন" + Core.alternatesFor("র")[0]);  // জন + ্য path
        eq("ন্য kar base", "ন্য", fs.base());
        eq("ন্যা kar form", "ন্যা", fs.topRow()[1]);
        fs.reset();

        // Kar row (Gboard-style): forms + state transitions
        String[] karKa = Core.karForms("ক");
        eq("kar row ক", "ক কা কি কী কু কূ কে কৈ কো কৌ", String.join(" ", karKa));
        eq("kar ড়ি", "ড়ি", Core.karForms("ড়")[2]);
        eq("kar ক্ষা", "ক্ষা", Core.karForms("ক্ষ")[1]);
        eq("kar শু", "শু", Core.karForms("শ")[4]);
        eq("kar হৌ", "হৌ", Core.karForms("হ")[9]);
        eq("kar য়ে", "য়ে", Core.karForms("য়")[6]);
        eq("kar ঢ়ো", "ঢ়ো", Core.karForms("ঢ়")[8]);
        eq("kar কৃ", "কৃ", Core.karRiForm("ক"));
        ok("isKarBase ক", Core.isKarBase("ক"));
        ok("isKarBase ক্ষ", Core.isKarBase("ক্ষ"));
        ok("isKarBase ক্ত", Core.isKarBase("ক্ত"));
        ok("isKarBase ড়", Core.isKarBase("ড়"));
        ok("isKarBase অ no", !Core.isKarBase("অ"));
        ok("isKarBase ং no", !Core.isKarBase("ং"));
        ok("isKarBase ৎ no", !Core.isKarBase("ৎ"));
        ok("isKarBase া no", !Core.isKarBase("া"));
        ok("isKarBase punct no", !Core.isKarBase("।"));

        Core.BnKarState ks = new Core.BnKarState();
        eq("kar state starts vowels", "অ", ks.topRow()[0]);
        ks.onTyped("ক");
        ok("kar state active ক", ks.karActive() && "ক".equals(ks.base()));
        eq("kar state row কা", "কা", ks.topRow()[1]);
        ks.onReplaced("কা");
        ok("kar state reset after কা", !ks.karActive());
        eq("kar state vowels back", "অ", ks.topRow()[0]);
        ks.onTyped("ক"); ks.onTyped("খ");
        eq("kar state switches to খ", "খ", ks.base());
        ks.reset();  // space / punctuation / delete path in the view
        ok("kar state reset on space", !ks.karActive());
        ks.onTyped("ক"); ks.onHasanta();
        ok("hasanta clears kar row", !ks.karActive());
        ks.onTyped("ষ");
        eq("hasanta conjunct base ক্ষ", "ক্ষ", ks.base());
        eq("ক্ষ kar row ক্ষি", "ক্ষি", ks.topRow()[2]);
        ks.onReplaced("ক্ষি");
        ok("reset after ক্ষি", !ks.karActive());
        ks.onTyped("অ");
        ok("vowel no kar row", !ks.karActive());
        ks.onTyped("ড়");
        eq("ড় kar row ড়ি", "ড়ি", ks.topRow()[2]);
        ks.onTyped("ং");
        ok("ং resets kar row", !ks.karActive());
        ks.onTyped("শ");
        eq("শ kar row শু", "শু", ks.topRow()[4]);
        ks.onReplaced("শ্র");  // conjunct alternate still awaits kar
        eq("শ্র kar base", "শ্র", ks.base());
        ks.reset();

        // Toolbar / voice / GIF (v1.5)
        ok("toolbar buttons 7", Core.TOOLBAR.length == 7);
        ok("greeting night 4", Core.greetingForHour(4).equals("Good night"));
        ok("greeting morning 5", Core.greetingForHour(5).equals("Good morning"));
        ok("greeting morning 11", Core.greetingForHour(11).equals("Good morning"));
        ok("greeting afternoon 12", Core.greetingForHour(12).equals("Good afternoon"));
        ok("greeting afternoon 16", Core.greetingForHour(16).equals("Good afternoon"));
        ok("greeting evening 17", Core.greetingForHour(17).equals("Good evening"));
        ok("greeting evening 20", Core.greetingForHour(20).equals("Good evening"));
        ok("greeting night 21", Core.greetingForHour(21).equals("Good night"));
        ok("greeting night 0", Core.greetingForHour(0).equals("Good night"));
        // Voice session (v3.4): one tap = at most 7 seconds on.
        // Inside the window the recognizer restarts if it stops
        // early and partials type live; any other key, a second
        // mic tap, or the window running out ends it.
        Core.VoiceSession vs = new Core.VoiceSession();
        vs.start(1000);
        ok("voice window 7s", Core.VoiceSession.WINDOW_MS == 7000
                && vs.remainingMs(1000) == 7000
                && vs.remainingMs(7999) == 1
                && vs.remainingMs(8000) == 0);
        ok("voice result restarts in window",
                vs.onResult(true, 2000) == Core.VoiceSession.RESTART);
        ok("voice partial live in window", vs.onPartial(3000));
        ok("voice timeout restarts in window",
                vs.onError(7, 6000) == Core.VoiceSession.RESTART);
        ok("voice silence past 3s still on",
                vs.onError(6, 7900) == Core.VoiceSession.RESTART);
        ok("voice window end stops",
                vs.onResult(true, 8000) == Core.VoiceSession.STOP);
        ok("voice inactive after window", !vs.isActive()
                && !vs.onPartial(8100));
        vs.start(10000);
        ok("voice key press stops",
                vs.onKeyPress() == Core.VoiceSession.STOP
                && !vs.isActive());
        vs.start(20000);
        ok("voice network error stops",
                vs.onError(2, 20500) == Core.VoiceSession.STOP);
        vs.start(30000);
        vs.stop();
        ok("voice manual stop",
                vs.onResult(true, 30100) == Core.VoiceSession.STOP);
        // Clipboard retention: recent expires, pinned never does.
        Core.ClipboardStore ret = new Core.ClipboardStore();
        long hour = 3600000L;
        ret.add("old", 0);
        ret.add("new", 10 * hour);
        ret.pin("keepme");
        ok("prune 24h keeps 10h old",
                ret.pruneExpired(10 * hour, 24) == 0
                        && ret.items().size() == 2);
        ok("prune 5h removes old only",
                ret.pruneExpired(10 * hour, 5) == 1
                        && ret.items().equals(java.util.Arrays.asList("new"))
                        && ret.pinnedItems().contains("keepme"));
        Core.ClipboardStore ret2 =
                new Core.ClipboardStore(ret.serialize(), 10 * hour);
        ok("retention times survive save",
                ret2.pruneExpired(16 * hour, 5) == 1
                        && ret2.items().isEmpty()
                        && ret2.pinnedItems().contains("keepme"));
        // Writing Tools transforms (offline).
        eq("wt spaces", "hello world. How are you?",
                Core.removeExtraSpaces("hello   world .  How are you ?"));
        eq("wt capitalize", "Hello world. How are you?",
                Core.capitalizeSentences("hello world. how are you?"));
        eq("wt title", "Hello World From Khagrachari",
                Core.titleCase("hello WORLD from khagrachari"));
        Core.Dict wtDict = new Core.Dict(
                new String[]{"hello", "friend", "the", "world"},
                java.util.Collections.emptyList());
        eq("wt fix", "Hello friend. The world",
                Core.fixMistakes("helllo freind . teh world", wtDict, null));
        ok("sensitivity clamp low", Core.clampSensitivity(0) == 1);
        ok("sensitivity clamp high", Core.clampSensitivity(9) == 5);
        ok("sensitivity delay decreases", Core.longPressDelayMs(5) < Core.longPressDelayMs(1));
        ok("sensitivity hit area grows", Core.hitExpandDp(5) > Core.hitExpandDp(1));
        ok("sensitivity swipe threshold drops", Core.swipeThresholdDp(5) < Core.swipeThresholdDp(1));
        eq("toolbar GIF label", "GIF", Core.TOOLBAR[2]);
        ok("toolbar when no suggestions", Core.showToolbar(0, false));
        ok("suggestions replace toolbar", !Core.showToolbar(3, false));
        ok("menu forces toolbar", Core.showToolbar(3, true));
        eq("voice bn layout", "bn-BD", Core.voiceLanguage(0));
        eq("voice avro layout", "bn-BD", Core.voiceLanguage(1));
        eq("voice english layout", "en-US", Core.voiceLanguage(2));
        eq("gif url", "https://gifsnap.com/api/v1/gifs/search?q=happy%20cat"
                + "&page=1&limit=50",
                Core.gifSearchUrl("happy cat"));
        // Real GifSnap response shape (verified live 2027-01-01).
        String fixture = "{\"data\":[{\"id\":\"klipy_1\",\"title\":\"Cat\","
                + "\"url\":\"https://media.gifsnap.com/gifs/klipy_1.gif\","
                + "\"preview_url\":\"https://media.gifsnap.com/thumbnails/klipy_1.webp\"},"
                + "{\"id\":\"x\",\"url\":\"https://media.gifsnap.com/gifs/x.webp\"},"
                + "{\"id\":\"y\",\"url\":\"https:\\/\\/media.gifsnap.com\\/gifs\\/y.gif\"}],"
                + "\"pagination\":{\"next_page\":2}}";
        ok("gif parse count 2", Core.parseGifUrls(fixture).size() == 2);
        eq("gif parse first", "https://media.gifsnap.com/gifs/klipy_1.gif", Core.parseGifUrls(fixture).get(0));
        eq("gif parse escaped", "https://media.gifsnap.com/gifs/y.gif",
                Core.parseGifUrls(fixture).get(1));
        ok("gif parse empty", Core.parseGifUrls("{}").isEmpty());

        // Update version comparison / parsing
        ok("isNewer 1.2>1.1", UpdateCheck.isNewer("1.2", "1.1"));
        ok("isNewer 1.10>1.9", UpdateCheck.isNewer("1.10", "1.9"));
        ok("isNewer 2.0>1.9", UpdateCheck.isNewer("2.0", "1.9"));
        ok("isNewer same no", !UpdateCheck.isNewer("1.1", "1.1"));
        ok("isNewer older no", !UpdateCheck.isNewer("1.0", "1.1"));
        ok("isNewer 1.1.1>1.1", UpdateCheck.isNewer("1.1.1", "1.1"));
        eq("parse tag", "1.2", UpdateCheck.parseTagFromLocation(
                "https://github.com/krishna073/k-board/releases/tag/v1.2"));
        ok("parse tag bad null", UpdateCheck.parseTagFromLocation(
                "https://github.com/krishna073/k-board/releases") == null);
        eq("asset url", "https://github.com/krishna073/k-board/releases/download/v1.2/KBoard-1.2.apk",
                UpdateCheck.assetUrlFor("1.2"));
        UpdateCheck.Release rel = UpdateCheck.parseRelease(
                "{\"tag_name\":\"v1.2\",\"assets\":[{\"browser_download_url\":"
                + "\"https://github.com/krishna073/k-board/releases/download/v1.2/KBoard-1.2.apk\"}]}");
        ok("parse release", rel != null && "1.2".equals(rel.version)
                && rel.apkUrl.endsWith("KBoard-1.2.apk"));

        // Suggestions
        ok("bn words >= 300", Words.BENGALI.length >= 300);
        ok("en words >= 1000", Words.ENGLISH.length >= 1000);
        List<String> s1 = Core.suggest(Words.BENGALI, "আম", 3);
        ok("suggest আম", s1.contains("আমি"));
        ok("suggest জন->জন্য", Core.suggest(Words.BENGALI, "জন", 3).contains("জন্য"));
        for (String w : new String[]{"জন্য", "অন্য", "ধন্য", "পণ্য", "বন্য", "শূন্য"})
            ok("bn word " + w, contains(Words.BENGALI, w));
        for (String w : new String[]{"অবস্থা", "অবস্থায়", "অবস্থান"})
            ok("bn word " + w, contains(Words.BENGALI, w));
        ok("suggest অবস্->অবস্থা",
                Core.suggest(Words.BENGALI, "অবস্", 3).contains("অবস্থা"));
        List<String> s2 = Core.suggest(Words.ENGLISH, "tha", 3);
        ok("suggest tha", s2.contains("thank") || s2.contains("that") || s2.contains("than"));
        ok("suggest empty prefix", Core.suggest(Words.ENGLISH, "", 3).isEmpty());
        ok("suggest max", Core.suggest(Words.ENGLISH, "t", 3).size() <= 3);
        ok("suggest no exact", !Core.suggest(Words.ENGLISH, "the", 5).contains("the"));

        // v2.5 dictionary + next-word prediction + learning
        try {
            java.nio.file.Path assets = null;
            for (String base : new String[]{
                    System.getenv("HOME"), System.getProperty("user.home"),
                    "/home/hatch", System.getProperty("user.dir")}) {
                if (base == null) continue;
                java.nio.file.Path cand = java.nio.file.Paths.get(base,
                        "workspace/k-board-app/app/src/main/assets");
                if (java.nio.file.Files.exists(
                        cand.resolve("dict_bn.txt"))) { assets = cand; break; }
                cand = java.nio.file.Paths.get(base,
                        "app/src/main/assets");
                if (java.nio.file.Files.exists(
                        cand.resolve("dict_bn.txt"))) { assets = cand; break; }
            }
            if (assets == null) throw new java.io.FileNotFoundException(
                    "dictionary assets not found");
            List<String> bnLines = java.nio.file.Files.readAllLines(
                    assets.resolve("dict_bn.txt"),
                    java.nio.charset.StandardCharsets.UTF_8);
            List<String> enLines = java.nio.file.Files.readAllLines(
                    assets.resolve("dict_en.txt"),
                    java.nio.charset.StandardCharsets.UTF_8);
            List<String> bgLines = java.nio.file.Files.readAllLines(
                    assets.resolve("bigram_bn.txt"),
                    java.nio.charset.StandardCharsets.UTF_8);
            ok("bn dict >= 80000", bnLines.size() >= 80000);
            ok("en dict >= 38000", enLines.size() >= 38000);
            ok("bigrams >= 8000", bgLines.size() >= 8000);
            Core.Dict bnDict = new Core.Dict(Words.BENGALI, bnLines);
            Core.Dict enDict = new Core.Dict(Words.ENGLISH, enLines);
            Core.Bigrams bigrams = new Core.Bigrams(bgLines);
            ok("bn dict size", bnDict.size() >= 80000);
            ok("dict suggest আম", bnDict.suggest("আম", null, 3)
                    .contains("আমি"));
            ok("dict suggest জন", bnDict.suggest("জন", null, 3)
                    .contains("জন্য"));
            ok("dict suggest en tha", enDict.suggest("tha", null, 3)
                    .contains("that"));
            ok("dict suggest empty", bnDict.suggest("", null, 3).isEmpty());
            // Next-word prediction from the static bigram table.
            List<String> afterKemon = Core.predictNext("কেমন", bnDict,
                    bigrams, null, 3);
            ok("predict কেমন->আছো/আছেন", afterKemon.contains("আছো")
                    || afterKemon.contains("আছেন"));
            List<String> afterAmi = Core.predictNext("আমি", bnDict,
                    bigrams, null, 3);
            ok("predict আমি has next", afterAmi.size() == 3
                    && !afterAmi.contains("আমি"));
            ok("predict empty field none",
                    Core.predictNext(null, bnDict, bigrams, null, 3)
                            .isEmpty());
            // Learning: new word joins, weight grows, pairs learned,
            // learned next word beats the static table.
            Core.UserDict user = new Core.UserDict();
            user.learn("আমি", "খাগড়াছড়ি");
            ok("learned new word", user.knows("খাগড়াছড়ি"));
            user.learn("আমি", "খাগড়াছড়ি");
            user.learn("আমি", "খাগড়াছড়ি");
            eq("learned count grows", "3",
                    String.valueOf(user.count("খাগড়াছড়ি")));
            eq("learned next first", "খাগড়াছড়ি",
                    Core.predictNext("আমি", bnDict, bigrams, user, 3)
                            .get(0));
            ok("learned boosts suggest",
                    bnDict.suggest("খাগ", user, 3).get(0)
                            .equals("খাগড়াছড়ি"));
            // Serialize roundtrip keeps counts and pairs.
            Core.UserDict user2 = new Core.UserDict(user.serialize());
            eq("user dict roundtrip count", "3",
                    String.valueOf(user2.count("খাগড়াছড়ি")));
            eq("user dict roundtrip pair", "খাগড়াছড়ি",
                    user2.learnedNext("আমি").get(0));
            // English learning works the same way.
            Core.UserDict userEn = new Core.UserDict();
            userEn.learn("good", "morning");
            userEn.learn("good", "morning");
            eq("en learned next", "morning",
                    Core.predictNext("good", enDict, null, userEn, 3)
                            .get(0));
            ok("en learned suggest", enDict.suggest("morn", userEn, 3)
                    .contains("morning"));
            // v2.6 autocorrect: clear Bengali typos are fixed
            // (kar confusion, missing hasanta, sound confusion).
            String[][] bnFix = {
                {"কেমোন", "কেমন"}, {"বন্দু", "বন্ধু"},
                {"সিক্ষা", "শিক্ষা"}, {"ডাকতার", "ডাক্তার"},
                {"ইস্কুল", "স্কুল"}, {"সুনদর", "সুন্দর"},
                {"বিস্বাস", "বিশ্বাস"}, {"বাংলাদেস", "বাংলাদেশ"},
                {"মানুস", "মানুষ"},
            };
            for (String[] c : bnFix)
                eq("autocorrect bn " + c[0], c[1],
                        String.valueOf(Core.autocorrect(c[0], bnDict, null)));
            // English typos: transposition, missing/doubled letter.
            String[][] enFix = {
                {"teh", "the"}, {"freind", "friend"},
                {"becuase", "because"}, {"tomorow", "tomorrow"},
                {"keybord", "keyboard"}, {"helllo", "hello"},
                {"thankss", "thanks"}, {"mornig", "morning"},
                {"pleese", "please"}, {"writting", "writing"},
            };
            for (String[] c : enFix)
                eq("autocorrect en " + c[0], c[1],
                        String.valueOf(Core.autocorrect(c[0], enDict, null)));
            // Correct words, names, places, learned words: untouched.
            for (String w : new String[]{"কেমন", "ভালো", "খাগড়াছড়ি",
                    "কৃষ্ণ", "বন্দুক", "আমার"})
                ok("autocorrect keeps " + w,
                        Core.autocorrect(w, bnDict, null) == null);
            for (String w : new String[]{"hello", "Krishna", "NASA",
                    "abc123", "a@b.com", "www.example.com"})
                ok("autocorrect keeps " + w,
                        Core.autocorrect(w, enDict, null) == null);
            Core.UserDict userAc = new Core.UserDict();
            userAc.learn(null, "কেমোন");
            ok("autocorrect keeps learned word",
                    Core.autocorrect("কেমোন", bnDict, userAc) == null);
            // Unsure cases stay as typed.
            ok("autocorrect unsure gud",
                    Core.autocorrect("gud", enDict, null) == null);
            // v3.6 bigger dictionary must stay fast: 200 mixed
            // suggest+autocorrect rounds well under a second.
            long t0 = System.nanoTime();
            for (int i = 0; i < 100; i++) {
                bnDict.suggest("কেম", null, 3);
                Core.autocorrect("কেমোন", bnDict, null);
                enDict.suggest("keyb", null, 3);
                Core.autocorrect("keybord", enDict, null);
            }
            long ms = (System.nanoTime() - t0) / 1000000;
            System.out.println("dict speed 400 ops ms=" + ms);
            ok("dict speed fast", ms < 1000);
        } catch (Exception e) {
            ok("v2.5 dictionary tests (" + e + ")", false);
        }

        // v2.5 English long-press edit actions (V paste habit)
        eq("long-press v", "Paste", Core.enLongPressAlt('v'));
        eq("long-press V", "Paste", Core.enLongPressAlt('V'));
        eq("long-press c", "Copy", Core.enLongPressAlt('c'));
        eq("long-press x", "Cut", Core.enLongPressAlt('x'));
        eq("long-press a", "Select all", Core.enLongPressAlt('a'));
        ok("long-press q none", Core.enLongPressAlt('q') == null);
        ok("isEditAction paste", Core.isEditAction("Paste"));
        ok("isEditAction word no", !Core.isEditAction("hello"));

        // Clipboard store
        Core.ClipboardStore cs = new Core.ClipboardStore();
        cs.add("প্রথম"); cs.add("দ্বিতীয়"); cs.add("প্রথম");
        eq("clip dedupe front", "প্রথম", cs.items().get(0));
        ok("clip size 2", cs.items().size() == 2);
        cs.add("   ");
        ok("clip blank ignored", cs.items().size() == 2);
        cs.add(null);
        ok("clip null ignored", cs.items().size() == 2);
        String ser = cs.serialize();
        Core.ClipboardStore cs2 = new Core.ClipboardStore(ser);
        eq("clip roundtrip", cs.items().toString(), cs2.items().toString());
        for (int i = 0; i < 30; i++) cs.add("item" + i);
        ok("clip max 20", cs.items().size() == 20);
        cs.remove("item29");
        ok("clip remove", !cs.items().contains("item29"));
        cs.clear();
        ok("clip clear", cs.items().isEmpty());
        // v2.3: copied text is kept exactly (no trim), long copies
        // are not cut at the old 2000-char cap.
        cs.add("  হুবহু লেখা\n");
        eq("clip exact text kept", "  হুবহু লেখা\n", cs.items().get(0));
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 5000; i++) longText.append('ক');
        cs.add(longText.toString());
        ok("clip long copy kept", cs.items().get(0).length() == 5000);

        // v2.7 clipboard pin: pinned clips stay apart from recent,
        // survive clearing recent, and roundtrip through serialize.
        Core.ClipboardStore pin = new Core.ClipboardStore();
        pin.add("এক"); pin.add("দুই"); pin.add("তিন");
        pin.pin("এক");
        eq("pin moves to pinned", "এক", pin.pinnedItems().get(0));
        ok("pin leaves recent", !pin.items().contains("এক"));
        ok("isPinned", pin.isPinned("এক") && !pin.isPinned("দুই"));
        pin.add("চার");
        pin.add("এক"); // copying a pinned clip again: no duplicate
        ok("pinned copy no dup", pin.pinnedItems().size() == 1
                && !pin.items().contains("এক"));
        pin.clear();
        ok("clear keeps pinned", pin.items().isEmpty()
                && pin.pinnedItems().size() == 1);
        pin.add("পাঁচ");
        Core.ClipboardStore pin2 =
                new Core.ClipboardStore(pin.serialize());
        eq("pin roundtrip pinned", pin.pinnedItems().toString(),
                pin2.pinnedItems().toString());
        eq("pin roundtrip recent", pin.items().toString(),
                pin2.items().toString());
        pin.unpin("এক");
        ok("unpin back to recent", pin.pinnedItems().isEmpty()
                && "এক".equals(pin.items().get(0)));
        pin.pin("এক");
        pin.remove("এক");
        ok("delete pinned", pin.pinnedItems().isEmpty()
                && !pin.items().contains("এক"));
        // Old saves (no pinned section) still load as recent.
        Core.ClipboardStore oldSave =
                new Core.ClipboardStore("আগের\u0001কপি");
        ok("old clip save loads", oldSave.items().size() == 2
                && oldSave.pinnedItems().isEmpty());

        // v2.7 theme pack
        ok("theme count 4", Core.THEMES.length == 4);
        eq("theme gold name", "Midnight Gold",
                Core.themeById("midnight_gold", true).name);
        eq("theme teal name", "Dark Glass Teal",
                Core.themeById("dark_glass_teal", true).name);
        eq("theme fallback dark", "Classic Dark",
                Core.themeById(null, true).name);
        eq("theme fallback light", "Light",
                Core.themeById("unknown", false).name);
        eq("theme next cycles", "Dark Glass Teal",
                Core.nextTheme("midnight_gold", true).name);
        ok("gold accent differs from teal",
                Core.THEMES[0].accent != Core.THEMES[1].accent
                && Core.THEMES[0].bg != Core.THEMES[1].bg);

        // Symbols pages (v1.8, Gboard layout)
        eq("sym1 row2 en", "@ # $ _ & - + ( ) /",
                String.join(" ", Core.SYM1_ROW2_EN));
        eq("sym1 row2 bn", "@ # ৳ _ & - + ( ) /",
                String.join(" ", Core.SYM1_ROW2_BN));
        eq("sym1 row3", "* \" ' : ; ! ?",
                String.join(" ", Core.SYM1_ROW3));
        // v1.9 number pad (Gboard 12/34 page)
        eq("numpad left", "+ - * /", String.join(" ", Core.NUMPAD_LEFT));
        eq("numpad grid en", "1 2 3 %|4 5 6 ␣|7 8 9 ⌫",
                String.join("|", java.util.Arrays.stream(Core.NUMPAD_GRID_EN)
                        .map(r -> String.join(" ", r)).toArray(String[]::new)));
        eq("numpad grid bn", "১ ২ ৩ %|৪ ৫ ৬ ␣|৭ ৮ ৯ ⌫",
                String.join("|", java.util.Arrays.stream(Core.NUMPAD_GRID_BN)
                        .map(r -> String.join(" ", r)).toArray(String[]::new)));
        ok("alt ( brackets", contains(Core.alternatesFor("("), "[")
                && contains(Core.alternatesFor("("), "{"));
        ok("alt ) brackets", contains(Core.alternatesFor(")"), "]")
                && contains(Core.alternatesFor(")"), ">"));
        ok("alt _ extras", contains(Core.alternatesFor("_"), "~")
                && contains(Core.alternatesFor("_"), "^"));
        ok("alt $ currency", contains(Core.alternatesFor("$"), "£")
                && contains(Core.alternatesFor("$"), "৳"));
        ok("alt bullet marks", contains(Core.alternatesFor("•"), "©")
                && contains(Core.alternatesFor("•"), "✓"));
        ok("alt caret math", contains(Core.alternatesFor("^"), "√")
                && contains(Core.alternatesFor("^"), "π"));

        // Emoji Kitchen (v2.8, grown v3.8): 60 grid emojis,
        // 1794 of 1830 pairs
        // mix, exact gstatic URLs, order does not matter.
        ok("kitchen grid 60", Core.KITCHEN_EMOJIS.length == 60);
        ok("kitchen mixable 1794", Core.kitchenMixablePairs() == 1794);
        eq("kitchen grin+heart url",
                "https://www.gstatic.com/android/keyboard/emojikitchen/"
                + "20250130/u2764-ufe0f/u2764-ufe0f_u1f600.png",
                Core.kitchenUrl(0, 1));
        eq("kitchen url order-free", Core.kitchenUrl(0, 1),
                Core.kitchenUrl(1, 0));
        ok("kitchen fire+fire mixes", Core.kitchenUrl(2, 2) != null);
        ok("kitchen heart+cake no mix", Core.kitchenUrl(1, 17) == null);
        ok("kitchen thumbs self no mix", Core.kitchenUrl(12, 12) == null);
        ok("kitchen out of range", Core.kitchenUrl(0, 60) == null
                && Core.kitchenUrl(-1, 0) == null);
        int mixCount = 0;
        for (int i = 0; i < 60; i++)
            for (int j = i; j < 60; j++)
                if (Core.kitchenUrl(i, j) != null) mixCount++;
        ok("kitchen pair recount", mixCount == 1794);

        // Voice accuracy (v3.8): bias words, best result, cleanup.
        java.util.Map<String, Integer> learned =
                new java.util.LinkedHashMap<>();
        learned.put("বন্ধু", 9); learned.put("খাগড়াছড়ি", 5);
        learned.put("x", 99);
        java.util.List<String> bias = Core.voiceBiasWords(0, learned);
        ok("voice bias has place", bias.contains("খাগড়াছড়ি"));
        ok("voice bias has learned", bias.contains("বন্ধু"));
        ok("voice bias dedup", bias.indexOf("খাগড়াছড়ি")
                == bias.lastIndexOf("খাগড়াছড়ি"));
        ok("voice bias skips tiny", !bias.contains("x"));
        ok("voice bias en", Core.voiceBiasWords(2, null)
                .contains("Khagrachari"));
        eq("voice language bn", "bn-BD", Core.voiceLanguage(0));
        eq("voice language avro", "bn-BD", Core.voiceLanguage(1));
        eq("voice language en", "en-US", Core.voiceLanguage(2));
        eq("voice best by score", "second",
                Core.bestVoiceResult(
                    java.util.Arrays.asList("first", "second"),
                    new float[]{0.4f, 0.9f}));
        eq("voice best first no scores", "first",
                Core.bestVoiceResult(
                    java.util.Arrays.asList("", "first", "second"),
                    null));
        eq("voice clean spaces", "hello world.",
                Core.cleanVoiceResult("  hello   world . ", 2, false));
        eq("voice clean capital", "Hello world",
                Core.cleanVoiceResult("hello world", 2, true));
        eq("voice clean bn", "কেমন আছো।",
                Core.cleanVoiceResult("কেমন  আছো ।", 0, true));

        System.out.println("JVM harness: " + pass + " passed, " + fail + " failed"
                + " (bn words=" + Words.BENGALI.length
                + ", en words=" + Words.ENGLISH.length + ")");
        if (fail > 0) System.exit(1);
    }
    static boolean contains(String[] arr, String s) {
        for (String a : arr) if (a.equals(s)) return true;
        return false;
    }
}
