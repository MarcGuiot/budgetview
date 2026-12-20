"""Adapte les visiteurs de champs à l'API du Globs public.

- supprime les méthodes visitLink(LinkField ...) : un ancien champ-lien est désormais un IntegerField, visité
  par visitInteger ;
- new FieldVisitor() / FieldValueVisitor() { → AbstractWithErrorVisitor (les types de champs non traités,
  tableaux, Glob, BigDecimal…, lèvent une exception comme le faisait l'ancien visiteur sur un type inattendu) ;
- field.visit / safeVisit → accept / safeAccept.
Usage : convert_visitors.py fichier.java...
"""
import re, sys

def method_end(s, i):
    i = s.index("{", i); d = 0
    while True:
        c = s[i]
        if c == "{": d += 1
        elif c == "}":
            d -= 1
            if d == 0: return i + 1
        elif c == '"':
            i += 1
            while s[i] != '"': i += 2 if s[i] == "\\" else 1
        i += 1

for p in sys.argv[1:]:
    s = open(p, encoding="utf-8", newline="").read(); o = s
    while True:
        m = re.search(r'\n[ \t]*(?:@Override\s*)?public void visitLink\(\s*(?:final\s+)?LinkField\b[^)]*\)[^{]*', s)
        if not m: break
        s = s[:m.start()] + s[method_end(s, m.end()):]
        s = re.sub(r'\n[ \t]*\n([ \t]*\n)+', '\n\n', s)
    s = re.sub(r'new (FieldVisitor|FieldValueVisitor)\(\)\s*\{', r'new \1.AbstractWithErrorVisitor() {', s)
    s = re.sub(r'\bimplements (FieldVisitor|FieldValueVisitor)\s*\{', r'extends \1.AbstractWithErrorVisitor {', s)
    s = re.sub(r'\.safeVisit\(', '.safeAccept(', s)
    s = re.sub(r'\.visit\((new |this\b|visitor\b)', r'.accept(\1', s)
    s = re.sub(r'^import org\.globsframework\.core\.metamodel\.fields\.LinkField;\r?\n', '', s, flags=re.M)
    if s != o:
        open(p, "w", encoding="utf-8", newline="").write(s); print("modifié", p)
