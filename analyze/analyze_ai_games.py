#!/usr/bin/env python3
"""Analyze AIDriver JSONL output: per-model win rates and stats."""
import collections
import json
import statistics
import sys

path = sys.argv[1] if len(sys.argv) > 1 else "/tmp/opencode/ai_games.jsonl"
games = []
with open(path) as f:
    for line in f:
        line = line.strip()
        if line:
            games.append(json.loads(line))

wins = collections.Counter()          # model -> games where any of its seats is among the top
losses = collections.Counter()        # model -> games where none of its seats is among the top
games_by_model = collections.Counter()
totals = collections.defaultdict(list)  # model -> list of per-seat final totals
timeouts = collections.Counter()
move_counts = collections.defaultdict(list)

for g in games:
    st = g["standings"]
    max_total = max(s["total"] for s in st)
    top = [s["seat"].split("-")[0] for s in st if s["total"] == max_total]
    if g["status"] == "timeout":
        timeouts[g["seed"]] += 1
    for s in st:
        m = s["seat"].split("-")[0]
        games_by_model[m] += 1
        totals[m].append(s["total"])
    for m in set(s["seat"].split("-")[0] for s in st):
        if m in top:
            wins[m] += 1
        else:
            losses[m] += 1
    if g["status"] != "timeout":
        move_counts[g["status"]].append(g["moveCount"])

print(f"games: {len(games)}  timeouts: {sum(timeouts.values())}")
print(f"{'model':<12} {'wins':>5} {'losses':>6} {'winrate':>8} {'seats':>5} {'avgTot':>7} {'tot sd':>7} {'avgMoves':>9}")
for m in sorted(games_by_model, key=lambda m: -wins[m] / max(1, games_by_model[m])):
    n = games_by_model[m]
    w = wins[m]
    rate = w / n
    t = totals[m]
    am = statistics.mean(move_counts.get("over", [0])) if move_counts.get("over") else 0
    print(f"{m:<12} {w:>5} {n-w:>6} {rate:>8.3f} {n:>5} {statistics.mean(t):>7.2f} "
          f"{statistics.pstdev(t):>7.2f} {am:>9.1f}")
