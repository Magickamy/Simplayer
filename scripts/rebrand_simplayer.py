#!/usr/bin/env python3
"""One-time, repository-wide SimpMusic -> Simplayer rebrand."""
from pathlib import Path
import re
import shutil
import subprocess

ROOT = Path.cwd()
LEGAL_SENTINEL = "__SIMPMUSIC_ORIGINAL_PROJECT_ATTRIBUTION__"
replacements = [
    ("Simp Music", "Simplayer"),
    ("SimpMusic", "Simplayer"),
    ("simpmusic", "simplayer"),
    ("SIMP MUSIC", "SIMPLAYER"),
    ("SIMP MUSIC", "SIMPLAYER"),
    ("simp-music", "simplayer"),
    ("simp_music", "simplayer"),
]

def tracked_files():
    raw = subprocess.check_output(["git", "ls-files", "-z"])
    return [ROOT / p.decode() for p in raw.split(b"\0") if p]

# Update tracked text files, excluding the canonical license. Preserve the
# upstream attribution phrase in project documentation and source comments.
for path in tracked_files():
    if not path.is_file() or path.name.upper().startswith("LICENSE"):
        continue
    try:
        data = path.read_bytes()
        if b"\0" in data:
            continue
        text = data.decode("utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    protected = "Based on SimpMusic by maxrave-dev"
    text = text.replace(protected, LEGAL_SENTINEL)
    # Keep upstream URLs intact; those must continue pointing to the original project.
    urls = []
    def hold_url(match):
        urls.append(match.group(0))
        return f"__UPSTREAM_URL_{len(urls)-1}__"
    text = re.sub(r"""https?://[^\s"'<>]+""", hold_url, text)
    for old, new in replacements:
        text = text.replace(old, new)
    for index, url in enumerate(urls):
        text = text.replace(f"__UPSTREAM_URL_{index}__", url)
    text = text.replace(LEGAL_SENTINEL, protected)
    if text.encode("utf-8") != data:
        path.write_text(text, encoding="utf-8", newline="")

# Rename tracked files and directories (deepest paths first), preserving
# file contents and Git history as rename candidates.
paths = subprocess.check_output(["git", "ls-files", "-z"]).split(b"\0")
existing = [p.decode() for p in paths if p]
rename_pairs = []
for old in existing:
    new = old.replace("SimpMusic", "Simplayer").replace("simpmusic", "simplayer")
    if new != old:
        rename_pairs.append((old, new))
for old, new in sorted(rename_pairs, key=lambda pair: pair[0].count("/"), reverse=True):
    src, dst = ROOT / old, ROOT / new
    if not src.exists():
        continue
    dst.parent.mkdir(parents=True, exist_ok=True)
    if dst.exists():
        raise RuntimeError(f"Refusing to overwrite existing path: {new}")
    src.rename(dst)

# Also rename now-empty directory components that were not represented as files.
for path in sorted(ROOT.rglob("*"), key=lambda p: len(p.parts), reverse=True):
    if not path.exists() or path == ROOT or ".git" in path.parts:
        continue
    name = path.name.replace("SimpMusic", "Simplayer").replace("simpmusic", "simplayer")
    if name != path.name:
        target = path.with_name(name)
        if target.exists():
            if path.is_dir() and target.is_dir():
                # File-level moves may already have populated the destination.
                # Merge any remaining tracked/untracked children without overwriting.
                for child in list(path.iterdir()):
                    destination = target / child.name
                    if destination.exists():
                        if child.is_dir() and destination.is_dir():
                            shutil.copytree(child, destination, dirs_exist_ok=True)
                            shutil.rmtree(child)
                        elif child.is_file() and destination.is_file() and child.read_bytes() == destination.read_bytes():
                            child.unlink()
                        else:
                            raise RuntimeError(f"Conflicting paths during directory merge: {child}")
                    else:
                        child.rename(destination)
                path.rmdir()
                continue
            raise RuntimeError(f"Refusing to overwrite path: {target}")
        path.rename(target)

# Stage additions, deletions and content changes for the workflow commit.
subprocess.check_call(["git", "add", "-A"])
# Fail loudly if branding references remain in tracked text files, apart from
# the intentional attribution phrase and LICENSE.
remaining = []
for path in tracked_files():
    if not path.is_file() or path.name.upper().startswith("LICENSE"):
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    scan = text.replace("Based on SimpMusic by maxrave-dev", "")
    if "SimpMusic" in scan or "simpmusic" in scan or "Simp Music" in scan or "simp-music" in scan:
        remaining.append(str(path.relative_to(ROOT)))
if remaining:
    raise RuntimeError("Unmigrated branding references: " + ", ".join(remaining[:50]))
print("Simplayer rebrand applied.")
