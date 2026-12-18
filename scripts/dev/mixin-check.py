#!/usr/bin/env python3
# mixin-check.py <minecraft version> <target>: checks every mixin injector of a target's generated sources against
# that Minecraft version: the method it injects into, and each INVOKE/FIELD target inside that method.
# Finds the "could not find any targets" crashes of an older or newer version before launching the game.
#   scripts/dev/mixin-check.py 1.21.8 1.21.8-fabric
import re, sys, subprocess, glob, os
version, target = sys.argv[1], sys.argv[2]
root = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
gen = f'{root}/versions/{target}/build/generated/stonecutter/main/java'
javap = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'javap-mc')
cache = {}

def code(cls):
    if cls not in cache:
        out = subprocess.run([javap, version, '-c', '-s', cls], capture_output=True, text=True).stdout
        methods, cur = {}, None
        simple = cls.split('.')[-1].split('$')[-1]
        for line in out.splitlines():
            if line.startswith('  ') and not line.startswith('   ') and line.rstrip().endswith(';') and '(' in line:
                m = re.search(r'([\w$<>]+)\(', line)
                cur = m.group(1)
                if cur.endswith(simple):
                    cur = '<init>'
                methods.setdefault(cur, [])
            elif cur and '// ' in line:
                methods[cur].append(line.split('// ', 1)[1])
        cache[cls] = methods if out else None
    return cache[cls]

problems = 0
for f in sorted(glob.glob(gen + '/**/mixin/**/*.java', recursive=True)):
    s = open(f).read()
    s = re.sub(r'/\*.*?\*/', '', s, flags=re.S)
    s = re.sub(r'//[^\n]*', '', s)
    m = re.search(r'@Mixin\((?:value\s*=\s*)?\{?\s*([\w.]+)\.class', s)
    if not m:
        continue
    simple = m.group(1)
    first = simple.split('.')[0]
    imp = re.search(r'import ([\w.]+\.' + re.escape(first) + ');', s)
    if not imp:
        continue
    parts = (imp.group(1) + simple[len(first):]).split('.')
    idx = next(i for i, p in enumerate(parts) if p[0].isupper())
    cls = '.'.join(parts[:idx + 1]) + ''.join('$' + p for p in parts[idx + 1:])
    name = os.path.basename(f)
    meths = code(cls)
    if meths is None:
        print(name, 'target class missing:', cls); problems += 1
        continue
    # Only the outer mixin's own members: nested mixins target other classes
    second = s.find('@Mixin(', s.find('@Mixin(') + 1)
    outer = s if second < 0 else s[:second]
    fields = {}
    out = subprocess.run([javap, version, cls], capture_output=True, text=True).stdout
    for line in out.splitlines():
        fm = re.search(r'\s([\w$]+);$', line)
        if fm and '(' not in line:
            fields[fm.group(1)] = line.split('(')[0].split()[-2].split('<')[0].split('.')[-1].replace('$', '.')
    for acc in re.finditer(r'@(Accessor|Invoker)(?:\(\s*(?:value\s*=\s*)?"([^"]+)"[^)]*\))?\s+(?:[\w.<>@?,\[\] ]+?\s)?(\w+)\s*\(', outer):
        kind, member, java_name = acc.groups()
        if not member:
            member = re.sub(r'^(invoke|call|get|is|set)', '', java_name)
            if not (member.isupper() or '_' in member):
                member = member[:1].lower() + member[1:]
        if (kind == 'Invoker' and member not in meths) or (kind == 'Accessor' and member not in fields):
            print(name, kind, member, 'missing in', cls.split('.')[-1]); problems += 1
    if True:
        for sh in re.finditer(r'@Shadow\b((?:\s*@\w+(?:\([^)]*\))?)*)\s+((?:(?:private|protected|public|static|final|abstract)\s+)*)([\w.<>?,\[\] @]+?)\s+(\w+)\s*([;(=])', outer):
            member, kind = sh.group(4), sh.group(5)
            if (kind == '(' and member not in meths) or (kind != '(' and member not in fields):
                print(name, 'shadow', member, 'missing in', cls.split('.')[-1]); problems += 1
            elif kind != '(':
                declared = sh.group(3).split()[-1].split('<')[0]
                actual = fields[member]
                if declared.split('.')[-1] != actual.split('.')[-1]:
                    print(name, 'shadow', member, 'is', actual, 'not', declared); problems += 1
    consts = dict(re.findall(r'static final String (\w+) = "([^"]*)"', s))
    for ann in re.finditer(r'@(Inject|Redirect|ModifyArg|ModifyArgs|ModifyVariable|ModifyConstant|ModifyExpressionValue|ModifyReturnValue|WrapOperation|WrapWithCondition|WrapMethod)\((.*?)\)\s*(?:private|public|protected)', s, flags=re.S):
        body = ann.group(2)
        mm = re.search(r'method\s*=\s*(\{[^}]*\}|"[^"]*"|\w+)', body)
        if not mm:
            continue
        raw = mm.group(1)
        names = [consts.get(raw, raw)] if re.fullmatch(r'\w+', raw) else re.findall(r'"([^"]+)"', raw)
        names = [n.split('(')[0] for n in names]
        targets = re.findall(r'target\s*=\s*"L([\w/$]+);([\w$<>]+)([^"]*)"', body)
        for method in names:
            if method == '*':
                continue
            if method not in meths:
                print(name, 'no method', method, 'in', cls.split('.')[-1]); problems += 1
                continue
            text = '\n'.join(meths[method])
            for owner, member, desc in targets:
                key = member + (desc if desc.startswith(':') else ':' + desc)
                if key not in text:
                    print(name, 'in', method, 'no', owner.split('/')[-1] + '.' + key[:100]); problems += 1
print(f'{problems} problem(s)')
sys.exit(1 if problems else 0)
