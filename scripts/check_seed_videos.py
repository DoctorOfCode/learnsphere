#!/usr/bin/env python3
"""Verify every YouTube video and creator channel URL defined in database/seed.sql."""

import json
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request


def main() -> int:
    repo_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    seed_path = os.path.join(repo_root, "database", "seed.sql")
    with open(seed_path, encoding="utf-8") as fh:
        content = fh.read()

    urls = re.findall(r"SET\s+(@\w+)\s*=\s*'([^']+)'", content)
    print(f"Checking {len(urls)} YouTube references from database/seed.sql...")

    failures = 0
    for var_name, url in urls:
        is_watch = "watch?v=" in url
        target = (
            "https://www.youtube.com/oembed?format=json&url=" + urllib.parse.quote(url, safe="")
            if is_watch
            else url
        )
        req = urllib.request.Request(
            target,
            headers={"User-Agent": "Mozilla/5.0 (compatible; LearnSphereLinkChecker/1.0)"},
        )
        try:
            with urllib.request.urlopen(req, timeout=10) as resp:
                if is_watch:
                    meta = json.loads(resp.read().decode("utf-8"))
                    print(f"[OK {resp.status}] {var_name:24} -> {meta.get('title')} ({meta.get('author_name')})")
                else:
                    print(f"[OK {resp.status}] {var_name:24} -> {url}")
        except urllib.error.HTTPError as exc:
            failures += 1
            print(f"[FAIL {exc.code}] {var_name:24} -> {url}")
        except Exception as exc:
            failures += 1
            print(f"[ERR] {var_name:24} -> {url} ({exc})")

    print(f"Summary: {len(urls) - failures}/{len(urls)} reachable, {failures} failures.")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
