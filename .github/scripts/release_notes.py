"""Validate the current Keep a Changelog entry and optionally export it."""
import argparse
from datetime import date
from pathlib import Path
import re


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()

    build = Path("build.gradle.kts").read_text(encoding="utf-8")
    version = re.search(r'^version = "([0-9]+\.[0-9]+\.[0-9]+)"$', build, re.MULTILINE)
    if version is None:
        parser.error("Expected a three-part release version in build.gradle.kts")
    version = version[1]
    changelog = Path("CHANGELOG.md").read_text(encoding="utf-8")
    headings = list(re.finditer(r"^## (.+)$", changelog, re.MULTILINE))
    if len(headings) < 2 or headings[0][1] != "[Unreleased]":
        parser.error("Expected Unreleased followed by the current release")

    heading = headings[1]
    release_date = re.fullmatch(rf"\[{re.escape(version)}\] - (\d{{4}}-\d{{2}}-\d{{2}})", heading[1])
    if release_date is None:
        parser.error(f"Latest dated changelog entry must match {version}")
    try:
        date.fromisoformat(release_date[1])
    except ValueError:
        parser.error(f"Invalid release date: {release_date[1]}")

    end = headings[2].start() if len(headings) > 2 else len(changelog)
    notes = changelog[heading.end():end].strip()
    notes = re.split(r"(?m)^\[(?:Unreleased|\d+\.\d+\.\d+)\]:", notes, maxsplit=1)[0].rstrip()
    categories = re.findall(r"(?m)^### (.+)$", notes)
    allowed = {"Added", "Changed", "Deprecated", "Removed", "Fixed", "Security"}
    if not categories or set(categories) - allowed or not re.search(r"(?m)^- \S", notes):
        parser.error("Current release needs changes grouped under Keep a Changelog categories")
    for label in ("Unreleased", version):
        if not re.search(rf"(?m)^\[{re.escape(label)}\]: https://\S+$", changelog):
            parser.error(f"Missing comparison link for {label}")
    if args.output:
        args.output.write_text(notes + "\n", encoding="utf-8")
    print(version)


if __name__ == "__main__":
    main()
