package com.krishna.kboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pure-Java logic: Avro transliteration, kar mapping, suggestions, clipboard. */
public final class Core {
    private Core() {}

    // ---------- Avro phonetic ----------
    // Whole-word exceptions for very common words whose spelling is irregular.
    private static final Map<String, String> EXCEPTIONS = new LinkedHashMap<>();
    static {
        EXCEPTIONS.put("dhonnobad", "ধন্যবাদ");
        EXCEPTIONS.put("bhalo", "ভালো");
        EXCEPTIONS.put("acho", "আছো");
        EXCEPTIONS.put("kemon", "কেমন");
        EXCEPTIONS.put("keno", "কেন");
        EXCEPTIONS.put("jabo", "যাবো");
        EXCEPTIONS.put("khabo", "খাবো");
        EXCEPTIONS.put("hobo", "হবো");
        EXCEPTIONS.put("bolbo", "বলবো");
        EXCEPTIONS.put("korbo", "করবো");
        EXCEPTIONS.put("dekhbo", "দেখবো");
        EXCEPTIONS.put("shunbo", "শুনবো");
        EXCEPTIONS.put("janbo", "জানবো");
        EXCEPTIONS.put("parbo", "পারবো");
        EXCEPTIONS.put("lagbo", "লাগবো");
        EXCEPTIONS.put("thakbo", "থাকবো");
        EXCEPTIONS.put("ashbo", "আসবো");
        EXCEPTIONS.put("asbo", "আসবো");
        EXCEPTIONS.put("gelo", "গেলো");
        EXCEPTIONS.put("elo", "এলো");
        EXCEPTIONS.put("holo", "হলো");
        EXCEPTIONS.put("chilo", "ছিলো");
        EXCEPTIONS.put("koro", "করো");
        EXCEPTIONS.put("bolo", "বলো");
        EXCEPTIONS.put("shono", "শোনো");
        EXCEPTIONS.put("dekho", "দেখো");
        EXCEPTIONS.put("jano", "জানো");
        EXCEPTIONS.put("mano", "মানো");
        EXCEPTIONS.put("cholo", "চলো");
        EXCEPTIONS.put("bosho", "বসো");
        EXCEPTIONS.put("khelo", "খেলো");
        EXCEPTIONS.put("poro", "পড়ো");
        EXCEPTIONS.put("lekho", "লেখো");
        EXCEPTIONS.put("shekho", "শেখো");
        EXCEPTIONS.put("bhalobasha", "ভালোবাসা");
        EXCEPTIONS.put("bhalobashi", "ভালোবাসি");
        EXCEPTIONS.put("shubho", "শুভ");
        EXCEPTIONS.put("shokal", "সকাল");
        EXCEPTIONS.put("shondha", "সন্ধ্যা");
        EXCEPTIONS.put("shondhya", "সন্ধ্যা");
        EXCEPTIONS.put("shoptaho", "সপ্তাহ");
        EXCEPTIONS.put("shomoy", "সময়");
        EXCEPTIONS.put("shob", "সব");
        EXCEPTIONS.put("shobai", "সবাই");
        EXCEPTIONS.put("shundor", "সুন্দর");
        EXCEPTIONS.put("shanti", "শান্তি");
        EXCEPTIONS.put("shohor", "শহর");
        EXCEPTIONS.put("shongshar", "সংসার");
        EXCEPTIONS.put("shongbad", "সংবাদ");
        EXCEPTIONS.put("shongge", "সঙ্গে");
        EXCEPTIONS.put("shathe", "সাথে");
        EXCEPTIONS.put("shuru", "শুরু");
        EXCEPTIONS.put("shesh", "শেষ");
        EXCEPTIONS.put("shikha", "শিক্ষা");
        EXCEPTIONS.put("shikkha", "শিক্ষা");
        EXCEPTIONS.put("shikkhok", "শিক্ষক");
        EXCEPTIONS.put("shishyo", "শিষ্য");
        EXCEPTIONS.put("bishoy", "বিষয়");
        EXCEPTIONS.put("bishesh", "বিশেষ");
        EXCEPTIONS.put("bishash", "বিশ্বাস");
        EXCEPTIONS.put("bishwas", "বিশ্বাস");
        EXCEPTIONS.put("krishna", "কৃষ্ণ");
        EXCEPTIONS.put("krishi", "কৃষি");
        EXCEPTIONS.put("prithibi", "পৃথিবী");
        EXCEPTIONS.put("hritoy", "হৃদয়");
        EXCEPTIONS.put("hridoy", "হৃদয়");
        EXCEPTIONS.put("chokh", "চোখ");
        EXCEPTIONS.put("mukh", "মুখ");
        EXCEPTIONS.put("sukh", "সুখ");
        EXCEPTIONS.put("dukh", "দুঃখ");
        EXCEPTIONS.put("dukkho", "দুঃখ");
        EXCEPTIONS.put("bondu", "বন্ধু");
        EXCEPTIONS.put("bondhu", "বন্ধু");
        EXCEPTIONS.put("shongi", "সঙ্গী");
        EXCEPTIONS.put("ongko", "অংক");
        EXCEPTIONS.put("rong", "রং");
        EXCEPTIONS.put("shong", "সং");
        EXCEPTIONS.put("bangladesh", "বাংলাদেশ");
        EXCEPTIONS.put("khagrachari", "খাগড়াছড়ি");
        EXCEPTIONS.put("rangamati", "রাঙামাটি");
        EXCEPTIONS.put("chattogram", "চট্টগ্রাম");
        EXCEPTIONS.put("dhaka", "ঢাকা");
        EXCEPTIONS.put("kolkata", "কলকাতা");
        EXCEPTIONS.put("india", "ইন্ডিয়া");
        EXCEPTIONS.put("bharat", "ভারত");
        EXCEPTIONS.put("allah", "আল্লাহ");
        EXCEPTIONS.put("bismillah", "বিসমিল্লাহ");
        EXCEPTIONS.put("inshaallah", "ইনশাআল্লাহ");
        EXCEPTIONS.put("alhamdulillah", "আলহামদুলিল্লাহ");
        EXCEPTIONS.put("assalamu", "আসসালামু");
        EXCEPTIONS.put("alaikum", "আলাইকুম");
        EXCEPTIONS.put("namaskar", "নমস্কার");
        EXCEPTIONS.put("shubhechha", "শুভেচ্ছা");
        EXCEPTIONS.put("shubheccha", "শুভেচ্ছা");
        EXCEPTIONS.put("abhinandan", "অভিনন্দন");
        EXCEPTIONS.put("ovinondon", "অভিনন্দন");
        EXCEPTIONS.put("apni", "আপনি");
        EXCEPTIONS.put("lagbe", "লাগবে");
        EXCEPTIONS.put("purono", "পুরনো");
        EXCEPTIONS.put("bodo", "বড়");
        EXCEPTIONS.put("choto", "ছোট");
        EXCEPTIONS.put("rod", "রোদ");
        EXCEPTIONS.put("kothay", "কোথায়");
        EXCEPTIONS.put("sotti", "সত্যি");
        EXCEPTIONS.put("mithya", "মিথ্যা");
        EXCEPTIONS.put("ghonta", "ঘণ্টা");
        EXCEPTIONS.put("angti", "আংটি");
        EXCEPTIONS.put("chandra", "চন্দ্র");
        EXCEPTIONS.put("chay", "চায়");
        EXCEPTIONS.put("boi", "বই");
        EXCEPTIONS.put("school", "স্কুল");
        EXCEPTIONS.put("train", "ট্রেন");
        EXCEPTIONS.put("minute", "মিনিট");
        EXCEPTIONS.put("passport", "পাসপোর্ট");
        EXCEPTIONS.put("slot", "স্লট");
        EXCEPTIONS.put("porikkha", "পরীক্ষা");
        EXCEPTIONS.put("bissho", "বিশ্ব");
        EXCEPTIONS.put("brishti", "বৃষ্টি");
        EXCEPTIONS.put("nodi", "নদী");
        EXCEPTIONS.put("shorir", "শরীর");
        EXCEPTIONS.put("jibon", "জীবন");
        EXCEPTIONS.put("taka", "টাকা");
        EXCEPTIONS.put("dokan", "দোকান");
        EXCEPTIONS.put("sona", "সোনা");
        EXCEPTIONS.put("shona", "সোনা");
        EXCEPTIONS.put("cha", "চা");
        EXCEPTIONS.put("bari", "বাড়ি");
        EXCEPTIONS.put("gadi", "গাড়ি");
        EXCEPTIONS.put("biral", "বিড়াল");
        EXCEPTIONS.put("pahad", "পাহাড়");
        EXCEPTIONS.put("thik", "ঠিক");
        EXCEPTIONS.put("bazar", "বাজার");

    }

    // Consonant tokens (longest first when matching).
    private static final String[][] CONS = {
        {"ksh", "ক্ষ"}, {"gy", "জ্ঞ"},
        {"kh", "খ"}, {"gh", "ঘ"}, {"ch", "ছ"}, {"jh", "ঝ"},
        {"Th", "ঠ"}, {"Dh", "ঢ"}, {"th", "থ"}, {"dh", "ধ"},
        {"ph", "ফ"}, {"bh", "ভ"}, {"sh", "শ"}, {"Sh", "ষ"},
        {"Rh", "ঢ়"},
        {"k", "ক"}, {"g", "গ"}, {"c", "চ"}, {"j", "জ"},
        {"T", "ট"}, {"D", "ড"}, {"N", "ণ"}, {"t", "ত"}, {"d", "দ"},
        {"n", "ন"}, {"p", "প"}, {"f", "ফ"}, {"b", "ব"}, {"v", "ভ"},
        {"m", "ম"}, {"z", "য"}, {"Y", "য"}, {"y", "য়"}, {"r", "র"},
        {"l", "ল"}, {"S", "ষ"}, {"s", "স"}, {"h", "হ"}, {"R", "ড়"},
        {"q", "ক"}, {"x", "ক্স"}, {"w", "ওয়"},
    };
    // Vowel tokens: {latin, independent, kar sign after consonant}
    private static final String[][] VOWELS = {
        {"rri", "ঋ", "ৃ"}, {"oi", "ঐ", "ৈ"}, {"ou", "ঔ", "ৌ"},
        {"aa", "আ", "া"}, {"ii", "ঈ", "ী"}, {"uu", "ঊ", "ূ"},
        {"a", "আ", "া"}, {"i", "ই", "ি"}, {"I", "ঈ", "ী"},
        {"u", "উ", "ু"}, {"U", "ঊ", "ূ"}, {"e", "এ", "ে"},
        {"O", "ও", "ো"}, {"o", "অ", ""},
    };

    private static String[] match(String[][] table, String s, int i) {
        String[] best = null;
        for (String[] row : table) {
            String tok = row[0];
            if (s.startsWith(tok, i) && (best == null || tok.length() > best[0].length()))
                best = row;
        }
        return best;
    }

    /** Transliterate one Latin word (no spaces) to Bengali, Avro style. */
    public static String avro(String latin) {
        if (latin == null || latin.isEmpty()) return "";
        String lower = latin.toLowerCase();
        String ex = EXCEPTIONS.get(lower);
        if (ex != null && latin.equals(lower)) return ex;
        StringBuilder out = new StringBuilder();
        boolean lastCons = false;   // previous output can take a kar / hasanta
        int i = 0;
        while (i < latin.length()) {
            char ch = latin.charAt(i);
            if (ch >= '0' && ch <= '9') {
                out.append("০১২৩৪৫৬৭৮৯".charAt(ch - '0'));
                lastCons = false; i++; continue;
            }
            if (latin.startsWith("ng", i) && out.length() > 0
                    && (i + 2 >= latin.length()
                        || "bcdfghjklmnpqrstvwxyzBCDFGHJKLMNPQRSTVWXYZ".indexOf(latin.charAt(i + 2)) >= 0)) {
                out.append('ং'); lastCons = false; i += 2; continue;
            }
            if (latin.startsWith("Ng", i) || latin.startsWith("NG", i)) {
                if (lastCons) out.append('্');
                out.append('ঙ'); lastCons = true; i += 2; continue;
            }
            if (ch == ':') { out.append('ঃ'); lastCons = false; i++; continue; }
            if (ch == '^') { out.append('ঁ'); lastCons = false; i++; continue; }
            if (ch == '`') { out.append('্'); lastCons = false; i++; continue; }
            String[] v = match(VOWELS, latin, i);
            String[] c = match(CONS, latin, i);
            // Prefer the longer token; vowel wins ties only if it is longer.
            if (v != null && (c == null || v[0].length() > c[0].length())) {
                out.append(lastCons ? v[2] : v[1]);
                lastCons = false;
                i += v[0].length();
                continue;
            }
            if (c != null) {
                if (lastCons) out.append('্');
                out.append(c[1]);
                lastCons = true;
                i += c[0].length();
                continue;
            }
            // Unknown character: pass through.
            out.append(ch);
            lastCons = false;
            i++;
        }
        return out.toString();
    }

    // ---------- Bengali layout kar mapping ----------
    private static final Map<String, String> KAR = new LinkedHashMap<>();
    static {
        KAR.put("অ", ""); KAR.put("আ", "া"); KAR.put("ই", "ি"); KAR.put("ঈ", "ী");
        KAR.put("উ", "ু"); KAR.put("ঊ", "ূ"); KAR.put("ঋ", "ৃ"); KAR.put("এ", "ে");
        KAR.put("ঐ", "ৈ"); KAR.put("ও", "ো"); KAR.put("ঔ", "ৌ");
    }
    public static String karFor(String vowel) {
        String k = KAR.get(vowel);
        return k == null ? vowel : k;
    }
    /** Compose consonant + vowel key press the way the Bengali layout does. */
    public static String composeBn(String consonant, String vowel) {
        return consonant + karFor(vowel);
    }
    public static String conjunct(String a, String b) { return a + "্" + b; }

    // ---------- Bengali kar-row state (Gboard-style) ----------
    public static final String[] BN_VOWELS =
            {"অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"};
    /** Row 5, Gboard-exact (v2.2): স হ ড় ঢ় য় ৎ ং ক্ষ ্, then delete.
     *  ঃ moved to long-press of ং (with ঁ), so nothing is lost. */
    public static final String[] BN_ROW5 =
            {"স", "হ", "ড়", "ঢ়", "য়", "ৎ", "ং", "ক্ষ", "্"};
    private static final String BN_CONSONANTS =
            "কখগঘঙচছজঝঞটঠডঢণতথদধনপফবভমযরলশষসহ";
    private static final String[] KAR_SIGNS =
            {"", "া", "ি", "ী", "ু", "ূ", "ে", "ৈ", "ো", "ৌ"};

    /** True if this typed unit can take a kar (shows the kar row). */
    public static boolean isKarBase(String text) {
        if (text == null || text.isEmpty()) return false;
        if (text.equals("ড়") || text.equals("ঢ়") || text.equals("য়")
                || text.equals("ক্ষ")) return true;
        if (text.length() == 1) return BN_CONSONANTS.contains(text);
        // Conjuncts (ক্ত, স্ত, জ্ঞ, শ্র…): hasanta inside, consonant at end.
        return text.contains("্")
                && BN_CONSONANTS.contains(text.substring(text.length() - 1));
    }

    /** Kar row for a base: ক কা কি কী কু কূ কে কৈ কো কৌ (কৃ is long-press কু). */
    public static String[] karForms(String base) {
        String[] out = new String[KAR_SIGNS.length];
        for (int i = 0; i < KAR_SIGNS.length; i++) out[i] = base + KAR_SIGNS[i];
        return out;
    }
    public static String karRiForm(String base) { return base + "ৃ"; }

    /** Tracks whether the top row shows vowels or a consonant's kar forms. */
    public static final class BnKarState {
        private String base;           // consonant whose kar row is shown
        private String hasantaPrefix;  // non-null after ্, awaiting next consonant

        public String base() { return base; }
        public boolean karActive() { return base != null; }
        /** Gboard-style: while a consonant's kar row shows, the র key itself
         *  becomes ্য (য-ফলা) — one tap inserts it (জন + ্য = জন্য).
         *  Space/punctuation/reset returns the key to র. */
        public String raKeyLabel() { return base != null ? "্য" : "র"; }
        public String[] topRow() {
            return base != null ? karForms(base) : BN_VOWELS.clone();
        }
        /** A normal character was committed (letter, vowel, sign, punct…). */
        public void onTyped(String text) {
            if (hasantaPrefix != null && isKarBase(text)) {
                base = hasantaPrefix + text;
                hasantaPrefix = null;
            } else if (isKarBase(text)) {
                base = text;
                hasantaPrefix = null;
            } else {
                reset();
            }
        }
        /** Hasanta committed: next consonant joins into a conjunct base. */
        public void onHasanta() {
            hasantaPrefix = base != null ? base + "্" : "";
            base = null;
        }
        /** A kar form (or conjunct alternate) replaced the base. */
        public void onReplaced(String newText) {
            base = isKarBase(newText) ? newText : null;
            hasantaPrefix = null;
            // After choosing a kar form the row returns to vowels, unless the
            // replacement itself is a bare conjunct still awaiting a kar.
            if (newText != null && newText.length() > 0
                    && "ািীুূৃেৈোৌ".contains(newText.substring(newText.length() - 1)))
                base = null;
        }
        public void reset() { base = null; hasantaPrefix = null; }
    }

    // Long-press alternates for Bengali keys.
    private static final Map<String, String[]> ALTS = new LinkedHashMap<>();
    static {
        ALTS.put("অ", new String[]{"্", "ং", "ঃ", "ঁ"});
        ALTS.put("আ", new String[]{"া"});
        ALTS.put("ই", new String[]{"ি"});
        ALTS.put("ঈ", new String[]{"ী"});
        ALTS.put("উ", new String[]{"ু"});
        ALTS.put("ঊ", new String[]{"ূ"});
        ALTS.put("এ", new String[]{"ে"});
        ALTS.put("ঐ", new String[]{"ৈ"});
        ALTS.put("ও", new String[]{"ো"});
        ALTS.put("ঔ", new String[]{"ৌ"});
        // Common conjuncts on long-press, e.g. স -> স্ত স্থ স্ন স্ম স্ব স্র.
        // From the kar row they replace the base (স -> স্থ); from the letter
        // rows they insert (অব + স্থ = অবস্থ, then kar row gives স্থা).
        ALTS.put("ক", new String[]{"ক্ষ", "ক্ক", "ক্ত", "ক্র", "ক্ল", "ক্য"});
        ALTS.put("গ", new String[]{"জ্ঞ", "গ্র", "গ্ল", "গ্ধ"});
        ALTS.put("ঘ", new String[]{"ঘ্র"});
        ALTS.put("ঙ", new String[]{"ঙ্ক", "ঙ্গ"});
        ALTS.put("চ", new String[]{"চ্চ", "চ্ছ"});
        ALTS.put("জ", new String[]{"জ্জ", "জ্ঞ", "জ্ব"});
        ALTS.put("ঞ", new String[]{"ঞ্চ", "ঞ্জ"});
        ALTS.put("ট", new String[]{"ট্ট"});
        ALTS.put("ড", new String[]{"ড়", "ড্র"});
        ALTS.put("ঢ", new String[]{"ঢ়"});
        ALTS.put("ণ", new String[]{"ণ্ড", "ণ্ট", "ণ্ঠ"});
        ALTS.put("ত", new String[]{"ত্ত", "ত্র", "ত্ব", "ৎ"});
        ALTS.put("দ", new String[]{"দ্দ", "দ্র", "দ্ব"});
        ALTS.put("ধ", new String[]{"ধ্র", "ধ্ব"});
        ALTS.put("ন", new String[]{"ন্ত", "ন্দ", "ন্ন", "ন্ম", "ন্ব"});
        ALTS.put("প", new String[]{"প্র", "প্ল", "প্প"});
        // Fola forms (hasanta + consonant) insert after the previous letter:
        // জন + ্য = জন্য. র long-press gives ্য first, like Gboard.
        ALTS.put("ব", new String[]{"্ব", "ব্র", "ব্ল"});
        ALTS.put("ভ", new String[]{"ভ্র"});
        ALTS.put("ম", new String[]{"্ম", "ম্প", "ম্ব"});
        ALTS.put("য", new String[]{"্য", "য়"});
        ALTS.put("র", new String[]{"্য", "্র", "র্ক", "র্গ", "র্ত", "র্ম"});
        ALTS.put("ল", new String[]{"্ল", "ল্ল"});
        ALTS.put("শ", new String[]{"শ্র", "শ্ব", "শ্ম", "শ্ল"});
        ALTS.put("ষ", new String[]{"ষ্ট", "ষ্ঠ", "ষ্ণ"});
        ALTS.put("স", new String[]{"স্ত", "স্থ", "স্ন", "স্ম", "স্ব", "স্র"});
        ALTS.put("হ", new String[]{"হ্ম", "হ্র", "হ্ল"});
        // ঃ sits on ং long-press since v2.2 (ক্ষ took its key);
        // ঃ is the middle/default alternate, ঁ and ঙ beside it.
        ALTS.put("ং", new String[]{"ঁ", "ঃ", "ঙ"});
        ALTS.put("ঃ", new String[]{"ঁ"});
        ALTS.put("ৎ", new String[]{"ত"});
        ALTS.put("ক্ষ", new String[]{"জ্ঞ", "ত্র"});
        // Symbols-page long-press extras (v1.8, Gboard-style page 2).
        ALTS.put("$", new String[]{"£", "€", "¥", "৳"});
        ALTS.put("৳", new String[]{"$", "£", "€", "¥"});
        ALTS.put("%", new String[]{"÷", "‰"});
        ALTS.put("~", new String[]{"≈"});
        ALTS.put("`", new String[]{"´"});
        ALTS.put("|", new String[]{"¦"});
        ALTS.put("•", new String[]{"·", "©", "®", "™", "✓"});
        ALTS.put("^", new String[]{"√", "π"});
        ALTS.put("°", new String[]{"Δ", "¶"});
        ALTS.put("=", new String[]{"≠", "≈"});
        ALTS.put("<", new String[]{"≤", "«"});
        ALTS.put(">", new String[]{"≥", "»"});
        ALTS.put("-", new String[]{"–", "—", "•"});
        ALTS.put(".", new String[]{"…", "•"});
        // v1.9: page 2 became Gboard's number pad, so the old page-2
        // signs live on long-press of related symbols-page keys.
        ALTS.put("(", new String[]{"[", "{", "<"});
        ALTS.put(")", new String[]{"]", "}", ">"});
        ALTS.put("/", new String[]{"\\", "|"});
        ALTS.put("_", new String[]{"~", "`", "^", "°"});
        ALTS.put("&", new String[]{"•"});
        ALTS.put("+", new String[]{"="});
        ALTS.put("।", new String[]{"॥", "…"});
    }
    public static String[] alternatesFor(String key) {
        String[] a = ALTS.get(key);
        return a == null ? new String[0] : a;
    }

    // ---------- Symbols pages (v1.8, matching Gboard) ----------
    // Page 1, English/Avro: digits / @ # $ _ & - + ( ) / /
    // =\< * " ' : ; ! ? delete / ABC , 12/34 space . enter
    public static final String[] SYM1_ROW2_EN =
            {"@", "#", "$", "_", "&", "-", "+", "(", ")", "/"};
    // Page 1, Bengali: Bengali digits, taka sign instead of $, rest mirrors.
    public static final String[] SYM1_ROW2_BN =
            {"@", "#", "৳", "_", "&", "-", "+", "(", ")", "/"};
    public static final String[] SYM1_ROW3 =
            {"*", "\"", "'", ":", ";", "!", "?"};
    // Page 2 is Gboard's number pad (v1.9, demo-exact v2.1), opened by =\< or 12/34:
    // left strip + - * /, grid 1 2 3 % / 4 5 6 space / 7 8 9 delete,
    // bottom ABC , !?# 0 = . enter. Bengali digits mirror it.
    public static final String[] NUMPAD_LEFT = {"+", "-", "*", "/"};
    public static final String[][] NUMPAD_GRID_EN = {
            {"1", "2", "3", "%"}, {"4", "5", "6", "␣"}, {"7", "8", "9", "⌫"}};
    public static final String[][] NUMPAD_GRID_BN = {
            {"১", "২", "৩", "%"}, {"৪", "৫", "৬", "␣"}, {"৭", "৮", "৯", "⌫"}};

    // ---------- Touch sensitivity (v2.1) ----------
    // Level 1..5 (default 4, middle-high): higher = larger effective
    // touch area into the gaps, shorter long-press delay, smaller
    // swipe threshold; lower = fewer accidental presses.
    public static int clampSensitivity(int level) {
        return Math.max(1, Math.min(5, level));
    }
    public static int longPressDelayMs(int level) {
        return new int[]{520, 450, 380, 300, 220}[clampSensitivity(level) - 1];
    }
    public static float hitExpandDp(int level) {
        return new float[]{0f, 2f, 4f, 6f, 9f}[clampSensitivity(level) - 1];
    }
    public static float swipeThresholdDp(int level) {
        return new float[]{34f, 28f, 22f, 16f, 12f}[clampSensitivity(level) - 1];
    }

    // ---------- Toolbar / voice / GIF (v1.5) ----------
    // Toolbar slots (v2.2: drawn as filled white icons, Gboard-style).
    public static final String[] TOOLBAR =
            {"menu", "emoji", "GIF", "sparkle", "clipboard", "settings", "voice"};
    /** Toolbar shows when there are no suggestions, or when forced via \u25A6. */
    public static boolean showToolbar(int suggestionCount, boolean forced) {
        return forced || suggestionCount <= 0;
    }
    /** Voice language: Bengali layouts bn-BD, English en-US. Mode: 0 BN,1 Avro,2 EN. */
    public static String voiceLanguage(int mode) {
        return mode == 2 ? "en-US" : "bn-BD";
    }
    /** GifSnap GIF search URL (public API, no key). v1.9 replaced
     *  Openverse: its anonymous search quota is 10/day per IP and
     *  1/min on shared networks, so on mobile-carrier NAT addresses
     *  every search was throttled (HTTP 429) even when online.
     *  GifSnap was verified live: search returns reaction GIFs and
     *  the .gif files download directly. */
    public static String gifSearchUrl(String query) {
        String q = query == null ? "" : query.trim();
        StringBuilder enc = new StringBuilder();
        for (byte b : q.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.')
                enc.append((char) c);
            else enc.append('%').append(String.format("%02X", c));
        }
        return "https://gifsnap.com/api/v1/gifs/search?q=" + enc
                + "&page=1&limit=50";
    }
    /** Extract direct .gif URLs from a GifSnap JSON response
     *  (data[].url; .webp entries are skipped, previews ignored). */
    public static List<String> parseGifUrls(String json) {
        List<String> out = new ArrayList<>();
        if (json == null) return out;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\"url\"\\s*:\\s*\"(https?://[^\"]+)\"")
                .matcher(json.replace("\\/", "/"));
        while (m.find()) {
            String u = m.group(1).replace("\\/", "/");
            String low = u.toLowerCase();
            int q = low.indexOf('?');
            String path = q >= 0 ? low.substring(0, q) : low;
            if (path.endsWith(".gif") && !out.contains(u)) out.add(u);
            if (out.size() >= 24) break;
        }
        return out;
    }

    // ---------- Suggestions ----------
    public static List<String> suggest(String[] words, String prefix, int max) {
        List<String> out = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) return out;
        String p = prefix.toLowerCase();
        for (String w : words) {
            if (w.toLowerCase().startsWith(p) && !w.equalsIgnoreCase(prefix)) {
                out.add(w);
                if (out.size() >= max) break;
            }
        }
        return out;
    }

    // ---------- Clipboard store (pure logic) ----------
    public static final class ClipboardStore {
        public static final int MAX = 20;
        private final List<String> items = new ArrayList<>();
        public ClipboardStore() {}
        public ClipboardStore(String serialized) {
            if (serialized != null && !serialized.isEmpty())
                for (String s : serialized.split("\u0001", -1))
                    if (!s.isEmpty()) items.add(s);
        }
        public void add(String text) {
            if (text == null) return;
            // Keep the copied text exactly as copied (v2.3): trimming
            // silently changed pasted text, and the old 2000-char cap
            // silently cut long copies in half.
            if (text.trim().isEmpty()) return;
            String t = text;
            if (t.length() > 20000) t = t.substring(0, 20000);
            items.remove(t);
            items.add(0, t);
            while (items.size() > MAX) items.remove(items.size() - 1);
        }
        public List<String> items() { return new ArrayList<>(items); }
        public void remove(String text) { items.remove(text); }
        public void clear() { items.clear(); }
        public String serialize() {
            StringBuilder sb = new StringBuilder();
            for (String s : items) {
                if (sb.length() > 0) sb.append('\u0001');
                sb.append(s.replace("\u0001", " "));
            }
            return sb.toString();
        }
    }
}
