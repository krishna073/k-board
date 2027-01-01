# K Board v1.9

- GIF search fixed: switched from Openverse to the GifSnap public API.
  Openverse's anonymous quota (10 searches/day per IP, 1/min on shared
  networks) meant every search from a mobile-carrier address was
  throttled with HTTP 429, even while online. GifSnap needs no key and
  returns reaction GIFs; verified live before shipping.
- GIF error messages now distinguish no internet, service limit, and
  no results.
- The `12/34` key now opens Gboard's number pad exactly: left strip
  `+ - * /`, grid `1 2 3 % / 4 5 6 space / 7 8 9 delete`, bottom
  `ABC , !?# 0 = .` enter (Bengali digits in the Bengali layout,
  bottom `কখগ , !?# ০ = ।` enter). `!?#` returns to the symbols page,
  `ABC`/`কখগ` returns to the letters. Brackets and rarer signs moved
  to long-press of related symbols keys.
- Panel back button is now just the arrow (no text), same tap size.
- Settings page trimmed: layout, theme, haptics, update, version only.
- Keyboard height stays 330dp including the toolbar.
