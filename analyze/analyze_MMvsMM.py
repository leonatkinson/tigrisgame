#!/usr/bin/env python3
"""A/B analysis for MultiMaxAI heuristic trials (old vs new).

Reads MMvsMM experiment data (ai_games_*.jsonl).  Seats are named
MMold-X (the "old" config) and MMnew-X (the "new" trial config).

Winning uses the game's own ranking (PlayerScoreSorter): each
standing's `vps` is the player's sorted final VP array
(Player.getFinalVictoryPoints()), where treasures were distributed onto
the lowest colors via Player.assignTreasures(); a game's winner is the
seat(s) whose array is lexicographically greatest (ties: joint
winners).

Reports:
- per-config wins and games (a config "wins" a game if any of its
  seats is among the game winners),
- per-config win rates + 95% CI,
- average score (the lowest final VP per seat) per config,
- win-rate diff between new and old with SE, and a verdict.

Usage: python3 analyze_MMvsMM.py [ai_games_*.jsonl]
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

def game_winners(standings):
    """Game ranking (PlayerScoreSorter): winner(s) = seats whose
    sorted final-VP array is the lexicographically greatest; ties
    count as joint winners."""
    arrays = [(s["seat"], s["vps"]) for s in standings]
    if not arrays:
        return []
    best = max(arr for _, arr in arrays)
    return [seat for seat, arr in arrays if arr == best]

def analyze(path):
    games = [json.loads(l) for l in open(path) if l.strip()]
    wins = collections.Counter()       # config -> games where config wins
    games_for = collections.Counter()  # config -> games played
    seat_wins = collections.Counter()
    seat_games = collections.Counter()
    score_sum = collections.Counter()
    score_n = collections.Counter()
    for g in games:
        st = g["standings"]
        winners = set(game_winners(st))
        for s in st:
            c = config_of(s["seat"])
            seat_games[s["seat"]] += 1
            score_sum[c] += min(s["vps"])   # lowest final VP (game score)
            score_n[c] += 1
            if s["seat"] in winners:
                seat_wins[s["seat"]] += 1
        for c in set(config_of(s["seat"]) for s in st):
            games_for[c] += 1
            if any(config_of(s["seat"]) == c and s["seat"] in winners
                   for s in st):
                wins[c] += 1
    return dict(games=games, wins=wins, games_for=games_for,
                seat_wins=seat_wins, seat_games=seat_games,
                score_sum=score_sum, score_n=score_n)

def ci(w, n):
    if n == 0:
        return 0.0
    p = w / n
    return 1.96 * math.sqrt(p * (1 - p) / n)

def verdict(r):
    games_for = r["games_for"]; wins = r["wins"]
    seat_wins = r["seat_wins"]; seat_games = r["seat_games"]
    out = []
    def avg(c):
        return f"{r['score_sum'][c]/r['score_n'][c]:.2f}" if r["score_n"][c] else "n/a"
    n_old, w_old = games_for["MMold"], wins["MMold"]
    n_new, w_new = games_for["MMnew"], wins["MMnew"]
    out.append(f"wins: MMold {w_old}/{n_old}, MMnew {w_new}/{n_new}")
    out.append(f"avg_score(min final VP): MMold {avg('MMold')}, MMnew {avg('MMnew')}")
    if n_old and n_new:
        ro, rn = w_old / n_old, w_new / n_new
        diff = rn - ro
        se = math.sqrt(ro * (1 - ro) / n_old + rn * (1 - rn) / n_new)
        out.append(f"winrate diff (new - old): {diff:+.3f}  "
                   f"(approx 95%CI ±{1.96*se:.3f})")
        if n_new == 0 or n_old == 0:
            out.append("verdict: INCONCLUSIVE (no data for one config)")
        elif wins["MMnew"] == 0 and wins["MMold"] == 0 and seat_wins:
            so = seat_wins["MMold"] / seat_games["MMold"]
            sn = seat_wins["MMnew"] / seat_games["MMnew"]
            out.append(f"seat winrate diff: {sn - so:+.3f}")
        if abs(diff) < 0.05 and abs(diff) < 1.96 * se:
            out.append("verdict: INCONCLUSIVE (|diff| < CI margin)")
        elif diff > 1.96 * se and diff > 0:
            out.append("verdict: KEEP the new heuristic (new config wins by margin)")
        elif diff < -1.96 * se and diff < 0:
            out.append("verdict: REMOVE the new heuristic (old wins by margin)")
        else:
            out.append("verdict: INCONCLUSIVE — check score deltas above")
    else:
        out.append("verdict: INCONCLUSIVE (missing config)")
    return "\n".join(out)

def main():
    path = sys.argv[1] if len(sys.argv) > 1 else "/tmp/opencode/ai_games_MMvsMM.jsonl"
    r = analyze(path)
    print(f"games: {len(r['games'])}")
    print(f"{'config':<8}{'wins':>6}{'games':>6}{'winrate':>9}{'95%CI':>8}  avg_score")
    for c in ["MMold", "MMnew"]:
        n = r["games_for"][c]
        print(f"{c:<8}{r['wins'][c]:>6}{n:>6}"
              f"{r['wins'][c]/n if n else 0:>9.3f}"
              f"{ci(r['wins'][c], n):>8.3f}  "
              f"{r['score_sum'][c]/r['score_n'][c] if r['score_n'][c] else 0:.2f}")
    print("\nper seat:")
    for s in sorted(r["seat_wins"]):
        if s.startswith("MM"):
            print(f"  {s:<8}{r['seat_wins'][s]:>4}/{r['seat_games'][s]:<4}"
                  f" = {r['seat_wins'][s]/r['seat_games'][s]:.3f}")
    print()
    print(verdict(r))

if __name__ == "__main__":
    main()
