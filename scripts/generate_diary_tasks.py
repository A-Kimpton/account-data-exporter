#!/usr/bin/env python3
"""Regenerate the task rows in DiaryTaskTable.java from Quest Helper's diary helpers.

Usage: python3 scripts/generate_diary_tasks.py <path to a quest-helper checkout>

Each Quest Helper diary helper adds one top-level step per task, guarded by a "not done"
requirement (`doEasy.addStep(notEssMine, essMineTask)`). That requirement is the task's
completion check, and the panel locked on that task gives its short name. The rows between
the table's start and end markers are replaced in place; check the per-tier counts it prints
against the OSRS Wiki (DiaryTaskTableTest enforces them) before committing.
"""
import os
import re
import sys
from collections import Counter

REGIONS = {
    'ardougne': 'ardougne', 'desert': 'desert', 'falador': 'falador', 'fremennik': 'fremennik',
    'kandarin': 'kandarin', 'karamja': 'karamja', 'kourend': 'kourend_kebos',
    'lumbridgeanddraynor': 'lumbridge_draynor', 'morytania': 'morytania', 'varrock': 'varrock',
    'westernprovinces': 'western_provinces', 'wilderness': 'wilderness',
}
TIERS = ['easy', 'medium', 'hard', 'elite']
# Tasks whose panel name can't be read statically.
NAME_OVERRIDES = {'VarbitID.ATJUN_HARD_OOMLIE': 'Eat Oomlie Wrap'}
# Tasks recorded on a second var for some accounts. Ironmen complete "Pollnivneach House" by
# moving their house rather than using a redirected tablet, and the game sets DIARY2 bit 9
# instead of DIARY bit 22 (Quest Helper notes "iron varb different"; verified on an ironman).
CHECK_OVERRIDES = {
    ('VarPlayerID.DESERT_ACHIEVEMENT_DIARY', 22):
        'anyOf(varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 22), varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 9))',
}
TABLE = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'java', 'io', 'kimpton',
                     'accountdataexporter', 'exporters', 'DiaryTaskTable.java')
START, END = '\t\ttasks = new ArrayList<>(492);\n', '\t\tTASKS = Collections.unmodifiableList(tasks);'


def parse(root):
    tasks = []
    for folder, region in REGIONS.items():
        for name in sorted(os.listdir(os.path.join(root, folder))):
            m = re.search(r'(Easy|Medium|Hard|Elite)\.java$', name)
            if not m:
                continue
            src = open(os.path.join(root, folder, name)).read()
            defs = {d.group(1): (d.group(2), [a.strip() for a in d.group(3).split(',')])
                    for d in re.finditer(r'\b(not\w+)\s*=\s*new\s+(\w+)\((.*?)\);', src, re.S)}
            adds = re.findall(r'(\w+)\.addStep\(\s*(?:new Conditions\(\s*)?(not\w+)\s*\)?\s*,\s*(\w+)\s*\)', src)
            top = Counter(a[0] for a in adds).most_common(1)[0][0]
            panels = {p.group(1): p.group(2) for p in
                      re.finditer(r'PanelDetails\s+(\w+)\s*=\s*new\s+PanelDetails\(\s*"([^"]+)"', src)}
            by_step = {p.group(2): p.group(1) for p in
                       re.finditer(r'PanelDetails\.lockedPanel\(\s*"([^"]+)"\s*,\s*\w+\s*,\s*(\w+)', src)}
            for p in re.finditer(r'(\w+)\.setLockingStep\((\w+)\)', src):
                if p.group(1) in panels:
                    by_step.setdefault(p.group(2), panels[p.group(1)])
            by_var = {}
            for p in re.finditer(r'(\w+)\.setDisplayCondition\(\s*(not\w+)\s*\)', src):
                if p.group(1) in panels:
                    by_var.setdefault(p.group(2), panels[p.group(1)])
            for receiver, var, step in adds:
                if receiver != top:
                    continue
                kind, args = defs[var]
                label = by_step.get(step) or by_var.get(var) or NAME_OVERRIDES.get(args[0])
                assert label, (name, var)
                tasks.append((region, m.group(1).lower(), label, kind, args))
    return tasks


def row(region, tier, label, kind, args):
    if kind == 'VarplayerRequirement':
        assert len(args) == 3 and args[1] == 'false', args  # done once the bit is set
        check = CHECK_OVERRIDES.get((args[0], int(args[2])), f'varpBit({args[0]}, {int(args[2])})')
    elif len(args) == 2:
        assert args[1] == '0', args  # not done while 0
        check = f'varbitAtLeast({args[0]}, 1)'
    else:
        assert args[2] == 'Operation.LESS_EQUAL', args  # not done while <= n
        check = f'varbitAtLeast({args[0]}, {int(args[1]) + 1})'
    label = label.replace('\\', '\\\\').replace('"', '\\"')
    return f'\t\tadd("{region}", {tier.upper()}, "{label}", {check});'


def main():
    tasks = parse(sys.argv[1])
    group_order = {}
    for i, t in enumerate(tasks):
        group_order.setdefault(t[:2], i)

    def key(t):  # journal-ish order: by varp then bit within a tier
        return (group_order[t[:2]],) + ((0, t[4][0], int(t[4][2])) if t[3] == 'VarplayerRequirement' else (1, '', 0))

    lines, prev = [], None
    for t in sorted(tasks, key=key):
        if t[:2] != prev:
            lines.append(f'\t\t// {t[0]} {t[1]}')
            prev = t[:2]
        lines.append(row(*t))

    src = open(TABLE).read()
    head, rest = src.split(START, 1)
    tail = rest[rest.index(END):]
    open(TABLE, 'w').write(head + START + '\n'.join(lines) + '\n' + tail)

    counts = Counter(t[:2] for t in tasks)
    for region in REGIONS.values():
        print(f'{region:<18}', [counts[(region, tier)] for tier in TIERS])
    print('total', len(tasks))


if __name__ == '__main__':
    main()
