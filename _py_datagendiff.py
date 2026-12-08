"""Verify regenerated datagen output differs from the committed 1.21.1 output only by
the documented MC 1.21.4 JSON changes, never by data loss.

Canonicalisation applied to BOTH sides so old and new forms collapse together:
  {"item": "ns:x"}   ->  "ns:x"            (1.21.4 ingredient shorthand)
  {"tag":  "c:y"}    ->  "#c:y"            (1.21.4 ingredient shorthand)
  "values" arrays in tag files are sorted, because tag membership is order-independent.
"""
import json
import subprocess
import sys

REPO = r"C:\Users\Bruker\Desktop\Modding 1.21\Nuclear-Science"


def norm(node):
    if isinstance(node, dict):
        keys = list(node)
        if len(keys) == 1 and keys[0] == "item" and isinstance(node["item"], str):
            return node["item"]
        if len(keys) == 1 and keys[0] == "tag" and isinstance(node["tag"], str):
            return "#tag=" + node["tag"]
        out = {}
        for key, value in node.items():
            if key == "values" and isinstance(value, list) and all(
                    isinstance(v, str) for v in value):
                out[key] = sorted(value)
            else:
                out[key] = norm(value)
        return out
    if isinstance(node, list):
        return [norm(v) for v in node]
    if isinstance(node, str) and node.startswith("#"):
        return "#tag=" + node[1:]
    return node


def changed_files():
    out = subprocess.run(
        ["git", "status", "--porcelain", "--", "src/generated/resources/data"],
        cwd=REPO, capture_output=True, text=True).stdout
    files = []
    for line in out.splitlines():
        line = line.strip()
        if not line:
            continue
        path = line[1:].strip().strip('"')
        if path.endswith(".json"):
            files.append(path)
    return sorted(files)


def _short(value, limit=200):
    text = repr(value)
    return text if len(text) <= limit else text[:limit] + "...(truncated)"


def first_diff(a, b):
    if isinstance(a, dict) and isinstance(b, dict):
        for key in sorted(set(a) | set(b)):
            if key not in a:
                return "key %r added in new" % key
            if key not in b:
                return "key %r removed in new" % key
            if a[key] != b[key]:
                return "%s: %r -> %r" % (key, _short(a[key]), _short(b[key]))
        return "nested difference"
    if isinstance(a, list) and isinstance(b, list):
        if len(a) != len(b):
            return "list length %d -> %d" % (len(a), len(b))
        for i, (x, y) in enumerate(zip(a, b)):
            if x != y:
                return "[%d]: %r -> %r" % (i, _short(x), _short(y))
        return "nested difference"
    return "%r -> %r" % (_short(a), _short(b))


def main():
    files = changed_files()
    genuine = []
    identical = 0
    for path in files:
        old_raw = subprocess.run(["git", "show", "HEAD:" + path], cwd=REPO,
                                 capture_output=True, text=True).stdout
        with open(REPO + "/" + path.replace("/", "\\"), encoding="utf-8") as handle:
            new_raw = handle.read()
        try:
            old = json.loads(old_raw)
            new = json.loads(new_raw)
        except json.JSONDecodeError as exc:
            genuine.append((path, "JSON parse error: %s" % exc))
            continue
        if norm(old) == norm(new):
            identical += 1
            continue
        genuine.append((path, first_diff(norm(old), norm(new))))

    print("compared=%d  expected-only-diffs=%d  genuine=%d"
          % (len(files), identical, len(genuine)))
    for path, why in genuine[:40]:
        print("  DIFF %s :: %s" % (path, why))
    return 0


if __name__ == "__main__":
    sys.exit(main())