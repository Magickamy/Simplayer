#!/usr/bin/env python3
"""Apply a validated release version to gradle/libs.versions.toml."""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

SEMVER = re.compile(
    r"(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)"
    r"(?:-[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?"
    r"(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?"
)
TOML_PATH = Path("gradle/libs.versions.toml")
MAX_ANDROID_VERSION_CODE = 2_100_000_000


def replace_exactly_one(text: str, pattern: str, replacement: str, field: str) -> str:
    updated, count = re.subn(pattern, replacement, text, count=1, flags=re.MULTILINE)
    if count != 1:
        raise ValueError(f"Expected exactly one {field} entry in {TOML_PATH}; found {count}.")
    return updated


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version", help="SemVer release version, without a leading v.")
    parser.add_argument(
        "--android-version-code",
        type=int,
        help="Optional Android versionCode for this release.",
    )
    args = parser.parse_args()

    version = args.version.strip()
    if not SEMVER.fullmatch(version):
        print(
            f"Invalid release version: {version!r}. Use SemVer such as 2.9.1, "
            "2.9.1-rc.1 or 2.9.1+build.4 (without a leading v).",
            file=sys.stderr,
        )
        return 2

    # Compose's Windows MSI packaging uses MAJOR.MINOR.BUILD, with
    # limits stricter than SemVer. Prerelease/build metadata is stripped
    # for MSI versioning in desktopApp/build.gradle.kts.
    core_version = version.split("-", 1)[0].split("+", 1)[0]
    major, minor, build = (int(part) for part in core_version.split("."))
    if major > 255 or minor > 255 or build > 65535:
        print(
            "Windows MSI version components exceed its limits "
            "(MAJOR <= 255, MINOR <= 255, BUILD <= 65535).",
            file=sys.stderr,
        )
        return 2

    if args.android_version_code is not None:
        if not 1 <= args.android_version_code <= MAX_ANDROID_VERSION_CODE:
            print("Android versionCode must be between 1 and 2,100,000,000.", file=sys.stderr)
            return 2

    if not TOML_PATH.is_file():
        print(f"Version file not found: {TOML_PATH}", file=sys.stderr)
        return 2

    original = TOML_PATH.read_text(encoding="utf-8")
    updated = replace_exactly_one(
        original,
        r'^version-name\s*=\s*"[^"]+"',
        f'version-name = "{version}"',
        "version-name",
    )

    if args.android_version_code is not None:
        updated = replace_exactly_one(
            updated,
            r'^version-code\s*=\s*"[0-9]+"',
            f'version-code = "{args.android_version_code}"',
            "version-code",
        )

    TOML_PATH.write_text(updated, encoding="utf-8", newline="")
    print(f"Release version: {version}")
    if args.android_version_code is not None:
        print(f"Android versionCode: {args.android_version_code}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
