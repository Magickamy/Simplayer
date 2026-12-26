#!/usr/bin/env python3
"""Idempotent SimpMusic -> Simplayer identity migration. Upstream URLs and Core package names stay."""
from pathlib import Path
import re, subprocess

PAIRS = [("com.maxrave.simpmusic", "com.magickamy.simplayer"),
         ("com/maxrave/simpmusic", "com/magickamy/simplayer"),
         ("simpmusic.composeapp.generated", "simplayer.composeapp.generated")]
SELF = "scripts/rebrand_simplayer.py"

def files():
    return [p for p in subprocess.check_output(["git", "ls-files", "-z"]).decode().split("\0")
            if p and p != SELF and not p.endswith(".md") and Path(p).is_file()]

def migrate(path, text):
    urls = []
    def hold(m):
        urls.append(m.group(0))
        return f"\x01{len(urls) - 1}\x01"
    text = re.sub(r"""https?://[^\s"'<>]+""", hold, text)
    for old, new in PAIRS:
        text = text.replace(old, new)
    if path == "settings.gradle.kts":
        text = text.replace('rootProject.name = "SimpMusic"', 'rootProject.name = "Simplayer"')
    if path == "desktopApp/build.gradle.kts":
        text = text.replace('packageName = "SimpMusic"', 'packageName = "Simplayer"')
    if re.search(r"/(res|composeResources)/values[^/]*/[^/]*strings[^/]*\.xml$", path):
        text = re.sub(r">[^<]*<", lambda m: m.group(0).replace("SimpMusic", "Simplayer"), text)
    return re.sub("\x01(\\d+)\x01", lambda m: urls[int(m.group(1))], text)

for p in files():
    try:
        old = Path(p).read_bytes().decode("utf-8")
    except UnicodeDecodeError:
        continue
    new = migrate(p, old)
    if new != old:
        Path(p).write_bytes(new.encode("utf-8"))
for p in files():
    target = p.replace("com/maxrave/simpmusic", "com/magickamy/simplayer")
    if target != p:
        if Path(target).exists():
            raise SystemExit(f"Refusing to overwrite {target}")
        Path(target).parent.mkdir(parents=True, exist_ok=True)
        Path(p).rename(target)
subprocess.check_call(["git", "add", "-A"])
