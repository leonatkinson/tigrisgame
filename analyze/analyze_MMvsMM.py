#!/usr/bin/env python3
"""A/B analysis for MultiMaxAI heuristic trials (old vs new).

Reads MMvsMM experiment data (ai_games_MMvsMM_<n>.jsonl).  Seats are named
MMold-X (current MultiMaxAI behavior) and MMnew-X (with the trial
heuristic).  Reports:

- per-config win rates (a config "wins" a game if any of its seats is at
  game top; ties count for each top seat),
- per-seat win rates (old vs new),
- average score (vps + treasures) per config,
- difference of win rates with its standard error, and a rough verdict.

Usage: python3 analyze_MMvsMM.py [ai_games_MMvsMM_<n>.jsonl]
"""
import collections
import json
import math
import sys

def config_of(seat):
    if seat.startswith("MMold"):
        return "MMold"
    if seat.startswith("MMnew"):
        return "MMnew"
    return "other"

path = sys.argv[1] if len(sys.argv) > 1 else "/tmp/opencode/ai_games_MMvsMM.jsonl"
games = [json.loads(l) for l in open(path) if l.strip()]

wins = collections.Counter()      # config -> games where config is in winners
games_for = collections.Counter() # config -> games played
seat_wins = collections.Counter()
seat_games = collections.Counter()
score_sum = collections.Counter()
score_n = collections.Counter()

for g in games:
    st = g["standings"]
    mx = max(s["total"] for s in st)
    tops = [s["seat"] for s in st if s["total"] == mx]
    for s in st:
        c = config_of(s["seat"])
        seat_games[s["seat"]] += 1
        score_sum[c] += s["total"]
        score_n[c] += 1
        if s["seat"] in tops:
            seat_wins[s["seat"]] += 1
    for c in set(config_of(s["seat"]) for s in st):
        games_for[c] += 1
        if any(config_of(s["seat"]) == c and s["seat"] in tops for s in st):
            wins[c] += 1

def ci(w, n):
    if n == 0:
        return 0.0
    p = w / n
    return 1.96 * math.sqrt(p * (1 - p) / n)

print(f"games: {len(games)}")
print(f"{'config':<8}{'wins':>6}{'games':>6}{'winrate':>9}{'95%CI':>8}  avg_score")
for c in ["MMold", "MMnew"]:
    n = games_for[c]
    print(f"{c:<8}{wins[c]:>6}{n:>6}{wins[c]/n if n else 0:>9.3f}"
          f"{ci(wins[c], n):>8.3f}  {score_sum[c]/score_n[c] if score_n[c] else 0:.2f}")

print("\nper seat:")
for s in sorted(seat_wins):
    if s.startswith("MM"):
        print(f"  {s:<8}{seat_wins[s]:>4}/{seat_games[s]:<4}"
              f" = {seat_wins[s]/seat_games[s]:.3f}")

n_old, w_old = games_for["MMold"], wins["MMold"]
n_new, w_new = games_for["MMnew"], wins["MMnew"]
if n_old and n_new:
    ro = w_old / n_old
    rn = w_new / n_new
    diff = rn - ro
    se = math.sqrt(ro * (1 - ro) / n_old + rn * (1 - rn) / n_new)
    print(f"\nwinrate diff (new - old): {diff:+.3f}  "
          f"(approx 95%CI ±{1.96*se:.3f})")
    if n_new == 0 or n_old == 0:
        print("verdict: INCONCLUSIVE (no data for one config)")
    elif wins["MMnew"] == 0 and wins["MMold"] == 0 and seat_wins:
        # all games had a top seat; compare seat win rates
        so = seat_wins["MMold"] / seat_games["MMold"]
        sn = seat_wins["MMnew"] / seat_games["MMnew"]
        print(f"seat winrate diff: {sn - so:+.3f}")
    if abs(diff) < 0.05 and abs(diff) < 1.96 * se:
        print("verdict: INCONCLUSIVE (|diff| < CI margin)")
    elif diff > 1.96 * se and diff > 0:
        print("verdict: KEEP the new heuristic (new config wins by margin)")
    elif diff < -1.96 * se and diff < 0:
        print("verdict: REMOVE the new heuristic (old wins by margin)")
    else:
        print("verdict: INCONCLUSIVE — check score deltas above")
