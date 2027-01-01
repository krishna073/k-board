# K Board v2.5

Big dictionary, next-word prediction, and learning — plus the
long-press V paste habit.

## What's new

- **Big Bengali dictionary:** ~16,000 Bengali words in frequency
  order (plus the hand-picked list), so common words suggest first
  while you type. English grows to ~12,000 words the same way.
- **Next-word prediction:** after a finished word, the suggestion
  strip predicts what comes next. Bengali word pairs were counted
  from Tatoeba sentences; e.g. কেমন suggests আছো/আছেন.
- **It learns your words:** words you type or pick gain weight, new
  words join your personal dictionary automatically, and learned
  word pairs outrank the static table. English learns too. Learned
  data stays on the phone only; password fields are never learned.
- **English long-press edit actions:** V = paste latest copy,
  C = copy, X = cut, A = select all (editor actions, so they work
  in any app that supports them).

## Data sources and licences

- Word frequencies adapted from hermitdave/FrequencyWords
  (OpenSubtitles 2018; content CC BY-SA 4.0). The bundled lists are
  shared under CC BY-SA 4.0; see README "Dictionary data".
- Bengali next-word pairs counted from Tatoeba Bengali sentences
  (CC BY 2.0 FR).
- No data or code from the Akshara keyboard is used: its repository
  publishes no licence and no source/data, so its dictionary could
  not be reused.

APK size grows from ~64 KB to ~230 KB because of the dictionaries
(they compress inside the APK). Same signing key, same four
permissions, installs over v2.4.
