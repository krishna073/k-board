# K Board ⌨️

Krishna's own Bengali keyboard for Android: Gboard-style Bengali layout, Avro
phonetic, and English. Theme pack, small (~750 KB with dictionaries), no ads,
no trackers. Since v3.7 the app icon is a teal circle with a white
keyboard, a "K", and a small gold badge with the Bengali letter
ক (adaptive icon, with a legacy icon for older Android).
Since v3.8 the bottom row has a language button (globe +
বাং / অভ্র / EN) that cycles Bengali, Avro and English in one
tap; emoji lives on the toolbar. The emoji panel opens with a
"New" section of the latest Unicode emojis the phone font can
draw. Emoji Kitchen has 60 emojis (1794 of 1830 pairs mix,
catalogue-checked) in a scrolling grid with Send pinned below.
Voice typing uses online recognition with biasing hints
(common names/places plus learned words) for accuracy.
Since v3.9 Settings is six accordion cards (Typing, Look,
Size, Clipboard, Privacy, Update), one open at a time, with
compact get-started chips at the top — no more long scroll.

![K Board Bengali layout](screenshot.png)
![Kar row](screenshot-kar.png)

## Features

- **Bengali layout (Gboard-style):** vowel row, every consonant visible
  (including the extra row under it), no shift key needed.
- **Kar row:** tap a consonant and the top row becomes its vowel-sign forms;
  tap the form you want. Long-press for the rare form. Space or punctuation
  brings the vowel row back.
- **Conjuncts:** long-press any consonant for its common conjuncts.
  The bottom letter row matches Gboard (v2.2): the extra letters,
  then the anusvara, the ksha key and a visible hasanta (্) key
  before delete. The visarga lives on long-press of the anusvara
  key, with the chandrabindu beside it, so nothing is lost.
- **Gboard look (v2.2):** Medium-weight letters, dim grey vowel
  row (kar forms stay white), dim anusvara/ksha keys, filled white
  toolbar icons, round pill symbols/enter keys (grey enter with a
  left arrow), lightly rounded keys with narrow gaps.
- **Fola:** after a consonant, the ksha key itself becomes the ya-fola (্য)
  key, like Gboard — one tap, e.g. জন্য (v3.3; the "ra" key always
  stays র, so words like জুম type normally). Long-press also works
  for the other fola forms.
- **Avro phonetic:** ami, kemon, bhalo, bangla type the Bengali words.
- **English QWERTY**, offline word suggestions, emoji panel, clipboard
  (stays on the phone), Bengali digits.
- **Autocorrect (v2.6):** pressing space or punctuation fixes a
  clear spelling mistake (কেমোন → কেমন, বন্দু → বন্ধু, teh → the) using
  the dictionary and your learned words. Known words, names, places,
  numbers and email/link-shaped text are never changed, and neither
  is anything in a password field. The strip shows the fixed word
  and your original; tapping the original, or pressing backspace
  right after the fix, brings your word back and teaches the
  keyboard you meant it. Settings has an Autocorrect toggle
  (default on). When the correction is not clear enough, your word
  stays exactly as typed.
- **Big dictionary + next-word prediction + learning (v2.5, grown
  in v2.6 and v3.6):** ~84,900 Bengali word forms and ~40,000
  English words
  in frequency order, so
  common words suggest first. After a finished word the strip
  predicts the next word (Bengali pairs counted from Tatoeba
  sentences). Words you actually type or pick gain weight, new
  words join your personal dictionary automatically, and learned
  word pairs outrank the static table. Learned data is stored only
  on the phone and never sent anywhere; password fields are never
  learned from. English long-press edit actions: **V = paste latest
  copy, C = copy, X = cut, A = select all**.
- **Mic pulse + key sounds (v3.6):** while voice typing listens,
  both mic icons (toolbar and suggestion strip) pulse with
  expanding rings in the theme accent colour — gold on Midnight
  Gold, teal on Dark Glass Teal — and stop when the mic stops.
  Settings → **Key press sound** (default on) plays Android's own
  keyboard sounds: a soft "tuk" on delete, a light tick on
  letters, the spacebar sound on space. Silent/vibrate ringer
  stays silent, and no audio files are bundled.
- **Onboarding first screen (v2.4):** white, minimal, left-aligned
  design with three steps — Enable keyboard (opens system input
  method settings), Select K Board (opens the keyboard picker), and
  Try it out (a test box). Finished steps get a teal tick, re-checked
  whenever you return to the app. Settings live below it on the same
  screen. **All app UI text is English** (settings, panels, menu,
  toasts, GIF search); only the keyboard letters are Bengali.
- **Theme pack + premium clipboard (v2.7):** four themes in
  Settings (and the menu cycles them): **Midnight Gold** (deep
  black, gold accent), **Dark Glass Teal** (dark blue-grey, teal
  accent), Classic Dark and Light. Switching theme recolours the
  whole keyboard — keys, toolbar, suggestion strip and every
  panel — with key borders on or off. The clipboard panel is now
  a two-column card grid with **Recent** and **Pinned** sections:
  tap a card to paste, long-press for Pin/Delete, the pencil
  toggles delete marks, and pinned clips survive clearing recent
  history. A small "Paste latest copy" pill stays on top.
- **Emoji Kitchen + tidier English (v2.8):** the emoji panel gains
  an **Emoji Kitchen** button — pick two of 24 emojis and Google's
  published mix loads as a sticker you can send (283 of the 300
  pairs mix; the rest say "This pair does not mix"). Mixes are
  cached on the phone, so a repeated pair is instant. The English
  and Avro layouts are rebuilt Gboard-style: small number hints on
  the top row (long-press for the digit), inset second row, wide
  shift (filled arrow) and backspace, lowercase by default with
  shift for capitals, no extra globe key, wide spacebar and a
  round accent-coloured enter key. English/Avro boards are
  288dp with near-square keys (v3.0, measured against Gboard);
  Bengali stays 330dp, and panels match the layout height so
  nothing jumps. The suggestion
  strip now keeps the grid icon on the left and a mic in a circle
  on the right, with three suggestions between them, like Gboard.
- **Fixed panel header + emoji backspace (v2.9):** every panel
  (Emoji, Emoji Kitchen, Clipboard, Menu, GIF) keeps its back
  arrow and title fixed above the scrolling content, so the way
  back to the keyboard never scrolls off-screen. The emoji
  panel header also has a backspace button: tap to delete a
  wrong emoji in place (the whole emoji, never half of one),
  hold to keep deleting.
- **Privacy settings (v2.7):** Settings → Privacy has a
  **Learn from typing** toggle (off stops new learning; words
  already learned stay until deleted) and **Delete learned words
  and data**, which wipes learned words, learned word pairs and
  clipboard history — pinned clips are kept. K Board never sends
  your typing anywhere.
- **Clipboard paste fixed (v2.3):** copies are captured whenever the
  keyboard starts or shows (Android does not deliver clipboard changes
  to a hidden keyboard), tapping a history item pastes it at the
  cursor, and the panel has a direct "paste latest copy" button for
  fields where long-press paste does nothing. Copied text is kept
  exactly as copied.
- **Symbols page** matches Gboard: `1-0`, `@ # $ _ & - + ( ) /`,
  `=\< * " ' : ; ! ?`, bottom `ABC , 12/34 English .` enter.
  `12/34` (or `=\<`) opens Gboard's **number pad**: narrow tall left
  strip `+ - * /`, wide digit keys `1 2 3 % / 4 5 6 space /
  7 8 9 delete`, bottom `ABC , !?# 0 = .` enter with oval ABC and
  enter keys (v2.1 layout, grey pill since v2.2). Bengali mirrors
  it with Bengali
  digits; brackets and rarer signs are on long-press of related keys.
- **Side padding (v2.1):** equal margins on both sides of every
  layout, so edge keys never clip or stick out.
- **Touch sensitivity (v2.1):** 5-step settings slider (default
  middle-high). Higher = larger effective touch area into the gaps,
  shorter long-press delay, smaller swipe threshold; lower = fewer
  accidental presses.
- Long-press the spacebar to switch layouts; slide on the spacebar or the
  cursor key to move the cursor.
- **Gboard-like height:** Bengali 330dp total including the
  toolbar; English/Avro 288dp with near-square keys (v3.0).
- **Keyboard size sliders (v3.0):** Settings → Keyboard size —
  keyboard height, key spacing, letter size, spacebar width and
  key corner roundness, each a percent slider (100 = default)
  with a Reset size button. Changes apply live and are saved.
  The symbols and number-pad pages keep their approved key
  proportions at any slider setting (v3.4): a maxed spacing or
  corner slider no longer squashes those fewer-row keys into
  flat ovals, while the letter rows follow the sliders fully.
- **Live preview (v3.1, refined v3.2 and v3.5):** a preview
  keyboard pinned below the settings list that rises only
  while a Keyboard size slider is being dragged (or Reset
  size is tapped) and drops away a few seconds after;
  scrolling past the section never raises it. Theme and
  default-layout changes update it while it is up. It is a
  picture only and does not type.
- **GIF panel (v3.1, refined v3.2):** takes the whole
  keyboard area — back arrow, search box and results grid.
  Tap the search box and the English keyboard rises for
  typing; searching drops it again so results get the full
  area. The panel closes itself once the GIF is sent — back
  to the layout you were typing on. Emoji Kitchen Send
  closes its panel the same way.
- **Clipboard retention (v3.0):** Settings → Clipboard → Keep
  copied items for 1–24 hours (default 24). Recent clips older
  than that delete themselves; pinned clips are never deleted.
- **Writing Tools (v3.0, English layout only):** the ✦✎ toolbar
  button opens offline tools — Fix mistakes, Capitalize
  sentences, Title Case, UPPER CASE, lower case, Remove extra
  spaces — with a before/after preview and Apply. Nothing
  leaves the phone. The sparkle button does not appear in the
  Bengali/Avro toolbar.
- **Voice typing (v3.0, refined v3.4):** one mic tap opens a
  window of at most 7 seconds. Inside it the mic stays on —
  if the recognizer stops early it restarts and keeps
  listening — and partial words type live as you speak, with
  the final result replacing them. Pressing any other key,
  tapping 🎤 again, closing the keyboard, or the 7 seconds
  running out ends the session, keeping the words already
  typed.
- **Clean strip (v3.0):** with nothing typed yet, no suggestions
  appear — the toolbar stays clear like Gboard. Suggestions
  start once you type; next-word prediction follows a space.
- **Greeting (v3.0):** the settings page greets by time of day
  (Good morning / afternoon / evening / night).
- **Key borders (v2.0):** Gboard-style toggle in settings and the
  menu. ON = rounded box per key with gaps (default), OFF = flat
  letters on the background.
- **Gboard-style top toolbar (filled white icons, v2.2):** menu,
  emoji, GIF, sparkle, clipboard, settings,
  voice typing in Bengali. The GIF panel keeps an English keyboard below
  the search box; type a word and tap search.

## Privacy

Typed text **never leaves the phone**. No analytics, no trackers.
Learned words and word pairs (v2.5) are kept in the app's private
storage on the phone only.

Internet is used only for the settings app's update check, for GIF
search when you open the GIF panel (the search words go to GifSnap),
and for Emoji Kitchen sticker images, which load from Google's
image servers (www.gstatic.com) only when you pick a pair. The pair
table — which pairs Google has published — comes from the
MIT-licensed catalogue at
[MattFor/emoji-mixer](https://github.com/MattFor/emoji-mixer);
see `tools/build-emoji-kitchen.py`.
Voice typing sends audio to Android's speech recognizer service (which
may be Google's and may use the internet); K Board itself stores or
sends no audio.

Permissions: `VIBRATE`, `INTERNET` (update check + GIF search +
Emoji Kitchen images),
`REQUEST_INSTALL_PACKAGES` (install the downloaded update),
`RECORD_AUDIO` (voice typing, asked at first use).

## Install

1. Download the latest `KBoard-X.Y.apk` from Releases and install it.
2. Open the K Board app and follow the three steps on the first
   screen: Enable keyboard, Select K Board, then try typing in the
   test box.

Later updates arrive in-app from the settings screen.

## Build

- Package `com.krishna.kboard`, minSdk 24, targetSdk 34, pure Java, no AndroidX.
- Build: `./build-manual.sh 3.9 30` → `~/workspace/your_files/KBoard-3.9.apk`
- Tests: `./run-tests.sh` (JVM harness + Robolectric renders)
- Signing keystore lives in `signing/` locally and is **never** published
  (see `.gitignore`).

## Dictionary data

Bundled word lists (`app/src/main/assets/dict_bn.txt`,
`dict_en.txt`) are adaptations of
[hermitdave/FrequencyWords](https://github.com/hermitdave/FrequencyWords)
(OpenSubtitles 2018; code MIT, content **CC BY-SA 4.0**), filtered
and trimmed by `tools/build-dictionary.py`; as adaptations they are
shared under **CC BY-SA 4.0**. Bengali next-word pairs
(`bigram_bn.txt`) were counted by the same script from
[Tatoeba](https://tatoeba.org/en/downloads) Bengali sentences
(**CC BY 2.0 FR**). No data or code from the Akshara keyboard is
used: its repository publishes no licence and no source/data (only
a README and release APKs), so its dictionary could not be reused.
