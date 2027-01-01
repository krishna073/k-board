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
        List<String> s2 = Core.suggest(Words.ENGLISH, "tha", 3);
        ok("suggest tha", s2.contains("thank") || s2.contains("that") || s2.contains("than"));
        ok("suggest empty prefix", Core.suggest(Words.ENGLISH, "", 3).isEmpty());
        ok("suggest max", Core.suggest(Words.ENGLISH, "t", 3).size() <= 3);
        ok("suggest no exact", !Core.suggest(Words.ENGLISH, "the", 5).contains("the"));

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
