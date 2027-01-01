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
    "bn_50k.txt": "https://raw.githubusercontent.com/hermitdave/"
                  "FrequencyWords/master/content/2018/bn/bn_50k.txt",
    "en_50k.txt": "https://raw.githubusercontent.com/hermitdave/"
                  "FrequencyWords/master/content/2018/en/en_50k.txt",
    "ben_sentences.tsv.bz2": "https://downloads.tatoeba.org/exports/"
                             "per_language/ben/ben_sentences.tsv.bz2",
}

BN_KEEP = 16000
EN_KEEP = 12000
BIGRAM_MIN = 2
BIGRAM_KEEP = 8000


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


def pure_bn(w):
    return len(w) >= 2 and all("\u0980" <= c <= "\u09ff" for c in w) \
        and not any(c.isdigit() for c in w)


def build_bn():
    words, seen = [], set()
    with open(fetch("bn_50k.txt"), encoding="utf-8") as f:
        for line in f:
            parts = line.rsplit(" ", 1)
            if len(parts) != 2:
                continue
            w = norm_bn(parts[0].strip())
            if pure_bn(w) and w not in seen:
                seen.add(w)
                words.append(w)
                if len(words) >= BN_KEEP:
                    break
    return words


def build_en():
    words, seen = [], set()
    with open(fetch("en_50k.txt"), encoding="utf-8") as f:
        for line in f:
            parts = line.rsplit(" ", 1)
            if len(parts) != 2:
                continue
            w = parts[0].strip().lower()
            if re.fullmatch(r"[a-z][a-z']*", w) and len(w) >= 2 \
                    and w not in seen:
                seen.add(w)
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
