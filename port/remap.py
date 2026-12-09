"""Intermediary -> Mojang names for the decompiled 1.21.1 sources (runs in CI)."""
import re, sys, json, pathlib, urllib.request

def get(url):
    return urllib.request.urlopen(url, timeout=120).read().decode()

manifest = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
meta = json.loads(get(next(v["url"] for v in manifest["versions"] if v["id"] == "1.21.1")))
pg = get(meta["downloads"]["client_mappings"]["url"])
inter = get("https://raw.githubusercontent.com/FabricMC/intermediary/master/mappings/1.21.1.tiny")

named_to_off, off_to_named = {}, {}
for line in pg.splitlines():
    if line and not line.startswith((" ", "#")):
        n, o = line.rstrip(":").split(" -> ")
        n, o = n.replace(".", "/"), o.replace(".", "/")
        named_to_off[n] = o
        off_to_named[o] = n

PRIM = dict(void="V", boolean="Z", byte="B", char="C", short="S", int="I", long="J", float="F", double="D")
def desc(t):
    dims = t.count("[]")
    t = t.replace("[]", "")
    if t in PRIM:
        return "[" * dims + PRIM[t]
    t = t.replace(".", "/")
    return "[" * dims + "L" + named_to_off.get(t, t) + ";"

fields, methods, owner = {}, {}, None
for line in pg.splitlines():
    if line.startswith("#") or not line:
        continue
    if not line.startswith(" "):
        owner = line.rstrip(":").split(" -> ")[1].replace(".", "/")
        continue
    left, off = line.strip().split(" -> ")
    left = re.sub(r"^\d+:\d+:", "", left)
    typ, name = left.split(" ", 1)
    if "(" in name:
        name, args = name.split("(", 1)
        args = args.split(")")[0]
        d = "(" + "".join(desc(a) for a in args.split(",") if a) + ")" + desc(typ)
        methods[(owner, off, d)] = name
    else:
        fields[(owner, off)] = name

classes, members = {}, {}
for line in inter.splitlines()[1:]:
    p = line.split("\t")
    if p[0] == "CLASS":
        classes[p[2]] = off_to_named.get(p[1], p[2])
    elif p[0] == "FIELD" and (p[1], p[3]) in fields:
        members[p[4]] = fields[(p[1], p[3])]
    elif p[0] == "METHOD" and (p[1], p[3], p[2]) in methods:
        members[p[4]] = methods[(p[1], p[3], p[2])]

by_simple = {k.split("/")[-1].split("$")[-1]: v for k, v in classes.items()}

def dotted(m):
    last = m.group(0).split(".")[-1]
    return by_simple.get(last, m.group(0)).replace("/", ".").replace("$", ".")

src, out = map(pathlib.Path, sys.argv[1:3])
left = set()
for f in src.rglob("*.java"):
    s = f.read_text()
    s = re.sub(r"net\.minecraft\.class_\d+(?:\.class_\d+)*", dotted, s)
    s = re.sub(r"net/minecraft/class_\d+(?:\$class_\d+)*", lambda m: classes.get(m.group(0), m.group(0)), s)
    s = re.sub(r"\bclass_\d+\b", lambda m: by_simple.get(m.group(0), m.group(0)).split("/")[-1].split("$")[-1], s)
    s = re.sub(r"\b(?:method|field|comp)_\d+\b", lambda m: members.get(m.group(0), m.group(0)), s)
    left |= set(re.findall(r"\b(?:class|method|field|comp)_\d+\b", s))
    q = out / f.relative_to(src)
    q.parent.mkdir(parents=True, exist_ok=True)
    q.write_text(s)
print("unmapped:", len(left), sorted(left))
