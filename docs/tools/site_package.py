#!/usr/bin/env python3
"""The components, theme and templates of the documentation and presentation sites, as a content package.

    python3 docs/tools/site_package.py [version]       ->  dist/studio-docs-site-<version>.zip

What docs/build.py writes with "apps conf", in the form an instance installs without being signed in
to: put the zip in the instance's install folder (on a server, the publish instance's:
/var/lib/studio/publish/install) and the OSGi installer takes it. The installer installs only a version
it has not seen, so each package gets a new one (by default the time it was made, 1.<yyyymmdd>.<hhmm>). The pages are not
in it: they are published from the author.

/apps/studio-docs comes from docs/site/apps/studio-docs (a folder's .node.json says what the folder is),
/conf/studio-docs from docs/build.py (conf_tree), with read access for everyone on the templates and
the policies, as docs/build.py conf gives it.
"""
import datetime
import io
import json
import os
import sys
import zipfile
from xml.sax.saxutils import quoteattr

HERE = os.path.dirname(os.path.abspath(__file__))
DOCS = os.path.dirname(HERE)
sys.path.insert(0, DOCS)
import build  # noqa: E402  (docs/build.py: the templates and the policies)

GROUP = "io.sensiblestudio"
NAME = "studio-docs-site"
NAMESPACES = {
    "jcr": "http://www.jcp.org/jcr/1.0", "nt": "http://www.jcp.org/jcr/nt/1.0", "mix": "http://www.jcp.org/jcr/mix/1.0",
    "sling": "http://sling.apache.org/jcr/sling/1.0", "cq": "http://www.day.com/jcr/cq/1.0", "rep": "internal",
}
READ_FOR_EVERYONE = {
    "jcr:primaryType": "rep:ACL",
    "allow": {"jcr:primaryType": "rep:GrantACE", "rep:principalName": "everyone", "rep:privileges": ["jcr:read"]},
}


def value(v, name):
    """A property in FileVault's document view: {Type} before what is not a string, [..] for several."""
    def one(x):
        if isinstance(x, bool):
            return "{Boolean}" + ("true" if x else "false")
        if isinstance(x, int):
            return "{Long}%d" % x
        if isinstance(x, float):
            return "{Double}%s" % x
        text = str(x)
        return ("\\" + text) if text.startswith("{") else text
    if isinstance(v, list):
        kind = "{Name}" if name in ("jcr:mixinTypes", "rep:privileges") else ""
        return kind + "[" + ",".join(one(x).replace("\\", "\\\\").replace(",", "\\,") for x in v) + "]"
    return one(v)


def element(name, node, depth):
    pad = "    " * depth
    attributes = []
    children = []
    for key, v in node.items():
        if isinstance(v, dict):
            children.append((key, v))
        else:
            attributes.append((key, v))
    attributes.sort(key=lambda kv: (kv[0] != "jcr:primaryType", kv[0] != "jcr:mixinTypes", kv[0]))
    head = pad + "<" + name
    for key, v in attributes:
        head += "\n%s    %s=%s" % (pad, key, quoteattr(value(v, key)))
    if not children:
        return head + "/>\n"
    out = head + ">\n"
    for key, child in children:
        out += element(key, child, depth + 1)
    return out + pad + "</" + name + ">\n"


def docview(node):
    root = dict(node)
    declarations = " ".join('xmlns:%s="%s"' % (prefix, uri) for prefix, uri in NAMESPACES.items())
    text = element("jcr:root", root, 0)
    return '<?xml version="1.0" encoding="UTF-8"?>\n' + text.replace("<jcr:root", "<jcr:root " + declarations, 1)


def conf():
    tree = build.conf_tree("en")
    wcm = tree["settings"]["wcm"]
    for part in ("templates", "policies"):
        wcm[part]["jcr:mixinTypes"] = ["rep:AccessControllable"]
        wcm[part]["rep:policy"] = READ_FOR_EVERYONE
    return tree


def main():
    # 1.<day>.<hour and minute>: each part of an OSGi version is a 32-bit number, and the installer
    # drops, without a word, a file whose version is not one (1.0.202611301006 was not)
    version = sys.argv[1] if len(sys.argv) > 1 else datetime.datetime.now(datetime.timezone.utc).strftime("1.%Y%m%d.%H%M")
    out_dir = os.path.join(os.path.dirname(DOCS), "dist")
    os.makedirs(out_dir, exist_ok=True)
    target = os.path.join(out_dir, "%s-%s.zip" % (NAME, version))
    entries = {}

    source = os.path.join(DOCS, "site", "apps", "studio-docs")
    for folder, folders, files in os.walk(source):
        folders.sort()
        relative = os.path.relpath(folder, source)
        base = "jcr_root/apps/studio-docs" + ("" if relative == "." else "/" + relative.replace(os.sep, "/"))
        node = {"jcr:primaryType": "nt:folder"}
        if ".node.json" in files:
            with open(os.path.join(folder, ".node.json"), encoding="utf-8") as f:
                node = json.load(f)
        entries[base + "/.content.xml"] = docview(node).encode("utf-8")
        for name in sorted(files):
            if not name.startswith("."):
                with open(os.path.join(folder, name), "rb") as f:
                    entries[base + "/" + name] = f.read()
    entries["jcr_root/conf/studio-docs/.content.xml"] = docview(conf()).encode("utf-8")

    entries["META-INF/vault/filter.xml"] = (
        '<?xml version="1.0" encoding="UTF-8"?>\n<workspaceFilter version="1.0">\n'
        '    <filter root="/apps/studio-docs"/>\n    <filter root="/conf/studio-docs"/>\n</workspaceFilter>\n').encode()
    entries["META-INF/vault/properties.xml"] = (
        '<?xml version="1.0" encoding="UTF-8" standalone="no"?>\n'
        '<!DOCTYPE properties SYSTEM "http://java.sun.com/dtd/properties.dtd">\n<properties>\n'
        '<entry key="group">%s</entry>\n<entry key="name">%s</entry>\n<entry key="version">%s</entry>\n'
        '<entry key="description">The components, theme and templates of the documentation and presentation sites</entry>\n'
        '<entry key="acHandling">overwrite</entry>\n<entry key="requiresRoot">false</entry>\n'
        '<entry key="packageType">mixed</entry>\n</properties>\n' % (GROUP, NAME, version)).encode()

    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as z:
        for path in sorted(entries):
            z.writestr(path, entries[path])
    print("%s (%d files)" % (target, len(entries)))


if __name__ == "__main__":
    main()
