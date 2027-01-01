# K Board v3.4

A layout fix and a voice-typing fix: the symbols and
number-pad pages keep their proper key shape at any Keyboard
size slider setting, and the mic now stays on for a full
7-second window with live typing.

## What's fixed

- **Symbols keys no longer squash flat:** the Keyboard size
  sliders are tuned for the letter rows. With the spacing
  slider near maximum, its effect doubled the deep vertical
  inset on the fewer-row symbols page and flattened those
  keys into ovals, even though the letter keyboard looked
  exactly as set. The symbols page (Bengali, English and
  Avro) and the 12/34 number pad now normalise the spacing
  and corner sliders to a sane band, so their keys keep the
  approved proportions whatever the sliders say.
- The letter layouts are untouched: height, spacing, letter
  size, spacebar width and corner roundness still follow
  your sliders exactly as before, and Reset size still
  returns everything to the default.
- **Voice typing stays on (7-second window):** one mic tap
  keeps the mic on for at most 7 seconds instead of ending
  after about 3 seconds of silence. If the recognizer stops
  early inside the window it restarts and keeps listening,
  and the words you say type live as partial results, with
  the final result replacing them. Pressing any other key,
  tapping the mic again, closing the keyboard, or the
  7 seconds running out ends the session, keeping the words
  already typed.

Everything else is unchanged: square English keys, Bengali
layout and kar row, ya-fola on the ksha key, autocorrect,
dictionaries, prediction and learning, theme pack, Emoji
Kitchen, the full-area GIF panel that closes after sending,
clipboard cards with pinning and retention, Privacy
settings, Writing Tools (English only), the Settings live
preview at Keyboard size, and long-press edit actions.
Typing never leaves the phone; the internet is used only
when you tap update check, voice, GIF search or an Emoji
Kitchen pair.
