#!/usr/bin/env python3
"""Win-rate analysis for the MMvsC experiment (4-player games, alternating
MultiMaxAI/CraigAI seats per game)."""
import collections
import json
import math
import sys

path = sys.argv[1] if len(sys.argv) > 1 else "/tmp/opencode/ai_games_MMvsC.jsonl"
games = [json.loads(l) for l in open(path) if l.strip()]

wins_model = collections.Counter()
games_model = collections.Counter()
wins_seat = collections.Counter()
games_seat = collections.Counter()
by_turn = collections.defaultdict(collections.Counter)  # turn -> {model: wins}
by_turn_n = collections.defaultdict(collections.Counter)
for g in games:
    if g.get("status") != "over":
        continue
    st = g["standings"]
    max_total = max(s["total"] for s in st)
    winners = set(s["seat"].split("-")[0] for s in st
                  if s["total"] == max_total)
    for s in st:
        m = s["seat"].split("-")[0]
        games_model[m] += 1
        games_seat[s["seat"]] += 1
        by_turn_n[s["dynasty"]][m] += 1
        if m in winners:
            wins_model[m] += 1
            wins_seat[s["seat"]] += 1
            by_turn[s["dynasty"]][m] += 1

def ci(w, n):
    if n == 0:
        return 0.0
    p = w / n
    return 1.96 * math.sqrt(p * (1 - p) / n)

print(f"games: {len(games)}")
print(f"{'model':<12}{'wins':>5}{'n':>5}{'winrate':>9}{'95%CI':>8}")
for m in sorted(games_model, key=lambda m: -wins_model[m] / games_model[m]):
    print(f"{m:<12}{wins_model[m]:>5}{games_model[m]:>5}"
          f"{wins_model[m]/games_model[m]:>9.3f}{ci(wins_model[m], games_model[m]):>8.3f}")
print("\nper-seat:")
for s in sorted(games_seat):
    if games_seat[s] == 0:
        continue
    print(f"  {s:<12}{wins_seat[s]:>4}/{games_seat[s]:<4}"
          f" = {wins_seat[s]/games_seat[s]:.3f}")
print("\nby turn (whose turn it is -> who wins):")
for t in sorted(by_turn_n):
    for m in sorted(by_turn_n[t], key=lambda m: -by_turn[t][m] / by_turn_n[t][m]):
        print(f"  turn {t} {m}: {by_turn[t][m]}/{by_turn_n[t][m]}"
              f" = {by_turn[t][m]/by_turn_n[t][m]:.3f}")
