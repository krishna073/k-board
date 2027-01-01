#!/usr/bin/env python3
"""Build K Board's bundled dictionary assets from openly licensed data.

Sources (checked 1 Jan 2027):
- Word frequencies: hermitdave/FrequencyWords (OpenSubtitles 2018).
  Code MIT, content CC BY-SA 4.0. https://github.com/hermitdave/FrequencyWords
- Bengali next-word (bigram) counts: counted here from Tatoeba Bengali
  sentences, CC BY 2.0 FR. https://tatoeba.org/en/downloads

The generated word lists are adaptations of CC BY-SA 4.0 content and are
shared under CC BY-SA 4.0 (see README "Dictionary data"). No data from
the Akshara keyboard is used: its repository publishes no licence and
no source/data, only a README and release APKs.

Usage: build-dictionary.py [cache-dir]   (downloads sources if missing)
Outputs: app/src/main/assets/dict_bn.txt, dict_en.txt, bigram_bn.txt
Words are one per line in frequency order (rank = line number).
Bigrams are "prev<TAB>next<TAB>count", most frequent first.
"""
import bz2
import collections
import os
import re
import sys
import unicodedata
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
CACHE = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, ".build", "dict-src")

SOURCES = {
    # Full Bengali list (v2.6 dictionary expansion): the 50k file
    # does not hold enough clean Bengali word forms for ~55k.
    "bn_full.txt": "https://raw.githubusercontent.com/hermitdave/"
                   "FrequencyWords/master/content/2018/bn/bn_full.txt",
    "en_50k.txt": "https://raw.githubusercontent.com/hermitdave/"
                  "FrequencyWords/master/content/2018/en/en_50k.txt",
    "ben_sentences.tsv.bz2": "https://downloads.tatoeba.org/exports/"
                             "per_language/ben/ben_sentences.tsv.bz2",
}

# v3.6 (Krishna: grow it more): Bengali up to ~90k word forms
# (the clean source list holds ~84.9k), ~40k English. Frequency
# order is preserved, so common words still rank first for
# suggestions/autocorrect.
BN_KEEP = 90000
EN_KEEP = 40000
BIGRAM_MIN = 2
BIGRAM_KEEP = 10000

# Common wrong spellings that appear in subtitles: keeping them
# would stop autocorrect fixing them (মানুস -> মানুষ).
BN_EXCLUDE = {"মানুস", "ধনবাদ", "ইসকুল"}


def fetch(name):
    path = os.path.join(CACHE, name)
    if not os.path.exists(path):
        os.makedirs(CACHE, exist_ok=True)
        req = urllib.request.Request(
            SOURCES[name], headers={"User-Agent": "KBoard-dict-build"})
        with urllib.request.urlopen(req, timeout=120) as r:
            data = r.read()
        with open(path, "wb") as f:
            f.write(data)
    return path


def norm_bn(w):
    w = unicodedata.normalize("NFC", w)
    # FrequencyWords writes nukta letters decomposed (য + ়); the
    # keyboard and curated lists use the composed forms (য় ড় ঢ়).
    return (w.replace("য\u09bc", "য়")
             .replace("ড\u09bc", "ড়")
             .replace("ঢ\u09bc", "ঢ়"))


BN_SIGNS_START = set("\u09be\u09bf\u09c0\u09c1\u09c2\u09c3\u09c7"
                     "\u09c8\u09cb\u09cc\u09cd\u09bc\u0981\u0982\u0983")


def pure_bn(w):
    if not (2 <= len(w) <= 20):
        return False
    if not all("\u0980" <= c <= "\u09ff" for c in w):
        return False
    if any(c.isdigit() for c in w):
        return False
    # Rare/broken forms from subtitles: a word cannot start with a
    # kar sign, hasanta or nukta, and tripled letters are laughter
    # or emphasis, not spelling (হাহাহা stays out of the book).
    if w[0] in BN_SIGNS_START:
        return False
    if re.search(r"(.)\1\1", w):
        return False
    return True


def build_bn():
    words, seen = [], set()
    with open(fetch("bn_full.txt"), encoding="utf-8") as f:
        for line in f:
            parts = line.rsplit(" ", 1)
            if len(parts) != 2:
                continue
            w = norm_bn(parts[0].strip())
            if pure_bn(w) and w not in seen and w not in BN_EXCLUDE:
                seen.add(w)
                words.append(w)
                if len(words) >= BN_KEEP:
                    break
    return words


def build_en():
    raw, seen = [], set()
    with open(fetch("en_50k.txt"), encoding="utf-8") as f:
        for line in f:
            parts = line.rsplit(" ", 1)
            if len(parts) != 2:
                continue
            w = parts[0].strip().lower()
            if re.fullmatch(r"[a-z][a-z']*", w) and 2 <= len(w) <= 20 \
                    and w not in seen:
                seen.add(w)
                raw.append(w)
    words = []
    for w in raw:
        # Subtitle slang (mornin, goin, nothin) would steal
        # autocorrect from the real -ing word; drop it when the
        # full form is in the list. Tripled letters likewise.
        if w.endswith("in") and len(w) > 3 and (w + "g") in seen:
            continue
        if re.search(r"(.)\1\1", w):
            continue
        words.append(w)
        if len(words) >= EN_KEEP:
            break
    return words


def build_bigrams(bn_words):
    known = set(bn_words)
    pairs = collections.Counter()
    with bz2.open(fetch("ben_sentences.tsv.bz2"), "rt",
                  encoding="utf-8") as f:
        for line in f:
            parts = line.rstrip("\n").split("\t")
            if len(parts) < 3:
                continue
            toks = [norm_bn(t) for t in
                    re.findall(r"[\u0980-\u09ff]+", parts[2])]
            for a, b in zip(toks, toks[1:]):
                if a in known and b in known and a != b:
                    pairs[(a, b)] += 1
    kept = [(a, b, c) for (a, b), c in pairs.most_common()
            if c >= BIGRAM_MIN][:BIGRAM_KEEP]
    return kept


def main():
    os.makedirs(ASSETS, exist_ok=True)
    bn = build_bn()
    en = build_en()
    bigrams = build_bigrams(bn)
    with open(os.path.join(ASSETS, "dict_bn.txt"), "w",
              encoding="utf-8") as f:
        f.write("\n".join(bn) + "\n")
    with open(os.path.join(ASSETS, "dict_en.txt"), "w",
              encoding="utf-8") as f:
        f.write("\n".join(en) + "\n")
    with open(os.path.join(ASSETS, "bigram_bn.txt"), "w",
              encoding="utf-8") as f:
        for a, b, c in bigrams:
            f.write("%s\t%s\t%d\n" % (a, b, c))
    for name in ("dict_bn.txt", "dict_en.txt", "bigram_bn.txt"):
        p = os.path.join(ASSETS, name)
        print(name, os.path.getsize(p), "bytes")
    print("bn words", len(bn), "en words", len(en),
          "bigrams", len(bigrams))


if __name__ == "__main__":
    main()
