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
    if m:
        todo.setdefault(m.group(1), set()).add((int(m.group(2)), int(m.group(3))))
for p, pos in todo.items():
    lines = open(p, encoding="utf-8", newline="").read().split("\n")
    own = os.path.basename(p)[:-5]
    for ln, col in sorted(pos, reverse=True):
        l = lines[ln - 1]
        def repl(m):
            cls, f = m.group(1), m.group(2)
            if cls and f in links.get(cls, []) or not cls and f in links.get(own, []):
                return m.group(0) + "_LINK"
            return m.group(0)
        new = re.sub(r'(?<![\w.])(?:(\w+)\.)?([A-Z][A-Z0-9_]*)\b(?!_LINK)(?!\s*\()', repl, l)
        if new == l:
            print("NON CORRIGÉ", p, ln, col, l.strip()); continue
        lines[ln - 1] = new
    open(p, "w", encoding="utf-8", newline="").write("\n".join(lines))
    print(len(pos), p)
