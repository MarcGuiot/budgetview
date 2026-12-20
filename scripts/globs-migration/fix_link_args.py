"""Corrige, d'après les erreurs du compilateur, les anciens champs-liens passés là où un Link est attendu :
« IntegerField cannot be converted to ...Link » à [ligne,colonne] → Classe.CHAMP devient Classe.CHAMP_LINK.
La colonne indiquée par javac n'est pas toujours celle de l'argument : on corrige sur la ligne les références
Classe.CHAMP (ou CHAMP dans sa propre classe) qui sont d'anciens champs-liens (link-fields.json).
Usage : mvn ... | fix_link_args.py   (lit la sortie de Maven sur l'entrée standard)
"""
import re, sys, json, os
links = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "link-fields.json")))
todo = {}
for line in sys.stdin:
    m = re.match(r'\[ERROR\] (/\S+\.java):\[(\d+),(\d+)\] incompatible types: \S*IntegerField cannot be converted to \S*\.(?:Link|DirectLink)\b', line)
    if not m:
        # appel d'une méthode qui n'existe plus qu'avec un Link (findLinkedTo, findLinkTarget...) : javac désigne
        # le nom de la méthode, le champ à corriger est le premier ancien champ-lien qui suit
        m = re.match(r'\[ERROR\] (/\S+\.java):\[(\d+),(\d+)\] no suitable method found for \w+\([^)]*IntegerField', line)
        if m:
            todo.setdefault(m.group(1), set()).add((int(m.group(2)), -int(m.group(3))))
            continue
    if m:
        todo.setdefault(m.group(1), set()).add((int(m.group(2)), int(m.group(3))))
for p, pos in todo.items():
    lines = open(p, encoding="utf-8", newline="").read().split("\n")
    own = os.path.basename(p)[:-5]
    for ln, col in sorted(pos, reverse=True):
        l = lines[ln - 1]
        after = col < 0
        col = abs(col)
        # javac désigne le nom du champ (après « Classe. ») : on corrige la référence la plus proche de la colonne
        best = None
        for m in re.finditer(r'(?<![\w.])(?:(\w+)\.)?([A-Z][A-Z0-9_]*)\b(?!_LINK)(?!\s*\()', l):
            cls, f = m.group(1), m.group(2)
            if cls and f in links.get(cls, []) or not cls and f in links.get(own, []):
                if after and m.start() < col - 1:
                    continue
                d = min(abs(m.start() - (col - 1)), abs(m.start(2) - (col - 1)))
                if best is None or d < best[0]:
                    best = (d, m)
        if best is None:
            print("NON CORRIGÉ", p, ln, col, l.strip()); continue
        m = best[1]
        lines[ln - 1] = l[:m.end()] + "_LINK" + l[m.end():]
    open(p, "w", encoding="utf-8", newline="").write("\n".join(lines))
    print(len(pos), p)
