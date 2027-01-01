# K Board ⌨️

কৃষ্ণের নিজের বাংলা কিবোর্ড — Gboard-এর মতো বাংলা লেআউট, অভ্র ফোনেটিক আর English।
Krishna's own Bengali keyboard for Android: Gboard-style Bengali layout, Avro
phonetic, and English. Black-red theme, tiny (~50 KB), no ads, no trackers.

![K Board বাংলা লেআউট](screenshot.png)
![কার-এর সারি](screenshot-kar.png)

## ফিচার / Features

- **বাংলা লেআউট (Gboard-এর মতো):** স্বরবর্ণের সারি অ–ঔ, সব ব্যঞ্জন সামনে
  (শ ষ স হ ড় ঢ় য় ৎ ং ঃ ্ সহ), কোনো shift লাগে না।
- **কার-এর সারি:** ব্যঞ্জন চাপলেই উপরের সারি বদলে কার-এর সারি হয় —
  ক চাপলে ক কা কি কী কু কূ কে কৈ কো কৌ। যেটা চাই চাপলেই বসে।
  কৃ পেতে কু চেপে ধরো। স্পেস/যতিচিহ্নে স্বরবর্ণের সারি ফিরে আসে।
- **যুক্তবর্ণ:** যেকোনো ব্যঞ্জন চেপে ধরলেই তার যুক্তবর্ণ আসবে —
  স চেপে ধরলে স্ত স্থ স্ন স্ম স্ব স্র, ক চেপে ধরলে ক্ষ ক্ক ক্ত ক্র ক্ল।
  অবস্থা = অ ব স, শ-এর নিচের ্ বাটন, থ, তারপর কার-সারি থেকে স্থা।
  ্ (হসন্ত) বাটনটা Gboard-এর মতোই শ-এর নিচে সামনেই আছে;
  ক্ষ পাবে ক চেপে ধরলে, বা ক ্ ষ লিখলে।
- **ফলা:** জন্য লিখতে জন লিখে র চেপে ধরে ্য নাও (Gboard-এর মতোই)।
  য/ল/ব/ম চেপে ধরলেও ্য/্ল/্ব/্ম পাবে।
- **অভ্র ফোনেটিক:** ami = আমি, kemon = কেমন, bhalo = ভালো, bangla = বাংলা।
- **English QWERTY**, শব্দ সাজেশন (অফলাইন তালিকা), ইমোজি প্যানেল,
  ক্লিপবোর্ড (শুধু ফোনেই থাকে), বাংলা সংখ্যা ০–৯, ৳ সহ চিহ্নের পেজ।
- স্পেসবার চেপে ধরে লেআউট বদল; স্পেসবার বা ⇤⇥ বাটনে স্লাইড করলে কার্সর সরে
  (⇤⇥ চাপলে বামে, চেপে ধরলে ডানে)।

## গোপনীয়তা / Privacy

কিবোর্ডটা টাইপ করার সময় **কখনোই ইন্টারনেটে যায় না** — যা টাইপ করো তা
ফোনের বাইরে যেতেই পারে না। কোনো analytics/tracker নেই।

ইন্টারনেট permission শুধু সেটিংস অ্যাপটা খুললে GitHub-এ নতুন সংস্করণ
আছে কিনা দেখার জন্য (auto-update)। কোনো লেখা পাঠানো হয় না।
কাজ পুরো শেষ হলে শেষ সংস্করণে ইন্টারনেট permission সরিয়ে পুরোপুরি
অফলাইন করে দেওয়া হবে।

The keyboard (IME) itself never makes network calls while typing and sends
nothing about typed text. Internet is used only by the settings app to check
GitHub Releases for updates. The final version will remove the internet
permission and go fully offline.

Permissions: `VIBRATE`, `INTERNET` (update check only),
`REQUEST_INSTALL_PACKAGES` (install the downloaded update).

## ইনস্টল / Install

1. Releases থেকে সর্বশেষ `KBoard-X.Y.apk` নামিয়ে ইনস্টল করো।
2. K Board অ্যাপ খুলে "সেটিংসে K Board চালু করো" চাপ দিয়ে কিবোর্ডটা চালু করো।
3. "কিবোর্ড বেছে নাও" চেপে K Board সিলেক্ট করো।

Download the latest `KBoard-X.Y.apk` from Releases, install it, open the
K Board app, enable the keyboard in Settings, then select K Board as the
current keyboard. Later updates arrive in-app from the settings screen.

## বানানো / Build

- Package `com.krishna.kboard`, minSdk 24, targetSdk 34, pure Java, no AndroidX.
- Build: `./build-manual.sh 1.4 5` → `~/workspace/your_files/KBoard-1.4.apk`
- Tests: `./run-tests.sh` (JVM harness + Robolectric renders)
- Signing keystore lives in `signing/` locally and is **never** published
  (see `.gitignore`).
