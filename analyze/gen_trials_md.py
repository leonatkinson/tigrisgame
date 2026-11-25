#!/usr/bin/env python3
"""Generate analyze/TRIALS.md — per-trial sections ("what we were
testing") plus revised results/verdicts from the game-ranking analyzer.

Trial rows are parsed from the trial log table in
analyze/AI_WEIGHTS_INVESTIGATION.md; data files mapped explicitly
(see ALIAS below); analysis via analyze_MMvsMM.py (game ranking:
lexicographic compare of sorted final VP arrays).
"""
import math
import os
import re
import sys

sys.path.insert(0, "analyze")
import analyze_MMvsMM as A

plan = open("analyze/AI_WEIGHTS_INVESTIGATION.md").read()
todo = open("analyze/AI_TODO_LIST.md").read()

# --- exact user intuition texts (struck items in AI_TODO_LIST.md) ---
STRUCK = re.findall(r"~~([^~]+)~~", todo)

def reread(n):
    m = re.search(rf"\*\*#{n}[^\n]*\n(?:.*\n)*?\s*\*\"([^*]+)\"\*", todo)
    return m.group(1).strip() if m else ""

CLAR = {
    "T11": reread("5/#6"),
    "T12": reread("5/#6"),
    "T13": reread("11 —"),
    "T20": reread("14 —"),
}

INTUITION = {
    "T2": 0,   # Leader clustering (original T2 trial, intuition #1)
    "T7": 2,   # "Prefer a hand with a majority of tiles in one color."
    "T8": 3,   # "Unless victory is assured, spend max tiles in conflicts."
    "T9": 4,   # "Prefer plays that score tiles for your lowest-count color."
    "T10": 5,  # "Prefer moves with multiple effects."
    "T11": 6,  # "+3 attacks (with user clarification)."
    "T12": 7,  # "Never initiate a conflict unless you have a +3 advantage."
    "T13": 12, # Black/green leaders on temple edge -> 2x2 pattern.
    "T14": 13, # "Prefer first-move leader placement at C6, J6, K11, G9; avoid corner temples B2, B16, H2, I15."
    "T15": 14, # "Prefer merchant (green) leader close to two treasures."
    "T16": 8,  # Early game (>75% tiles left in bag), 3 temple (red) tiles in hand -> internal conflict with green leader.
    "T17": 9,  # Early game, 3 black or 3 green tiles in hand -> place tiles near opposing leader of the same color.
    "T18": 10, # "Prefer using catastrophe if an opponent adds >2 temples next to a leader."
    "T19": 11, # "Avoid external conflicts early game."
    "T20": 15, # "Starting with 4 blue tiles: prefer blue monument at D15,D16,E14,E16."
    "T21": 16, # "Avoid creating single-file lines of three tiles."
    "T22": 17, # "Avoid creating open places allowing opponent leaders touching >= 2 temples."
    "T23": 18, # "Prefer filling vacated spots of leaders following an internal conflict."
    "T24": 0,  # "Keeping all your leaders close to each other in one kingdom seems most efficient."
    "T25": 1,  # '"A catastrophe cutting a kingdom to help internal/external conflicts."'
    "T26": 19, # "Prefer placing temple tiles and leaders next to river spaces."
    "T27": 20, # "Prefer keeping >= 1 leader off the board early game (>75% tiles left)."
    "T28": 21, # "Never trade tiles until late game (<75%)."
    "T29": 22, # "In late game (<75% left), prefer playing catastrophes."
    "T30": 23, # "Never build a monument unless you have 3 other tiles of the same color as the four tiles converted to a monument."
    "T31": 24, # "Prefer building monuments as quickly as possible."
}

# --- trial log table ---
table = []
for line in plan.split("\n"):
    if not line.startswith("|"):
        continue
    cells = [c.strip() for c in line.split("|")[1:-1] if c.strip()]
    if cells and re.match(r"^T\d", cells[0]):
        table.append(cells)

def fmt_cells(cells):
    tid = re.match(r"^T\d+[a-z-]*", cells[0]).group(0)
    if len(cells) >= 4:
        return tid, cells[1], cells[-2], cells[-1]
    if len(cells) == 3:
        return tid, cells[1], "", cells[2]
    return tid, cells[1] if len(cells) > 1 else "", "", ""

# --- data files (explicit mapping: trial -> data file) ---
ALIAS = {
    "T2":       "analyze/ai_games_T2_cluster.jsonl",
    "T2-retry": "analyze/ai_games_T2retry_leadercluster.jsonl",
    "T3":       "analyze/ai_games_T3_prescore.jsonl",
    "T4":       "analyze/ai_games_T4_randommove.jsonl",
    "T5":       "analyze/ai_games_T4_randommove.jsonl",
    "T6":       "analyze/ai_games_T6_leaderopt.jsonl",
    "T7":       "analyze/ai_games_T7_handcolor.jsonl",
    "T8":       "analyze/ai_games_T8_spend.jsonl",
    "T9":       "analyze/ai_games_T9_lowest.jsonl",
    "T10":      "analyze/ai_games_T10_multi.jsonl",
    "T11":      "analyze/ai_games_T11_attack.jsonl",
    "T12":      "analyze/ai_games_T12_confadv.jsonl",
    "T13":      "analyze/ai_games_T13_temple.jsonl",
    "T14":      "analyze/ai_games_T14_openspots.jsonl",
    "T15":      "analyze/ai_games_T15_merchant.jsonl",
    "T16":      "analyze/ai_games_T16_earlyred.jsonl",
    "T17":      "analyze/ai_games_T17_earlyplacement.jsonl",
    "T18":      "analyze/ai_games_T18_catblock.jsonl",
    "T19":      "analyze/ai_games_T19_earlyext.jsonl",
    "T20":      "analyze/ai_games_T20_bluespots.jsonl",
    "T21":      "analyze/ai_games_T21_3inrow.jsonl",
    "T22":      "analyze/ai_games_T22_openplaces.jsonl",
    "T23":      "analyze/ai_games_T23_leadervacated.jsonl",
    "T24":      "analyze/ai_games_T24_leadercluster.jsonl",
    "T25":      "analyze/ai_games_T25_catconflict.jsonl",
    "T26":      "analyze/ai_games_T26_river.jsonl",
    "T27":      "analyze/ai_games_T27_leaderoffboard.jsonl",
    "T28":      "analyze/ai_games_T28_notradeearly.jsonl",
    "T29":      "analyze/ai_games_T29_latecats.jsonl",
    "T30":      "analyze/ai_games_T30_monumentprecond.jsonl",
    "T31":      "analyze/ai_games_T31_monuments.jsonl",
}

def fmt_wins(r):
    def w(c):
        n = r["games_for"][c]
        return f"{r['wins'][c]}/{n}" if n else "n/a"
    return f"MMold {w('MMold')}, MMnew {w('MMnew')}"

def fmt_diff(r):
    n_old, w_old = r["games_for"]["MMold"], r["wins"]["MMold"]
    n_new, w_new = r["games_for"]["MMnew"], r["wins"]["MMnew"]
    if not n_old or not n_new:
        return "n/a (missing config)"
    ro, rn = w_old / n_old, w_new / n_new
    diff = rn - ro
    se = math.sqrt(ro * (1 - ro) / n_old + rn * (1 - rn) / n_new)
    return f"{diff:+.3f} (approx 95%CI ±{1.96*se:.3f})"

def verdict_line(v):
    m = re.search(r"verdict: (.*)", v)
    return m.group(1) if m else v.strip()

rows = []
for cells in table:
    tid, heuristic, result, verdict = fmt_cells(cells)
    f = ALIAS.get(tid)
    if f and os.path.exists(f):
        r = A.analyze(f)
        wins_s = fmt_wins(r)
        diff_s = fmt_diff(r)
        vnew = verdict_line(A.verdict(r))
        data_s = f"`{f}`"
    else:
        wins_s, diff_s, vnew, data_s = "n/a", "n/a", "(no data file)", "(none found)"
    rows.append((tid, heuristic, result, verdict, f, wins_s, diff_s, vnew, data_s))

out = []
out.append("# Trials — revised results (game ranking)")
out.append("")
out.append("Re-analysis of every trial's data with the **game's own ranking "
           "semantics**: per game, the winner is the seat(s) whose sorted "
           "final VP array (`Player.getFinalVictoryPoints()`) is "
           "lexicographically greatest (ties = joint winners); \"avg_score\" "
           "is the lowest final VP per seat.  Tool: `analyze/analyze_MMvsMM.py`.")
out.append("")
out.append("## Revised summary table")
out.append("")
out.append("| Trial | What was tested | Data | Wins (MMold / MMnew) | Diff | Recommended verdict |")
out.append("|---|---|---|---|---|---|")
for row in rows:
    out.append(f"| {row[0]} | {row[1]} | {row[8]} | {row[5]} | {row[6]} | {row[7]} |")
out.append("")
out.append("## Trial sections")
out.append("")
for tid, heuristic, result, verdict, f, wins_s, diff_s, vnew, data_s in rows:
    it = STRUCK[INTUITION[tid]] if tid in INTUITION else ""
    out.append(f"## {tid} — {heuristic}")
    out.append("")
    out.append(f"What we were testing: {heuristic}")
    out.append("")
    if it:
        out.append(f"User intuition (exact text, AI_TODO_LIST.md): {it}")
        cl = CLAR.get(tid, "")
        if cl:
            out.append(f"User clarification when questioned: {cl}")
        out.append("")
    out.append(f"Data: {data_s}")
    out.append("")
    out.append(f"Original log row: `{result}` | `{verdict}`")
    out.append("")
    out.append(f"Revised result: wins {wins_s}; winrate diff {diff_s}")
    out.append("")
    out.append(f"Revised verdict: {vnew}")
    out.append("")

open("analyze/TRIALS.md", "w").write("\n".join(out))
print("trials in TRIALS.md:", len(table),
      "| files with data:", sum(1 for r in rows if r[4] and os.path.exists(r[4])))
for row in rows:
    if row[8] == "(no data file)":
        print("  no-data:", row[0])
