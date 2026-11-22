#!/usr/bin/env python3
"""Fit static-eval weights from AI-only game states.

Reads ai_states.jsonl (AIDriver -Dai.dumpStates=1 output): per decision
state, the MultiMaxAI evaluator values (evA..evD, what the static
evaluators compute) plus the game's final scores.  For each decision
row we regress the *actor's final score* on the evaluator values:

    final[turn] = wA*sum(evA) + wB*sum(evB) + wC*sum(evC) + wD*sum(evD) + b

and write the fitted weights to proposed_weights.json.

Usage: python3 fit_weights.py [states.jsonl] [out.json]
"""
import json
import sys

import numpy as np

def main():
    states_path = sys.argv[1] if len(sys.argv) > 1 else "/tmp/opencode/ai_states.jsonl"
    out_path = sys.argv[2] if len(sys.argv) > 2 else "proposed_weights.json"

    rows = []
    finals = {}
    for line in open(states_path):
        line = line.strip()
        if not line:
            continue
        r = json.loads(line)
        rows.append(r)
        if "final" in r:
            finals[r["game"]] = r["final"]

    X, y, meta = [], [], []
    for r in rows:
        g = r["game"]
        if g not in finals:
            continue
        turn = r["turn"]
        if not (0 <= turn < 4):
            continue
        evA = sum(r["evA"]); evB = sum(r["evB"])
        evC = sum(r["evC"]); evD = sum(r["evD"])
        X.append([evA, evB, evC, evD, 1.0])
        y.append(finals[g][turn])
        meta.append((g, turn, evA, evB, evC, evD))

    X = np.array(X, dtype=float)
    y = np.array(y, dtype=float)
    print(f"samples: {len(y)}")

    coef, *_ = np.linalg.lstsq(X, y, rcond=None)
    yhat = X @ coef
    ss_res = float(np.sum((y - yhat) ** 2))
    ss_tot = float(np.sum((y - np.mean(y)) ** 2))
    r2 = 1.0 - ss_res / ss_tot if ss_tot > 0 else 0.0

    names = ["evA", "evB", "evC", "evD", "intercept"]
    print(f"{'term':<10}{'coef':>10}")
    for n, c in zip(names, coef):
        print(f"{n:<10}{c:>10.1f}")
    print(f"R^2 = {r2:.3f}")

    out = {
        "weights": {n: float(c) for n, c in zip(names, coef)},
        "r2": r2,
        "n": len(y),
        "states_file": states_path,
    }
    with open(out_path, "w") as f:
        json.dump(out, f, indent=2)
    print(f"wrote {out_path}")

if __name__ == "__main__":
    main()
