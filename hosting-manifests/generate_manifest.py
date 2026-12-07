#!/usr/bin/env python3
"""Generate VEYRON game-files manifest JSON dari folder game files.

Usage:
    python generate_manifest.py <folder-game> <base-url> [gpu]

Contoh:
    python generate_manifest.py ./gamedata https://veyron-samp.com/gamedata all > game-files-standard.json

- <folder-game> : folder lokal yang isinya file game (path di manifest =
                  path relatif dari folder ini, pakai forward slash).
- <base-url>    : URL publik tempat folder itu diupload, tanpa trailing slash.
- [gpu]         : opsional, "all" (default), "dxt", "pvr", atau "etc" —
                  nilai gpu untuk SEMUA file di list ini.
"""
import json
import os
import sys


def main():
    if len(sys.argv) < 3:
        print(__doc__)
        sys.exit(1)

    root = os.path.abspath(sys.argv[1])
    base_url = sys.argv[2].rstrip("/")
    gpu = sys.argv[3] if len(sys.argv) > 3 else "all"

    files = []
    for dirpath, _dirnames, filenames in os.walk(root):
        for fname in sorted(filenames):
            full = os.path.join(dirpath, fname)
            rel = os.path.relpath(full, root).replace(os.sep, "/")
            size = os.path.getsize(full)
            files.append({
                "name": fname,
                "path": rel,
                "size": size,
                "url": base_url + "/" + rel,
                "gpu": gpu,
            })

    json.dump({"files": files}, sys.stdout, indent=2)
    print()


if __name__ == "__main__":
    main()
