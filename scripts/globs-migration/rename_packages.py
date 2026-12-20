"""Renomme les packages du cœur interne vers ceux du Globs public, comme le fera la bascule.

    python3 rename_packages.py <sources copiées> <kept-classes.txt> <public-classes.txt> <sources gardées...>

org.globsframework.{model,metamodel,streams,utils} devient org.globsframework.core.…, et
utils.directory devient core.directory. Les classes gardées (kept-classes.txt : classes du cœur interne
sans équivalent public que BudgetView conserve) gardent leur nom complet : elles ne sont pas renommées,
et un import « .* » de leur package est conservé à côté de sa version renommée. Les sources des classes
gardées gardent leur package et importent celui du cœur public qui lui correspond, s'il existe.
"""
import pathlib
import re
import sys

RENAMES = [
    (re.compile(r'\borg\.globsframework\.utils\.directory\b'), 'org.globsframework.core.directory'),
    (re.compile(r'\borg\.globsframework\.(model|metamodel|streams|utils)\b'), r'org.globsframework.core.\1'),
]


def renamed(name):
    for pattern, replacement in RENAMES:
        name = pattern.sub(replacement, name)
    return name


def main():
    work = pathlib.Path(sys.argv[1])
    kept = [line.split('#')[0].strip() for line in open(sys.argv[2], encoding='utf-8')]
    kept = sorted((k for k in kept if k), key=len, reverse=True)
    public_packages = {line.strip().rsplit('.', 1)[0] for line in open(sys.argv[3], encoding='utf-8') if line.strip()}
    kept_sources = {pathlib.Path(p).resolve() for p in sys.argv[4:]}
    kept_packages = {k.rsplit('.', 1)[0] for k in kept}

    for path in work.rglob('*.java'):
        text = open(path, encoding='utf-8', newline='').read()
        nl = '\r\n' if '\r\n' in text else '\n'
        own_package = re.search(r'^package ([\w.]+);', text, re.M)
        own_package = own_package.group(1) if own_package else ''
        is_kept_source = path.resolve() in kept_sources

        wildcards = [p for p in kept_packages
                     if re.search(r'^import %s\.\*;' % re.escape(p), text, re.M)]

        placeholders = {}
        for i, fqn in enumerate(kept):
            token = '@@KEPT%d@@' % i
            text, n = re.subn(r'\b%s\b' % re.escape(fqn), token, text)
            if n:
                placeholders[token] = fqn
        if is_kept_source:
            text = text.replace('package %s;' % own_package, 'package @@OWN@@;', 1)

        text = renamed(text)

        for token, fqn in placeholders.items():
            text = text.replace(token, fqn)
        extra = ['import %s.*;' % p for p in wildcards]
        if is_kept_source:
            text = text.replace('package @@OWN@@;', 'package %s;' % own_package, 1)
            if renamed(own_package) in public_packages:
                extra.append('import %s.*;' % renamed(own_package))
        extra = [line for line in extra if line not in text]
        if extra:
            first_import = re.search(r'^import ', text, re.M)
            block = nl.join(extra) + nl
            if first_import:
                text = text[:first_import.start()] + block + text[first_import.start():]
            else:
                package_line = re.search(r'^package [^\n]*\n', text, re.M)
                text = text[:package_line.end()] + nl + block + text[package_line.end():]
        open(path, 'w', encoding='utf-8', newline='').write(text)


if __name__ == '__main__':
    main()
