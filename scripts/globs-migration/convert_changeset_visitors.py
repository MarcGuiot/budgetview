"""Fait passer les visiteurs de changeset aux signatures historiques (FieldValues) par le pont
org.globsframework.support.FieldValuesChangeSetVisitor de globs-support.
Ne touche que les classes qui déclarent visitCreation(Key, FieldValues ...) ou visitUpdate(Key, FieldValuesWithPrevious ...).
Usage : convert_changeset_visitors.py fichier.java...
"""
import re, sys
IMP = "import org.globsframework.support.FieldValuesChangeSetVisitor;"
for p in sys.argv[1:]:
    s = open(p, encoding="utf-8", newline="").read(); o = s
    if not re.search(r'visit(Creation|Update|Deletion)\(\s*(final\s+)?Key \w+,\s*(final\s+)?FieldValues', s):
        continue
    s = re.sub(r'new ChangeSetVisitor\(\)\s*\{', 'new FieldValuesChangeSetVisitor() {', s)
    s = re.sub(r'(implements(?:\s+[\w.<>]+\s*,)*\s*)ChangeSetVisitor\b', r'\1FieldValuesChangeSetVisitor', s)
    s = re.sub(r'(implements[^{]*,\s*)ChangeSetVisitor\b', r'\1FieldValuesChangeSetVisitor', s)
    if s != o:
        if IMP not in s:
            nl = "\r\n" if "\r\n" in s else "\n"
            i = s.index(nl + "import ") + len(nl); s = s[:i] + IMP + nl + s[i:]
        open(p, "w", encoding="utf-8", newline="").write(s); print("modifié", p)
