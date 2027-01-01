#!/usr/bin/env python3
"""Regenerate the Emoji Kitchen pair table baked into Core.java.

Source of truth for which pairs Google has published (and the exact
gstatic URL of the newest image per pair): the compatibility table
from https://github.com/MattFor/emoji-mixer (MIT licence), which
tracks Google's Emoji Kitchen catalogue. The images themselves are
served by Google from www.gstatic.com and are only downloaded when
the user opens Emoji Kitchen and picks a pair.

Usage: python3 tools/build-emoji-kitchen.py > /tmp/kitchen-table.txt
then paste the KITCHEN_PAIRS entries into Core.java.
"""
import itertools
import json
import urllib.request

GRID = [
        "😀", "❤️", "🔥", "⭐", "😂", "🥰", "😎", "🤔",
        "😴", "🥳", "😭", "🤯", "👍", "🥺", "😍", "🦋",
        "🌸", "🍰", "🐱", "🐶", "💯", "🍓", "🌈", "⚡",
        "😁", "🤣", "😊", "🙃", "😉", "😜", "🤪", "🤗",
        "🤭", "🫢", "🫣", "🤫", "🙄", "😬", "😷", "🥵",
        "🥶", "🤠", "😈", "👻", "💀", "🎃", "🤖", "💙",
        "🩷", "🩵", "🎂", "🍕", "🌹", "🐸", "🦄", "👑",
        "💎", "🫠", "🫡", "🥹"
]
# Note: five emojis from the approved demo (party popper, moon, sun,
# sparkles, music note) have no Emoji Kitchen combinations at all in
# Google's catalogue, so they were swapped for pleading face,
# heart-eyes, butterfly, strawberry and rainbow, which mix widely.

URL = ("https://raw.githubusercontent.com/MattFor/emoji-mixer/"
       "master/compatibility.json")
BASE = "https://www.gstatic.com/android/keyboard/emojikitchen"


def main():
    data = json.load(urllib.request.urlopen(URL))

    def strip(k):
        return "-".join(p for p in k.split("-") if p != "fe0f")

    by = {strip(k): k for k in data if not k.startswith("$")}

    def emoji_at(i):
        e = data["$e"][~i if i < 0 else i]
        return format(e, "x") if isinstance(e, int) else e

    def combos(anchor):
        out = []
        for idx, di in data.get(anchor, []):
            other, date = emoji_at(idx), str(data["$d"][di])
            out.append((other, anchor, date) if idx < 0
                       else (anchor, other, date))
        return out

    def key_of(e):
        cp = "-".join(format(ord(c), "x") for c in e)
        return by.get(strip(cp))

    def mix(a, b):
        ka, kb = key_of(a), key_of(b)
        if not ka or not kb:
            return None
        found = []
        for anchor, other in ((ka, kb), (kb, ka)):
            for left, right, date in combos(anchor):
                partner = right if left == anchor else left
                if partner == other:
                    found.append((left, right, date))
        return max(found, key=lambda c: c[2]) if found else None

    def part(e):
        return "-".join("u" + p for p in e.split("-"))

    entries = []
    for i, j in itertools.combinations_with_replacement(range(len(GRID)), 2):
        c = mix(GRID[i], GRID[j])
        if c:
            path = f"{c[2]}/{part(c[0])}/{part(c[0])}_{part(c[1])}.png"
            entries.append(f'"{i},{j},{path}"')
    total=len(GRID)*(len(GRID)+1)//2
    print(f"// {len(entries)} of {total} pairs mix")
    for n in range(0, len(entries), 3):
        print("        " + ", ".join(entries[n:n + 3]) + ",")


if __name__ == "__main__":
    main()
