package com.krishna.kboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Pure-Java logic: Avro transliteration, kar mapping, suggestions, clipboard. */
public final class Core {
    private Core() {}

    /** Time-of-day greeting for the settings page (v3.0).
     *  05-11 morning, 12-16 afternoon, 17-20 evening, else night. */
    public static String greetingForHour(int hour) {
        int h = ((hour % 24) + 24) % 24;
        if (h >= 5 && h < 12) return "Good morning";
        if (h >= 12 && h < 17) return "Good afternoon";
        if (h >= 17 && h < 21) return "Good evening";
        return "Good night";
    }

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
        /** The র key always stays র (v3.3 fix: it used to become ্য
         *  after a consonant, which broke words like জুম). */
        public String raKeyLabel() { return "র"; }
        /** Gboard-style: while a consonant's kar row shows, the ক্ষ key
         *  itself becomes ্য (য-ফলা) — one tap inserts it (জন + ্য = জন্য).
         *  Space/punctuation/reset returns the key to ক্ষ, whose tap then
         *  gives ক্ষ with its kar row as before. */
        public String kshaKeyLabel() { return base != null ? "্য" : "ক্ষ"; }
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

    /** Voice accuracy hints (v3.8): common names/places Krishna
     *  says often, plus his most-learned words, as recognizer
     *  biasing strings so those words are heard right. Capped
     *  and de-duplicated. The hints travel with the recognition
     *  request to Android's speech service, the same place the
     *  audio itself goes; K Board sends them nowhere else. */
    public static java.util.List<String> voiceBiasWords(
            int mode, java.util.Map<String, Integer> learned) {
        String[] base = mode == 2
            ? new String[]{"Krishna", "Khagrachari", "Rangamati",
                "Chattogram", "Dhaka", "Bangladesh", "HillTrack",
                "Kolkata", "Mayapur", "Puri"}
            : new String[]{"খাগড়াছড়ি", "কৃষ্ণ", "রাঙামাটি",
                "চট্টগ্রাম", "ঢাকা", "বাংলাদেশ", "সাতকানিয়া",
                "স্বর্ণরুপ", "হিলট্র্যাক", "কলকাতা", "মায়াপুর", "পুরী"};
        java.util.LinkedHashSet<String> out =
                new java.util.LinkedHashSet<>();
        for (String w : base) out.add(w);
        if (learned != null) {
            java.util.List<java.util.Map.Entry<String, Integer>> es =
                    new java.util.ArrayList<>(learned.entrySet());
            es.sort((a, b) -> b.getValue() - a.getValue());
            for (java.util.Map.Entry<String, Integer> e : es) {
                if (out.size() >= 50) break;
                String w = e.getKey() == null ? "" : e.getKey().trim();
                if (w.length() >= 2 && w.length() <= 32) out.add(w);
            }
        }
        return new java.util.ArrayList<>(out);
    }

    /** Pick the recognizer's best alternative (v3.8): highest
     *  confidence score when scores are provided, else the
     *  first non-empty result. */
    public static String bestVoiceResult(
            java.util.List<String> results, float[] scores) {
        if (results == null) return null;
        String best = null;
        float bestScore = -1f;
        for (int i = 0; i < results.size(); i++) {
            String r = results.get(i);
            if (r == null || r.trim().isEmpty()) continue;
            float s = scores != null && i < scores.length
                    ? scores[i] : (best == null ? 0f : -1f);
            if (best == null || s > bestScore) {
                best = r; bestScore = s;
            }
        }
        return best;
    }

    /** Light cleanup of a voice result (v3.8): collapse extra
     *  spaces, no space before punctuation, and in English a
     *  capital letter at a sentence start. */
    public static String cleanVoiceResult(String text, int mode,
                                          boolean sentenceStart) {
        if (text == null) return "";
        String s = text.replaceAll("\\s+", " ").trim();
        s = s.replaceAll("\\s+([,.!?;:।])", "$1");
        if (mode == 2 && sentenceStart && !s.isEmpty())
            s = Character.toUpperCase(s.charAt(0)) + s.substring(1);
        return s;
    }

    /** Voice session state (v3.4, Krishna's rule): one mic tap
     *  opens a window of at most 7 seconds. Inside the window
     *  the mic stays on — if the recognizer ends a phrase or
     *  times out, the service restarts it and keeps listening,
     *  and partial results type live as composing text. The
     *  session ends when the 7 seconds run out, when any other
     *  key is pressed, when the mic is tapped again, or when
     *  the keyboard closes. Pure logic, unit-tested with fake
     *  timestamps. */
    public static final class VoiceSession {
        public static final long WINDOW_MS = 7000;
        public static final int RESTART = 1, STOP = 0;
        private boolean active;
        private long startedAt;
        private int rounds;
        public void start(long now) {
            active = true; startedAt = now; rounds = 0;
        }
        public boolean isActive() { return active; }
        public void stop() { active = false; }
        /** Any other key/letter pressed: mic off at once. */
        public int onKeyPress() {
            active = false;
            return STOP;
        }
        /** Milliseconds left in the 7-second window (0 = over). */
        public long remainingMs(long now) {
            if (!active) return 0;
            return Math.max(0, startedAt + WINDOW_MS - now);
        }
        public boolean expired(long now) {
            return !active || now - startedAt >= WINDOW_MS;
        }
        /** Partial words are showing live; they never extend
         *  the window, and after it they are ignored. */
        public boolean onPartial(long now) {
            return active && !expired(now);
        }
        /** A phrase finished: keep listening inside the window. */
        public int onResult(boolean hasText, long now) {
            if (!active) return STOP;
            return decide(now);
        }
        /** Recognizer error: 6 = speech timeout, 7 = no match —
         *  both just mean it stopped early, so restart inside
         *  the window. Anything else (network, audio,
         *  permission) stops the session. */
        public int onError(int error, long now) {
            if (!active) return STOP;
            if (error != 6 && error != 7) { active = false; return STOP; }
            return decide(now);
        }
        private int decide(long now) {
            // Round cap only guards a recognizer error-loop;
            // 7s with a restart delay cannot reach it normally.
            if (expired(now) || ++rounds > 24) {
                active = false;
                return STOP;
            }
            return RESTART;
        }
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

    // ---------- Dictionary, next-word prediction, learning (v2.5) ----------
    /** Frequency-ordered dictionary (rank = position, commonest first).
     *  Bundled assets: ~55k Bengali + ~28k English words adapted from
     *  hermitdave/FrequencyWords (CC BY-SA 4.0); see README. The small
     *  curated Words lists are merged in front so hand-picked words
     *  (জন্য, অবস্থা, place names…) always rank well. */
    public static final class Dict {
        private final List<String> words = new ArrayList<>();
        private final List<String> lower = new ArrayList<>();
        private final Map<String, Integer> rank = new java.util.HashMap<>();
        // First-two-letters index (v3.6): with ~85k Bengali words
        // a full scan per keystroke is too slow; suggestions only
        // walk the bucket sharing the typed prefix.
        private final Map<String, List<Integer>> byPrefix =
                new java.util.HashMap<>();
        public Dict(String[] curated, List<String> assetWords) {
            if (curated != null) for (String w : curated) add(w);
            if (assetWords != null) for (String w : assetWords) add(w);
        }
        private void add(String w) {
            if (w == null) return;
            w = w.trim();
            if (w.isEmpty() || rank.containsKey(w)) return;
            rank.put(w, words.size());
            words.add(w);
            String lw = w.toLowerCase();
            lower.add(lw);
            String key = lw.substring(0, Math.min(2, lw.length()));
            List<Integer> bucket = byPrefix.get(key);
            if (bucket == null) {
                bucket = new ArrayList<>();
                byPrefix.put(key, bucket);
            }
            bucket.add(words.size() - 1);
        }
        public int size() { return words.size(); }
        public boolean contains(String w) { return rank.containsKey(w); }
        public int rankOf(String w) {
            Integer r = rank.get(w);
            return r == null ? Integer.MAX_VALUE : r;
        }
        /** Prefix matches in frequency order, learned words boosted.
         *  Scans in rank order and stops after collecting enough good
         *  candidates, so a keystroke never sorts the whole book. */
        public List<String> suggest(String prefix, UserDict user, int max) {
            List<String> out = new ArrayList<>();
            if (prefix == null || prefix.isEmpty() || max <= 0) return out;
            String p = prefix.toLowerCase();
            // Candidate pool: first static matches (best ranks) plus any
            // learned word with this prefix, wherever it ranks.
            Map<String, Double> score = new LinkedHashMap<>();
            int collected = 0;
            List<Integer> bucket = p.length() >= 2
                    ? byPrefix.get(p.substring(0, 2)) : null;
            if (bucket != null) {
                for (int i : bucket) {
                    if (collected >= 60) break;
                    String w = words.get(i);
                    if (w.length() > p.length()
                            && lower.get(i).startsWith(p)) {
                        score.put(w, -i / 1000.0);
                        collected++;
                    }
                }
            } else {
                for (int i = 0; i < words.size() && collected < 60; i++) {
                    String w = words.get(i);
                    if (w.length() > p.length()
                            && lower.get(i).startsWith(p)) {
                        score.put(w, -i / 1000.0);
                        collected++;
                    }
                }
            }
            if (user != null) {
                for (Map.Entry<String, Integer> e : user.counts().entrySet()) {
                    String w = e.getKey();
                    if (w.length() > p.length()
                            && w.toLowerCase().startsWith(p)
                            && !score.containsKey(w))
                        score.put(w, -rankOf(w) / 1000.0);
                }
                for (String w : new ArrayList<>(score.keySet()))
                    score.put(w, score.get(w) + user.count(w) * 10.0);
            }
            List<Map.Entry<String, Double>> cand =
                    new ArrayList<>(score.entrySet());
            cand.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            for (Map.Entry<String, Double> e : cand) {
                out.add(e.getKey());
                if (out.size() >= max) break;
            }
            return out;
        }
        /** Commonest words, for the start of a sentence. */
        public List<String> frequent(UserDict user, int max) {
            Map<String, Double> score = new LinkedHashMap<>();
            for (int i = 0; i < Math.min(words.size(), 40); i++)
                score.put(words.get(i), -i / 1000.0);
            if (user != null) {
                for (Map.Entry<String, Integer> e : user.counts().entrySet())
                    if (!score.containsKey(e.getKey()))
                        score.put(e.getKey(), -rankOf(e.getKey()) / 1000.0);
                for (String w : new ArrayList<>(score.keySet()))
                    score.put(w, score.get(w) + user.count(w) * 10.0);
            }
            List<Map.Entry<String, Double>> cand =
                    new ArrayList<>(score.entrySet());
            cand.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            List<String> out = new ArrayList<>();
            for (Map.Entry<String, Double> e : cand) {
                out.add(e.getKey());
                if (out.size() >= max) break;
            }
            return out;
        }
    }

    /** Static next-word table: prev -> likely next words, best first.
     *  Bengali pairs counted from Tatoeba sentences (CC BY 2.0 FR). */
    public static final class Bigrams {
        private final Map<String, List<String>> next =
                new java.util.HashMap<>();
        private int pairs = 0;
        public Bigrams(List<String> lines) {
            if (lines == null) return;
            for (String line : lines) {
                String[] p = line.split("\t");
                if (p.length < 2) continue;
                List<String> l = next.get(p[0]);
                if (l == null) { l = new ArrayList<>(); next.put(p[0], l); }
                if (l.size() < 8 && !l.contains(p[1])) { l.add(p[1]); pairs++; }
            }
        }
        public int pairCount() { return pairs; }
        public List<String> nextAfter(String prev) {
            List<String> l = prev == null ? null : next.get(prev);
            return l == null ? new ArrayList<>() : new ArrayList<>(l);
        }
    }

    /** What Krishna actually types, learned on the phone only.
     *  Word counts + word-pair counts, capped and pruned so the
     *  store stays small; serialised into SharedPreferences. */
    public static final class UserDict {
        static final int MAX_WORDS = 2000;
        static final int MAX_PAIRS = 3000;
        private final Map<String, Integer> counts = new LinkedHashMap<>();
        private final Map<String, Map<String, Integer>> pairs =
                new LinkedHashMap<>();
        public UserDict() {}
        public UserDict(String serialized) {
            if (serialized == null || serialized.isEmpty()) return;
            for (String line : serialized.split("\u0002", -1)) {
                if (line.isEmpty()) continue;
                String[] p = line.split("\t", -1);
                try {
                    if (p.length == 2)
                        counts.put(p[0], Integer.parseInt(p[1]));
                    else if (p.length == 3) {
                        Map<String, Integer> m = pairs.get(p[0]);
                        if (m == null) {
                            m = new LinkedHashMap<>();
                            pairs.put(p[0], m);
                        }
                        m.put(p[1], Integer.parseInt(p[2]));
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        public Map<String, Integer> counts() { return counts; }
        public int count(String w) {
            Integer c = counts.get(w);
            return c == null ? 0 : c;
        }
        public boolean knows(String w) { return counts.containsKey(w); }
        /** A finished word (space/punctuation/suggestion pick). New
         *  words join the personal dictionary automatically. */
        public void learn(String prev, String word) {
            if (word == null) return;
            word = word.trim();
            if (word.length() < 2 || word.length() > 32) return;
            if (word.indexOf('\t') >= 0 || word.indexOf('\u0002') >= 0)
                return;
            counts.put(word, count(word) + 1);
            if (prev != null && prev.trim().length() >= 2
                    && !prev.trim().equals(word)) {
                String p = prev.trim();
                Map<String, Integer> m = pairs.get(p);
                if (m == null) { m = new LinkedHashMap<>(); pairs.put(p, m); }
                Integer c = m.get(word);
                m.put(word, c == null ? 1 : c + 1);
            }
            prune();
        }
        private void prune() {
            while (counts.size() > MAX_WORDS) {
                String worst = null; int worstCount = Integer.MAX_VALUE;
                for (Map.Entry<String, Integer> e : counts.entrySet())
                    if (e.getValue() < worstCount) {
                        worstCount = e.getValue(); worst = e.getKey();
                    }
                if (worst == null) break;
                counts.remove(worst);
            }
            int total = 0;
            for (Map<String, Integer> m : pairs.values()) total += m.size();
            while (total > MAX_PAIRS) {
                String worstPrev = null, worstNext = null;
                int worstCount = Integer.MAX_VALUE;
                for (Map.Entry<String, Map<String, Integer>> e
                        : pairs.entrySet())
                    for (Map.Entry<String, Integer> n
                            : e.getValue().entrySet())
                        if (n.getValue() < worstCount) {
                            worstCount = n.getValue();
                            worstPrev = e.getKey(); worstNext = n.getKey();
                        }
                if (worstPrev == null) break;
                pairs.get(worstPrev).remove(worstNext);
                if (pairs.get(worstPrev).isEmpty()) pairs.remove(worstPrev);
                total--;
            }
        }
        /** Learned next words after prev, most-used first. */
        public List<String> learnedNext(String prev) {
            List<String> out = new ArrayList<>();
            Map<String, Integer> m = prev == null ? null : pairs.get(prev);
            if (m == null) return out;
            List<Map.Entry<String, Integer>> l =
                    new ArrayList<>(m.entrySet());
            l.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
            for (Map.Entry<String, Integer> e : l) out.add(e.getKey());
            return out;
        }
        public String serialize() {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> e : counts.entrySet()) {
                if (sb.length() > 0) sb.append('\u0002');
                sb.append(e.getKey()).append('\t').append(e.getValue());
            }
            for (Map.Entry<String, Map<String, Integer>> e
                    : pairs.entrySet())
                for (Map.Entry<String, Integer> n : e.getValue().entrySet()) {
                    if (sb.length() > 0) sb.append('\u0002');
                    sb.append(e.getKey()).append('\t').append(n.getKey())
                      .append('\t').append(n.getValue());
                }
            return sb.toString();
        }
    }

    /** Next-word prediction: learned pairs first, then the static
     *  bigram table, then frequent words to fill the strip. */
    public static List<String> predictNext(String prev, Dict dict,
            Bigrams bigrams, UserDict user, int max) {
        List<String> out = new ArrayList<>();
        // v3.0: nothing typed yet (no previous word) -> no
        // suggestions at all, clean toolbar like Gboard.
        if (max <= 0 || prev == null || prev.isEmpty()) return out;
        if (user != null)
            for (String w : user.learnedNext(prev))
                if (!out.contains(w) && !w.equals(prev)) out.add(w);
        if (bigrams != null)
            for (String w : bigrams.nextAfter(prev))
                if (!out.contains(w) && !w.equals(prev)) out.add(w);
        if (out.size() < max && dict != null)
            for (String w : dict.frequent(user, max + 2))
                if (!out.contains(w) && !w.equals(prev)) out.add(w);
        while (out.size() > max) out.remove(out.size() - 1);
        return out;
    }

    // ---------- English long-press edit actions (v2.5) ----------
    // Krishna's habit: long-press V to paste. C/X/A follow the same
    // pattern (copy / cut / select all) via editor actions.
    public static String enLongPressAlt(char c) {
        switch (Character.toLowerCase(c)) {
            case 'v': return "Paste";
            case 'c': return "Copy";
            case 'x': return "Cut";
            case 'a': return "Select all";
            default: return null;
        }
    }
    public static boolean isEditAction(String alt) {
        return "Paste".equals(alt) || "Copy".equals(alt)
                || "Cut".equals(alt) || "Select all".equals(alt);
    }

    // ---------- Autocorrect (v2.6) ----------
    // On space/punctuation the finished word is checked against the
    // dictionary and Krishna's learned words. Known words are never
    // touched. An unknown word is replaced only by a clearly-best
    // near neighbour (weighted edit distance: Bengali kar/sound
    // confusions and missing hasanta/nukta are cheap, neighbouring
    // keys medium, everything else full price) — when in doubt the
    // original stays, because a wrong "fix" is worse than none.
    private static final String[] BN_CONFUSIONS = {
        "িী", "ুূ", "েৈ", "োৌ", "ণন", "শষস", "জয", "বভ", "পফ",
        "কখ", "গঘ", "চছ", "টঠ", "তথ", "দধ", "ডঢ", "রড", "ংঙ",
        "ঃহ", "তৎ", "অআ", "ইঈ", "উঊ", "এঐ", "ওঔ", "নণ",
    };
    private static final String[] BN_KEY_ROWS = {
        "অআইঈউঊএঐওঔ", "কখগঘঙচছজঝঞ", "টঠডঢণতথদধন",
        "পফবভমযরলশষ", "সহ", "ািীুূেৈোৌ",
    };
    private static final String[] EN_KEY_ROWS = {
        "qwertyuiop", "asdfghjkl", "zxcvbnm",
    };

    private static boolean sameGroup(String[] groups, char a, char b) {
        for (String g : groups)
            if (g.indexOf(a) >= 0 && g.indexOf(b) >= 0) return true;
        return false;
    }
    private static boolean adjacentKey(String[] rows, char a, char b) {
        for (int r = 0; r < rows.length; r++) {
            int ca = rows[r].indexOf(a);
            if (ca < 0) continue;
            for (int r2 = Math.max(0, r - 1);
                 r2 <= Math.min(rows.length - 1, r + 1); r2++) {
                int cb = rows[r2].indexOf(b);
                if (cb >= 0 && Math.abs(cb - ca) <= 1) return true;
            }
        }
        return false;
    }
    private static double insertDeleteCost(char c) {
        if (c == '্' || c == '়') return 0.35;      // hasanta / nukta
        if (c == 'ঁ') return 0.4;                    // chandrabindu
        if ("ািীুূৃেৈোৌ".indexOf(c) >= 0) return 0.65; // kar sign
        if (c == 'ং' || c == 'ঃ' || c == 'ৎ') return 0.6;
        return 1.0;
    }
    private static double substituteCost(char a, char b) {
        if (a == b) return 0;
        if (sameGroup(BN_CONFUSIONS, a, b)) return 0.4;
        if (adjacentKey(BN_KEY_ROWS, a, b)
                || adjacentKey(EN_KEY_ROWS, a, b)) return 0.7;
        return 1.0;
    }

    // Alphabets for generating one-edit neighbours of a typed word.
    private static final String BN_ALPHABET =
            "অআইঈউঊঋএঐওঔকখগঘঙচছজঝঞটঠডঢণতথদধনপফবভমযরলশষসহ"
            + "ৎংঃঁািীুূৃেৈোৌ্‌়";
    private static final String EN_ALPHABET = "abcdefghijklmnopqrstuvwxyz";
    // Fola/conjunct insertions typed as one missing piece (ধনবাদ
    // missing the য-ফলা of ধন্যবাদ): hasanta + consonant together.
    private static final String[] BN_FOLA = {"্য", "্র", "্ল", "্ব", "্ম"};

    /** Words autocorrect must never touch: too short, digits, email /
     *  link shaped, mixed script, or capitalised (names, acronyms). */
    static boolean autocorrectEligible(String word) {
        if (word == null || word.length() < 3 || word.length() > 24)
            return false;
        boolean bengali = false, latin = false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') bengali = true;
            else if ((c >= 'a' && c <= 'z')) latin = true;
            else if (c == '\u200C' || c == '\u200D') { /* joiners ok */ }
            else return false;   // digits, @, ., -, uppercase, anything
        }
        return bengali != latin;
    }

    /** Best correction for a finished word, or null to leave it as
     *  typed. Known words (dictionary or learned) always stay.
     *  Candidates are the word's one-edit neighbours that exist in
     *  the dictionary — a few hundred hash lookups, so a space press
     *  never waits on scanning the whole 85k-word book. */
    public static String autocorrect(String word, Dict dict, UserDict user) {
        if (dict == null || !autocorrectEligible(word)) return null;
        if (dict.contains(word)) return null;
        if (user != null && user.knows(word)) return null;
        boolean bengali = word.charAt(0) >= '\u0980';
        String alphabet = bengali ? BN_ALPHABET : EN_ALPHABET;
        Map<String, Double> neighbours = new java.util.HashMap<>();
        int n = word.length();
        for (int i = 0; i < n; i++) {                       // deletion
            String v = word.substring(0, i) + word.substring(i + 1);
            // Doubled letter (writting) is a classic typo: cheap.
            boolean dup = (i > 0 && word.charAt(i - 1) == word.charAt(i))
                    || (i + 1 < n && word.charAt(i + 1) == word.charAt(i));
            offer(neighbours, v, dup ? 0.5
                    : insertDeleteCost(word.charAt(i)));
        }
        for (int i = 0; i + 1 < n; i++) {                   // transposition
            if (word.charAt(i) == word.charAt(i + 1)) continue;
            String v = word.substring(0, i) + word.charAt(i + 1)
                    + word.charAt(i) + word.substring(i + 2);
            offer(neighbours, v, 0.5);
        }
        for (int i = 0; i < n; i++) {                       // substitution
            for (int k = 0; k < alphabet.length(); k++) {
                char c = alphabet.charAt(k);
                if (c == word.charAt(i)) continue;
                String v = word.substring(0, i) + c + word.substring(i + 1);
                offer(neighbours, v,
                        substituteCost(word.charAt(i), c));
            }
        }
        for (int i = 0; i <= n; i++) {                      // insertion
            for (int k = 0; k < alphabet.length(); k++) {
                char c = alphabet.charAt(k);
                String v = word.substring(0, i) + c + word.substring(i);
                offer(neighbours, v, insertDeleteCost(c));
            }
            if (bengali && i > 0)                           // fola piece
                for (String f : BN_FOLA)
                    offer(neighbours,
                            word.substring(0, i) + f + word.substring(i),
                            1.35);
        }
        String best = null;
        double bestDist = Double.MAX_VALUE, bestScore = Double.MAX_VALUE;
        double secondScore = Double.MAX_VALUE;
        int bestRank = Integer.MAX_VALUE;
        for (Map.Entry<String, Double> e : neighbours.entrySet()) {
            String cand = e.getKey();
            int rank = dict.rankOf(cand);
            if (rank == Integer.MAX_VALUE) continue;
            double dist = e.getValue();
            // Frequent words win ties: rank penalty (v3.6 stronger,
            // the bigger book holds rare neighbours like keyword
            // next to keyboard that must not block the fix).
            double score = dist + 0.20 * Math.log10(rank + 20);
            if (user != null) score -= Math.min(user.count(cand), 5) * 0.05;
            if (score < bestScore) {
                secondScore = bestScore;
                bestScore = score; bestDist = dist; best = cand;
                bestRank = rank;
            } else if (score < secondScore) {
                secondScore = score;
            }
        }
        if (best == null) return null;
        double margin = secondScore - bestScore;
        if (bestDist <= 0.45) return best;               // clear confusion
        if (bestDist <= 1.01 && margin >= 0.12) return best;
        if (bestDist <= 1.45 && margin >= 0.35
                && bestRank <= 4000 && word.length() >= 5) return best;
        return null;   // not sure enough: leave Krishna's word alone
    }

    private static void offer(Map<String, Double> map, String variant,
                              double cost) {
        Double old = map.get(variant);
        if (old == null || cost < old) map.put(variant, cost);
    }

    // ---------- Themes (v2.7 theme pack) ----------
    /** One keyboard colour theme. Every surface (keys, toolbar,
     *  suggestion strip, panels, clipboard cards) reads its colours
     *  from here, so switching theme recolours the whole keyboard. */
    public static final class Theme {
        public final String id, name;
        public final int bg, key, special, text, dim, sub, accent,
                accentSoft, card, cardStroke, pressed, border;
        public final boolean dark;
        Theme(String id, String name, boolean dark, int bg, int key,
              int special, int text, int dim, int sub, int accent,
              int accentSoft, int card, int cardStroke, int pressed,
              int border) {
            this.id = id; this.name = name; this.dark = dark;
            this.bg = bg; this.key = key; this.special = special;
            this.text = text; this.dim = dim; this.sub = sub;
            this.accent = accent; this.accentSoft = accentSoft;
            this.card = card; this.cardStroke = cardStroke;
            this.pressed = pressed; this.border = border;
        }
    }
    public static final Theme[] THEMES = {
        new Theme("midnight_gold", "Midnight Gold", true,
                0xFF0A0906, 0xFF1C1A15, 0xFF262219, 0xFFF5EFE3,
                0xFFA89B7D, 0xFF8A7F63, 0xFFD4AF37, 0xFF2A2413,
                0xFF171410, 0xFF4A3F22, 0xFF3A3220, 0xFF3D3520),
        new Theme("dark_glass_teal", "Dark Glass Teal", true,
                0xFF0C1A20, 0xFF1E2E35, 0xFF263A42, 0xFFE8F4F4,
                0xFF8FB3B8, 0xFF7A9BA1, 0xFF2DD4BF, 0xFF123B38,
                0xFF1A2A31, 0xFF2A4A52, 0xFF2E454F, 0xFF2A444D),
        new Theme("classic_dark", "Classic Dark", true,
                0xFF1E1E1E, 0xFF393939, 0xFF404040, 0xFFF5F5F5,
                0xFFA3A3A3, 0xFF9A9A9A, 0xFFE5252A, 0xFF404040,
                0xFF262626, 0xFF4A4A4A, 0xFF4D4D4D, 0xFF4A4A4A),
        new Theme("light", "Light", false,
                0xFFF2F2F2, 0xFFFFFFFF, 0xFFDDDDDD, 0xFF111111,
                0xFF8A8A8A, 0xFF777777, 0xFF0E7C86, 0xFFE0F2F3,
                0xFFFFFFFF, 0xFFDDDDDD, 0xFFCCCCCC, 0xFFCCCCCC),
    };
    /** Theme by stored id; unknown/absent falls back to the old
     *  dark/light preference so existing users keep their look. */
    public static Theme themeById(String id, boolean darkFallback) {
        if (id != null)
            for (Theme t : THEMES) if (t.id.equals(id)) return t;
        return darkFallback ? THEMES[2] : THEMES[3];
    }
    public static Theme nextTheme(String id, boolean darkFallback) {
        Theme cur = themeById(id, darkFallback);
        for (int i = 0; i < THEMES.length; i++)
            if (THEMES[i] == cur) return THEMES[(i + 1) % THEMES.length];
        return THEMES[0];
    }

    // ---------- Clipboard store (pure logic) ----------
    /** Recent clips + pinned clips (v2.7). Pinned clips survive new
     *  copies and clearing recent history, like Gboard. Serialized
     *  as pinned \u0001-joined, then \u0002, then recent \u0001-joined;
     *  old saves without \u0002 load as recent only. */
    public static final class ClipboardStore {
        public static final int MAX = 20;
        public static final int MAX_PINNED = 20;
        private final List<String> items = new ArrayList<>();
        private final List<Long> itemTimes = new ArrayList<>();
        private final List<String> pinned = new ArrayList<>();
        public ClipboardStore() {}
        public ClipboardStore(String serialized) {
            this(serialized, System.currentTimeMillis());
        }
        /** Format: pinned \u0002 items \u0002 itemTimes(csv).
         *  Older saves have no times; those clips get "now" as
         *  their time so an upgrade never deletes them at once. */
        public ClipboardStore(String serialized, long now) {
            if (serialized == null || serialized.isEmpty()) return;
            String[] parts = serialized.split("\u0002", -1);
            if (parts.length >= 2) {
                for (String s : parts[0].split("\u0001", -1))
                    if (!s.isEmpty()) pinned.add(s);
                for (String s : parts[1].split("\u0001", -1))
                    if (!s.isEmpty()) items.add(s);
                if (parts.length >= 3 && !parts[2].isEmpty()) {
                    for (String s : parts[2].split(",", -1)) {
                        try { itemTimes.add(Long.parseLong(s)); }
                        catch (Exception e) { itemTimes.add(now); }
                    }
                }
            } else {
                for (String s : serialized.split("\u0001", -1))
                    if (!s.isEmpty()) items.add(s);
            }
            while (itemTimes.size() < items.size()) itemTimes.add(now);
            while (itemTimes.size() > items.size())
                itemTimes.remove(itemTimes.size() - 1);
        }
        public void add(String text) { add(text, System.currentTimeMillis()); }
        public void add(String text, long now) {
            if (text == null) return;
            if (text.trim().isEmpty()) return;
            String t = text;
            if (t.length() > 20000) t = t.substring(0, 20000);
            if (pinned.contains(t)) return;
            int old = items.indexOf(t);
            if (old >= 0) { items.remove(old); itemTimes.remove(old); }
            items.add(0, t);
            itemTimes.add(0, now);
            while (items.size() > MAX) {
                items.remove(items.size() - 1);
                itemTimes.remove(itemTimes.size() - 1);
            }
        }
        /** Delete recent clips older than keepHours (1..24).
         *  Pinned clips are never deleted by age. Returns count. */
        public int pruneExpired(long now, int keepHours) {
            int hours = Math.max(1, Math.min(24, keepHours));
            long limit = hours * 3600000L;
            int removed = 0;
            for (int i = items.size() - 1; i >= 0; i--) {
                if (now - itemTimes.get(i) > limit) {
                    items.remove(i); itemTimes.remove(i); removed++;
                }
            }
            return removed;
        }
        public List<String> items() { return new ArrayList<>(items); }
        public List<String> pinnedItems() { return new ArrayList<>(pinned); }
        public boolean isPinned(String text) { return pinned.contains(text); }
        public void pin(String text) {
            if (text == null || text.trim().isEmpty()) return;
            int i = items.indexOf(text);
            if (i >= 0) { items.remove(i); itemTimes.remove(i); }
            pinned.remove(text);
            pinned.add(0, text);
            while (pinned.size() > MAX_PINNED)
                pinned.remove(pinned.size() - 1);
        }
        public void unpin(String text) {
            unpin(text, System.currentTimeMillis());
        }
        public void unpin(String text, long now) {
            if (pinned.remove(text)) {
                int i = items.indexOf(text);
                if (i >= 0) { items.remove(i); itemTimes.remove(i); }
                items.add(0, text);
                itemTimes.add(0, now);
                while (items.size() > MAX) {
                    items.remove(items.size() - 1);
                    itemTimes.remove(itemTimes.size() - 1);
                }
            }
        }
        public void remove(String text) {
            int i = items.indexOf(text);
            if (i >= 0) { items.remove(i); itemTimes.remove(i); }
            pinned.remove(text);
        }
        /** Clear recent history; pinned clips stay (Gboard behaviour). */
        public void clear() { items.clear(); itemTimes.clear(); }
        public void clearAll() {
            items.clear(); itemTimes.clear(); pinned.clear();
        }
        public String serialize() {
            StringBuilder sb = new StringBuilder();
            for (String s : pinned) {
                if (sb.length() > 0) sb.append('\u0001');
                sb.append(clean(s));
            }
            sb.append('\u0002');
            boolean first = true;
            for (String s : items) {
                if (!first) sb.append('\u0001');
                first = false;
                sb.append(clean(s));
            }
            sb.append('\u0002');
            for (int i = 0; i < itemTimes.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(itemTimes.get(i));
            }
            return sb.toString();
        }
        private static String clean(String s) {
            return s.replace("\u0001", " ").replace("\u0002", " ");
        }
    }

    // ---------- Writing Tools (v3.0, offline, English only) ----------
    public static String removeExtraSpaces(String s) {
        if (s == null) return "";
        return s.replaceAll("[ \t]+", " ")
                .replaceAll(" +([,.!?;:।])", "$1")
                .replaceAll("([,.!?;:।])([^ \n])", "$1 $2")
                .trim();
    }
    public static String capitalizeSentences(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s);
        boolean start = true;
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            if (start && Character.isLetter(c)) {
                sb.setCharAt(i, Character.toUpperCase(c));
                start = false;
            } else if (".!?।".indexOf(c) >= 0) {
                start = true;
            } else if (!Character.isWhitespace(c)) {
                start = false;
            }
        }
        return sb.toString();
    }
    public static String titleCase(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        boolean start = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) {
                sb.append(start ? Character.toUpperCase(c)
                        : Character.toLowerCase(c));
                start = false;
            } else {
                sb.append(c);
                if (Character.isWhitespace(c)) start = true;
            }
        }
        return sb.toString();
    }
    /** Fix mistakes: autocorrect each word with the dictionary,
     *  capitalise sentence starts, tidy spaces/punctuation. */
    public static String fixMistakes(String s, Dict dict, UserDict user) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (Character.isLetter(c) || c == '\'') {
                int j = i;
                while (j < s.length()
                        && (Character.isLetter(s.charAt(j))
                            || s.charAt(j) == '\''))
                    j++;
                String word = s.substring(i, j);
                String fixed = word.length() >= 3 && dict != null
                        ? autocorrect(word, dict, user) : null;
                sb.append(fixed != null ? fixed : word);
                i = j;
            } else {
                sb.append(c);
                i++;
            }
        }
        return capitalizeSentences(removeExtraSpaces(sb.toString()));
    }

    // ---------- Emoji Kitchen (v2.8) ----------
    /** 60 emojis that mix widely in Google's Emoji Kitchen
     *  (24 since v2.8, grown to 60 in v3.8 at Krishna's request;
     *  every added emoji was checked against the catalogue and
     *  sample new pairs were downloaded live to verify).
     *  Five demo emojis (party popper, moon, sun, sparkles, music
     *  note) have no published combinations at all, so pleading
     *  face, heart-eyes, butterfly, strawberry and rainbow stand
     *  in their places. Pair table: which of the 1830 pairs Google
     *  has published, with the exact gstatic path of the newest
     *  image. Generated by tools/build-emoji-kitchen.py from the
     *  MIT-licensed catalogue at github.com/MattFor/emoji-mixer;
     *  images are Google's, downloaded only when the user picks
     *  a pair. 1794 of 1830 pairs mix. */
    public static final String[] KITCHEN_EMOJIS = {
        "😀", "❤️", "🔥", "⭐", "😂", "🥰", "😎", "🤔", "😴", "🥳",
        "😭", "🤯", "👍", "🥺", "😍", "🦋", "🌸", "🍰", "🐱", "🐶",
        "💯", "🍓", "🌈", "⚡", "😁", "🤣", "😊", "🙃", "😉", "😜",
        "🤪", "🤗", "🤭", "🫢", "🫣", "🤫", "🙄", "😬", "😷", "🥵",
        "🥶", "🤠", "😈", "👻", "💀", "🎃", "🤖", "💙", "🩷", "🩵",
        "🎂", "🍕", "🌹", "🐸", "🦄", "👑", "💎", "🫠", "🫡", "🥹"
    };
    private static final String[] KITCHEN_PAIRS = {
        "0,0,20260202/u1f600/u1f600_u1f600.png", "0,1,20250130/u2764-ufe0f/u2764-ufe0f_u1f600.png", "0,2,20201001/u1f600/u1f600_u1f525.png",
        "0,3,20230301/u1f600/u1f600_u2b50.png", "0,4,20201001/u1f600/u1f600_u1f602.png", "0,5,20201001/u1f600/u1f600_u1f970.png",
        "0,6,20230301/u1f600/u1f600_u1f60e.png", "0,7,20201001/u1f600/u1f600_u1f914.png", "0,8,20201001/u1f600/u1f600_u1f634.png",
        "0,9,20230301/u1f600/u1f600_u1f973.png", "0,10,20201001/u1f600/u1f600_u1f62d.png", "0,11,20230301/u1f600/u1f600_u1f92f.png",
        "0,12,20260202/u1f44d/u1f44d_u1f600.png", "0,13,20201001/u1f600/u1f600_u1f97a.png", "0,14,20201001/u1f600/u1f600_u1f60d.png",
        "0,15,20240206/u1f98b/u1f98b_u1f600.png", "0,16,20230127/u1f338/u1f338_u1f600.png", "0,17,20240530/u1f370/u1f370_u1f600.png",
        "0,18,20230301/u1f600/u1f600_u1f431.png", "0,19,20211115/u1f436/u1f436_u1f600.png", "0,20,20220815/u1f600/u1f600_u1f4af.png",
        "0,21,20230127/u1f353/u1f353_u1f600.png", "0,22,20230301/u1f600/u1f600_u1f308.png", "0,23,20241021/u26a1/u26a1_u1f600.png",
        "0,24,20201001/u1f600/u1f600_u1f601.png", "0,25,20201001/u1f600/u1f600_u1f923.png", "0,26,20201001/u1f600/u1f600_u1f60a.png",
        "0,27,20201001/u1f600/u1f600_u1f643.png", "0,28,20201001/u1f600/u1f600_u1f609.png", "0,29,20201001/u1f600/u1f600_u1f61c.png",
        "0,30,20201001/u1f600/u1f600_u1f92a.png", "0,31,20201001/u1f600/u1f600_u1f917.png", "0,32,20201001/u1f600/u1f600_u1f92d.png",
        "0,33,20211115/u1fae2/u1fae2_u1f600.png", "0,34,20211115/u1fae3/u1fae3_u1f600.png", "0,35,20201001/u1f600/u1f600_u1f92b.png",
        "0,36,20201001/u1f600/u1f600_u1f644.png", "0,37,20201001/u1f600/u1f600_u1f62c.png", "0,38,20201001/u1f600/u1f600_u1f637.png",
        "0,39,20201001/u1f600/u1f600_u1f975.png", "0,40,20230301/u1f600/u1f600_u1f976.png", "0,41,20201001/u1f600/u1f600_u1f920.png",
        "0,42,20201001/u1f600/u1f600_u1f608.png", "0,43,20201001/u1f600/u1f600_u1f47b.png", "0,44,20260202/u1f600/u1f600_u1f480.png",
        "0,45,20201001/u1f600/u1f600_u1f383.png", "0,46,20201001/u1f600/u1f600_u1f916.png", "0,47,20250130/u1f499/u1f499_u1f600.png",
        "0,48,20250130/u1fa77/u1fa77_u1f600.png", "0,49,20250130/u1fa75/u1fa75_u1f600.png", "0,50,20201001/u1f600/u1f600_u1f382.png",
        "0,51,20241021/u1f355/u1f355_u1f600.png", "0,52,20201001/u1f600/u1f600_u1f339.png", "0,53,20230803/u1f438/u1f438_u1f600.png",
        "0,54,20210831/u1f984/u1f984_u1f600.png", "0,55,20201001/u1f600/u1f600_u1f451.png", "0,56,20230301/u1f600/u1f600_u1f48e.png",
        "0,57,20211115/u1fae0/u1fae0_u1f600.png", "0,58,20211115/u1fae1/u1fae1_u1f600.png", "0,59,20211115/u1f979/u1f979_u1f600.png",
        "1,1,20230821/u2764-ufe0f/u2764-ufe0f_u2764-ufe0f.png", "1,2,20230821/u2764-ufe0f/u2764-ufe0f_u1f525.png", "1,3,20230821/u2764-ufe0f/u2764-ufe0f_u2b50.png",
        "1,4,20250130/u2764-ufe0f/u2764-ufe0f_u1f602.png", "1,5,20201001/u1f970/u1f970_u2764-ufe0f.png", "1,6,20201001/u1f60e/u1f60e_u2764-ufe0f.png",
        "1,7,20250130/u2764-ufe0f/u2764-ufe0f_u1f914.png", "1,8,20250130/u2764-ufe0f/u2764-ufe0f_u1f634.png", "1,9,20201001/u1f973/u1f973_u2764-ufe0f.png",
        "1,10,20250130/u2764-ufe0f/u2764-ufe0f_u1f62d.png", "1,11,20250130/u2764-ufe0f/u2764-ufe0f_u1f92f.png", "1,12,20240530/u1f44d/u1f44d_u2764-ufe0f.png",
        "1,13,20250130/u2764-ufe0f/u2764-ufe0f_u1f97a.png", "1,14,20201001/u1f60d/u1f60d_u2764-ufe0f.png", "1,16,20230127/u1f338/u1f338_u2764-ufe0f.png",
        "1,20,20230821/u2764-ufe0f/u2764-ufe0f_u1f4af.png", "1,22,20230821/u2764-ufe0f/u2764-ufe0f_u1f308.png", "1,23,20251029/u26a1/u26a1_u2764-ufe0f.png",
        "1,24,20250130/u2764-ufe0f/u2764-ufe0f_u1f601.png", "1,25,20250130/u2764-ufe0f/u2764-ufe0f_u1f923.png", "1,26,20250130/u2764-ufe0f/u2764-ufe0f_u1f60a.png",
        "1,27,20231113/u1f643/u1f643_u2764-ufe0f.png", "1,28,20250130/u2764-ufe0f/u2764-ufe0f_u1f609.png", "1,29,20250130/u2764-ufe0f/u2764-ufe0f_u1f61c.png",
        "1,30,20250130/u2764-ufe0f/u2764-ufe0f_u1f92a.png", "1,31,20250130/u2764-ufe0f/u2764-ufe0f_u1f917.png", "1,32,20250130/u2764-ufe0f/u2764-ufe0f_u1f92d.png",
        "1,33,20260128/u1fae2/u1fae2_u2764-ufe0f.png", "1,34,20261020/u1fae3/u1fae3_u2764-ufe0f.png", "1,35,20250130/u2764-ufe0f/u2764-ufe0f_u1f92b.png",
        "1,36,20250130/u2764-ufe0f/u2764-ufe0f_u1f644.png", "1,37,20250130/u2764-ufe0f/u2764-ufe0f_u1f62c.png", "1,38,20250130/u2764-ufe0f/u2764-ufe0f_u1f637.png",
        "1,39,20250130/u2764-ufe0f/u2764-ufe0f_u1f975.png", "1,40,20250130/u2764-ufe0f/u2764-ufe0f_u1f976.png", "1,41,20230818/u1f920/u1f920_u2764-ufe0f.png",
        "1,42,20250130/u2764-ufe0f/u2764-ufe0f_u1f608.png", "1,43,20201001/u1f47b/u1f47b_u2764-ufe0f.png", "1,44,20250130/u2764-ufe0f/u2764-ufe0f_u1f480.png",
        "1,45,20250130/u2764-ufe0f/u2764-ufe0f_u1f383.png", "1,46,20240206/u1f916/u1f916_u2764-ufe0f.png", "1,47,20230821/u2764-ufe0f/u2764-ufe0f_u1f499.png",
        "1,48,20230821/u1fa77/u1fa77_u2764-ufe0f.png", "1,49,20230821/u1fa75/u1fa75_u2764-ufe0f.png", "1,50,20230821/u2764-ufe0f/u2764-ufe0f_u1f382.png",
        "1,51,20241021/u1f355/u1f355_u2764-ufe0f.png", "1,52,20230821/u2764-ufe0f/u2764-ufe0f_u1f339.png", "1,53,20261020/u1f438/u1f438_u2764-ufe0f.png",
        "1,54,20210831/u1f984/u1f984_u2764-ufe0f.png", "1,55,20230821/u2764-ufe0f/u2764-ufe0f_u1f451.png", "1,56,20230821/u2764-ufe0f/u2764-ufe0f_u1f48e.png",
        "1,57,20230818/u1fae0/u1fae0_u2764-ufe0f.png", "1,58,20260128/u1fae1/u1fae1_u2764-ufe0f.png", "2,2,20201001/u1f525/u1f525_u1f525.png",
        "2,3,20240610/u2b50/u2b50_u1f525.png", "2,4,20201001/u1f602/u1f602_u1f525.png", "2,5,20201001/u1f970/u1f970_u1f525.png",
        "2,6,20230301/u1f60e/u1f60e_u1f525.png", "2,7,20201001/u1f914/u1f914_u1f525.png", "2,8,20230301/u1f634/u1f634_u1f525.png",
        "2,9,20201001/u1f973/u1f973_u1f525.png", "2,10,20201001/u1f62d/u1f62d_u1f525.png", "2,11,20201001/u1f92f/u1f92f_u1f525.png",
        "2,12,20260202/u1f44d/u1f44d_u1f525.png", "2,13,20230301/u1f97a/u1f97a_u1f525.png", "2,14,20201001/u1f60d/u1f60d_u1f525.png",
        "2,15,20230803/u1f525/u1f525_u1f98b.png", "2,16,20230127/u1f338/u1f338_u1f525.png", "2,17,20230803/u1f525/u1f525_u1f370.png",
        "2,18,20201001/u1f431/u1f431_u1f525.png", "2,19,20211115/u1f436/u1f436_u1f525.png", "2,20,20220815/u1f4af/u1f4af_u1f525.png",
        "2,21,20230127/u1f353/u1f353_u1f525.png", "2,22,20201001/u1f525/u1f525_u1f308.png", "2,23,20231113/u1f525/u1f525_u26a1.png",
        "2,24,20201001/u1f601/u1f601_u1f525.png", "2,25,20230301/u1f923/u1f923_u1f525.png", "2,26,20201001/u1f60a/u1f60a_u1f525.png",
        "2,27,20201001/u1f643/u1f643_u1f525.png", "2,28,20201001/u1f609/u1f609_u1f525.png", "2,29,20201001/u1f61c/u1f61c_u1f525.png",
        "2,30,20201001/u1f92a/u1f92a_u1f525.png", "2,31,20201001/u1f917/u1f917_u1f525.png", "2,32,20201001/u1f92d/u1f92d_u1f525.png",
        "2,33,20211115/u1fae2/u1fae2_u1f525.png", "2,34,20211115/u1fae3/u1fae3_u1f525.png", "2,35,20201001/u1f92b/u1f92b_u1f525.png",
        "2,36,20201001/u1f644/u1f644_u1f525.png", "2,37,20201001/u1f62c/u1f62c_u1f525.png", "2,38,20201001/u1f637/u1f637_u1f525.png",
        "2,39,20201001/u1f975/u1f975_u1f525.png", "2,40,20201001/u1f976/u1f976_u1f525.png", "2,41,20201001/u1f920/u1f920_u1f525.png",
        "2,42,20201001/u1f608/u1f608_u1f525.png", "2,43,20201001/u1f47b/u1f47b_u1f525.png", "2,44,20201001/u1f480/u1f480_u1f525.png",
        "2,45,20230127/u1f383/u1f383_u1f525.png", "2,46,20201001/u1f916/u1f916_u1f525.png", "2,47,20230821/u1f499/u1f499_u1f525.png",
        "2,48,20230821/u1fa77/u1fa77_u1f525.png", "2,49,20230821/u1fa75/u1fa75_u1f525.png", "2,50,20201001/u1f525/u1f525_u1f382.png",
        "2,51,20241021/u1f355/u1f355_u1f525.png", "2,52,20230127/u1f339/u1f339_u1f525.png", "2,53,20230803/u1f438/u1f438_u1f525.png",
        "2,54,20210831/u1f984/u1f984_u1f525.png", "2,55,20201001/u1f451/u1f451_u1f525.png", "2,56,20201001/u1f525/u1f525_u1f48e.png",
        "2,57,20230821/u1fae0/u1fae0_u1f525.png", "2,58,20211115/u1fae1/u1fae1_u1f525.png", "2,59,20211115/u1f979/u1f979_u1f525.png",
        "3,3,20240610/u2b50/u2b50_u2b50.png", "3,4,20230301/u1f602/u1f602_u2b50.png", "3,5,20201001/u1f970/u1f970_u2b50.png",
        "3,6,20230301/u1f60e/u1f60e_u2b50.png", "3,7,20201001/u1f914/u1f914_u2b50.png", "3,8,20230301/u1f634/u1f634_u2b50.png",
        "3,9,20230301/u1f973/u1f973_u2b50.png", "3,10,20201001/u1f62d/u1f62d_u2b50.png", "3,11,20230301/u1f92f/u1f92f_u2b50.png",
        "3,12,20260202/u1f44d/u1f44d_u2b50.png", "3,13,20230301/u1f97a/u1f97a_u2b50.png", "3,14,20230301/u1f60d/u1f60d_u2b50.png",
        "3,15,20240610/u2b50/u2b50_u1f98b.png", "3,16,20230127/u1f338/u1f338_u2b50.png", "3,17,20240530/u2b50/u2b50_u1f370.png",
        "3,18,20201001/u1f431/u1f431_u2b50.png", "3,19,20211115/u1f436/u1f436_u2b50.png", "3,20,20220815/u1f4af/u1f4af_u2b50.png",
        "3,21,20230127/u1f353/u1f353_u2b50.png", "3,22,20240610/u2b50/u2b50_u1f308.png", "3,23,20240610/u2b50/u2b50_u26a1.png",
        "3,24,20230301/u1f601/u1f601_u2b50.png", "3,25,20230301/u1f923/u1f923_u2b50.png", "3,26,20230301/u1f60a/u1f60a_u2b50.png",
        "3,27,20230301/u1f643/u1f643_u2b50.png", "3,28,20230301/u1f609/u1f609_u2b50.png", "3,29,20230301/u1f61c/u1f61c_u2b50.png",
        "3,30,20230301/u1f92a/u1f92a_u2b50.png", "3,31,20201001/u1f917/u1f917_u2b50.png", "3,32,20230301/u1f92d/u1f92d_u2b50.png",
        "3,33,20211115/u1fae2/u1fae2_u2b50.png", "3,34,20211115/u1fae3/u1fae3_u2b50.png", "3,35,20230301/u1f92b/u1f92b_u2b50.png",
        "3,36,20230301/u1f644/u1f644_u2b50.png", "3,37,20230301/u1f62c/u1f62c_u2b50.png", "3,38,20230301/u1f637/u1f637_u2b50.png",
        "3,39,20201001/u1f975/u1f975_u2b50.png", "3,40,20230301/u1f976/u1f976_u2b50.png", "3,41,20230301/u1f920/u1f920_u2b50.png",
        "3,42,20201001/u1f608/u1f608_u2b50.png", "3,43,20230216/u1f47b/u1f47b_u2b50.png", "3,44,20230216/u1f480/u1f480_u2b50.png",
        "3,45,20230127/u1f383/u1f383_u2b50.png", "3,46,20201001/u1f916/u1f916_u2b50.png", "3,47,20230821/u1f499/u1f499_u2b50.png",
        "3,48,20230821/u1fa77/u1fa77_u2b50.png", "3,49,20230821/u1fa75/u1fa75_u2b50.png", "3,50,20240610/u2b50/u2b50_u1f382.png",
        "3,51,20241021/u1f355/u1f355_u2b50.png", "3,52,20230127/u1f339/u1f339_u2b50.png", "3,53,20230803/u1f438/u1f438_u2b50.png",
        "3,54,20210831/u1f984/u1f984_u2b50.png", "3,55,20201001/u1f451/u1f451_u2b50.png", "3,56,20240610/u2b50/u2b50_u1f48e.png",
        "3,57,20230821/u1fae0/u1fae0_u2b50.png", "3,58,20211115/u1fae1/u1fae1_u2b50.png", "3,59,20211115/u1f979/u1f979_u2b50.png",
        "4,4,20201001/u1f602/u1f602_u1f602.png", "4,5,20230301/u1f602/u1f602_u1f970.png", "4,6,20230301/u1f602/u1f602_u1f60e.png",
        "4,7,20201001/u1f602/u1f602_u1f914.png", "4,8,20201001/u1f602/u1f602_u1f634.png", "4,9,20230301/u1f602/u1f602_u1f973.png",
        "4,10,20201001/u1f602/u1f602_u1f62d.png", "4,11,20230301/u1f602/u1f602_u1f92f.png", "4,12,20260202/u1f44d/u1f44d_u1f602.png",
        "4,13,20201001/u1f602/u1f602_u1f97a.png", "4,14,20201001/u1f602/u1f602_u1f60d.png", "4,15,20220506/u1f602/u1f602_u1f98b.png",
        "4,16,20230127/u1f338/u1f338_u1f602.png", "4,17,20260202/u1f602/u1f602_u1f370.png", "4,18,20230301/u1f602/u1f602_u1f431.png",
        "4,19,20211115/u1f436/u1f436_u1f602.png", "4,20,20201001/u1f602/u1f602_u1f4af.png", "4,21,20230127/u1f353/u1f353_u1f602.png",
        "4,22,20230301/u1f602/u1f602_u1f308.png", "4,23,20250130/u26a1/u26a1_u1f602.png", "4,24,20201001/u1f601/u1f601_u1f602.png",
        "4,25,20201001/u1f602/u1f602_u1f923.png", "4,26,20201001/u1f602/u1f602_u1f60a.png", "4,27,20230301/u1f602/u1f602_u1f643.png",
        "4,28,20201001/u1f602/u1f602_u1f609.png", "4,29,20201001/u1f602/u1f602_u1f61c.png", "4,30,20201001/u1f602/u1f602_u1f92a.png",
        "4,31,20201001/u1f602/u1f602_u1f917.png", "4,32,20201001/u1f602/u1f602_u1f92d.png", "4,33,20211115/u1fae2/u1fae2_u1f602.png",
        "4,34,20211115/u1fae3/u1fae3_u1f602.png", "4,35,20201001/u1f602/u1f602_u1f92b.png", "4,36,20201001/u1f602/u1f602_u1f644.png",
        "4,37,20201001/u1f602/u1f602_u1f62c.png", "4,38,20201001/u1f602/u1f602_u1f637.png", "4,39,20201001/u1f602/u1f602_u1f975.png",
        "4,40,20230301/u1f602/u1f602_u1f976.png", "4,41,20201001/u1f602/u1f602_u1f920.png", "4,42,20201001/u1f602/u1f602_u1f608.png",
        "4,43,20230301/u1f602/u1f602_u1f47b.png", "4,44,20230301/u1f602/u1f602_u1f480.png", "4,45,20201001/u1f602/u1f602_u1f383.png",
        "4,46,20201001/u1f602/u1f602_u1f916.png", "4,47,20250130/u1f499/u1f499_u1f602.png", "4,48,20250130/u1fa77/u1fa77_u1f602.png",
        "4,49,20250130/u1fa75/u1fa75_u1f602.png", "4,50,20230301/u1f602/u1f602_u1f382.png", "4,51,20241021/u1f355/u1f355_u1f602.png",
        "4,52,20201001/u1f602/u1f602_u1f339.png", "4,53,20230803/u1f438/u1f438_u1f602.png", "4,54,20210831/u1f984/u1f984_u1f602.png",
        "4,55,20201001/u1f602/u1f602_u1f451.png", "4,56,20230301/u1f602/u1f602_u1f48e.png", "4,57,20211115/u1fae0/u1fae0_u1f602.png",
        "4,58,20211115/u1fae1/u1fae1_u1f602.png", "4,59,20211115/u1f979/u1f979_u1f602.png", "5,5,20201001/u1f970/u1f970_u1f970.png",
        "5,6,20201001/u1f970/u1f970_u1f60e.png", "5,7,20201001/u1f970/u1f970_u1f914.png", "5,8,20201001/u1f970/u1f970_u1f634.png",
        "5,9,20201001/u1f970/u1f970_u1f973.png", "5,10,20201001/u1f62d/u1f62d_u1f970.png", "5,11,20201001/u1f970/u1f970_u1f92f.png",
        "5,12,20260202/u1f44d/u1f44d_u1f970.png", "5,13,20201001/u1f970/u1f970_u1f97a.png", "5,14,20201001/u1f970/u1f970_u1f60d.png",
        "5,15,20220506/u1f970/u1f970_u1f98b.png", "5,16,20230127/u1f338/u1f338_u1f970.png", "5,17,20220203/u1f970/u1f970_u1f370.png",
        "5,18,20201001/u1f970/u1f970_u1f431.png", "5,19,20211115/u1f436/u1f436_u1f970.png", "5,20,20201001/u1f970/u1f970_u1f4af.png",
        "5,21,20230127/u1f353/u1f353_u1f970.png", "5,22,20201001/u1f970/u1f970_u1f308.png", "5,23,20260202/u1f970/u1f970_u26a1.png",
        "5,24,20201001/u1f601/u1f601_u1f970.png", "5,25,20230301/u1f923/u1f923_u1f970.png", "5,26,20201001/u1f60a/u1f60a_u1f970.png",
        "5,27,20201001/u1f970/u1f970_u1f643.png", "5,28,20201001/u1f970/u1f970_u1f609.png", "5,29,20201001/u1f970/u1f970_u1f61c.png",
        "5,30,20201001/u1f970/u1f970_u1f92a.png", "5,31,20201001/u1f970/u1f970_u1f917.png", "5,32,20201001/u1f970/u1f970_u1f92d.png",
        "5,33,20211115/u1fae2/u1fae2_u1f970.png", "5,34,20211115/u1fae3/u1fae3_u1f970.png", "5,35,20201001/u1f970/u1f970_u1f92b.png",
        "5,36,20201001/u1f970/u1f970_u1f644.png", "5,37,20201001/u1f970/u1f970_u1f62c.png", "5,38,20201001/u1f970/u1f970_u1f637.png",
        "5,39,20201001/u1f970/u1f970_u1f975.png", "5,40,20201001/u1f970/u1f970_u1f976.png", "5,41,20201001/u1f970/u1f970_u1f920.png",
        "5,42,20201001/u1f970/u1f970_u1f608.png", "5,43,20201001/u1f970/u1f970_u1f47b.png", "5,44,20201001/u1f970/u1f970_u1f480.png",
        "5,45,20201001/u1f970/u1f970_u1f383.png", "5,46,20201001/u1f970/u1f970_u1f916.png", "5,47,20201001/u1f970/u1f970_u1f499.png",
        "5,48,20230821/u1fa77/u1fa77_u1f970.png", "5,49,20230821/u1fa75/u1fa75_u1f970.png", "5,50,20201001/u1f970/u1f970_u1f382.png",
        "5,51,20241021/u1f355/u1f355_u1f970.png", "5,52,20201001/u1f970/u1f970_u1f339.png", "5,53,20230803/u1f438/u1f438_u1f970.png",
        "5,54,20210831/u1f984/u1f984_u1f970.png", "5,55,20201001/u1f970/u1f970_u1f451.png", "5,56,20201001/u1f970/u1f970_u1f48e.png",
        "5,57,20211115/u1fae0/u1fae0_u1f970.png", "5,58,20211115/u1fae1/u1fae1_u1f970.png", "5,59,20211115/u1f979/u1f979_u1f970.png",
        "6,6,20230821/u1f60e/u1f60e_u1f60e.png", "6,7,20201001/u1f914/u1f914_u1f60e.png", "6,8,20230301/u1f634/u1f634_u1f60e.png",
        "6,9,20230301/u1f973/u1f973_u1f60e.png", "6,10,20201001/u1f62d/u1f62d_u1f60e.png", "6,11,20230301/u1f92f/u1f92f_u1f60e.png",
        "6,12,20260202/u1f44d/u1f44d_u1f60e.png", "6,13,20230301/u1f97a/u1f97a_u1f60e.png", "6,14,20230301/u1f60d/u1f60d_u1f60e.png",
        "6,15,20220815/u1f60e/u1f60e_u1f98b.png", "6,16,20230127/u1f338/u1f338_u1f60e.png", "6,17,20260202/u1f60e/u1f60e_u1f370.png",
        "6,18,20230301/u1f60e/u1f60e_u1f431.png", "6,19,20211115/u1f436/u1f436_u1f60e.png", "6,20,20220815/u1f60e/u1f60e_u1f4af.png",
        "6,21,20230127/u1f353/u1f353_u1f60e.png", "6,22,20230301/u1f60e/u1f60e_u1f308.png", "6,23,20241021/u26a1/u26a1_u1f60e.png",
        "6,24,20230301/u1f601/u1f601_u1f60e.png", "6,25,20230301/u1f923/u1f923_u1f60e.png", "6,26,20230301/u1f60a/u1f60a_u1f60e.png",
        "6,27,20230301/u1f643/u1f643_u1f60e.png", "6,28,20230301/u1f609/u1f609_u1f60e.png", "6,29,20230301/u1f61c/u1f61c_u1f60e.png",
        "6,30,20230301/u1f92a/u1f92a_u1f60e.png", "6,31,20201001/u1f917/u1f917_u1f60e.png", "6,32,20230301/u1f92d/u1f92d_u1f60e.png",
        "6,33,20211115/u1fae2/u1fae2_u1f60e.png", "6,34,20211115/u1fae3/u1fae3_u1f60e.png", "6,35,20230301/u1f92b/u1f92b_u1f60e.png",
        "6,36,20230301/u1f644/u1f644_u1f60e.png", "6,37,20230301/u1f62c/u1f62c_u1f60e.png", "6,38,20230301/u1f637/u1f637_u1f60e.png",
        "6,39,20201001/u1f975/u1f975_u1f60e.png", "6,40,20230301/u1f976/u1f976_u1f60e.png", "6,41,20230301/u1f920/u1f920_u1f60e.png",
        "6,42,20201001/u1f608/u1f608_u1f60e.png", "6,43,20230301/u1f60e/u1f60e_u1f47b.png", "6,44,20230301/u1f60e/u1f60e_u1f480.png",
        "6,45,20201001/u1f60e/u1f60e_u1f383.png", "6,46,20201001/u1f60e/u1f60e_u1f916.png", "6,47,20201001/u1f60e/u1f60e_u1f499.png",
        "6,48,20230821/u1fa77/u1fa77_u1f60e.png", "6,49,20230821/u1fa75/u1fa75_u1f60e.png", "6,50,20230301/u1f60e/u1f60e_u1f382.png",
        "6,51,20241021/u1f355/u1f355_u1f60e.png", "6,52,20201001/u1f60e/u1f60e_u1f339.png", "6,53,20230803/u1f438/u1f438_u1f60e.png",
        "6,54,20210831/u1f984/u1f984_u1f60e.png", "6,55,20201001/u1f60e/u1f60e_u1f451.png", "6,56,20230301/u1f60e/u1f60e_u1f48e.png",
        "6,57,20211115/u1fae0/u1fae0_u1f60e.png", "6,58,20211115/u1fae1/u1fae1_u1f60e.png", "6,59,20211115/u1f979/u1f979_u1f60e.png",
        "7,7,20201001/u1f914/u1f914_u1f914.png", "7,8,20201001/u1f914/u1f914_u1f634.png", "7,9,20201001/u1f914/u1f914_u1f973.png",
        "7,10,20201001/u1f62d/u1f62d_u1f914.png", "7,11,20201001/u1f914/u1f914_u1f92f.png", "7,12,20260202/u1f44d/u1f44d_u1f914.png",
        "7,13,20201001/u1f914/u1f914_u1f97a.png", "7,14,20201001/u1f60d/u1f60d_u1f914.png", "7,15,20241021/u1f914/u1f914_u1f98b.png",
        "7,16,20230127/u1f338/u1f338_u1f914.png", "7,17,20240530/u1f370/u1f370_u1f914.png", "7,18,20201001/u1f914/u1f914_u1f431.png",
        "7,19,20211115/u1f436/u1f436_u1f914.png", "7,20,20201001/u1f914/u1f914_u1f4af.png", "7,21,20230127/u1f353/u1f353_u1f914.png",
        "7,22,20201001/u1f914/u1f914_u1f308.png", "7,23,20241021/u26a1/u26a1_u1f914.png", "7,24,20201001/u1f601/u1f601_u1f914.png",
        "7,25,20201001/u1f923/u1f923_u1f914.png", "7,26,20201001/u1f60a/u1f60a_u1f914.png", "7,27,20201001/u1f643/u1f643_u1f914.png",
        "7,28,20201001/u1f609/u1f609_u1f914.png", "7,29,20201001/u1f61c/u1f61c_u1f914.png", "7,30,20201001/u1f92a/u1f92a_u1f914.png",
        "7,31,20230301/u1f917/u1f917_u1f914.png", "7,32,20201001/u1f914/u1f914_u1f92d.png", "7,33,20211115/u1fae2/u1fae2_u1f914.png",
        "7,34,20211115/u1fae3/u1fae3_u1f914.png", "7,35,20201001/u1f914/u1f914_u1f92b.png", "7,36,20201001/u1f914/u1f914_u1f644.png",
        "7,37,20201001/u1f914/u1f914_u1f62c.png", "7,38,20201001/u1f914/u1f914_u1f637.png", "7,39,20201001/u1f914/u1f914_u1f975.png",
        "7,40,20201001/u1f914/u1f914_u1f976.png", "7,41,20201001/u1f914/u1f914_u1f920.png", "7,42,20201001/u1f914/u1f914_u1f608.png",
        "7,43,20201001/u1f914/u1f914_u1f47b.png", "7,44,20201001/u1f914/u1f914_u1f480.png", "7,45,20201001/u1f914/u1f914_u1f383.png",
        "7,46,20201001/u1f914/u1f914_u1f916.png", "7,47,20250130/u1f499/u1f499_u1f914.png", "7,48,20250130/u1fa77/u1fa77_u1f914.png",
        "7,49,20250130/u1fa75/u1fa75_u1f914.png", "7,50,20201001/u1f914/u1f914_u1f382.png", "7,51,20241021/u1f355/u1f355_u1f914.png",
        "7,52,20201001/u1f914/u1f914_u1f339.png", "7,53,20230803/u1f438/u1f438_u1f914.png", "7,54,20210831/u1f984/u1f984_u1f914.png",
        "7,55,20201001/u1f914/u1f914_u1f451.png", "7,56,20201001/u1f914/u1f914_u1f48e.png", "7,57,20211115/u1fae0/u1fae0_u1f914.png",
        "7,58,20211115/u1fae1/u1fae1_u1f914.png", "7,59,20211115/u1f979/u1f979_u1f914.png", "8,8,20201001/u1f634/u1f634_u1f634.png",
        "8,9,20201001/u1f634/u1f634_u1f973.png", "8,10,20201001/u1f62d/u1f62d_u1f634.png", "8,11,20201001/u1f92f/u1f92f_u1f634.png",
        "8,12,20260202/u1f44d/u1f44d_u1f634.png", "8,13,20230301/u1f97a/u1f97a_u1f634.png", "8,14,20201001/u1f60d/u1f60d_u1f634.png",
        "8,15,20240530/u1f98b/u1f98b_u1f634.png", "8,16,20230127/u1f338/u1f338_u1f634.png", "8,17,20240530/u1f370/u1f370_u1f634.png",
        "8,18,20230301/u1f634/u1f634_u1f431.png", "8,19,20211115/u1f436/u1f436_u1f634.png", "8,20,20220815/u1f634/u1f634_u1f4af.png",
        "8,21,20230127/u1f353/u1f353_u1f634.png", "8,22,20230301/u1f634/u1f634_u1f308.png", "8,23,20241021/u26a1/u26a1_u1f634.png",
        "8,24,20201001/u1f601/u1f601_u1f634.png", "8,25,20201001/u1f923/u1f923_u1f634.png", "8,26,20201001/u1f60a/u1f60a_u1f634.png",
        "8,27,20201001/u1f643/u1f643_u1f634.png", "8,28,20201001/u1f609/u1f609_u1f634.png", "8,29,20201001/u1f61c/u1f61c_u1f634.png",
        "8,30,20201001/u1f92a/u1f92a_u1f634.png", "8,31,20201001/u1f917/u1f917_u1f634.png", "8,32,20201001/u1f92d/u1f92d_u1f634.png",
        "8,33,20211115/u1fae2/u1fae2_u1f634.png", "8,34,20211115/u1fae3/u1fae3_u1f634.png", "8,35,20201001/u1f92b/u1f92b_u1f634.png",
        "8,36,20201001/u1f644/u1f644_u1f634.png", "8,37,20201001/u1f62c/u1f62c_u1f634.png", "8,38,20201001/u1f637/u1f637_u1f634.png",
        "8,39,20201001/u1f975/u1f975_u1f634.png", "8,40,20201001/u1f976/u1f976_u1f634.png", "8,41,20201001/u1f634/u1f634_u1f920.png",
        "8,42,20201001/u1f608/u1f608_u1f634.png", "8,43,20201001/u1f634/u1f634_u1f47b.png", "8,44,20230301/u1f634/u1f634_u1f480.png",
        "8,45,20230301/u1f634/u1f634_u1f383.png", "8,46,20201001/u1f634/u1f634_u1f916.png", "8,47,20250130/u1f499/u1f499_u1f634.png",
        "8,48,20250130/u1fa77/u1fa77_u1f634.png", "8,49,20250130/u1fa75/u1fa75_u1f634.png", "8,50,20230301/u1f634/u1f634_u1f382.png",
        "8,51,20241021/u1f355/u1f355_u1f634.png", "8,52,20201001/u1f634/u1f634_u1f339.png", "8,53,20230803/u1f438/u1f438_u1f634.png",
        "8,54,20210831/u1f984/u1f984_u1f634.png", "8,55,20230301/u1f634/u1f634_u1f451.png", "8,56,20230301/u1f634/u1f634_u1f48e.png",
        "8,57,20211115/u1fae0/u1fae0_u1f634.png", "8,58,20211115/u1fae1/u1fae1_u1f634.png", "8,59,20211115/u1f979/u1f979_u1f634.png",
        "9,9,20260202/u1f973/u1f973_u1f973.png", "9,10,20201001/u1f62d/u1f62d_u1f973.png", "9,11,20230301/u1f92f/u1f92f_u1f973.png",
        "9,12,20260202/u1f44d/u1f44d_u1f973.png", "9,13,20230301/u1f97a/u1f97a_u1f973.png", "9,14,20201001/u1f60d/u1f60d_u1f973.png",
        "9,15,20240530/u1f973/u1f973_u1f98b.png", "9,16,20230127/u1f338/u1f338_u1f973.png", "9,17,20240530/u1f973/u1f973_u1f370.png",
        "9,18,20230301/u1f973/u1f973_u1f431.png", "9,19,20211115/u1f436/u1f436_u1f973.png", "9,20,20220815/u1f973/u1f973_u1f4af.png",
        "9,21,20230127/u1f353/u1f353_u1f973.png", "9,22,20230301/u1f973/u1f973_u1f308.png", "9,23,20241021/u26a1/u26a1_u1f973.png",
        "9,24,20201001/u1f601/u1f601_u1f973.png", "9,25,20230301/u1f923/u1f923_u1f973.png", "9,26,20201001/u1f60a/u1f60a_u1f973.png",
        "9,27,20201001/u1f643/u1f643_u1f973.png", "9,28,20201001/u1f609/u1f609_u1f973.png", "9,29,20201001/u1f61c/u1f61c_u1f973.png",
        "9,30,20201001/u1f92a/u1f92a_u1f973.png", "9,31,20201001/u1f917/u1f917_u1f973.png", "9,32,20201001/u1f92d/u1f92d_u1f973.png",
        "9,33,20211115/u1fae2/u1fae2_u1f973.png", "9,34,20211115/u1fae3/u1fae3_u1f973.png", "9,35,20201001/u1f92b/u1f92b_u1f973.png",
        "9,36,20201001/u1f644/u1f644_u1f973.png", "9,37,20201001/u1f62c/u1f62c_u1f973.png", "9,38,20201001/u1f637/u1f637_u1f973.png",
        "9,39,20201001/u1f975/u1f975_u1f973.png", "9,40,20230301/u1f976/u1f976_u1f973.png", "9,41,20201001/u1f920/u1f920_u1f973.png",
        "9,42,20201001/u1f608/u1f608_u1f973.png", "9,43,20201001/u1f973/u1f973_u1f47b.png", "9,44,20230301/u1f973/u1f973_u1f480.png",
        "9,45,20201001/u1f973/u1f973_u1f383.png", "9,46,20201001/u1f973/u1f973_u1f916.png", "9,47,20201001/u1f973/u1f973_u1f499.png",
        "9,48,20230821/u1fa77/u1fa77_u1f973.png", "9,49,20230821/u1fa75/u1fa75_u1f973.png", "9,50,20230301/u1f973/u1f973_u1f382.png",
        "9,51,20241021/u1f355/u1f355_u1f973.png", "9,52,20201001/u1f973/u1f973_u1f339.png", "9,53,20230803/u1f438/u1f438_u1f973.png",
        "9,54,20210831/u1f984/u1f984_u1f973.png", "9,55,20201001/u1f973/u1f973_u1f451.png", "9,56,20230301/u1f973/u1f973_u1f48e.png",
        "9,57,20211115/u1fae0/u1fae0_u1f973.png", "9,58,20211115/u1fae1/u1fae1_u1f973.png", "9,59,20211115/u1f979/u1f979_u1f973.png",
        "10,10,20201001/u1f62d/u1f62d_u1f62d.png", "10,11,20201001/u1f62d/u1f62d_u1f92f.png", "10,12,20260202/u1f44d/u1f44d_u1f62d.png",
        "10,13,20201001/u1f62d/u1f62d_u1f97a.png", "10,14,20241023/u1f62d/u1f62d_u1f60d.png", "10,15,20240530/u1f62d/u1f62d_u1f98b.png",
        "10,16,20230127/u1f338/u1f338_u1f62d.png", "10,17,20240530/u1f370/u1f370_u1f62d.png", "10,18,20240610/u1f62d/u1f62d_u1f431.png",
        "10,19,20211115/u1f436/u1f436_u1f62d.png", "10,20,20220815/u1f62d/u1f62d_u1f4af.png", "10,21,20230127/u1f353/u1f353_u1f62d.png",
        "10,22,20201001/u1f62d/u1f62d_u1f308.png", "10,23,20241021/u26a1/u26a1_u1f62d.png", "10,24,20201001/u1f601/u1f601_u1f62d.png",
        "10,25,20201001/u1f923/u1f923_u1f62d.png", "10,26,20201001/u1f62d/u1f62d_u1f60a.png", "10,27,20201001/u1f62d/u1f62d_u1f643.png",
        "10,28,20201001/u1f62d/u1f62d_u1f609.png", "10,29,20201001/u1f62d/u1f62d_u1f61c.png", "10,30,20201001/u1f62d/u1f62d_u1f92a.png",
        "10,31,20201001/u1f62d/u1f62d_u1f917.png", "10,32,20201001/u1f62d/u1f62d_u1f92d.png", "10,33,20211115/u1fae2/u1fae2_u1f62d.png",
        "10,34,20211115/u1fae3/u1fae3_u1f62d.png", "10,35,20201001/u1f62d/u1f62d_u1f92b.png", "10,36,20201001/u1f62d/u1f62d_u1f644.png",
        "10,37,20201001/u1f62d/u1f62d_u1f62c.png", "10,38,20201001/u1f62d/u1f62d_u1f637.png", "10,39,20201001/u1f62d/u1f62d_u1f975.png",
        "10,40,20201001/u1f62d/u1f62d_u1f976.png", "10,41,20230301/u1f62d/u1f62d_u1f920.png", "10,42,20201001/u1f62d/u1f62d_u1f608.png",
        "10,43,20230301/u1f62d/u1f62d_u1f47b.png", "10,44,20201001/u1f62d/u1f62d_u1f480.png", "10,45,20240610/u1f62d/u1f62d_u1f383.png",
        "10,46,20201001/u1f62d/u1f62d_u1f916.png", "10,47,20260128/u1f499/u1f499_u1f62d.png", "10,48,20250130/u1fa77/u1fa77_u1f62d.png",
        "10,49,20250130/u1fa75/u1fa75_u1f62d.png", "10,50,20240610/u1f62d/u1f62d_u1f382.png", "10,51,20241021/u1f355/u1f355_u1f62d.png",
        "10,52,20201001/u1f62d/u1f62d_u1f339.png", "10,53,20230803/u1f438/u1f438_u1f62d.png", "10,54,20210831/u1f984/u1f984_u1f62d.png",
        "10,55,20201001/u1f62d/u1f62d_u1f451.png", "10,56,20201001/u1f62d/u1f62d_u1f48e.png", "10,57,20230821/u1fae0/u1fae0_u1f62d.png",
        "10,58,20211115/u1fae1/u1fae1_u1f62d.png", "10,59,20211115/u1f979/u1f979_u1f62d.png", "11,11,20230301/u1f92f/u1f92f_u1f92f.png",
        "11,12,20260202/u1f44d/u1f44d_u1f92f.png", "11,13,20230301/u1f97a/u1f97a_u1f92f.png", "11,14,20201001/u1f60d/u1f60d_u1f92f.png",
        "11,15,20230803/u1f92f/u1f92f_u1f98b.png", "11,16,20230127/u1f338/u1f338_u1f92f.png", "11,17,20230803/u1f92f/u1f92f_u1f370.png",
        "11,18,20230301/u1f92f/u1f92f_u1f431.png", "11,19,20211115/u1f436/u1f436_u1f92f.png", "11,20,20220815/u1f92f/u1f92f_u1f4af.png",
        "11,21,20230127/u1f353/u1f353_u1f92f.png", "11,22,20230301/u1f92f/u1f92f_u1f308.png", "11,23,20241021/u26a1/u26a1_u1f92f.png",
        "11,24,20230301/u1f601/u1f601_u1f92f.png", "11,25,20230301/u1f923/u1f923_u1f92f.png", "11,26,20230301/u1f60a/u1f60a_u1f92f.png",
        "11,27,20230301/u1f643/u1f643_u1f92f.png", "11,28,20230301/u1f609/u1f609_u1f92f.png", "11,29,20230301/u1f61c/u1f61c_u1f92f.png",
        "11,30,20230301/u1f92a/u1f92a_u1f92f.png", "11,31,20201001/u1f917/u1f917_u1f92f.png", "11,32,20230301/u1f92d/u1f92d_u1f92f.png",
        "11,33,20211115/u1fae2/u1fae2_u1f92f.png", "11,34,20211115/u1fae3/u1fae3_u1f92f.png", "11,35,20230301/u1f92b/u1f92b_u1f92f.png",
        "11,36,20230301/u1f644/u1f644_u1f92f.png", "11,37,20230301/u1f62c/u1f62c_u1f92f.png", "11,38,20201001/u1f92f/u1f92f_u1f637.png",
        "11,39,20201001/u1f92f/u1f92f_u1f975.png", "11,40,20230301/u1f92f/u1f92f_u1f976.png", "11,41,20201001/u1f92f/u1f92f_u1f920.png",
        "11,42,20201001/u1f92f/u1f92f_u1f608.png", "11,43,20201001/u1f92f/u1f92f_u1f47b.png", "11,44,20230301/u1f92f/u1f92f_u1f480.png",
        "11,45,20201001/u1f92f/u1f92f_u1f383.png", "11,46,20201001/u1f92f/u1f92f_u1f916.png", "11,47,20250130/u1f499/u1f499_u1f92f.png",
        "11,48,20250130/u1fa77/u1fa77_u1f92f.png", "11,49,20250130/u1fa75/u1fa75_u1f92f.png", "11,50,20201001/u1f92f/u1f92f_u1f382.png",
        "11,51,20241021/u1f355/u1f355_u1f92f.png", "11,52,20201001/u1f92f/u1f92f_u1f339.png", "11,53,20230803/u1f438/u1f438_u1f92f.png",
        "11,54,20210831/u1f984/u1f984_u1f92f.png", "11,55,20201001/u1f92f/u1f92f_u1f451.png", "11,56,20230301/u1f92f/u1f92f_u1f48e.png",
        "11,57,20211115/u1fae0/u1fae0_u1f92f.png", "11,58,20211115/u1fae1/u1fae1_u1f92f.png", "11,59,20211115/u1f979/u1f979_u1f92f.png",
        "12,13,20260202/u1f44d/u1f44d_u1f97a.png", "12,14,20260202/u1f44d/u1f44d_u1f60d.png", "12,15,20260202/u1f44d/u1f44d_u1f98b.png",
        "12,16,20260202/u1f44d/u1f44d_u1f338.png", "12,17,20260202/u1f44d/u1f44d_u1f370.png", "12,18,20260202/u1f44d/u1f44d_u1f431.png",
        "12,19,20260202/u1f44d/u1f44d_u1f436.png", "12,20,20260202/u1f44d/u1f44d_u1f4af.png", "12,21,20260202/u1f44d/u1f44d_u1f353.png",
        "12,22,20260202/u1f44d/u1f44d_u1f308.png", "12,23,20260202/u1f44d/u1f44d_u26a1.png", "12,24,20260202/u1f44d/u1f44d_u1f601.png",
        "12,25,20260202/u1f44d/u1f44d_u1f923.png", "12,26,20260202/u1f44d/u1f44d_u1f60a.png", "12,27,20260202/u1f44d/u1f44d_u1f643.png",
        "12,28,20260202/u1f44d/u1f44d_u1f609.png", "12,29,20260202/u1f44d/u1f44d_u1f61c.png", "12,30,20260202/u1f44d/u1f44d_u1f92a.png",
        "12,31,20260202/u1f44d/u1f44d_u1f917.png", "12,32,20260202/u1f44d/u1f44d_u1f92d.png", "12,33,20260202/u1f44d/u1f44d_u1fae2.png",
        "12,34,20260202/u1f44d/u1f44d_u1fae3.png", "12,35,20260202/u1f44d/u1f44d_u1f92b.png", "12,36,20260202/u1f44d/u1f44d_u1f644.png",
        "12,37,20260202/u1f44d/u1f44d_u1f62c.png", "12,38,20260202/u1f44d/u1f44d_u1f637.png", "12,39,20260202/u1f44d/u1f44d_u1f975.png",
        "12,40,20260202/u1f44d/u1f44d_u1f976.png", "12,41,20260202/u1f44d/u1f44d_u1f920.png", "12,42,20260202/u1f44d/u1f44d_u1f608.png",
        "12,43,20260202/u1f44d/u1f44d_u1f47b.png", "12,44,20260202/u1f44d/u1f44d_u1f480.png", "12,45,20260202/u1f44d/u1f44d_u1f383.png",
        "12,46,20260202/u1f44d/u1f44d_u1f916.png", "12,47,20250430/u1f44d/u1f44d_u1f499.png", "12,48,20250430/u1f44d/u1f44d_u1fa77.png",
        "12,49,20250430/u1f44d/u1f44d_u1fa75.png", "12,50,20260202/u1f44d/u1f44d_u1f382.png", "12,51,20241021/u1f355/u1f355_u1f44d.png",
        "12,52,20260202/u1f44d/u1f44d_u1f339.png", "12,53,20230803/u1f438/u1f438_u1f44d.png", "12,54,20260202/u1f44d/u1f44d_u1f984.png",
        "12,55,20260202/u1f44d/u1f44d_u1f451.png", "12,56,20260202/u1f44d/u1f44d_u1f48e.png", "12,57,20260202/u1f44d/u1f44d_u1fae0.png",
        "12,58,20260202/u1f44d/u1f44d_u1fae1.png", "12,59,20260202/u1f44d/u1f44d_u1f979.png", "13,13,20230301/u1f97a/u1f97a_u1f97a.png",
        "13,14,20201001/u1f60d/u1f60d_u1f97a.png", "13,15,20220506/u1f97a/u1f97a_u1f98b.png", "13,16,20230127/u1f338/u1f338_u1f97a.png",
        "13,17,20260202/u1f97a/u1f97a_u1f370.png", "13,18,20230301/u1f97a/u1f97a_u1f431.png", "13,19,20211115/u1f436/u1f436_u1f97a.png",
        "13,20,20201001/u1f97a/u1f97a_u1f4af.png", "13,21,20230127/u1f353/u1f353_u1f97a.png", "13,22,20230301/u1f97a/u1f97a_u1f308.png",
        "13,23,20241021/u26a1/u26a1_u1f97a.png", "13,24,20201001/u1f601/u1f601_u1f97a.png", "13,25,20201001/u1f923/u1f923_u1f97a.png",
        "13,26,20201001/u1f60a/u1f60a_u1f97a.png", "13,27,20201001/u1f643/u1f643_u1f97a.png", "13,28,20201001/u1f609/u1f609_u1f97a.png",
        "13,29,20201001/u1f61c/u1f61c_u1f97a.png", "13,30,20201001/u1f92a/u1f92a_u1f97a.png", "13,31,20201001/u1f917/u1f917_u1f97a.png",
        "13,32,20201001/u1f97a/u1f97a_u1f92d.png", "13,33,20211115/u1fae2/u1fae2_u1f97a.png", "13,34,20211115/u1fae3/u1fae3_u1f97a.png",
        "13,35,20201001/u1f97a/u1f97a_u1f92b.png", "13,36,20201001/u1f644/u1f644_u1f97a.png", "13,37,20201001/u1f97a/u1f97a_u1f62c.png",
        "13,38,20201001/u1f97a/u1f97a_u1f637.png", "13,39,20201001/u1f97a/u1f97a_u1f975.png", "13,40,20230301/u1f97a/u1f97a_u1f976.png",
        "13,41,20201001/u1f97a/u1f97a_u1f920.png", "13,42,20201001/u1f97a/u1f97a_u1f608.png", "13,43,20230301/u1f97a/u1f97a_u1f47b.png",
        "13,44,20230301/u1f97a/u1f97a_u1f480.png", "13,45,20201001/u1f97a/u1f97a_u1f383.png", "13,46,20201001/u1f97a/u1f97a_u1f916.png",
        "13,47,20250130/u1f499/u1f499_u1f97a.png", "13,48,20250130/u1fa77/u1fa77_u1f97a.png", "13,49,20250130/u1fa75/u1fa75_u1f97a.png",
        "13,50,20230301/u1f97a/u1f97a_u1f382.png", "13,51,20241021/u1f355/u1f355_u1f97a.png", "13,52,20230301/u1f97a/u1f97a_u1f339.png",
        "13,53,20230803/u1f438/u1f438_u1f97a.png", "13,54,20210831/u1f984/u1f984_u1f97a.png", "13,55,20201001/u1f97a/u1f97a_u1f451.png",
        "13,56,20230301/u1f97a/u1f97a_u1f48e.png", "13,57,20211115/u1fae0/u1fae0_u1f97a.png", "13,58,20211115/u1fae1/u1fae1_u1f97a.png",
        "13,59,20211115/u1f979/u1f979_u1f97a.png", "14,14,20260202/u1f60d/u1f60d_u1f60d.png", "14,15,20220506/u1f60d/u1f60d_u1f98b.png",
        "14,16,20230127/u1f338/u1f338_u1f60d.png", "14,17,20220203/u1f60d/u1f60d_u1f370.png", "14,18,20201001/u1f60d/u1f60d_u1f431.png",
        "14,19,20211115/u1f436/u1f436_u1f60d.png", "14,20,20201001/u1f60d/u1f60d_u1f4af.png", "14,21,20230127/u1f353/u1f353_u1f60d.png",
        "14,22,20201001/u1f60d/u1f60d_u1f308.png", "14,23,20241021/u26a1/u26a1_u1f60d.png", "14,24,20201001/u1f601/u1f601_u1f60d.png",
        "14,25,20201001/u1f923/u1f923_u1f60d.png", "14,26,20201001/u1f60a/u1f60a_u1f60d.png", "14,27,20201001/u1f60d/u1f60d_u1f643.png",
        "14,28,20201001/u1f60d/u1f60d_u1f609.png", "14,29,20201001/u1f60d/u1f60d_u1f61c.png", "14,30,20201001/u1f60d/u1f60d_u1f92a.png",
        "14,31,20201001/u1f60d/u1f60d_u1f917.png", "14,32,20201001/u1f60d/u1f60d_u1f92d.png", "14,33,20211115/u1fae2/u1fae2_u1f60d.png",
        "14,34,20211115/u1fae3/u1fae3_u1f60d.png", "14,35,20201001/u1f60d/u1f60d_u1f92b.png", "14,36,20201001/u1f60d/u1f60d_u1f644.png",
        "14,37,20201001/u1f60d/u1f60d_u1f62c.png", "14,38,20201001/u1f60d/u1f60d_u1f637.png", "14,39,20201001/u1f60d/u1f60d_u1f975.png",
        "14,40,20201001/u1f60d/u1f60d_u1f976.png", "14,41,20201001/u1f60d/u1f60d_u1f920.png", "14,42,20201001/u1f60d/u1f60d_u1f608.png",
        "14,43,20201001/u1f60d/u1f60d_u1f47b.png", "14,44,20201001/u1f60d/u1f60d_u1f480.png", "14,45,20201001/u1f60d/u1f60d_u1f383.png",
        "14,46,20201001/u1f60d/u1f60d_u1f916.png", "14,47,20201001/u1f60d/u1f60d_u1f499.png", "14,48,20230821/u1fa77/u1fa77_u1f60d.png",
        "14,49,20230821/u1fa75/u1fa75_u1f60d.png", "14,50,20230301/u1f60d/u1f60d_u1f382.png", "14,51,20241021/u1f355/u1f355_u1f60d.png",
        "14,52,20201001/u1f60d/u1f60d_u1f339.png", "14,53,20230803/u1f438/u1f438_u1f60d.png", "14,54,20210831/u1f984/u1f984_u1f60d.png",
        "14,55,20201001/u1f60d/u1f60d_u1f451.png", "14,56,20230301/u1f60d/u1f60d_u1f48e.png", "14,57,20211115/u1fae0/u1fae0_u1f60d.png",
        "14,58,20211115/u1fae1/u1fae1_u1f60d.png", "14,59,20240610/u1f979/u1f979_u1f60d.png", "15,15,20250130/u1f98b/u1f98b_u1f98b.png",
        "15,16,20241021/u1f98b/u1f98b_u1f338.png", "15,17,20241021/u1f98b/u1f98b_u1f370.png", "15,18,20250731/u1f98b/u1f98b_u1f431.png",
        "15,19,20250430/u1f98b/u1f98b_u1f436.png", "15,20,20240206/u1f4af/u1f4af_u1f98b.png", "15,21,20241021/u1f98b/u1f98b_u1f353.png",
        "15,22,20241021/u1f308/u1f308_u1f98b.png", "15,23,20250430/u1f98b/u1f98b_u26a1.png", "15,24,20240206/u1f98b/u1f98b_u1f601.png",
        "15,25,20240530/u1f923/u1f923_u1f98b.png", "15,26,20240206/u1f98b/u1f98b_u1f60a.png", "15,27,20240206/u1f98b/u1f98b_u1f643.png",
        "15,28,20240206/u1f98b/u1f98b_u1f609.png", "15,29,20240530/u1f98b/u1f98b_u1f61c.png", "15,30,20240530/u1f98b/u1f98b_u1f92a.png",
        "15,31,20241021/u1f917/u1f917_u1f98b.png", "15,32,20250130/u1f98b/u1f98b_u1f92d.png", "15,33,20250130/u1f98b/u1f98b_u1fae2.png",
        "15,34,20241021/u1fae3/u1fae3_u1f98b.png", "15,35,20241021/u1f92b/u1f92b_u1f98b.png", "15,36,20240530/u1f98b/u1f98b_u1f644.png",
        "15,37,20240206/u1f98b/u1f98b_u1f62c.png", "15,38,20240530/u1f637/u1f637_u1f98b.png", "15,39,20240530/u1f975/u1f975_u1f98b.png",
        "15,40,20240530/u1f976/u1f976_u1f98b.png", "15,41,20240530/u1f920/u1f920_u1f98b.png", "15,42,20240530/u1f608/u1f608_u1f98b.png",
        "15,43,20260202/u1f47b/u1f47b_u1f98b.png", "15,44,20241021/u1f98b/u1f98b_u1f480.png", "15,45,20241021/u1f98b/u1f98b_u1f383.png",
        "15,46,20240206/u1f916/u1f916_u1f98b.png", "15,50,20240530/u1f382/u1f382_u1f98b.png", "15,51,20241021/u1f355/u1f355_u1f98b.png",
        "15,52,20241021/u1f98b/u1f98b_u1f339.png", "15,53,20250501/u1f98b/u1f98b_u1f438.png", "15,54,20240206/u1f984/u1f984_u1f98b.png",
        "15,55,20241021/u1f451/u1f451_u1f98b.png", "15,56,20240530/u1f48e/u1f48e_u1f98b.png", "15,57,20240530/u1fae0/u1fae0_u1f98b.png",
        "15,58,20241021/u1fae1/u1fae1_u1f98b.png", "15,59,20240530/u1f98b/u1f98b_u1f979.png", "16,16,20260202/u1f338/u1f338_u1f338.png",
        "16,18,20230127/u1f338/u1f338_u1f431.png", "16,19,20260202/u1f436/u1f436_u1f338.png", "16,20,20230127/u1f338/u1f338_u1f4af.png",
        "16,21,20260202/u1f353/u1f353_u1f338.png", "16,22,20230127/u1f338/u1f338_u1f308.png", "16,24,20230127/u1f338/u1f338_u1f601.png",
        "16,25,20230127/u1f338/u1f338_u1f923.png", "16,26,20230127/u1f338/u1f338_u1f60a.png", "16,27,20230127/u1f338/u1f338_u1f643.png",
        "16,28,20230127/u1f338/u1f338_u1f609.png", "16,29,20230127/u1f338/u1f338_u1f61c.png", "16,30,20230127/u1f338/u1f338_u1f92a.png",
        "16,31,20230127/u1f338/u1f338_u1f917.png", "16,32,20230127/u1f338/u1f338_u1f92d.png", "16,33,20260202/u1fae2/u1fae2_u1f338.png",
        "16,34,20260202/u1fae3/u1fae3_u1f338.png", "16,35,20230127/u1f338/u1f338_u1f92b.png", "16,36,20230127/u1f338/u1f338_u1f644.png",
        "16,37,20230127/u1f338/u1f338_u1f62c.png", "16,38,20230127/u1f338/u1f338_u1f637.png", "16,39,20230127/u1f338/u1f338_u1f975.png",
        "16,40,20230127/u1f338/u1f338_u1f976.png", "16,41,20230127/u1f338/u1f338_u1f920.png", "16,42,20230127/u1f338/u1f338_u1f608.png",
        "16,43,20230127/u1f338/u1f338_u1f47b.png", "16,44,20230127/u1f338/u1f338_u1f480.png", "16,45,20230127/u1f338/u1f338_u1f383.png",
        "16,46,20230127/u1f338/u1f338_u1f916.png", "16,47,20230127/u1f338/u1f338_u1f499.png", "16,48,20230821/u1fa77/u1fa77_u1f338.png",
        "16,49,20230821/u1fa75/u1fa75_u1f338.png", "16,50,20230127/u1f338/u1f338_u1f382.png", "16,51,20241021/u1f355/u1f355_u1f338.png",
        "16,52,20230127/u1f338/u1f338_u1f339.png", "16,53,20230803/u1f438/u1f438_u1f338.png", "16,54,20240214/u1f984/u1f984_u1f338.png",
        "16,55,20230127/u1f338/u1f338_u1f451.png", "16,56,20230127/u1f338/u1f338_u1f48e.png", "16,57,20260202/u1fae0/u1fae0_u1f338.png",
        "16,58,20260202/u1fae1/u1fae1_u1f338.png", "16,59,20260202/u1f979/u1f979_u1f338.png", "17,20,20240206/u1f4af/u1f4af_u1f370.png",
        "17,22,20250130/u1f308/u1f308_u1f370.png", "17,24,20240530/u1f370/u1f370_u1f601.png", "17,25,20240530/u1f923/u1f923_u1f370.png",
        "17,26,20240530/u1f370/u1f370_u1f60a.png", "17,27,20240530/u1f370/u1f370_u1f643.png", "17,28,20240530/u1f370/u1f370_u1f609.png",
        "17,29,20240530/u1f370/u1f370_u1f61c.png", "17,30,20240530/u1f370/u1f370_u1f92a.png", "17,31,20240530/u1f370/u1f370_u1f917.png",
        "17,32,20240530/u1f370/u1f370_u1f92d.png", "17,33,20240530/u1f370/u1f370_u1fae2.png", "17,34,20240530/u1f370/u1f370_u1fae3.png",
        "17,35,20240530/u1f370/u1f370_u1f92b.png", "17,36,20240530/u1f370/u1f370_u1f644.png", "17,37,20240530/u1f370/u1f370_u1f62c.png",
        "17,38,20240530/u1f637/u1f637_u1f370.png", "17,39,20240530/u1f975/u1f975_u1f370.png", "17,40,20240530/u1f976/u1f976_u1f370.png",
        "17,41,20240530/u1f920/u1f920_u1f370.png", "17,42,20240530/u1f608/u1f608_u1f370.png", "17,43,20260202/u1f47b/u1f47b_u1f370.png",
        "17,45,20250130/u1f383/u1f383_u1f370.png", "17,46,20240206/u1f916/u1f916_u1f370.png", "17,50,20240530/u1f382/u1f382_u1f370.png",
        "17,51,20241021/u1f355/u1f355_u1f370.png", "17,52,20261020/u1f339/u1f339_u1f370.png", "17,53,20261020/u1f438/u1f438_u1f370.png",
        "17,54,20240206/u1f984/u1f984_u1f370.png", "17,55,20241021/u1f451/u1f451_u1f370.png", "17,56,20240530/u1f48e/u1f48e_u1f370.png",
        "17,57,20261020/u1fae0/u1fae0_u1f370.png", "17,58,20240530/u1f370/u1f370_u1fae1.png", "17,59,20240530/u1f370/u1f370_u1f979.png",
        "18,18,20201001/u1f431/u1f431_u1f431.png", "18,19,20211115/u1f436/u1f436_u1f431.png", "18,20,20220815/u1f4af/u1f4af_u1f431.png",
        "18,21,20230127/u1f353/u1f353_u1f431.png", "18,22,20201001/u1f431/u1f431_u1f308.png", "18,24,20230301/u1f601/u1f601_u1f431.png",
        "18,25,20201001/u1f923/u1f923_u1f431.png", "18,26,20201001/u1f60a/u1f60a_u1f431.png", "18,27,20201001/u1f643/u1f643_u1f431.png",
        "18,28,20230301/u1f609/u1f609_u1f431.png", "18,29,20230301/u1f61c/u1f61c_u1f431.png", "18,30,20201001/u1f92a/u1f92a_u1f431.png",
        "18,31,20201001/u1f917/u1f917_u1f431.png", "18,32,20201001/u1f92d/u1f92d_u1f431.png", "18,33,20211115/u1fae2/u1fae2_u1f431.png",
        "18,34,20211115/u1fae3/u1fae3_u1f431.png", "18,35,20201001/u1f92b/u1f92b_u1f431.png", "18,36,20201001/u1f644/u1f644_u1f431.png",
        "18,37,20201001/u1f62c/u1f62c_u1f431.png", "18,38,20201001/u1f637/u1f637_u1f431.png", "18,39,20201001/u1f975/u1f975_u1f431.png",
        "18,40,20230301/u1f976/u1f976_u1f431.png", "18,41,20230301/u1f920/u1f920_u1f431.png", "18,42,20201001/u1f608/u1f608_u1f431.png",
        "18,43,20230216/u1f47b/u1f47b_u1f431.png", "18,44,20230216/u1f480/u1f480_u1f431.png", "18,45,20201001/u1f431/u1f431_u1f383.png",
        "18,46,20201001/u1f916/u1f916_u1f431.png", "18,50,20201001/u1f431/u1f431_u1f382.png", "18,51,20241021/u1f355/u1f355_u1f431.png",
        "18,52,20230127/u1f339/u1f339_u1f431.png", "18,53,20230803/u1f438/u1f438_u1f431.png", "18,54,20210831/u1f984/u1f984_u1f431.png",
        "18,55,20230216/u1f431/u1f431_u1f451.png", "18,56,20230216/u1f431/u1f431_u1f48e.png", "18,57,20211115/u1fae0/u1fae0_u1f431.png",
        "18,58,20211115/u1fae1/u1fae1_u1f431.png", "18,59,20211115/u1f979/u1f979_u1f431.png", "19,19,20211115/u1f436/u1f436_u1f436.png",
        "19,20,20211115/u1f436/u1f436_u1f4af.png", "19,21,20230127/u1f353/u1f353_u1f436.png", "19,22,20211115/u1f436/u1f436_u1f308.png",
        "19,24,20211115/u1f436/u1f436_u1f601.png", "19,25,20211115/u1f436/u1f436_u1f923.png", "19,26,20211115/u1f436/u1f436_u1f60a.png",
        "19,27,20211115/u1f436/u1f436_u1f643.png", "19,28,20211115/u1f436/u1f436_u1f609.png", "19,29,20211115/u1f436/u1f436_u1f61c.png",
        "19,30,20211115/u1f436/u1f436_u1f92a.png", "19,31,20211115/u1f436/u1f436_u1f917.png", "19,32,20211115/u1f436/u1f436_u1f92d.png",
        "19,33,20211115/u1fae2/u1fae2_u1f436.png", "19,34,20211115/u1fae3/u1fae3_u1f436.png", "19,35,20211115/u1f436/u1f436_u1f92b.png",
        "19,36,20211115/u1f436/u1f436_u1f644.png", "19,37,20211115/u1f436/u1f436_u1f62c.png", "19,38,20211115/u1f436/u1f436_u1f637.png",
        "19,39,20211115/u1f436/u1f436_u1f975.png", "19,40,20211115/u1f436/u1f436_u1f976.png", "19,41,20211115/u1f436/u1f436_u1f920.png",
        "19,42,20211115/u1f436/u1f436_u1f608.png", "19,43,20211115/u1f436/u1f436_u1f47b.png", "19,44,20211115/u1f436/u1f436_u1f480.png",
        "19,45,20211115/u1f436/u1f436_u1f383.png", "19,46,20211115/u1f436/u1f436_u1f916.png", "19,50,20211115/u1f436/u1f436_u1f382.png",
        "19,51,20241021/u1f355/u1f355_u1f436.png", "19,52,20211115/u1f436/u1f436_u1f339.png", "19,53,20230803/u1f438/u1f438_u1f436.png",
        "19,54,20211115/u1f436/u1f436_u1f984.png", "19,55,20211115/u1f436/u1f436_u1f451.png", "19,56,20211115/u1f436/u1f436_u1f48e.png",
        "19,57,20211115/u1fae0/u1fae0_u1f436.png", "19,58,20211115/u1fae1/u1fae1_u1f436.png", "19,59,20211115/u1f979/u1f979_u1f436.png",
        "20,20,20260202/u1f4af/u1f4af_u1f4af.png", "20,21,20230127/u1f353/u1f353_u1f4af.png", "20,22,20230216/u1f4af/u1f4af_u1f308.png",
        "20,23,20240206/u1f4af/u1f4af_u26a1.png", "20,24,20220815/u1f601/u1f601_u1f4af.png", "20,25,20220815/u1f923/u1f923_u1f4af.png",
        "20,26,20220815/u1f60a/u1f60a_u1f4af.png", "20,27,20201001/u1f643/u1f643_u1f4af.png", "20,28,20220815/u1f609/u1f609_u1f4af.png",
        "20,29,20220815/u1f61c/u1f61c_u1f4af.png", "20,30,20220815/u1f92a/u1f92a_u1f4af.png", "20,31,20220815/u1f917/u1f917_u1f4af.png",
        "20,32,20220815/u1f92d/u1f92d_u1f4af.png", "20,33,20211115/u1fae2/u1fae2_u1f4af.png", "20,34,20220815/u1fae3/u1fae3_u1f4af.png",
        "20,35,20220815/u1f92b/u1f92b_u1f4af.png", "20,36,20220815/u1f644/u1f644_u1f4af.png", "20,37,20220815/u1f62c/u1f62c_u1f4af.png",
        "20,38,20220815/u1f637/u1f637_u1f4af.png", "20,39,20220815/u1f975/u1f975_u1f4af.png", "20,40,20220815/u1f976/u1f976_u1f4af.png",
        "20,41,20201001/u1f920/u1f920_u1f4af.png", "20,42,20220815/u1f608/u1f608_u1f4af.png", "20,43,20230216/u1f47b/u1f47b_u1f4af.png",
        "20,44,20201001/u1f480/u1f480_u1f4af.png", "20,45,20230216/u1f4af/u1f4af_u1f383.png", "20,46,20201001/u1f916/u1f916_u1f4af.png",
        "20,47,20230821/u1f499/u1f499_u1f4af.png", "20,48,20230821/u1fa77/u1fa77_u1f4af.png", "20,49,20230821/u1fa75/u1fa75_u1f4af.png",
        "20,50,20260202/u1f4af/u1f4af_u1f382.png", "20,51,20241021/u1f4af/u1f4af_u1f355.png", "20,52,20230216/u1f4af/u1f4af_u1f339.png",
        "20,53,20230803/u1f438/u1f438_u1f4af.png", "20,54,20210831/u1f984/u1f984_u1f4af.png", "20,55,20230216/u1f4af/u1f4af_u1f451.png",
        "20,56,20220815/u1f4af/u1f4af_u1f48e.png", "20,57,20241023/u1fae0/u1fae0_u1f4af.png", "20,58,20211115/u1fae1/u1fae1_u1f4af.png",
        "20,59,20211115/u1f979/u1f979_u1f4af.png", "21,21,20260202/u1f353/u1f353_u1f353.png", "21,22,20230127/u1f353/u1f353_u1f308.png",
        "21,24,20230127/u1f353/u1f353_u1f601.png", "21,25,20230127/u1f353/u1f353_u1f923.png", "21,26,20230127/u1f353/u1f353_u1f60a.png",
        "21,27,20230127/u1f353/u1f353_u1f643.png", "21,28,20230127/u1f353/u1f353_u1f609.png", "21,29,20230127/u1f353/u1f353_u1f61c.png",
        "21,30,20230127/u1f353/u1f353_u1f92a.png", "21,31,20230127/u1f353/u1f353_u1f917.png", "21,32,20230127/u1f353/u1f353_u1f92d.png",
        "21,33,20211115/u1fae2/u1fae2_u1f353.png", "21,34,20211115/u1fae3/u1fae3_u1f353.png", "21,35,20230127/u1f353/u1f353_u1f92b.png",
        "21,36,20230127/u1f353/u1f353_u1f644.png", "21,37,20230127/u1f353/u1f353_u1f62c.png", "21,38,20230127/u1f353/u1f353_u1f637.png",
        "21,39,20230127/u1f353/u1f353_u1f975.png", "21,40,20230127/u1f353/u1f353_u1f976.png", "21,41,20230127/u1f353/u1f353_u1f920.png",
        "21,42,20230127/u1f353/u1f353_u1f608.png", "21,43,20230127/u1f353/u1f353_u1f47b.png", "21,44,20230127/u1f353/u1f353_u1f480.png",
        "21,45,20230127/u1f353/u1f353_u1f383.png", "21,46,20230127/u1f353/u1f353_u1f916.png", "21,50,20230127/u1f353/u1f353_u1f382.png",
        "21,51,20241021/u1f355/u1f355_u1f353.png", "21,52,20230127/u1f353/u1f353_u1f339.png", "21,53,20230803/u1f438/u1f438_u1f353.png",
        "21,54,20230127/u1f353/u1f353_u1f984.png", "21,55,20230127/u1f353/u1f353_u1f451.png", "21,56,20230127/u1f353/u1f353_u1f48e.png",
        "21,57,20211115/u1fae0/u1fae0_u1f353.png", "21,58,20211115/u1fae1/u1fae1_u1f353.png", "21,59,20211115/u1f979/u1f979_u1f353.png",
        "22,22,20230127/u1f308/u1f308_u1f308.png", "22,23,20250130/u1f308/u1f308_u26a1.png", "22,24,20201001/u1f601/u1f601_u1f308.png",
        "22,25,20230301/u1f923/u1f923_u1f308.png", "22,26,20201001/u1f60a/u1f60a_u1f308.png", "22,27,20230301/u1f643/u1f643_u1f308.png",
        "22,28,20230301/u1f609/u1f609_u1f308.png", "22,29,20230301/u1f61c/u1f61c_u1f308.png", "22,30,20230301/u1f92a/u1f92a_u1f308.png",
        "22,31,20201001/u1f917/u1f917_u1f308.png", "22,32,20201001/u1f92d/u1f92d_u1f308.png", "22,33,20211115/u1fae2/u1fae2_u1f308.png",
        "22,34,20211115/u1fae3/u1fae3_u1f308.png", "22,35,20201001/u1f92b/u1f92b_u1f308.png", "22,36,20201001/u1f644/u1f644_u1f308.png",
        "22,37,20201001/u1f62c/u1f62c_u1f308.png", "22,38,20201001/u1f637/u1f637_u1f308.png", "22,39,20201001/u1f975/u1f975_u1f308.png",
        "22,40,20230301/u1f976/u1f976_u1f308.png", "22,41,20230301/u1f920/u1f920_u1f308.png", "22,42,20201001/u1f608/u1f608_u1f308.png",
        "22,43,20201001/u1f47b/u1f47b_u1f308.png", "22,44,20201001/u1f480/u1f480_u1f308.png", "22,45,20230127/u1f383/u1f383_u1f308.png",
        "22,46,20230301/u1f916/u1f916_u1f308.png", "22,47,20230821/u1f499/u1f499_u1f308.png", "22,48,20230821/u1fa77/u1fa77_u1f308.png",
        "22,49,20230821/u1fa75/u1fa75_u1f308.png", "22,50,20230127/u1f308/u1f308_u1f382.png", "22,51,20241021/u1f355/u1f355_u1f308.png",
        "22,52,20230127/u1f339/u1f339_u1f308.png", "22,53,20230803/u1f438/u1f438_u1f308.png", "22,54,20210831/u1f984/u1f984_u1f308.png",
        "22,55,20201001/u1f451/u1f451_u1f308.png", "22,56,20241023/u1f48e/u1f48e_u1f308.png", "22,57,20211115/u1fae0/u1fae0_u1f308.png",
        "22,58,20211115/u1fae1/u1fae1_u1f308.png", "22,59,20211115/u1f979/u1f979_u1f308.png", "23,24,20241021/u26a1/u26a1_u1f601.png",
        "23,25,20241021/u26a1/u26a1_u1f923.png", "23,26,20241021/u26a1/u26a1_u1f60a.png", "23,27,20241021/u26a1/u26a1_u1f643.png",
        "23,28,20241021/u26a1/u26a1_u1f609.png", "23,29,20241021/u26a1/u26a1_u1f61c.png", "23,30,20241021/u26a1/u26a1_u1f92a.png",
        "23,31,20241021/u26a1/u26a1_u1f917.png", "23,32,20241021/u26a1/u26a1_u1f92d.png", "23,33,20241021/u26a1/u26a1_u1fae2.png",
        "23,34,20241021/u26a1/u26a1_u1fae3.png", "23,35,20241021/u26a1/u26a1_u1f92b.png", "23,36,20241021/u26a1/u26a1_u1f644.png",
        "23,37,20241021/u26a1/u26a1_u1f62c.png", "23,38,20250130/u26a1/u26a1_u1f637.png", "23,39,20241021/u26a1/u26a1_u1f975.png",
        "23,40,20241021/u26a1/u26a1_u1f976.png", "23,41,20241021/u26a1/u26a1_u1f920.png", "23,42,20241021/u26a1/u26a1_u1f608.png",
        "23,43,20260202/u1f47b/u1f47b_u26a1.png", "23,44,20250130/u26a1/u26a1_u1f480.png", "23,45,20241021/u26a1/u26a1_u1f383.png",
        "23,46,20240206/u1f916/u1f916_u26a1.png", "23,47,20251029/u26a1/u26a1_u1f499.png", "23,49,20251029/u26a1/u26a1_u1fa75.png",
        "23,50,20240530/u1f382/u1f382_u26a1.png", "23,51,20241021/u1f355/u1f355_u26a1.png", "23,52,20250130/u26a1/u26a1_u1f339.png",
        "23,53,20261020/u1f438/u1f438_u26a1.png", "23,54,20240206/u1f984/u1f984_u26a1.png", "23,55,20241021/u1f451/u1f451_u26a1.png",
        "23,56,20240530/u1f48e/u1f48e_u26a1.png", "23,57,20261020/u1fae0/u1fae0_u26a1.png", "23,58,20241021/u26a1/u26a1_u1fae1.png",
        "23,59,20241021/u26a1/u26a1_u1f979.png", "24,24,20201001/u1f601/u1f601_u1f601.png", "24,25,20201001/u1f601/u1f601_u1f923.png",
        "24,26,20201001/u1f601/u1f601_u1f60a.png", "24,27,20201001/u1f601/u1f601_u1f643.png", "24,28,20201001/u1f601/u1f601_u1f609.png",
        "24,29,20201001/u1f601/u1f601_u1f61c.png", "24,30,20201001/u1f601/u1f601_u1f92a.png", "24,31,20201001/u1f601/u1f601_u1f917.png",
        "24,32,20201001/u1f601/u1f601_u1f92d.png", "24,33,20211115/u1fae2/u1fae2_u1f601.png", "24,34,20211115/u1fae3/u1fae3_u1f601.png",
        "24,35,20201001/u1f601/u1f601_u1f92b.png", "24,36,20201001/u1f601/u1f601_u1f644.png", "24,37,20201001/u1f601/u1f601_u1f62c.png",
        "24,38,20201001/u1f601/u1f601_u1f637.png", "24,39,20201001/u1f601/u1f601_u1f975.png", "24,40,20201001/u1f601/u1f601_u1f976.png",
        "24,41,20201001/u1f601/u1f601_u1f920.png", "24,42,20201001/u1f601/u1f601_u1f608.png", "24,43,20201001/u1f601/u1f601_u1f47b.png",
        "24,44,20230301/u1f601/u1f601_u1f480.png", "24,45,20201001/u1f601/u1f601_u1f383.png", "24,46,20201001/u1f601/u1f601_u1f916.png",
        "24,47,20250130/u1f499/u1f499_u1f601.png", "24,48,20250130/u1fa77/u1fa77_u1f601.png", "24,49,20250130/u1fa75/u1fa75_u1f601.png",
        "24,50,20201001/u1f601/u1f601_u1f382.png", "24,51,20241021/u1f355/u1f355_u1f601.png", "24,52,20201001/u1f601/u1f601_u1f339.png",
        "24,53,20230803/u1f438/u1f438_u1f601.png", "24,54,20210831/u1f984/u1f984_u1f601.png", "24,55,20201001/u1f601/u1f601_u1f451.png",
        "24,56,20230301/u1f601/u1f601_u1f48e.png", "24,57,20211115/u1fae0/u1fae0_u1f601.png", "24,58,20211115/u1fae1/u1fae1_u1f601.png",
        "24,59,20211115/u1f979/u1f979_u1f601.png", "25,25,20201001/u1f923/u1f923_u1f923.png", "25,26,20201001/u1f923/u1f923_u1f60a.png",
        "25,27,20230301/u1f923/u1f923_u1f643.png", "25,28,20201001/u1f923/u1f923_u1f609.png", "25,29,20201001/u1f923/u1f923_u1f61c.png",
        "25,30,20201001/u1f923/u1f923_u1f92a.png", "25,31,20230301/u1f923/u1f923_u1f917.png", "25,32,20201001/u1f923/u1f923_u1f92d.png",
        "25,33,20211115/u1fae2/u1fae2_u1f923.png", "25,34,20211115/u1fae3/u1fae3_u1f923.png", "25,35,20201001/u1f923/u1f923_u1f92b.png",
        "25,36,20201001/u1f923/u1f923_u1f644.png", "25,37,20201001/u1f923/u1f923_u1f62c.png", "25,38,20201001/u1f923/u1f923_u1f637.png",
        "25,39,20201001/u1f923/u1f923_u1f975.png", "25,40,20230301/u1f923/u1f923_u1f976.png", "25,41,20201001/u1f923/u1f923_u1f920.png",
        "25,42,20201001/u1f923/u1f923_u1f608.png", "25,43,20230301/u1f923/u1f923_u1f47b.png", "25,44,20230301/u1f923/u1f923_u1f480.png",
        "25,45,20201001/u1f923/u1f923_u1f383.png", "25,46,20201001/u1f923/u1f923_u1f916.png", "25,47,20250130/u1f499/u1f499_u1f923.png",
        "25,48,20250130/u1fa77/u1fa77_u1f923.png", "25,49,20250130/u1fa75/u1fa75_u1f923.png", "25,50,20230301/u1f923/u1f923_u1f382.png",
        "25,51,20241021/u1f355/u1f355_u1f923.png", "25,52,20201001/u1f923/u1f923_u1f339.png", "25,53,20230803/u1f438/u1f438_u1f923.png",
        "25,54,20210831/u1f984/u1f984_u1f923.png", "25,55,20201001/u1f923/u1f923_u1f451.png", "25,56,20230301/u1f923/u1f923_u1f48e.png",
        "25,57,20230821/u1fae0/u1fae0_u1f923.png", "25,58,20211115/u1fae1/u1fae1_u1f923.png", "25,59,20211115/u1f979/u1f979_u1f923.png",
        "26,26,20201001/u1f60a/u1f60a_u1f60a.png", "26,27,20201001/u1f60a/u1f60a_u1f643.png", "26,28,20201001/u1f60a/u1f60a_u1f609.png",
        "26,29,20201001/u1f60a/u1f60a_u1f61c.png", "26,30,20201001/u1f60a/u1f60a_u1f92a.png", "26,31,20201001/u1f60a/u1f60a_u1f917.png",
        "26,32,20201001/u1f60a/u1f60a_u1f92d.png", "26,33,20211115/u1fae2/u1fae2_u1f60a.png", "26,34,20211115/u1fae3/u1fae3_u1f60a.png",
        "26,35,20201001/u1f60a/u1f60a_u1f92b.png", "26,36,20201001/u1f60a/u1f60a_u1f644.png", "26,37,20201001/u1f60a/u1f60a_u1f62c.png",
        "26,38,20201001/u1f60a/u1f60a_u1f637.png", "26,39,20201001/u1f60a/u1f60a_u1f975.png", "26,40,20201001/u1f60a/u1f60a_u1f976.png",
        "26,41,20201001/u1f60a/u1f60a_u1f920.png", "26,42,20201001/u1f60a/u1f60a_u1f608.png", "26,43,20201001/u1f60a/u1f60a_u1f47b.png",
        "26,44,20201001/u1f60a/u1f60a_u1f480.png", "26,45,20201001/u1f60a/u1f60a_u1f383.png", "26,46,20201001/u1f60a/u1f60a_u1f916.png",
        "26,47,20250130/u1f499/u1f499_u1f60a.png", "26,48,20250130/u1fa77/u1fa77_u1f60a.png", "26,50,20201001/u1f60a/u1f60a_u1f382.png",
        "26,51,20241021/u1f355/u1f355_u1f60a.png", "26,52,20201001/u1f60a/u1f60a_u1f339.png", "26,53,20230803/u1f438/u1f438_u1f60a.png",
        "26,54,20210831/u1f984/u1f984_u1f60a.png", "26,55,20201001/u1f60a/u1f60a_u1f451.png", "26,56,20230301/u1f60a/u1f60a_u1f48e.png",
        "26,57,20211115/u1fae0/u1fae0_u1f60a.png", "26,58,20211115/u1fae1/u1fae1_u1f60a.png", "26,59,20211115/u1f979/u1f979_u1f60a.png",
        "27,27,20230301/u1f643/u1f643_u1f643.png", "27,28,20201001/u1f643/u1f643_u1f609.png", "27,29,20201001/u1f643/u1f643_u1f61c.png",
        "27,30,20201001/u1f643/u1f643_u1f92a.png", "27,31,20201001/u1f917/u1f917_u1f643.png", "27,32,20201001/u1f643/u1f643_u1f92d.png",
        "27,33,20211115/u1fae2/u1fae2_u1f643.png", "27,34,20211115/u1fae3/u1fae3_u1f643.png", "27,35,20201001/u1f643/u1f643_u1f92b.png",
        "27,36,20201001/u1f643/u1f643_u1f644.png", "27,37,20201001/u1f643/u1f643_u1f62c.png", "27,38,20201001/u1f643/u1f643_u1f637.png",
        "27,39,20201001/u1f643/u1f643_u1f975.png", "27,40,20201001/u1f643/u1f643_u1f976.png", "27,41,20201001/u1f643/u1f643_u1f920.png",
        "27,42,20201001/u1f643/u1f643_u1f608.png", "27,43,20201001/u1f643/u1f643_u1f47b.png", "27,44,20201001/u1f643/u1f643_u1f480.png",
        "27,45,20201001/u1f643/u1f643_u1f383.png", "27,46,20201001/u1f643/u1f643_u1f916.png", "27,47,20231113/u1f643/u1f643_u1f499.png",
        "27,48,20231113/u1f643/u1f643_u1fa77.png", "27,49,20231113/u1f643/u1f643_u1fa75.png", "27,50,20201001/u1f643/u1f643_u1f382.png",
        "27,51,20241021/u1f355/u1f355_u1f643.png", "27,52,20201001/u1f643/u1f643_u1f339.png", "27,53,20230803/u1f438/u1f438_u1f643.png",
        "27,54,20210831/u1f984/u1f984_u1f643.png", "27,55,20201001/u1f643/u1f643_u1f451.png", "27,56,20230301/u1f643/u1f643_u1f48e.png",
        "27,57,20211115/u1fae0/u1fae0_u1f643.png", "27,58,20211115/u1fae1/u1fae1_u1f643.png", "27,59,20211115/u1f979/u1f979_u1f643.png",
        "28,28,20230301/u1f609/u1f609_u1f609.png", "28,29,20201001/u1f609/u1f609_u1f61c.png", "28,30,20201001/u1f609/u1f609_u1f92a.png",
        "28,31,20201001/u1f917/u1f917_u1f609.png", "28,32,20201001/u1f609/u1f609_u1f92d.png", "28,33,20211115/u1fae2/u1fae2_u1f609.png",
        "28,34,20211115/u1fae3/u1fae3_u1f609.png", "28,35,20201001/u1f609/u1f609_u1f92b.png", "28,36,20201001/u1f609/u1f609_u1f644.png",
        "28,37,20201001/u1f609/u1f609_u1f62c.png", "28,38,20201001/u1f609/u1f609_u1f637.png", "28,39,20201001/u1f609/u1f609_u1f975.png",
        "28,40,20201001/u1f609/u1f609_u1f976.png", "28,41,20201001/u1f609/u1f609_u1f920.png", "28,42,20201001/u1f609/u1f609_u1f608.png",
        "28,43,20201001/u1f609/u1f609_u1f47b.png", "28,44,20230301/u1f609/u1f609_u1f480.png", "28,45,20201001/u1f609/u1f609_u1f383.png",
        "28,46,20201001/u1f609/u1f609_u1f916.png", "28,47,20250130/u1f499/u1f499_u1f609.png", "28,48,20250130/u1fa77/u1fa77_u1f609.png",
        "28,49,20250130/u1fa75/u1fa75_u1f609.png", "28,50,20230301/u1f609/u1f609_u1f382.png", "28,51,20241021/u1f355/u1f355_u1f609.png",
        "28,52,20201001/u1f609/u1f609_u1f339.png", "28,53,20230803/u1f438/u1f438_u1f609.png", "28,54,20210831/u1f984/u1f984_u1f609.png",
        "28,55,20201001/u1f609/u1f609_u1f451.png", "28,56,20230301/u1f609/u1f609_u1f48e.png", "28,57,20211115/u1fae0/u1fae0_u1f609.png",
        "28,58,20211115/u1fae1/u1fae1_u1f609.png", "28,59,20211115/u1f979/u1f979_u1f609.png", "29,29,20201001/u1f61c/u1f61c_u1f61c.png",
        "29,30,20201001/u1f61c/u1f61c_u1f92a.png", "29,31,20230301/u1f917/u1f917_u1f61c.png", "29,32,20201001/u1f61c/u1f61c_u1f92d.png",
        "29,33,20211115/u1fae2/u1fae2_u1f61c.png", "29,34,20211115/u1fae3/u1fae3_u1f61c.png", "29,35,20201001/u1f61c/u1f61c_u1f92b.png",
        "29,36,20201001/u1f61c/u1f61c_u1f644.png", "29,37,20201001/u1f61c/u1f61c_u1f62c.png", "29,38,20201001/u1f61c/u1f61c_u1f637.png",
        "29,39,20201001/u1f61c/u1f61c_u1f975.png", "29,40,20230301/u1f61c/u1f61c_u1f976.png", "29,41,20201001/u1f61c/u1f61c_u1f920.png",
        "29,42,20201001/u1f61c/u1f61c_u1f608.png", "29,43,20201001/u1f61c/u1f61c_u1f47b.png", "29,44,20201001/u1f61c/u1f61c_u1f480.png",
        "29,45,20201001/u1f61c/u1f61c_u1f383.png", "29,46,20201001/u1f61c/u1f61c_u1f916.png", "29,47,20250130/u1f499/u1f499_u1f61c.png",
        "29,48,20250130/u1fa77/u1fa77_u1f61c.png", "29,49,20250130/u1fa75/u1fa75_u1f61c.png", "29,50,20201001/u1f61c/u1f61c_u1f382.png",
        "29,51,20241021/u1f355/u1f355_u1f61c.png", "29,52,20201001/u1f61c/u1f61c_u1f339.png", "29,53,20230803/u1f438/u1f438_u1f61c.png",
        "29,54,20210831/u1f984/u1f984_u1f61c.png", "29,55,20201001/u1f61c/u1f61c_u1f451.png", "29,56,20230301/u1f61c/u1f61c_u1f48e.png",
        "29,57,20211115/u1fae0/u1fae0_u1f61c.png", "29,58,20211115/u1fae1/u1fae1_u1f61c.png", "29,59,20211115/u1f979/u1f979_u1f61c.png",
        "30,30,20201001/u1f92a/u1f92a_u1f92a.png", "30,31,20201001/u1f917/u1f917_u1f92a.png", "30,32,20201001/u1f92a/u1f92a_u1f92d.png",
        "30,33,20211115/u1fae2/u1fae2_u1f92a.png", "30,34,20211115/u1fae3/u1fae3_u1f92a.png", "30,35,20201001/u1f92a/u1f92a_u1f92b.png",
        "30,36,20201001/u1f92a/u1f92a_u1f644.png", "30,37,20201001/u1f92a/u1f92a_u1f62c.png", "30,38,20201001/u1f92a/u1f92a_u1f637.png",
        "30,39,20201001/u1f92a/u1f92a_u1f975.png", "30,40,20230301/u1f92a/u1f92a_u1f976.png", "30,41,20201001/u1f92a/u1f92a_u1f920.png",
        "30,42,20201001/u1f92a/u1f92a_u1f608.png", "30,43,20201001/u1f92a/u1f92a_u1f47b.png", "30,44,20201001/u1f92a/u1f92a_u1f480.png",
        "30,45,20201001/u1f92a/u1f92a_u1f383.png", "30,46,20201001/u1f92a/u1f92a_u1f916.png", "30,47,20250130/u1f499/u1f499_u1f92a.png",
        "30,48,20250130/u1fa77/u1fa77_u1f92a.png", "30,49,20250130/u1fa75/u1fa75_u1f92a.png", "30,50,20201001/u1f92a/u1f92a_u1f382.png",
        "30,51,20241021/u1f355/u1f355_u1f92a.png", "30,52,20201001/u1f92a/u1f92a_u1f339.png", "30,53,20230803/u1f438/u1f438_u1f92a.png",
        "30,54,20210831/u1f984/u1f984_u1f92a.png", "30,55,20201001/u1f92a/u1f92a_u1f451.png", "30,56,20230301/u1f92a/u1f92a_u1f48e.png",
        "30,57,20211115/u1fae0/u1fae0_u1f92a.png", "30,58,20211115/u1fae1/u1fae1_u1f92a.png", "30,59,20211115/u1f979/u1f979_u1f92a.png",
        "31,31,20201001/u1f917/u1f917_u1f917.png", "31,32,20201001/u1f917/u1f917_u1f92d.png", "31,33,20211115/u1fae2/u1fae2_u1f917.png",
        "31,34,20211115/u1fae3/u1fae3_u1f917.png", "31,35,20201001/u1f917/u1f917_u1f92b.png", "31,36,20230301/u1f917/u1f917_u1f644.png",
        "31,37,20201001/u1f917/u1f917_u1f62c.png", "31,38,20201001/u1f917/u1f917_u1f637.png", "31,39,20201001/u1f917/u1f917_u1f975.png",
        "31,40,20201001/u1f917/u1f917_u1f976.png", "31,41,20230301/u1f917/u1f917_u1f920.png", "31,42,20201001/u1f917/u1f917_u1f608.png",
        "31,43,20230301/u1f917/u1f917_u1f47b.png", "31,44,20230301/u1f917/u1f917_u1f480.png", "31,45,20201001/u1f917/u1f917_u1f383.png",
        "31,46,20201001/u1f917/u1f917_u1f916.png", "31,47,20250130/u1f499/u1f499_u1f917.png", "31,48,20250130/u1fa77/u1fa77_u1f917.png",
        "31,49,20250130/u1fa75/u1fa75_u1f917.png", "31,50,20201001/u1f917/u1f917_u1f382.png", "31,51,20241021/u1f355/u1f355_u1f917.png",
        "31,52,20201001/u1f917/u1f917_u1f339.png", "31,53,20230803/u1f438/u1f438_u1f917.png", "31,54,20210831/u1f984/u1f984_u1f917.png",
        "31,55,20201001/u1f917/u1f917_u1f451.png", "31,56,20230301/u1f917/u1f917_u1f48e.png", "31,57,20211115/u1fae0/u1fae0_u1f917.png",
        "31,58,20211115/u1fae1/u1fae1_u1f917.png", "31,59,20211115/u1f979/u1f979_u1f917.png", "32,32,20201001/u1f92d/u1f92d_u1f92d.png",
        "32,33,20211115/u1fae2/u1fae2_u1f92d.png", "32,34,20211115/u1fae3/u1fae3_u1f92d.png", "32,35,20201001/u1f92b/u1f92b_u1f92d.png",
        "32,36,20201001/u1f644/u1f644_u1f92d.png", "32,37,20201001/u1f62c/u1f62c_u1f92d.png", "32,38,20201001/u1f92d/u1f92d_u1f637.png",
        "32,39,20201001/u1f92d/u1f92d_u1f975.png", "32,40,20201001/u1f92d/u1f92d_u1f976.png", "32,41,20201001/u1f92d/u1f92d_u1f920.png",
        "32,42,20201001/u1f92d/u1f92d_u1f608.png", "32,43,20201001/u1f92d/u1f92d_u1f47b.png", "32,44,20230301/u1f92d/u1f92d_u1f480.png",
        "32,45,20201001/u1f92d/u1f92d_u1f383.png", "32,46,20201001/u1f92d/u1f92d_u1f916.png", "32,47,20250130/u1f499/u1f499_u1f92d.png",
        "32,48,20250130/u1fa77/u1fa77_u1f92d.png", "32,49,20250130/u1fa75/u1fa75_u1f92d.png", "32,50,20230301/u1f92d/u1f92d_u1f382.png",
        "32,51,20241021/u1f355/u1f355_u1f92d.png", "32,52,20201001/u1f92d/u1f92d_u1f339.png", "32,53,20230803/u1f438/u1f438_u1f92d.png",
        "32,54,20210831/u1f984/u1f984_u1f92d.png", "32,55,20201001/u1f92d/u1f92d_u1f451.png", "32,56,20230301/u1f92d/u1f92d_u1f48e.png",
        "32,57,20211115/u1fae0/u1fae0_u1f92d.png", "32,58,20211115/u1fae1/u1fae1_u1f92d.png", "32,59,20211115/u1f979/u1f979_u1f92d.png",
        "33,33,20211115/u1fae2/u1fae2_u1fae2.png", "33,34,20211115/u1fae3/u1fae3_u1fae2.png", "33,35,20211115/u1fae2/u1fae2_u1f92b.png",
        "33,36,20211115/u1fae2/u1fae2_u1f644.png", "33,37,20211115/u1fae2/u1fae2_u1f62c.png", "33,38,20211115/u1fae2/u1fae2_u1f637.png",
        "33,39,20211115/u1fae2/u1fae2_u1f975.png", "33,40,20211115/u1fae2/u1fae2_u1f976.png", "33,41,20211115/u1fae2/u1fae2_u1f920.png",
        "33,42,20211115/u1fae2/u1fae2_u1f608.png", "33,43,20211115/u1fae2/u1fae2_u1f47b.png", "33,44,20211115/u1fae2/u1fae2_u1f480.png",
        "33,45,20211115/u1fae2/u1fae2_u1f383.png", "33,46,20211115/u1fae2/u1fae2_u1f916.png", "33,47,20250130/u1f499/u1f499_u1fae2.png",
        "33,48,20250130/u1fa77/u1fa77_u1fae2.png", "33,49,20250130/u1fa75/u1fa75_u1fae2.png", "33,50,20211115/u1fae2/u1fae2_u1f382.png",
        "33,51,20241021/u1f355/u1f355_u1fae2.png", "33,52,20211115/u1fae2/u1fae2_u1f339.png", "33,53,20230803/u1f438/u1f438_u1fae2.png",
        "33,54,20211115/u1fae2/u1fae2_u1f984.png", "33,55,20211115/u1fae2/u1fae2_u1f451.png", "33,56,20211115/u1fae2/u1fae2_u1f48e.png",
        "33,57,20260202/u1fae2/u1fae2_u1fae0.png", "33,58,20211115/u1fae2/u1fae2_u1fae1.png", "33,59,20211115/u1f979/u1f979_u1fae2.png",
        "34,34,20211115/u1fae3/u1fae3_u1fae3.png", "34,35,20211115/u1fae3/u1fae3_u1f92b.png", "34,36,20211115/u1fae3/u1fae3_u1f644.png",
        "34,37,20211115/u1fae3/u1fae3_u1f62c.png", "34,38,20211115/u1fae3/u1fae3_u1f637.png", "34,39,20211115/u1fae3/u1fae3_u1f975.png",
        "34,40,20211115/u1fae3/u1fae3_u1f976.png", "34,41,20211115/u1fae3/u1fae3_u1f920.png", "34,42,20211115/u1fae3/u1fae3_u1f608.png",
        "34,43,20211115/u1fae3/u1fae3_u1f47b.png", "34,44,20211115/u1fae3/u1fae3_u1f480.png", "34,45,20211115/u1fae3/u1fae3_u1f383.png",
        "34,46,20211115/u1fae3/u1fae3_u1f916.png", "34,47,20250130/u1f499/u1f499_u1fae3.png", "34,48,20250130/u1fa77/u1fa77_u1fae3.png",
        "34,49,20250130/u1fa75/u1fa75_u1fae3.png", "34,50,20211115/u1fae3/u1fae3_u1f382.png", "34,51,20241021/u1f355/u1f355_u1fae3.png",
        "34,52,20211115/u1fae3/u1fae3_u1f339.png", "34,53,20230803/u1f438/u1f438_u1fae3.png", "34,54,20211115/u1fae3/u1fae3_u1f984.png",
        "34,55,20211115/u1fae3/u1fae3_u1f451.png", "34,56,20211115/u1fae3/u1fae3_u1f48e.png", "34,57,20260202/u1fae3/u1fae3_u1fae0.png",
        "34,58,20211115/u1fae3/u1fae3_u1fae1.png", "34,59,20211115/u1f979/u1f979_u1fae3.png", "35,35,20201001/u1f92b/u1f92b_u1f92b.png",
        "35,36,20201001/u1f644/u1f644_u1f92b.png", "35,37,20201001/u1f62c/u1f62c_u1f92b.png", "35,38,20201001/u1f92b/u1f92b_u1f637.png",
        "35,39,20201001/u1f92b/u1f92b_u1f975.png", "35,40,20201001/u1f92b/u1f92b_u1f976.png", "35,41,20201001/u1f92b/u1f92b_u1f920.png",
        "35,42,20201001/u1f92b/u1f92b_u1f608.png", "35,43,20201001/u1f92b/u1f92b_u1f47b.png", "35,44,20230301/u1f92b/u1f92b_u1f480.png",
        "35,45,20201001/u1f92b/u1f92b_u1f383.png", "35,46,20201001/u1f92b/u1f92b_u1f916.png", "35,47,20250130/u1f499/u1f499_u1f92b.png",
        "35,48,20250130/u1fa77/u1fa77_u1f92b.png", "35,49,20250130/u1fa75/u1fa75_u1f92b.png", "35,50,20201001/u1f92b/u1f92b_u1f382.png",
        "35,51,20241021/u1f355/u1f355_u1f92b.png", "35,52,20201001/u1f92b/u1f92b_u1f339.png", "35,53,20230803/u1f438/u1f438_u1f92b.png",
        "35,54,20210831/u1f984/u1f984_u1f92b.png", "35,55,20201001/u1f92b/u1f92b_u1f451.png", "35,56,20230301/u1f92b/u1f92b_u1f48e.png",
        "35,57,20211115/u1fae0/u1fae0_u1f92b.png", "35,58,20211115/u1fae1/u1fae1_u1f92b.png", "35,59,20211115/u1f979/u1f979_u1f92b.png",
        "36,36,20201001/u1f644/u1f644_u1f644.png", "36,37,20201001/u1f644/u1f644_u1f62c.png", "36,38,20201001/u1f644/u1f644_u1f637.png",
        "36,39,20201001/u1f644/u1f644_u1f975.png", "36,40,20201001/u1f644/u1f644_u1f976.png", "36,41,20201001/u1f644/u1f644_u1f920.png",
        "36,42,20201001/u1f644/u1f644_u1f608.png", "36,43,20201001/u1f644/u1f644_u1f47b.png", "36,44,20201001/u1f644/u1f644_u1f480.png",
        "36,45,20201001/u1f644/u1f644_u1f383.png", "36,46,20201001/u1f644/u1f644_u1f916.png", "36,47,20250130/u1f499/u1f499_u1f644.png",
        "36,48,20250130/u1fa77/u1fa77_u1f644.png", "36,49,20250130/u1fa75/u1fa75_u1f644.png", "36,50,20201001/u1f644/u1f644_u1f382.png",
        "36,51,20241021/u1f355/u1f355_u1f644.png", "36,52,20201001/u1f644/u1f644_u1f339.png", "36,53,20230803/u1f438/u1f438_u1f644.png",
        "36,54,20210831/u1f984/u1f984_u1f644.png", "36,55,20201001/u1f644/u1f644_u1f451.png", "36,56,20230301/u1f644/u1f644_u1f48e.png",
        "36,57,20211115/u1fae0/u1fae0_u1f644.png", "36,58,20211115/u1fae1/u1fae1_u1f644.png", "36,59,20211115/u1f979/u1f979_u1f644.png",
        "37,37,20201001/u1f62c/u1f62c_u1f62c.png", "37,38,20201001/u1f62c/u1f62c_u1f637.png", "37,39,20201001/u1f62c/u1f62c_u1f975.png",
        "37,40,20201001/u1f62c/u1f62c_u1f976.png", "37,41,20201001/u1f62c/u1f62c_u1f920.png", "37,42,20201001/u1f62c/u1f62c_u1f608.png",
        "37,43,20201001/u1f62c/u1f62c_u1f47b.png", "37,44,20230301/u1f62c/u1f62c_u1f480.png", "37,45,20201001/u1f62c/u1f62c_u1f383.png",
        "37,46,20201001/u1f62c/u1f62c_u1f916.png", "37,47,20250130/u1f499/u1f499_u1f62c.png", "37,48,20250130/u1fa77/u1fa77_u1f62c.png",
        "37,49,20250130/u1fa75/u1fa75_u1f62c.png", "37,50,20201001/u1f62c/u1f62c_u1f382.png", "37,51,20241021/u1f355/u1f355_u1f62c.png",
        "37,52,20201001/u1f62c/u1f62c_u1f339.png", "37,53,20230803/u1f438/u1f438_u1f62c.png", "37,54,20210831/u1f984/u1f984_u1f62c.png",
        "37,55,20201001/u1f62c/u1f62c_u1f451.png", "37,56,20230301/u1f62c/u1f62c_u1f48e.png", "37,57,20211115/u1fae0/u1fae0_u1f62c.png",
        "37,58,20211115/u1fae1/u1fae1_u1f62c.png", "37,59,20211115/u1f979/u1f979_u1f62c.png", "38,38,20201001/u1f637/u1f637_u1f637.png",
        "38,39,20201001/u1f637/u1f637_u1f975.png", "38,40,20201001/u1f637/u1f637_u1f976.png", "38,41,20201001/u1f637/u1f637_u1f920.png",
        "38,42,20201001/u1f637/u1f637_u1f608.png", "38,43,20201001/u1f637/u1f637_u1f47b.png", "38,44,20230301/u1f637/u1f637_u1f480.png",
        "38,45,20201001/u1f637/u1f637_u1f383.png", "38,46,20201001/u1f637/u1f637_u1f916.png", "38,47,20250130/u1f499/u1f499_u1f637.png",
        "38,48,20250130/u1fa77/u1fa77_u1f637.png", "38,49,20250130/u1fa75/u1fa75_u1f637.png", "38,50,20201001/u1f637/u1f637_u1f382.png",
        "38,51,20241021/u1f355/u1f355_u1f637.png", "38,52,20201001/u1f637/u1f637_u1f339.png", "38,53,20230803/u1f438/u1f438_u1f637.png",
        "38,54,20210831/u1f984/u1f984_u1f637.png", "38,55,20201001/u1f637/u1f637_u1f451.png", "38,56,20230301/u1f637/u1f637_u1f48e.png",
        "38,57,20211115/u1fae0/u1fae0_u1f637.png", "38,58,20211115/u1fae1/u1fae1_u1f637.png", "38,59,20211115/u1f979/u1f979_u1f637.png",
        "39,39,20201001/u1f975/u1f975_u1f975.png", "39,40,20201001/u1f975/u1f975_u1f976.png", "39,41,20201001/u1f975/u1f975_u1f920.png",
        "39,42,20201001/u1f975/u1f975_u1f608.png", "39,43,20201001/u1f975/u1f975_u1f47b.png", "39,44,20201001/u1f975/u1f975_u1f480.png",
        "39,45,20201001/u1f975/u1f975_u1f383.png", "39,46,20201001/u1f975/u1f975_u1f916.png", "39,47,20250130/u1f499/u1f499_u1f975.png",
        "39,48,20250130/u1fa77/u1fa77_u1f975.png", "39,49,20250130/u1fa75/u1fa75_u1f975.png", "39,50,20201001/u1f975/u1f975_u1f382.png",
        "39,51,20241021/u1f355/u1f355_u1f975.png", "39,52,20201001/u1f975/u1f975_u1f339.png", "39,53,20230803/u1f438/u1f438_u1f975.png",
        "39,54,20210831/u1f984/u1f984_u1f975.png", "39,55,20201001/u1f975/u1f975_u1f451.png", "39,56,20201001/u1f975/u1f975_u1f48e.png",
        "39,57,20211115/u1fae0/u1fae0_u1f975.png", "39,58,20211115/u1fae1/u1fae1_u1f975.png", "39,59,20211115/u1f979/u1f979_u1f975.png",
        "40,40,20230301/u1f976/u1f976_u1f976.png", "40,41,20201001/u1f976/u1f976_u1f920.png", "40,42,20201001/u1f976/u1f976_u1f608.png",
        "40,43,20201001/u1f976/u1f976_u1f47b.png", "40,44,20230301/u1f976/u1f976_u1f480.png", "40,45,20201001/u1f976/u1f976_u1f383.png",
        "40,46,20201001/u1f976/u1f976_u1f916.png", "40,47,20250130/u1f499/u1f499_u1f976.png", "40,48,20250130/u1fa77/u1fa77_u1f976.png",
        "40,49,20250130/u1fa75/u1fa75_u1f976.png", "40,50,20230301/u1f976/u1f976_u1f382.png", "40,51,20241021/u1f355/u1f355_u1f976.png",
        "40,52,20201001/u1f976/u1f976_u1f339.png", "40,53,20230803/u1f438/u1f438_u1f976.png", "40,54,20240214/u1f984/u1f984_u1f976.png",
        "40,55,20201001/u1f976/u1f976_u1f451.png", "40,56,20230301/u1f976/u1f976_u1f48e.png", "40,57,20211115/u1fae0/u1fae0_u1f976.png",
        "40,58,20211115/u1fae1/u1fae1_u1f976.png", "40,59,20211115/u1f979/u1f979_u1f976.png", "41,41,20201001/u1f920/u1f920_u1f920.png",
        "41,42,20201001/u1f608/u1f608_u1f920.png", "41,43,20201001/u1f920/u1f920_u1f47b.png", "41,44,20201001/u1f920/u1f920_u1f480.png",
        "41,45,20201001/u1f920/u1f920_u1f383.png", "41,46,20201001/u1f920/u1f920_u1f916.png", "41,47,20230818/u1f920/u1f920_u1f499.png",
        "41,48,20230821/u1fa77/u1fa77_u1f920.png", "41,49,20230821/u1fa75/u1fa75_u1f920.png", "41,50,20201001/u1f920/u1f920_u1f382.png",
        "41,51,20241021/u1f355/u1f355_u1f920.png", "41,52,20201001/u1f920/u1f920_u1f339.png", "41,53,20230803/u1f438/u1f438_u1f920.png",
        "41,54,20210831/u1f984/u1f984_u1f920.png", "41,55,20201001/u1f920/u1f920_u1f451.png", "41,56,20230301/u1f920/u1f920_u1f48e.png",
        "41,57,20211115/u1fae0/u1fae0_u1f920.png", "41,58,20211115/u1fae1/u1fae1_u1f920.png", "41,59,20211115/u1f979/u1f979_u1f920.png",
        "42,42,20201001/u1f608/u1f608_u1f608.png", "42,43,20201001/u1f608/u1f608_u1f47b.png", "42,44,20201001/u1f608/u1f608_u1f480.png",
        "42,45,20201001/u1f608/u1f608_u1f383.png", "42,46,20201001/u1f608/u1f608_u1f916.png", "42,47,20250130/u1f499/u1f499_u1f608.png",
        "42,48,20250130/u1fa77/u1fa77_u1f608.png", "42,49,20250130/u1fa75/u1fa75_u1f608.png", "42,50,20201001/u1f608/u1f608_u1f382.png",
        "42,51,20241021/u1f355/u1f355_u1f608.png", "42,52,20201001/u1f608/u1f608_u1f339.png", "42,53,20230803/u1f438/u1f438_u1f608.png",
        "42,54,20210831/u1f984/u1f984_u1f608.png", "42,55,20201001/u1f608/u1f608_u1f451.png", "42,56,20201001/u1f608/u1f608_u1f48e.png",
        "42,57,20211115/u1fae0/u1fae0_u1f608.png", "42,58,20211115/u1fae1/u1fae1_u1f608.png", "42,59,20211115/u1f979/u1f979_u1f608.png",
        "43,43,20230216/u1f47b/u1f47b_u1f47b.png", "43,44,20230216/u1f480/u1f480_u1f47b.png", "43,45,20201001/u1f47b/u1f47b_u1f383.png",
        "43,46,20201001/u1f916/u1f916_u1f47b.png", "43,47,20201001/u1f47b/u1f47b_u1f499.png", "43,48,20260202/u1f47b/u1f47b_u1fa77.png",
        "43,49,20260202/u1f47b/u1f47b_u1fa75.png", "43,50,20201001/u1f47b/u1f47b_u1f382.png", "43,51,20241021/u1f355/u1f355_u1f47b.png",
        "43,52,20201001/u1f47b/u1f47b_u1f339.png", "43,53,20230803/u1f438/u1f438_u1f47b.png", "43,54,20210831/u1f984/u1f984_u1f47b.png",
        "43,55,20230216/u1f47b/u1f47b_u1f451.png", "43,56,20230216/u1f47b/u1f47b_u1f48e.png", "43,57,20211115/u1fae0/u1fae0_u1f47b.png",
        "43,58,20211115/u1fae1/u1fae1_u1f47b.png", "43,59,20211115/u1f979/u1f979_u1f47b.png", "44,44,20201001/u1f480/u1f480_u1f480.png",
        "44,45,20201001/u1f480/u1f480_u1f383.png", "44,46,20201001/u1f480/u1f480_u1f916.png", "44,47,20250130/u1f499/u1f499_u1f480.png",
        "44,48,20250130/u1fa77/u1fa77_u1f480.png", "44,49,20250130/u1fa75/u1fa75_u1f480.png", "44,50,20201001/u1f480/u1f480_u1f382.png",
        "44,51,20241021/u1f355/u1f355_u1f480.png", "44,52,20201001/u1f480/u1f480_u1f339.png", "44,53,20230803/u1f438/u1f438_u1f480.png",
        "44,54,20210831/u1f984/u1f984_u1f480.png", "44,55,20240610/u1f480/u1f480_u1f451.png", "44,56,20230216/u1f480/u1f480_u1f48e.png",
        "44,57,20211115/u1fae0/u1fae0_u1f480.png", "44,58,20211115/u1fae1/u1fae1_u1f480.png", "44,59,20211115/u1f979/u1f979_u1f480.png",
        "45,45,20230127/u1f383/u1f383_u1f383.png", "45,46,20201001/u1f916/u1f916_u1f383.png", "45,47,20250130/u1f499/u1f499_u1f383.png",
        "45,48,20250130/u1fa77/u1fa77_u1f383.png", "45,49,20250130/u1fa75/u1fa75_u1f383.png", "45,50,20230127/u1f383/u1f383_u1f382.png",
        "45,51,20241021/u1f355/u1f355_u1f383.png", "45,52,20230127/u1f339/u1f339_u1f383.png", "45,53,20230803/u1f438/u1f438_u1f383.png",
        "45,54,20210831/u1f984/u1f984_u1f383.png", "45,55,20230127/u1f383/u1f383_u1f451.png", "45,56,20230127/u1f383/u1f383_u1f48e.png",
        "45,57,20211115/u1fae0/u1fae0_u1f383.png", "45,58,20211115/u1fae1/u1fae1_u1f383.png", "45,59,20211115/u1f979/u1f979_u1f383.png",
        "46,46,20201001/u1f916/u1f916_u1f916.png", "46,47,20240206/u1f916/u1f916_u1f499.png", "46,48,20240206/u1f916/u1f916_u1fa77.png",
        "46,49,20240206/u1f916/u1f916_u1fa75.png", "46,50,20201001/u1f916/u1f916_u1f382.png", "46,51,20241021/u1f355/u1f355_u1f916.png",
        "46,52,20201001/u1f916/u1f916_u1f339.png", "46,53,20230803/u1f438/u1f438_u1f916.png", "46,54,20210831/u1f984/u1f984_u1f916.png",
        "46,55,20201001/u1f916/u1f916_u1f451.png", "46,56,20230301/u1f916/u1f916_u1f48e.png", "46,57,20211115/u1fae0/u1fae0_u1f916.png",
        "46,58,20211115/u1fae1/u1fae1_u1f916.png", "46,59,20211115/u1f979/u1f979_u1f916.png", "47,47,20230821/u1f499/u1f499_u1f499.png",
        "47,48,20230821/u1fa77/u1fa77_u1f499.png", "47,49,20230821/u1fa75/u1fa75_u1f499.png", "47,50,20230821/u1f499/u1f499_u1f382.png",
        "47,51,20241021/u1f355/u1f355_u1f499.png", "47,52,20230821/u1f499/u1f499_u1f339.png", "47,53,20261020/u1f438/u1f438_u1f499.png",
        "47,54,20210831/u1f984/u1f984_u1f499.png", "47,55,20230821/u1f499/u1f499_u1f451.png", "47,56,20230821/u1f499/u1f499_u1f48e.png",
        "47,57,20230818/u1fae0/u1fae0_u1f499.png", "47,58,20250130/u1f499/u1f499_u1fae1.png", "47,59,20250130/u1f499/u1f499_u1f979.png",
        "48,48,20230821/u1fa77/u1fa77_u1fa77.png", "48,49,20230818/u1fa75/u1fa75_u1fa77.png", "48,50,20230821/u1fa77/u1fa77_u1f382.png",
        "48,51,20241021/u1f355/u1f355_u1fa77.png", "48,52,20230821/u1fa77/u1fa77_u1f339.png", "48,53,20261020/u1f438/u1f438_u1fa77.png",
        "48,54,20230821/u1fa77/u1fa77_u1f984.png", "48,55,20230821/u1fa77/u1fa77_u1f451.png", "48,56,20230821/u1fa77/u1fa77_u1f48e.png",
        "48,57,20230818/u1fae0/u1fae0_u1fa77.png", "48,58,20250130/u1fa77/u1fa77_u1fae1.png", "48,59,20250130/u1fa77/u1fa77_u1f979.png",
        "49,49,20230821/u1fa75/u1fa75_u1fa75.png", "49,50,20230821/u1fa75/u1fa75_u1f382.png", "49,51,20241021/u1f355/u1f355_u1fa75.png",
        "49,52,20230821/u1fa75/u1fa75_u1f339.png", "49,53,20261020/u1f438/u1f438_u1fa75.png", "49,54,20230821/u1fa75/u1fa75_u1f984.png",
        "49,55,20230821/u1fa75/u1fa75_u1f451.png", "49,56,20230821/u1fa75/u1fa75_u1f48e.png", "49,57,20230818/u1fae0/u1fae0_u1fa75.png",
        "49,58,20250130/u1fa75/u1fa75_u1fae1.png", "49,59,20250130/u1fa75/u1fa75_u1f979.png", "50,50,20240610/u1f382/u1f382_u1f382.png",
        "50,51,20241021/u1f355/u1f355_u1f382.png", "50,52,20230127/u1f339/u1f339_u1f382.png", "50,53,20230803/u1f438/u1f438_u1f382.png",
        "50,54,20210831/u1f984/u1f984_u1f382.png", "50,55,20201001/u1f451/u1f451_u1f382.png", "50,56,20240610/u1f48e/u1f48e_u1f382.png",
        "50,57,20211115/u1fae0/u1fae0_u1f382.png", "50,58,20211115/u1fae1/u1fae1_u1f382.png", "50,59,20211115/u1f979/u1f979_u1f382.png",
        "51,51,20241021/u1f355/u1f355_u1f355.png", "51,52,20241021/u1f355/u1f355_u1f339.png", "51,53,20241021/u1f355/u1f355_u1f438.png",
        "51,54,20241021/u1f984/u1f984_u1f355.png", "51,55,20241021/u1f355/u1f355_u1f451.png", "51,56,20241021/u1f355/u1f355_u1f48e.png",
        "51,57,20241021/u1f355/u1f355_u1fae0.png", "51,58,20241021/u1f355/u1f355_u1fae1.png", "51,59,20241021/u1f355/u1f355_u1f979.png",
        "52,52,20230127/u1f339/u1f339_u1f339.png", "52,53,20230803/u1f438/u1f438_u1f339.png", "52,54,20210831/u1f984/u1f984_u1f339.png",
        "52,55,20230127/u1f339/u1f339_u1f451.png", "52,56,20230127/u1f339/u1f339_u1f48e.png", "52,57,20211115/u1fae0/u1fae0_u1f339.png",
        "52,58,20211115/u1fae1/u1fae1_u1f339.png", "52,59,20211115/u1f979/u1f979_u1f339.png", "53,53,20230803/u1f438/u1f438_u1f438.png",
        "53,54,20230803/u1f438/u1f438_u1f984.png", "53,55,20230803/u1f438/u1f438_u1f451.png", "53,56,20230803/u1f438/u1f438_u1f48e.png",
        "53,57,20230803/u1f438/u1f438_u1fae0.png", "53,58,20230803/u1f438/u1f438_u1fae1.png", "53,59,20230803/u1f438/u1f438_u1f979.png",
        "54,54,20240214/u1f984/u1f984_u1f984.png", "54,55,20210831/u1f984/u1f984_u1f451.png", "54,56,20210831/u1f984/u1f984_u1f48e.png",
        "54,57,20211115/u1fae0/u1fae0_u1f984.png", "54,58,20211115/u1fae1/u1fae1_u1f984.png", "54,59,20211115/u1f979/u1f979_u1f984.png",
        "55,55,20230216/u1f451/u1f451_u1f451.png", "55,56,20230216/u1f451/u1f451_u1f48e.png", "55,57,20211115/u1fae0/u1fae0_u1f451.png",
        "55,58,20211115/u1fae1/u1fae1_u1f451.png", "55,59,20211115/u1f979/u1f979_u1f451.png", "56,56,20240610/u1f48e/u1f48e_u1f48e.png",
        "56,57,20211115/u1fae0/u1fae0_u1f48e.png", "56,58,20211115/u1fae1/u1fae1_u1f48e.png", "56,59,20211115/u1f979/u1f979_u1f48e.png",
        "57,57,20260202/u1fae0/u1fae0_u1fae0.png", "57,58,20211115/u1fae0/u1fae0_u1fae1.png", "57,59,20260202/u1f979/u1f979_u1fae0.png",
        "58,58,20211115/u1fae1/u1fae1_u1fae1.png", "58,59,20211115/u1f979/u1f979_u1fae1.png", "59,59,20211115/u1f979/u1f979_u1f979.png"
    };
    private static final java.util.Map<String, String> KITCHEN_URLS =
            new java.util.HashMap<>();
    static {
        for (String e : KITCHEN_PAIRS) {
            int first = e.indexOf(',');
            int second = e.indexOf(',', first + 1);
            KITCHEN_URLS.put(e.substring(0, second),
                    e.substring(second + 1));
        }
    }
    /** Full image URL for grid emojis i and j (either order), or
     *  null when Google never published that pair. */
    public static String kitchenUrl(int i, int j) {
        if (i < 0 || j < 0 || i >= KITCHEN_EMOJIS.length
                || j >= KITCHEN_EMOJIS.length) return null;
        String path = KITCHEN_URLS.get(Math.min(i, j) + ","
                + Math.max(i, j));
        return path == null ? null
                : "https://www.gstatic.com/android/keyboard/"
                + "emojikitchen/" + path;
    }
    public static int kitchenMixablePairs() {
        return KITCHEN_URLS.size();
    }
}
