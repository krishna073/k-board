# K Board v2.3

- **Clipboard paste fixed.** Copied text now pastes: tap a history
  item in the clipboard panel and it lands at the cursor, in every
  layout (Bengali, Avro, English).
- **Copies are captured reliably.** Android does not tell a hidden
  keyboard when something is copied in another app, so K Board now
  also checks the clipboard whenever it starts, shows, or the
  clipboard panel opens.
- **Direct paste button** at the top of the clipboard panel pastes
  the latest copy in one tap — for fields where long-press paste
  does nothing. If an app refuses direct text insertion, K Board
  falls back to the app's own paste action instead of failing
  silently.
- **Copied text is kept exactly as copied** — no trimming, and long
  copies are no longer cut off at 2000 characters.
- Height stays 330dp; permissions unchanged.
