# K Board v2.6

Autocorrect, and a much bigger dictionary.

## What's new

- **Autocorrect:** pressing space or punctuation fixes a clear
  spelling mistake using the dictionary and your learned words —
  for example কেমোন → কেমন, বন্দু → বন্ধু, সিক্ষা → শিক্ষা, teh → the,
  freind → friend, tomorow → tomorrow. Bengali kar/sound confusions
  (ি/ী, ু/ূ, শ/ষ/স, ণ/ন), a missing hasanta or nukta, neighbouring
  keys, swapped letters and missing/doubled letters are all
  understood. Works in the Bengali, Avro and English layouts.
- **Your word wins when unsure:** known words, names, places,
  learned words, numbers and email/link-shaped text are never
  changed, and neither is anything in a password field. If the
  correction is not clear enough, the word stays as typed.
- **Undo:** the suggestion strip shows the fixed word and your
  original. Tapping the original, or pressing backspace right
  after the fix, brings your word back — and teaches the keyboard
  you meant it, so it is not "fixed" again.
- **Settings toggle:** Typing → Autocorrect, on by default.
- **Bigger dictionary:** Bengali grows from ~16,000 to ~55,000 word
  forms and English from ~12,000 to ~28,000 words, still in
  frequency order so common words suggest and correct first.
  Broken subtitle forms (words starting with a kar sign, tripled
  letters, English slang like "mornin" when "morning" exists) are
  filtered out.

## Data sources and licences

- Word frequencies adapted from hermitdave/FrequencyWords
  (OpenSubtitles 2018; content CC BY-SA 4.0). The bundled lists are
  shared under CC BY-SA 4.0; see README "Dictionary data".
  `tools/build-dictionary.py` rebuilds them from source.
- Bengali next-word pairs counted from Tatoeba Bengali sentences
  (CC BY 2.0 FR).
- No data or code from the Akshara keyboard is used: its repository
  publishes no licence and no source/data, so its dictionary could
  not be reused.

APK size grows from ~230 KB to ~500 KB because of the bigger
dictionaries (they compress inside the APK). Same signing key, same
four permissions, installs over v2.5.
