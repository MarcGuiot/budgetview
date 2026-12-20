"""Convertit les déclarations de types GlobTypeLoader (annotations Java sur des champs statiques) vers le
builder du Globs public (GlobTypeBuilderFactory, annotations-Globs, DirectLink publiés par LinkRegister).

    python3 convert_types.py <fichier> ... > rapport

Pour chaque classe dont le bloc statique appelle TypeLoader.init / GlobTypeLoader.init :
  - noms de champs identiques à ceux de GlobTypeLoader (toNiceLowerCase, @Name, nom d'une lettre gardé) ;
  - @Key -> KeyField.ZERO, ONE…, dans l'ordre de déclaration ; @Required, @NamingField, @Default*,
    @DoublePrecision, @MaxSize, @AutoIncrement -> annotations-Globs ; @NoObfuscation et @Target disparaissent ;
  - LinkField X (@Target(C.class)) -> IntegerField X + DirectLink X_LINK, publié dans le modèle (LinkRegister)
    vers la clé de C ;
  - loader.defineXxxIndex(INDEX, champs) -> INDEX = builder.addXxxIndex("INDEX", champs).
Les cas non pris en charge (defineLink, load, plusieurs clés de cible…) sont signalés et laissés tels quels.
"""
import pathlib
import re
import sys

KINDS = {"IntegerField", "DoubleField", "StringField", "BooleanField", "DateField", "DateTimeField",
         "LongField", "BytesField", "LinkField"}
INDEX_KINDS = {"NotUniqueIndex": "addNotUniqueIndex", "UniqueIndex": "addUniqueIndex",
               "MultiFieldNotUniqueIndex": "addMultiFieldNotUniqueIndex",
               "MultiFieldUniqueIndex": "addMultiFieldUniqueIndex"}
DEFINE_TO_KIND = {"defineNonUniqueIndex": "NotUniqueIndex", "defineUniqueIndex": "UniqueIndex",
                  "defineMultiFieldNotUniqueIndex": "MultiFieldNotUniqueIndex",
                  "defineMultiFieldUniqueIndex": "MultiFieldUniqueIndex"}
DECLARE = {"IntegerField": "declareIntegerField", "DoubleField": "declareDoubleField",
           "StringField": "declareStringField", "BooleanField": "declareBooleanField",
           "DateField": "declareDateField", "DateTimeField": "declareDateTimeField",
           "LongField": "declareLongField", "BytesField": "declareBytesField", "LinkField": "declareIntegerField"}
KEY_GLOBS = ["KeyField.ZERO", "KeyField.ONE", "KeyField.TWO", "KeyField.THREE", "KeyField.FOUR"]
FIELD_DECL = re.compile(
    r'(?P<annots>(?:[ \t]*@\w+(?:\([^)]*\))?[ \t]*(?://[^\n]*)?\r?\n|[ \t]*@\w+(?:\([^)]*\))?[ \t]+)*)'
    r'(?P<indent>[ \t]*)(?P<mods>(?:public |protected |private )?static (?:final )?)(?P<kind>\w+) (?P<name>[A-Z_][A-Z0-9_]*);')
ANNOT = re.compile(r'@(\w+)(?:\(([^)]*)\))?')


def nice(name):
    if len(name) == 1:
        return name
    out, upper = [], False
    for c in name:
        if c == '_':
            upper = True
        else:
            out.append(c.upper() if upper else c.lower())
            upper = False
    return "".join(out)


def block_end(s, open_brace):
    depth, i = 0, open_brace
    while True:
        c = s[i]
        if c == '"':
            i += 1
            while s[i] != '"':
                i += 2 if s[i] == '\\' else 1
        elif c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
            if depth == 0:
                return i
        i += 1


def class_body(s, cls):
    m = re.search(r'\b(class|enum)\s+%s\b[^{]*\{' % re.escape(cls), s)
    return (m.end() - 1, block_end(s, m.end() - 1)) if m else None


def depth_one_fields(s, start, end):
    """Champs statiques au niveau 1 du corps [start, end]."""
    fields, depth, i = [], 0, start
    depth_at = {}
    while i <= end:
        c = s[i]
        if c == '"':
            i += 1
            while s[i] != '"':
                i += 2 if s[i] == '\\' else 1
        elif c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
        elif c == '\n':
            depth_at[i + 1] = depth
        i += 1
    for m in FIELD_DECL.finditer(s, start, end):
        line_start = s.rfind('\n', 0, m.start('indent')) + 1
        if depth_at.get(line_start, 1) == 1:
            fields.append(m)
    return fields


def key_fields(path, cls):
    s = path.read_text(errors="replace")
    body = class_body(s, cls)
    if not body:
        return None
    return [m.group("name") for m in depth_one_fields(s, *body) if "@Key" in m.group("annots")]


def main():
    files = [pathlib.Path(p) for p in sys.argv[1:]]
    by_class = {}
    for p in files:
        for m in re.finditer(r'(?:TypeLoader|GlobTypeLoader)\.init\((\w+)\.class', p.read_text(errors="replace")):
            by_class[m.group(1)] = p
    keys = {cls: key_fields(p, cls) for cls, p in by_class.items()}  # avant toute conversion
    for p in files:
        convert(p, keys)


def convert(path, keys):
    s = open(path, encoding="utf-8", newline="").read()
    nl = "\r\n" if "\r\n" in s else "\n"
    s = s.replace("\r\n", "\n")
    init = re.search(r'^([ \t]*)(?:(?:TypeLoader|GlobTypeLoader) (\w+) = )?(?:TypeLoader|GlobTypeLoader)\.init\((\w+)\.class(?:,\s*"([^"]*)")?\);[ \t]*\n', s, re.M)
    if not init:
        print("IGNORÉ (pas d'appel d'initialisation reconnu) %s" % path)
        return
    indent, loader_var, cls, type_name = init.group(1), init.group(2), init.group(3), init.group(4)
    if type_name is None:
        type_name = cls[0].lower() + cls[1:]
    body = class_body(s, cls)
    if not body:
        print("IGNORÉ (classe %s introuvable) %s" % (cls, path))
        return
    problems = []
    fields = depth_one_fields(s, *body)
    decl_lines, link_lines, index_decls, removals, new_links = [], [], [], [], []
    key_count = 0
    for m in fields:
        kind, name = m.group("kind"), m.group("name")
        annots = {a.group(1): (a.group(2) or "").strip() for a in ANNOT.finditer(m.group("annots"))}
        if kind == "GlobType":
            removals.append((m.start("annots"), m.start("indent"), ""))
            continue
        if kind in INDEX_KINDS:
            continue
        if kind == "Link":
            problems.append("Link multi-champs %s" % name)
            continue
        if kind not in KINDS:
            continue
        globs = []
        if "Key" in annots:
            globs.append(KEY_GLOBS[key_count])
            key_count += 1
        if "NamingField" in annots:
            globs.append("NamingField.UNIQUE_GLOB")
        if "Required" in annots and kind != "LinkField":
            globs.append("Required.UNIQUE_GLOB")
        for a, f in [("DefaultDouble", "DefaultDouble.create(%s)"), ("DefaultInteger", "DefaultInteger.create(%s)"),
                     ("DefaultBoolean", "DefaultBoolean.create(%s)"), ("DefaultString", "DefaultString.create(%s)"),
                     ("DoublePrecision", "DoublePrecision.create(%s)"), ("MaxSize", "MaxSize.create(%s)")]:
            if a in annots:
                v = annots[a]
                v = re.sub(r'^value\s*=\s*', '', v)
                if a == "DefaultBoolean" and not v:
                    v = "true"
                globs.append(f % v)
        if "AutoIncrement" in annots:
            globs.append("AutoIncrement.INSTANCE")
        unknown = set(annots) - {"Key", "NamingField", "Required", "DefaultDouble", "DefaultInteger", "DefaultBoolean",
                                 "DefaultString", "DoublePrecision", "MaxSize", "AutoIncrement", "NoObfuscation",
                                 "Target", "Name", "Deprecated", "ContainmentLink"}
        if unknown:
            problems.append("annotations %s sur %s" % (sorted(unknown), name))
        fname = annots["Name"].strip('"') if "Name" in annots else nice(name)
        args = ", ".join(['"%s"' % fname] + globs)
        decl_lines.append("%s%s = builder.%s(%s);" % (indent, name, DECLARE[kind], args))
        new_kind = "IntegerField" if kind == "LinkField" else kind
        decl = "%s%s%s %s;" % (m.group("indent"), m.group("mods"), new_kind, name)
        if kind == "LinkField":
            target = re.match(r'(\w+)\.class', annots.get("Target", ""))
            if not target:
                problems.append("LinkField %s sans @Target" % name)
                continue
            tcls = target.group(1)
            tkeys = keys.get(tcls)
            if not tkeys or len(tkeys) != 1:
                problems.append("LinkField %s : clé de %s introuvable ou composée (%s)" % (name, tcls, tkeys))
                continue
            required = "true" if "Required" in annots else "false"
            if "ContainmentLink" in annots:
                problems.append("ContainmentLink sur %s : à reporter sur le lien" % name)
            link = name + "_LINK"
            new_links.append(link)
            decl += "\n%s%sDirectLink %s;" % (m.group("indent"), m.group("mods").replace("final ", ""), link)
            # chaque modèle contenant le type publie ses propres liens ; X_LINK garde le premier (cf. Links)
            link_lines.append('%s    %s = Links.first(%s, linkModel.getDirectLinkBuilder(null, "%s", %s)'
                              '.add(%s, %s.%s).publish());' % (indent, link, link, fname, required, name, tcls, tkeys[0]))
        removals.append((m.start("annots"), m.end(), decl))
    # index déclarés par le loader
    if loader_var:
        for d in re.finditer(r'^[ \t]*%s\.(\w+)\(([^;]*)\);[ \t]*\n' % re.escape(loader_var), s, re.M):
            meth, args = d.group(1), [a.strip() for a in d.group(2).split(",")]
            if meth in DEFINE_TO_KIND:
                index_decls.append('%s%s = builder.%s("%s", %s);' % (indent, args[0], INDEX_KINDS[DEFINE_TO_KIND[meth]],
                                                                    args[0], ", ".join(args[1:])))
                removals.append((d.start(), d.end(), ""))
            else:
                problems.append("appel %s.%s à reprendre" % (loader_var, meth))
    code = ['%sGlobTypeBuilder builder = GlobTypeBuilderFactory.create("%s");' % (indent, type_name)]
    code += decl_lines + index_decls
    if link_lines:
        code.append("%sbuilder.register(MutableGlobLinkModel.LinkRegister.class, linkModel -> {" % indent)
        code += link_lines
        code.append("%s});" % indent)
    code.append("%sTYPE = builder.build();" % indent)
    removals.append((init.start(), init.end(), "\n".join(code) + "\n"))
    for a, b, text in sorted(removals, key=lambda r: -r[0]):
        s = s[:a] + text + s[b:]
    # imports
    s = re.sub(r'^import [\w.]*\.(TypeLoader|GlobTypeLoader);\n', '', s, flags=re.M)
    s = re.sub(r'^import org\.globsframework\.core\.metamodel\.annotations\.\*;\n', '', s, flags=re.M)
    s = re.sub(r'^import org\.globsframework\.core\.metamodel\.annotations\.(Key|Target|NoObfuscation|Name|Required|'
               r'NamingField|DefaultDouble|DefaultInteger|DefaultBoolean|DefaultString|DoublePrecision|MaxSize|'
               r'AutoIncrement|ContainmentLink);\n', '', s, flags=re.M)
    s = re.sub(r'^import org\.globsframework\.core\.metamodel\.fields\.LinkField;\n', '', s, flags=re.M)
    needed = ["org.globsframework.core.metamodel.GlobTypeBuilder", "org.globsframework.core.metamodel.GlobTypeBuilderFactory"]
    for g in ["KeyField", "NamingField", "Required", "DefaultDouble", "DefaultInteger", "DefaultBoolean", "DefaultString",
              "DoublePrecision", "MaxSize", "AutoIncrement"]:
        if re.search(r'\b%s\.(\w+)' % g, "\n".join(code)):
            needed.append("org.globsframework.core.metamodel.annotations." + g)
    if link_lines:
        needed += ["org.globsframework.core.metamodel.MutableGlobLinkModel", "org.globsframework.core.metamodel.links.DirectLink", "org.globsframework.support.Links"]
    if re.search(r'\bIntegerField\b', s):
        needed.append("org.globsframework.core.metamodel.fields.IntegerField")
    for imp in needed:
        if "import %s;" % imp not in s and not re.search(r'^import %s\.\*;' % re.escape(imp.rsplit(".", 1)[0]), s, re.M):
            first = re.search(r'^import ', s, re.M)
            s = s[:first.start()] + "import %s;\n" % imp + s[first.start():]
    open(path, "w", encoding="utf-8", newline="").write(s.replace("\n", nl))
    print("OK %s (%s) liens=%s%s" % (path, type_name, ",".join(new_links) or "-",
                                       "" if not problems else "  À REPRENDRE: " + "; ".join(problems)))


if __name__ == '__main__':
    main()
