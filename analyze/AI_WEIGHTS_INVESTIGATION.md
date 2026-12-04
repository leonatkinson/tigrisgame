# AI Investigation: 4-Player Model Comparison + Weight Retraining

**Status:** Part A running (60 games, `ai_games_partA.jsonl` + `ai_states.jsonl` in `analyze/`),
then Part B fit (`fit_weights.py`).

**Tooling:** `AIDriver.java` (AI-only driver), `fit_weights.py` (regression on dumped
evaluator values).

**Objective:** (A) determine which of `MultiMaxAI`, `CraigAI`, `MiniMaxAI` plays
best in 4-player games with the current heuristics; then (B) plan how to run
AI-only games to mine decision-state + outcome data so the static-eval
weights of the winning model can be retrained/improved.

This doc is the living plan; results of Part A go in it as they come.

---

## Part A — Which model plays best in 4-player games

### Part A2 — MultiMaxAI vs CraigAI, alternating seats (60 games, threads=32)

### Part A2 results (60 games, all completed)

| model | games won | winrate | 95% CI |
|---|---|---|---|
| **MultiMaxAI** | **60/60** | **1.000** | 0.000 |
| CraigAI | 0/60 | 0.000 | — |

Games with an MM seat at the top: 60/60.  Top seats: MM-0 (15), MM-1 (15),
MM-2 (15), MM-3 (16).  CraigAI is never at the top.

**Conclusion: MultiMaxAI won every game against CraigAI in 4-player games** —
even when CraigAI leads mid-game or takes a seat the other model vacates, MM
finishes on top.  This corrects the Part A1 interpretation: the seat-1
MiniMaxAI advantage was a seat effect (MM wins at seat 1 ~85% per
fit_results.json), but MultiMaxAI itself is the 4-player winner, dominating
even CraigAI head-to-head.

### Part B on the latest data (A2)

Re-ran `fit_weights.py` on the A2 states (`ai_states_MMvsC.jsonl`):
R² = 0.014, coefficients ≈ 0 — same conclusion as on Part A1 data: the
static heuristics are uninformative for outcome prediction; MM's dominance
comes from search behavior.  `analyze/proposed_weights_A2.json`; by-turn
winner rates ≈ 0.29-0.31 everywhere (the game-level winner is MM at every
turn).

### Part A2 — design recap (the flawed Part A)

- Driver: `ai.experiment=MMvsC`.  Even games: MM-0, C-1, MM-2, C-3; odd
  games: C-0, MM-1, C-2, MM-3.  Each model has 2 seats per game (4 total).
- Why: Part A1 always put MiniMaxAI in seat 1, where turn-1/seat-1 outcomes
  are ~85% (from fit_results.json) — the leader effect confounds model
  comparison.  With alternating seats, both models get the same chances,
  and the by-turn breakdown shows who "wins when it's their turn".
- 60 games for the usual statistical precision (±~7-10pp).
- Data: `analyze/ai_games_MMvsC.jsonl`; analysis: `analyze/analyze_MMvsC.py`.

### Part A results (60 games, threads=32, all completed)

| model | wins/games | winrate | 95% CI | avg final score |
|---|---|---|---|---|
| **MiniMaxAI** | **51/60** | **0.850** | ±0.090 | 45.58 |
| CraigAI | 12 (2 seats) | ~0.10 | ±0.054 | 8.16 |
| MultiMaxAI | 6/60 | ~0.10 | ±0.076 | 27.90 |

Game-level winner counts (unique-max model wins): MiniMaxAI "winner alone" in 50 games,
CraigAI in 5 (both_top=1), MultiMaxAI in 4 (both_top=2) — MiniMaxAI leads by a large
margin (~0.75 in win rate, CIs far from overlapping).

**Conclusion: MiniMaxAI plays the best in 4-player games with the current heuristics** —
contrary to the code's own warning that it is "only fair head-to-head".  Data in
`analyze/ai_games_partA.jsonl`.

### Interim findings (mixed pilot data, ~13 games)

(As above — consistent direction: MiniMaxAI leads.)

### A1. Why the code already biases toward MultiMaxAI

`GUIGameClient.main()`:
- defaults to `MultiMaxAI` for 3–4 player games;
- prints a warning: *"MiniMaxAI is only fair head-to-head. Consider
  -Dtigris.ai=MultiMaxAI, which ..."* when MiniMaxAI is used for 3+ players
  (the code comment: "MiniMaxAI is only fair head-to-head").

That is a good prior, but the experiment will verify it empirically.

### A2. Experiment format

- **4-player games, all three models present** (one seat per model + one
  4th seat held by a reference AI — pick MultiMaxAI, or rotate it).
  Reporting is per model: win rate = (wins + 0.5·ties) / games.
- Fixed **Moderate settings** for all:
  - `MiniMaxAI`: GUI defaults `(aDepth=2, mDepth=20, prune=80)`
    (`setEvalWeights()` defaults `evalA..evalE` unchanged).
  - `MultiMaxAI`: GUI defaults `(aDepth=1, mDepth=10, prune=80)` —
    deepened to `(2,10,80)` or `(3,10,80)` only after the pilot tells us
    the cost.
  - `CraigAI`: `setThinkTime(5000)` and `setThinkActionDepth(2)` —
    **5s down from the default 30s**. Rationale: 5s still lets CraigAI
    evaluate its action-2 search depth (30s × number of craigai turns is
    far too slow for a few hundred games), and our harness measured it
    still finds moves quickly.
- `-Dtigris.ai.threads=8` everywhere (MultiMaxAI ~5.5x, CraigAI ~3.5x
  speedup from the recent parallel root-search work).
- **Game length**: standard game, random start player (the game randomizes
  the starting player per game already).

### A3. Sample size (how many games)

Assumptions: ~balanced win rates near 1/3, ties count as 0.5, we want
**95% confidence on win-rate differences**. Standard error of a proportion
with n games ≈ sqrt(p(1−p)/n); p≈2/9→0.667, so SE ≈ 0.471/√n.

| half-width ε | n games per model (≈ total games) |
|--------------|-----------------------------------|
| ±10 points   | ~16                               |
| ±7 points    | ~62                               |
| ±5 points    | ~340                              |
| ±4 points    | ~590                              |

Because every game has all three models, **n_games = n per model**.

But the real cost driver is how long a game takes. **Pilot first:**
- 10 games per model (~30 total) with the final planned configs.
- Measure: mean game length, win-rate spread, and per-seat behavior.
- Then decide n: if games average ~30–60 s and you have ~2h of runtime,
  plan ~200–250 games (n≈60–70/model, ε≈±7pp) — good enough to declare
  "no difference" or a small edge; for a decisive claim run the
  ±5pp tier (~350 games).

**Time budget estimate (rough, from our perf measurements):**
- MultiMaxAI move ≈ 1–2 s (aDepth 1–3); per-game ≈ 30–60 s if it has ~3
  turns + conflicts.
- CraigAI move ≈ 0.5–3 s at 5s budget (harness: ~0.5–1.8 s mid-game);
  worst case ~3 × 5 s if it doesn't complete.
- MiniMaxAI move ≈ 0.05–0.2 s; per-game a few seconds.
- ⇒ expect ≈ 30–90 s per MultiMaxAI-heavy game; ≈ 2–6 min per CraigAI-heavy
  game. So ±7pp tier ≈ 0.5–1.5 h of runtime; ±5pp tier ≈ 3–7 h.
  Mitigations: use MultiMaxAI defaults, keep craigai at 5s, run overnight
  or on a background job; if runtime is the binding constraint, drop to
  the ±10pp tier and let Part B decide by effect size.

**Acceptance criteria for "best model":** pick the model with the highest
win rate ≥ 1–2pp above the others; if within ±2–3pp, call it
*indistinguishable-ish* and bias toward the faster/safer model (or run
more games for Part B value anyway).

### A4. Recording spec (per game)

Log each game as one JSON object:

```json
{
  "game_index": 17,
  "seeds": { "gameSeed": 1234567890 },
  "players": ["CraigAI", "MiniMaxAI", "MultiMaxAI", "MultiMaxAI"],
  "config": {
    "craigai":  {"thinkMillis": 5000, "actionDepth": 2},
    "minimax":  {"actionDepth": 2, "trueDepth": 20, "prune": 80},
    "multimax": {"actionDepth": 1, "trueDepth": 10, "prune": 80},
    "threads": 8
  },
  "moveCount": 34,
  "moves": [ {"type": "PLACE_TILE", "dynasty": 2, "sphere": "red", "row": 4, "col": 7} ],
  "finalVPs": [ 3, 5, 8, 6 ],
  "finalTreasures": [ 0, 1, 2, 0 ],
  "finalScores": [ ... ],           // lowest-sphere total after treasures
  "standings": [ { "dynasty": 2, "result": "W" }, ... ]  // W/L/T
}
```

- `moves`: `server.getMoveHistory().getMoves()` (Move serializes via
  `toString()`; or use `Move` fields: `getType()`, `getSphere()`,
  `getDynasty()`, `getLocation()`).
- `finalVPs`: `game.getPlayer(ii).getFinalVictoryPoints()` — but careful:
  read from the server's game *after* GAME_OVER. Note `getFinalVictoryPoints`
  assigns treasures (`assignTreasures`) — calling it twice is idempotent on
  a fresh game, fine.
- Standings from `Player`/`TigrisGame`: compute winner(s) by comparing
  final scores (lowest sphere + treasures).

Write JSONL (one line per game) — trivial to stream, easy to filter/diff.

### A5. Where to run it

- Driver: **AI-only driver** (see Part B's `AIDriver.java`) — drives
  `GameServerImpl` with all-AI players, no GUI. This also directly enables
  the Part B data mining: the same driver dumps decision states.
- Loop: `for g in 1..N { runAIOnlyGame(); writeJson(gameRecord); }`
  with a fixed `Random` seed sequence (one `Random` for the driver; game
  seeds = `new Random(baseSeed + gameIndex)` so results are reproducible).

---

## Part C — Sequential MultiMaxAI heuristic A/B trials (MultiMaxAI only)


**Trial sequence status: all trials completed (T1–T32).** Sequential trials, one

**T1 dynamic-p (binomial assumed-support probabilities with dynamic per-color p,
counting tiles seen) is now permanent + default-on for MultiMaxAI** — part of MMold;
`p` params removed; the dynamic `p` calculation is now `dynamicSupportProbability()` =
remaining supportSphere / remaining unknown (initial `Rules.TOTAL_*` + my known hand +
board); `Conflict.getSupportSphere()`.

**T2 is now permanent + default-on for MultiMaxAI** (`evalB.leaderKingdomBonus = leaderKingdomBonus` in the constructor; `setNewHeuristics` only toggles the trial flag) — T2 is part of MMold; future trial candidates use `setNewHeuristics(true)`.
heuristic per experiment, keep-or-drop between experiments.

**T15/T19/T21 now default behavior for MultiMaxAI, considered part of MMold**
(MultiMaxAI `newHeuristics = false` by default; T19/T21 active
unconditionally; `LeaderEval.merchantBonus = 500` for MultiMaxAI). A/B infra
for future trials: "MMold" -> `setNewHeuristics(false)` (updated old: T15/T19/T21
on), "MMnew" -> `setNewHeuristics(true)` (new trial candidate on top). Smoke
test: 3 MMvsMM games with defaults, clean play.

### Part C trial log

| # | Heuristic | Result (new vs old) | Verdict |
|---|-----------|---------------------|---------|
| T1 | Binomial assumed-support probabilities (MultiMaxAI:1285) | MMold 186/200 (0.930, ±0.035) vs MMnew 14/200 (0.070, ±0.035); diff -0.860 ±0.050 | REMOVED — regression |
| T1-dynamic-p (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, t1DynamicP=true) | Binomial assumed-support probabilities with **dynamic per-color p**: count tiles seen (initial `Rules.TOTAL_*` + my known hand + tiles on board); p = remaining supportSphere / remaining unknown, clamped [0,1]; supportSphere = `Conflict.getSupportSphere()`; fallback `t1PRate=0.25` | MMold 372/1000 (0.372, ±0.030), MMnew 632/1000 (0.632, ±0.030) | diff +0.260 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T1-retry-p250 (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, p=0.25) | Binomial distribution for assumed support probabilities (MultiMaxAI, `binomialPmf(max, ii, p=0.25)`, one support color per conflict; replaces stock uniform 1/(max+1); MMnew only) | MMold 378/1000 (0.378, ±0.030), MMnew 628/1000 (0.628, ±0.030) | diff +0.250 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T1-dynamic-p (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, t1DynamicP=true) | Binomial assumed-support probabilities with **dynamic per-color p**: count tiles seen (initial `Rules.TOTAL_*` + my known hand + tiles on board); p = remaining supportSphere / remaining unknown, clamped [0,1]; supportSphere = `Conflict.getSupportSphere()`; fallback `t1PRate=0.25` | MMold 372/1000 (0.372, ±0.030), MMnew 632/1000 (0.632, ±0.030) | diff +0.260 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T1-retry (n=1000, actionDepth=2, MMvsMM-only, T2 baseline) | Binomial distribution for assumed support probabilities (MultiMaxAI, `binomialPmf(max, ii, p)` p=0.5; replaces stock uniform 1/(max+1); MMnew only) | MMold 511/1000 (0.511, ±0.031), MMnew 492/1000 (0.492, ±0.031) | diff -0.019 ±0.044 — inconclusive | INCONCLUSIVE |
| T1-dynamic-p (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, t1DynamicP=true) | Binomial assumed-support probabilities with **dynamic per-color p**: count tiles seen (initial `Rules.TOTAL_*` + my known hand + tiles on board); p = remaining supportSphere / remaining unknown, clamped [0,1]; supportSphere = `Conflict.getSupportSphere()`; fallback `t1PRate=0.25` | MMold 372/1000 (0.372, ±0.030), MMnew 632/1000 (0.632, ±0.030) | diff +0.260 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T1-retry-p250 (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, p=0.25) | Binomial distribution for assumed support probabilities (MultiMaxAI, `binomialPmf(max, ii, p=0.25)`, one support color per conflict; replaces stock uniform 1/(max+1); MMnew only) | MMold 378/1000 (0.378, ±0.030), MMnew 628/1000 (0.628, ±0.030) | diff +0.250 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T1-dynamic-p (n=1000, actionDepth=2, MMvsMM-only, T2 baseline, t1DynamicP=true) | Binomial assumed-support probabilities with **dynamic per-color p**: count tiles seen (initial `Rules.TOTAL_*` + my known hand + tiles on board); p = remaining supportSphere / remaining unknown, clamped [0,1]; supportSphere = `Conflict.getSupportSphere()`; fallback `t1PRate=0.25` | MMold 372/1000 (0.372, ±0.030), MMnew 632/1000 (0.632, ±0.030) | diff +0.260 ±0.042 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2 | Leader clustering ("leaders in one kingdom are efficient") — T2 retest: LeaderEval.leaderKingdomBonus (+500 * maxCluster, cluster = number of player's on-board leaders sharing one Kingdom via board.getKingdomNum; distinct from T24's adjacency-based clusters); actionDepth=1, games=4000, multiplier 500 | MMold 1872/4000 (0.468, ±0.015), MMnew 2134/4000 (0.533, ±0.015) | diff +0.065 ±0.022 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d100 (bonus=250 default, actionDepth=2, n=100) | LeaderEval.leaderKingdomBonus (+250; MMold 44/100 (0.440, ±0.097), MMnew 57/100 (0.570, ±0.097)) | diff +0.130 ±0.137 — inconclusive | INCONCLUSIVE |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2b250 (bonus=250, n=1000) | LeaderEval.leaderKingdomBonus (+250; AIDriver -Dai.t2Bonus=250) (MMold 450/1000 (0.450, ±0.031), MMnew 553/1000 (0.553, ±0.031)) | diff +0.103 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d100 (bonus=250 default, actionDepth=2, n=100) | LeaderEval.leaderKingdomBonus (+250; MMold 44/100 (0.440, ±0.097), MMnew 57/100 (0.570, ±0.097)) | diff +0.130 ±0.137 — inconclusive | INCONCLUSIVE |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2b1000 (bonus=1000, n=1000) | LeaderEval.leaderKingdomBonus (+1000; AIDriver -Dai.t2Bonus=1000); MMold 493/1000 (0.493, ±0.031), MMnew 510/1000 (0.510, ±0.031) | diff +0.017 ±0.044 — inconclusive | INCONCLUSIVE |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d100 (bonus=250 default, actionDepth=2, n=100) | LeaderEval.leaderKingdomBonus (+250; MMold 44/100 (0.440, ±0.097), MMnew 57/100 (0.570, ±0.097)) | diff +0.130 ±0.137 — inconclusive | INCONCLUSIVE |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2b250 (bonus=250, n=1000) | LeaderEval.leaderKingdomBonus (+250; AIDriver -Dai.t2Bonus=250) (MMold 450/1000 (0.450, ±0.031), MMnew 553/1000 (0.553, ±0.031)) | diff +0.103 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T2a2d100 (bonus=250 default, actionDepth=2, n=100) | LeaderEval.leaderKingdomBonus (+250; MMold 44/100 (0.440, ±0.097), MMnew 57/100 (0.570, ±0.097)) | diff +0.130 ±0.137 — inconclusive | INCONCLUSIVE |
| T2a2d1000 (bonus=250 default, actionDepth=2, n=1000) | LeaderEval.leaderKingdomBonus (+250; MMold 469/1000 (0.469, ±0.031), MMnew 539/1000 (0.539, ±0.031)) | diff +0.070 ±0.044 — significant (CI excludes 0) | KEEP (heuristic retained) |
| T3 | Pre-score root moves (MultiMaxAI:1003; static ordering before trimming; standard n=1000 actionDepth=2 corrected game-ranking scoring) | MMold 365/1000 (0.365, ±0.030), MMnew 639/1000 (0.639, ±0.030) | diff +0.274 ±0.042 — significant (CI excludes 0) | KEEP permanent + default-on (part of MMold) |
| T4 | Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186; random move/space within each kingdom pair; MMnew trial only) | standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 528/1000 (0.528, ±0.031), MMnew 479/1000 (0.479, ±0.031); diff -0.049 ±0.044; MMnew avg_score 6.10 vs MMold 6.22; runtime 3805237 ms | REMOVED — regression (old wins by margin) |
| T2-retry (actionDepth=3, trueDepth=20, prune=80; MMold = updated old, T15/T19/T21 on) | LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186) | diff −0.800 ±0.263 — REMOVED (old wins by margin; n=10, deep search) |
| T5 | Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208) | 60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump | REMOVED — no A/B data (perf trial) |
| T6 | Leader-move generation optimization (LegalMoveGenerator.java:284) | 60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump | REMOVED — no A/B data (perf trial) |
| T7 | Prefer a hand with 5+ known tiles in one color + lower-count-first ordering (refined combined T7; MMnew trial only) | refined combined T7: HandEval +500 when known hand has 5+ in one color (any color; known hand only) + lower-count-first ordering-only on equal score (currently 1-2 before 3-5+; no move made illegal); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 495/1000 (0.495, ±0.031), MMnew 509/1000 (0.509, ±0.031); diff +0.014 ±0.044; MMnew avg_score 6.21 vs MMold 6.14; runtime 3072059 ms | REMOVED — inconclusive (|diff| < CI margin) |
| T8 | Spend max legal support on attack +500 (refined T8; attacker only; permanent/default-on part of MMold) | refined combined T8: attacker-only WAIT_ATTACK_SUPPORT; own known support-color tiles (Conflict.getSupportSphere(): red/temples for internal, conflict color for external); maximum legal support always generated; +500 for maximum legal support move; no change to opponent hidden-support guessing; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 344/1000 (0.344, ±0.029), MMnew 668/1000 (0.668, ±0.029); diff +0.324 ±0.041; MMnew avg_score 5.90 vs MMold 5.31; runtime 3481585 ms | KEEP permanent + default-on |
| T9 | Prefer plays that score tiles for your lowest-count color (refined T9; +500) | refined T9: current per-color VP before candidate; compare lowest-tied colors; +500 when any legal move increases current per-color VP for a color that was lowest-tied before the move; all totals tied => no boost; 1-3 lowest-tied colors => boost any; MMnew trial only on top of T8; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 499/1000 (0.499, ±0.031), MMnew 515/1000 (0.515, ±0.031); diff +0.016 ±0.044; MMnew avg_score 5.25 vs MMold 5.14; runtime 3175817 ms | REMOVED — inconclusive (|diff| < CI margin) |
| T10 | Prefer moves with multiple effects (HandEval) | MMold 107/200 (0.535, ±0.069) vs MMnew 106/200 (0.530, ±0.069) | diff −0.005 ±0.098 — inconclusive | REMOVED — inconclusive |
| T11 | Prefer attacks with your leader when you have ≥ +3 advantage (HandEval) | MMold 103/200 (0.515, ±0.069) vs MMnew 105/200 (0.525, ±0.069) | diff +0.010 ±0.098 — inconclusive | REMOVED — inconclusive |
| T12 | Never initiate a conflict unless you have a +3 advantage (refined T12 soft -500; no hidden opponent support guessing) | refined T12 soft -500: prefer not to initiate conflict when known support advantage < +3; known support = own board + own known support-sphere hand + own screen - defender board - defender screen; no hidden/opponent support guessing; MMnew trial only on top of T8/T1/T2/T3; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 553/1000 (0.553, ±0.031), MMnew 461/1000 (0.461, ±0.031); diff -0.092 ±0.044; MMnew avg_score 5.11 vs MMold 5.25; runtime 3169772 ms | REMOVED — regression (old wins by margin) |
| T13 | Refined opening incentives: +1000 black leader on my first action, +1000 green leader on a right-angle neighbor of a red treasure temple on my second action, +1000 red tile in the open space touching both leaders on my first action of my second turn | refined T13 corrected rerun: three independent MMnew-only soft +1000 incentives; no hard filtering and no connected-sequence requirement; temple = adjacent red tile with treasure; earlier run invalid because root check happened after `applyMove()` incremented `trueDepth` and placed leaders were looked up via `Player.getLeader()` after removal; debug confirmed all three incentives fired; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 516/1000 (0.516, ±0.031), MMnew 499/1000 (0.499, ±0.031); diff -0.017 ±0.044; MMnew avg_score 5.09 vs MMold 5.15; runtime 3177793 ms | REMOVED — inconclusive |
| T14 | Refined opening preference: +500 for leader placements in my first two opening actions when not adjacent to a must-take corner treasure temple | refined T14: MMnew-only soft +500 on leader-placement moves only; all leader colors; corner temple identified by `Space.hasMustTakeTreasure()` (verified B2, B16, H2, I15); orthogonal adjacency to any corner temple blocks the bonus; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 490/1000 (0.490, ±0.031), MMnew 520/1000 (0.520, ±0.031); diff +0.030 ±0.044; MMnew avg_score 5.16 vs MMold 5.13; runtime 3223087 ms | REMOVED — inconclusive |
| T15 | Refined merchant-kingdom proximity: +500 for green leader placement when its treasure kingdom has an empty-land boundary within four empty squares of any other treasure kingdom | refined T15: MMnew-only soft +500 on legal green leader placement moves anytime; resulting kingdom must have a treasure; other kingdom may be mine or opponent's and may have any treasure; shortest orthogonal path through empty land from a boundary empty square to an other-kingdom space, with at most four empty squares strictly between (max 5 steps); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 530/1000 (0.530, ±0.031), MMnew 481/1000 (0.481, ±0.031); diff -0.049 ±0.044; MMnew avg_score 5.15 vs MMold 5.18; runtime 3193957 ms | REMOVED — regression (old wins by margin) |
| T16 | Refined early green internal-conflict opening: +500 for a root green leader placement that starts an internal conflict with my green as attacker | refined T16: MMnew-only soft +500 on legal green leader placement moves at root only; early game = bag >=90 tiles (75% of the 119-tile post-deal bag, rounded up); I hold >=3 red tiles in hand; defender may be any same-color leader; safety check uses defender board support (red tiles adjacent to defender) < my board support at the new location + all my red hand tiles, with ties blocking; no hidden opponent hand guessing, no legality change; debug confirmed bonus fires; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 513/1000 (0.513, ±0.031), MMnew 498/1000 (0.498, ±0.031); diff -0.015 ±0.044; MMnew avg_score 5.15 vs MMold 5.16; runtime 3076573 ms | REMOVED — inconclusive |
| T17 | MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069)) | diff +0.025 ±0.098 — inconclusive | REMOVED — inconclusive |
| T18 | Refined anti-support catastrophe: +500 for a root catastrophe on a red tile adjacent to an opponent leader with 3 or 4 adjacent red tiles | refined T18: MMnew-only soft +500 on legal root catastrophe moves; target tile must be red and orthogonally adjacent to an opposing leader whose red adjacency count is exactly 3 or 4; target tile must not also be orthogonally adjacent to any of my leaders on the board; all qualifying moves get the bonus; no hard filtering, no penalty, and no legality change; debug confirmed bonus fires; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 533/1000 (0.533, ±0.031), MMnew 476/1000 (0.476, ±0.031); diff -0.057 ±0.044; MMnew avg_score 5.12 vs MMold 5.19; runtime 3171460 ms | REMOVED — regression (old wins by margin) |
| T19 | Refined early internal-conflict avoidance: penalty for a root leader placement that causes an internal conflict with a same-color opponent leader | refined T19 corrected trial (-500): original implementation was wrong and no active T19 hook was present in current source; fresh MMnew-only soft -500 on root POSITION_LEADER moves only; early game = bag >=90 tiles (same definition established earlier); qualification uses the actual resulting game conflict after applying the move: internal conflict, attacker is my placed leader, defender is an opponent leader of the same color; initial placement and later repositioning both count; all qualifying moves get the penalty; no legality change; debug confirmed penalty fires; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 493/1000 (0.493, ±0.031), MMnew 519/1000 (0.519, ±0.031); diff +0.026 ±0.044; MMnew avg_score 5.11 vs MMold 5.08; runtime 3126055 ms. -1000 rerun: identical logic with the penalty doubled to -1000; debug confirmed penalty fires (1247 hits in 10 games); full n=1000 actionDepth=2 correct scoring; 0 move warnings; MMold 503/1000 (0.503, ±0.031), MMnew 502/1000 (0.502, ±0.031); diff -0.001 ±0.044; MMnew avg_score 5.10 vs MMold 5.12; runtime 3163669 ms | REMOVED — inconclusive at both -500 and -1000 |
| T20 | Refined blue-monument opening spots: +500 for blue tile placement or blue monument build at D15, D16, E14 or E16 while holding >=4 blue tiles | refined T20 re-run: MMnew-only soft +500 on root PLACE_TILE or BUILD_MONUMENT moves; move sphere must be blue; current root hand must have >=4 blue tiles; locations use codebase format row letter + column number: D15=(3,14), D16=(3,15), E14=(4,13), E16=(4,15); all qualifying moves get the bonus; no legality change, no penalty elsewhere; debug confirmed bonus fires; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 502/1000 (0.502, ±0.031), MMnew 510/1000 (0.510, ±0.031); diff +0.008 ±0.044; both avg_score 5.16; runtime 3098838 ms | REMOVED — inconclusive |
| T21 | Refined kingdom-touch reward: +500 for a root tile placement touching at least two orthogonal tiles in the same kingdom | refined T21 retest: old implementation was an unconditional -500 same-color 3-tile-chain penalty and is not active in current source; fresh MMnew-only soft +500 on root PLACE_TILE moves only; qualifies when the destination has at least two orthogonally adjacent tiles with positive kingdom number and at least two of those tiles share the same kingdom; touched tile colors do not matter; simple adjacency pattern only, no catastrophe articulation analysis; all qualifying moves get the bonus; no legality change and no penalty elsewhere; debug confirmed bonus fires; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 503/1000 (0.503, ±0.031), MMnew 507/1000 (0.507, ±0.031); diff +0.004 ±0.044; MMnew avg_score 5.16 vs MMold 5.11; runtime 3059532 ms | REMOVED — inconclusive |
| T22 | Refined end-of-turn red gap penalty: -1000 for a red tile placement that ends my turn and creates a legal leader gap between two red tiles in a kingdom where I have a leader | refined T22 retest: MMnew-only soft -1000 on root PLACE_TILE moves with red sphere; applies when the move ends my turn (post-move action dynasty != lead in WAIT_ACTION); pattern is any two red tiles around a single orthogonal gap (placed red tile adjacent to an empty, non-river gap, and the gap adjacent to another red tile); gap must be a legal leader spot in the simple sense: empty, not water, and not joining two kingdoms; other red tile may be any red tile on board; penalty applies only when the placed tile is in a kingdom containing at least one of my leaders of any color; flat -1000 once per qualifying move; no legality change; debug confirmed penalty fires (331 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 508/1000 (0.508, ±0.031), MMnew 500/1000 (0.500, ±0.031); diff -0.008 ±0.044; MMnew avg_score 5.14 vs MMold 5.11; runtime 3133843 ms | REMOVED — inconclusive |
| T23 | Refined vacated-leader-spot fill: +500 for my next action when it fills the spot of an opponent leader I just removed in a conflict | refined T23 retest: old implementation was unrelated (leader not on board) and is not active in current source; fresh MMnew-only soft +500 on root PLACE_TILE or POSITION_LEADER moves at a remembered vacated opponent-leader spot; only conflict wins count, not orphan removals; spot is remembered from the actual conflict resolution (opponent leader disappears while a conflict is active) and applies only to my immediately following action; if another player acts first or the opportunity is not used, it is cleared; multiple displaced spots use any matching spot with a flat +500 once; debug confirmed the spot was recorded and the bonus fired (340 spots / 244 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 499/1000 (0.499, ±0.031), MMnew 512/1000 (0.512, ±0.031); diff +0.013 ±0.044; MMnew avg_score 5.14 vs MMold 5.16; runtime 3171557 ms | REMOVED — inconclusive |
| T24 | Refined leader-kingdom placement reward: +1000 for placing a leader into a kingdom where I already have another leader | refined T24 retest: old implementation was adjacency-based LeaderEval clustering and is not active; fresh MMnew-only soft +1000 on root POSITION_LEADER moves only; destination is checked before the move against its adjacent kingdom(s); qualifies if that kingdom already contains another of my leaders of any color; the leader being placed/repositioned itself is excluded; flat +1000 once; no legality change and no deeper-search changes; debug confirmed bonus fires (3623 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 543/1000 (0.543, ±0.031), MMnew 465/1000 (0.465, ±0.031); diff -0.078 ±0.044; MMnew avg_score 5.04 vs MMold 5.16; runtime 3361224 ms. +500 rerun: same logic with bonus halved to +500, n=200 actionDepth=2 correct scoring, 0 move warnings; MMold 92/200 (0.460, ±0.069), MMnew 109/200 (0.545, ±0.069); diff +0.085 ±0.098; MMnew avg_score 5.25 vs MMold 5.19; runtime 635156 ms. +500 fresh full run: same logic at +500, fresh n=1000 actionDepth=2 correct scoring (not combined with the 200-game run, to avoid optional-stopping bias), 0 move warnings; MMold 488/1000 (0.488, ±0.031), MMnew 521/1000 (0.521, ±0.031); diff +0.033 ±0.044; both avg_scores 5.19; runtime 3217414 ms | REMOVED — regression at +1000; inconclusive at +500 (both the 200-game and the fresh 1000-game runs) |
| T25 | Refined catastrophe-on-opponent-support reward (old T25: +500 to any catastrophe when any leader on the board had >=3 adjacent red tiles; MMold 101/200 (0.505, ±0.069) vs MMnew 109/200 (0.545, ±0.069), diff +0.040 ±0.098 — inconclusive) | refined T25 request: +500 to a catastrophe on a red tile supporting another player's leader with at least three red tiles supporting it, n=1000 actionDepth=2. This is logically the same rule as T18: a leader has at most 4 orthogonal neighbours, so ">=3" equals T18's "exactly 3 or 4"; matching T18 exactly also keeps its guard that the target not support one of my leaders. T18 already tested this exact rule at +500, n=1000, actionDepth=2 and regressed (MMold 533/1000, MMnew 476/1000; diff -0.057 ±0.044; data analyze/ai_games_T18_redsupport.jsonl). Per user decision, T18 is treated as the answer and the duplicate run was skipped; no new data file | NOT RE-RUN — duplicate of T18 (regression) |
| T26 | Refined river-adjacency reward: +500 for a red tile placement or any leader placement adjacent to a water space | refined T26 retest: old 200-game n=200 result was inconclusive; fresh MMnew-only soft +500 on root PLACE_TILE moves when the tile is red, or any root POSITION_LEADER move, when the destination is orthogonally adjacent to a water space; flat +500 once; no legality change and no deeper-search changes; debug confirmed bonus fires (9990 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 500/1000 (0.500, ±0.031), MMnew 512/1000 (0.512, ±0.031); diff +0.012 ±0.044; both avg_scores 5.00; runtime 3346972 ms. +1000 rerun: identical logic with the bonus doubled to +1000, fresh n=1000 actionDepth=2 correct scoring, 0 move warnings; MMold 575/1000 (0.575, ±0.031), MMnew 436/1000 (0.436, ±0.031); diff -0.139 ±0.043; avg_score MMold 4.99, MMnew 4.84; runtime 3463532 ms | REMOVED — inconclusive at +500; regression at +1000 |
| T27 | Refined reserve-leader disincentive: -500 to place my last off-board leader while bag is early (>=90) | refined T27 retest: MMnew-only soft -500 on root POSITION_LEADER moves from hand; applies only when bag >=90 tiles (post-deal early game, same threshold as T19) and placing this leader would leave zero leaders in reserve (exactly one of my leaders currently off board). No penalty when >=2 leaders are off board; no penalty for repositioning an on-board leader; leader color does not matter; flat -500 once; no legality change and no deeper-search changes; debug confirmed penalty fires (1008 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 499/1000 (0.499, ±0.031), MMnew 511/1000 (0.511, ±0.031); diff +0.012 ±0.044; MMnew avg_score 5.18 vs MMold 5.15; runtime 3092159 ms | REMOVED — inconclusive |
| T28 | Refined early swap-tiles disincentive: -500 to swap-tiles moves while bag is early (>=90) | refined T28 retest: MMnew-only soft -500 on root SWAP_TILES action moves; applies while the bag still holds at least 90 tiles (post-deal early game, same threshold as T19/T27); flat -500 once; no legality change and no deeper-search changes; debug confirmed penalty fires (205 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 506/1000 (0.506, ±0.031), MMnew 514/1000 (0.514, ±0.031); diff +0.008 ±0.044; MMnew avg_score 5.13 vs MMold 5.09; runtime 3175379 ms | REMOVED — inconclusive |
| T29 | Refined late-game catastrophe incentive: +1000 for a root catastrophe when the bag holds ≤25% of the post-deal starting count (≤29 tiles) | refined T29 retest: fresh MMnew-only soft +1000 on root CATASTROPHE moves only; applies when the post-deal tile bag has ≤29 tiles (≈25% of the 119-tile starting post-deal bag); flat +1000 once; no legality change and no deeper-search changes; debug confirmed bonus fires (325 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 501/1000 (0.501, ±0.031), MMnew 506/1000 (0.506, ±0.031); diff +0.005 ±0.044; both avg_scores 5.15; runtime 3171584 ms | REMOVED — inconclusive |
| T30 | Refined monument-color precondition: -1000 for root monument build when the kingdom would have fewer than 3 primary-color tiles remaining | refined T30 retest: MMnew-only soft -1000 on root BUILD_MONUMENT moves; applies when the kingdom where the monument is built has fewer than 7 tiles of the monument's primary color (i.e., after removing the 4 monument tiles, fewer than 3 of that color would remain); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 498/1000 (0.498, ±0.031), MMnew 507/1000 (0.507, ±0.031); diff +0.009 ±0.044; both avg_scores 5.12; runtime 3109192 ms | REMOVED — inconclusive |
| T31 | Refined monument-building incentive: +500 for root BUILD_MONUMENT moves | refined T31 retest: MMnew-only soft +500 on root BUILD_MONUMENT moves; standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 504/1000 (0.504, ±0.031), MMnew 505/1000 (0.505, ±0.031); diff +0.001 ±0.044; both avg_scores 5.16; runtime 3110716 ms | REMOVED — inconclusive |
| T32 | Combined T23+T26+T27: all three independent MMnew-only soft bonuses active at once | T32 combo trial: T23 +500 on my next action filling a spot vacated by an opponent leader removed in a conflict (original conflict-tracking implementation); T26 +500 for red tile or leader placement adjacent to water; T27 -500 for placing my last off-board leader from hand while bag >=90; each bonus computed independently and summed; debug confirmed all three fire (T23 347 spots / 275 hits; T26 9872 hits; T27 1571 hits in 10 games); standard n=1000 actionDepth=2 corrected game-ranking scoring; MMold 537/1000 (0.537, ±0.031), MMnew 479/1000 (0.479, ±0.031); diff -0.058 ±0.044; MMnew avg_score 4.94 vs MMold 5.04; runtime 3380253 ms | REMOVED — regression (old wins by margin) |

Data per trial: `analyze/ai_games_T1_binomial.jsonl`, `ai_games_T2_cluster.jsonl`, `ai_games_T2retry_leadercluster.jsonl`,
`ai_games_T3_prescore.jsonl`, `ai_games_T5_hash.jsonl`, `ai_games_T6_leaderopt.jsonl`, `ai_games_T7_handcolor.jsonl`, `ai_games_T8_spend.jsonl`, `ai_games_T9_lowest.jsonl`, `ai_games_T10_multi.jsonl`, `ai_games_T11_attack.jsonl`, `ai_games_T12_confadv.jsonl`, `ai_games_T13_temple.jsonl`,
`ai_games_T14_openspots.jsonl`, `ai_games_T15_merchant.jsonl`, `ai_games_T16_earlyred.jsonl`, `ai_games_T17_earlyplacement.jsonl`, `ai_games_T18_catblock.jsonl`, `ai_games_T19_earlyext.jsonl`, `ai_games_T20_bluespots.jsonl`, `ai_games_T21_3inrow.jsonl`, `ai_games_T22_openplaces.jsonl`, `ai_games_T23_leadervacated.jsonl`, `ai_games_T24_leadercluster.jsonl`, `ai_games_T25_catconflict.jsonl`, `ai_games_T26_river.jsonl`, `ai_games_T27_leaderoffboard.jsonl`, `ai_games_T28_notradeearly.jsonl`, `ai_games_T29_latecats.jsonl`, `ai_games_T30_monumentprecond.jsonl`, `ai_games_T31_monuments.jsonl`, `ai_games_T32_combined.jsonl`; analysis: `analyze/analyze_MMvsMM.py`.  The
candidate pool for further trials is in `analyze/AI_TODO_LIST.md`
("Part C completed — trial summary" lists all trials; "User intuition
heuristic candidates" has the new list with ~20 user intuitions — ask
questions on the ones marked below).


- **Trial 1 (binomial assumption probabilities)** — REMOVED: MMold
  186/200 (0.930, ±0.035) vs MMnew 14/200 (0.070, ±0.035); diff -0.860 ±0.050.
  Regression — the crude p-rate model mispredicts support assumptions badly.
- **Trial 2 (leader clustering — "leaders in one kingdom are efficient")** —
  REMOVED: inconclusive, diff +0.030 ±0.098.
- **Trial 3 (pre-score root moves, MultiMaxAI:1003)** — KEEP on current
  retest: standard n=1000, actionDepth=2, MMold 365/1000 vs MMnew 639/1000;
  diff +0.274 ±0.042; pre-scoring can change which moves survive trimming,
  plus tie-breaks. (Earlier n=200 result was inconclusive under old scoring.)

Conclusion: current corrected-scoring retest keeps T3; earlier Part C
entries predate that retest. Data: `ai_games_T1_binomial.jsonl`,
`ai_games_T1retry_binomial.jsonl`, `ai_games_T2_cluster.jsonl`,
`ai_games_T3_prescore.jsonl`.

**Goal:** decide per heuristic whether it improves MultiMaxAI vs MultiMaxAI.

### C1. Driver: `ai.experiment=MMvsMM`

4-player games; seat parity alternates per game so each config gets 2 seats
and parity effects average out:

- even games: `MMold-0, MMnew-1, MMold-2, MMnew-3`
- odd games:  `MMnew-0, MMold-1, MMnew-2, MMold-3`

`MMold` = current MultiMaxAI behavior; `MMnew` = with the trial heuristic
enabled (config flag, e.g., `ai.mmvariant=old|new` or
`MultiMaxAI.setNewHeuristics(true)` — implementation detail for later).

### C2. One heuristic per trial

Enable exactly one candidate heuristic per experiment (from the refined list:
pre-score moves, binomial assumption probabilities, ExtConflictModule tables,
etc.).  Sequence trials: keep-or-drop between experiments.

### C3. Run & analyze

- `-Dai.experiment=MMvsMM -Dai.games=40..60 -Dai.out=ai_games_MMvsMM_<n>.jsonl`
  (**est. ~10-30 min per 60-game trial** — MMvM baseline below: 3 games in
  227/126/76 ms → ~150 ms/game; Part A2 was ~56 s/game because CraigAI takes
  up to 5s/move; MM at default (1,10,80) is ~0.7 ms/move).
- `analyze/analyze_MMvsMM.py` — per-config win rates, per-seat win rates,
  average score deltas (vps+tr per seat).

### C4. Decision rule

Keep the heuristic if:
- new-config win rate > old-config win rate by a clear margin (check the
  script's CIs — e.g., diff ≥ 3–5pp at 95% CI), or
- win rates are tied but average score delta consistently favors the new
  config (score differences are more sensitive when both are saturated).
Else: remove the heuristic, start the next trial.

### C5. How many games per trial — effect of reducing N

Per-seat win rates with p ≈ 0.5 per config, SE ≈ √(0.5/N_seats) for N seats:

| N games (2 seats/config each) | SE of diff | Detects ~5pp differences? |
|---|---|---|
| 10  | 0.22 | no |
| 30  | 0.13 | no (1σ ≈ 8pp) |
| 50  | 0.10 | maybe (margin ≈ 20pp for significance) |
| 100 | 0.07 | yes (4–5pp margins OK) |
| 200 | 0.05 | yes, ~3pp margins |

Reducing N: wider CIs → you can't reliably distinguish a real improvement from
luck (risk of keeping a no-op heuristic that showed a positive swing, or of
removing a real one).  With MM-vs-MM games the win rate is heavily saturated,
so the average-score delta (recorded per seat as `total`) is the more sensitive
signal — plan for ~60 games if you want to see small deltas, less if the
heuristic is expected to be large.  Reasonable starting point: **~40–60 games
per trial** (≈ 40–60 min each).

Data per trial → `analyze/ai_games_MMvsMM_<n>.jsonl` (states if dumped).

## Part B — Weight-retraining investigation: results on Part A data

- Pipeline works: `AIDriver -Dai.dumpStates=1` dumps 8,211 decision states to
  `analyze/ai_states.jsonl`; `fit_weights.py` fits via `numpy.linalg.lstsq`.
- **Score fit** (`final[turn] ~ ΣevA + ΣevB + ΣevC + ΣevD`): coefficients
  `[~3.9e-05, -5.4e-05, 5.4e-04, 6.9e-04]`, **R² ≈ 0.021** — the evaluator
  values explain ~nothing about final scores.
- **Binary fit** (`actor is winner`, `fit_results.json`): coefficients
  `[~4e-07, ~-5e-07, ~-2e-06, ~4e-06, 0.258]`, **R² ≈ 0.002** — again ~zero.
- **By-turn win rates** (seat → win rate): turn 0: 0.148, turn 1: **0.855**,
  turn 2: 0.097, turn 3: 0.0.  Note turn-1 ≈ MiniMaxAI's Part-A win rate (seat 1);
  MiniMaxAI wins because it *sits* at the strong turn — not because of heuristics.
- **Conclusion:** with current heuristics, retraining weights won't help — the
  heuristics don't discriminate outcomes.  Better plan: improve *features*
  (e.g., internal support, leader-position, potential-tile counts — the things
  `LeaderEval` computes but with weak current weighting), or change the evaluator
  structure itself.

**Data in `analyze/`:** `ai_games_partA.jsonl` (60 games), `ai_states.jsonl`
(8,211 decision states), `fit_results.json`, `fit_weights_output.txt`,
`proposed_weights.json`.  **Part C baseline** (`ai_games_MMvM_baseline.jsonl`,
3 games): per-game elapsedMs = 227, 126, 76 ms (mean ~150 ms/game, ~200 moves
per game) — MultiMaxAI at (1,10,80) with actionDepth=1 is very fast; the
MM-vs-Craig games above are dominated by CraigAI's up-to-5s-per-move thinking.

---

## Part B — Weight retraining (if heuristics were useful)

(Blind to the weak fits above; kept for when features/evaluators change.)

### B1. Goal
Improve the static evaluator weights of the winning model by fitting them to
outcomes measured on AI-vs-AI games: convert states at decision points to
features, labels = actual final scores, then solve a least-squares fit.

### B2. Data extraction (done: AIDriver `-ai.dumpStates=1`)

`AIDriver -Dai.dumpStates=1` replays each game's moves on a fresh game and dumps
one JSON line per decision point (pre-move state) with:
- evaluator values: `evA..evD` (per-player `VPEval`, `LeaderEval`, `MonumentEval`,
  `HandEval` of the state),
- raw features: `vp` (per-player victory points), `tr` (treasures), `hand`
  (per-player per-sphere hand tiles).

Final per-player scores (`sum(vps) + treasures`) are attached to the game's
last state line.  Data lands in `/tmp/opencode/ai_states.jsonl` (see `analyze/`).

### B3. Fitting (`analyze/fit_weights.py`)

Fit target: for each decision row, the *actor's* final score:
`final[turn] = wA·ΣevA + wB·ΣevB + wC·ΣevC + wD·ΣevD + b` — solved with
`numpy.linalg.lstsq`.  Output: fitted coefficients + R² (`proposed_weights.json`).

If R² is low or the coefficients look wrong, reconsider the feature set or
gather more games (the fit needs enough games — with only a few games the
coefficients are noise, as we saw in the pilot).

### B4. Interpreting the fit (VPEval example)

`VPEval.evaluatePlayer` computes:
`score = efficientScore·effSum + smallWasteScore·min(waste,threshold) + largeWasteScore·max(0, waste−threshold) + treasureBonus·treasures`
where `effSum` = total VP − waste and `waste` = Σ over spheres of `vps[s] − min−1` when positive.

The fitted `wA` coefficient is approximately the new "efficientScore" scale.
To retune, set weights with `setEfficientScore`/`setSmallWasteScore`/
`setLargeWasteScore`/`setLargeWasteThreshold`/`setTreasureBonus` to match the
fit (approximation; validate in B6).
LeaderEval/HandEval/MonumentEval have analogous setters.

Deliverables of Part B: fitted weight table, original-vs-new diff, and
re-validated win rate of the retrained model on the Part-A pilot set
(confirm improvement, guard against overfitting via hold-out or cross-
validation on the game-lengths-weighted samples).

### B5. Validation of the whole loop

- Re-run a smaller AI-only experiment (~30–60 games) with the retrained
  weights; confirm win rate ≥ the retrained model's win rate measured
  without the new weights (and no significant drop for others).

---

## AIDriver spec (shared by A & B)

```java
// AIDriver.java — package com.tigrisgame.ai
// Runs AI-only games and writes AI-only game records as JSONL.
// Usage: AIDriver -games N -seed S -out records.jsonl
//                [-ai experiment]          (default "")
//                [-ai.experiment=MMvsC | MMvsMM | MMvM | ""]
//                [-threads 8]  [-dumpStates]
```

Experiments:
- default: seats CraigAI-0, MiniMaxAI-1, MultiMaxAI-2, CraigAI-3
  (used for Part A, Part A2 MM-vs-Craig runs).
- `MMvsC`: alternating MM/C (Part A2).
- `MMvM`: all 4 seats MultiMaxAI (Part C speed baseline — see Part A2
  data note: ~150 ms/game, 60 games ≈ ~10s).
- `MMvsMM`: Part C A/B: even games `MMold-0,MMnew-1,MMold-2,MMnew-3`;
  odd games `MMnew-0,MMold-1,MMnew-2,MMold-3`.  "MMnew" seats call
  `MultiMaxAI.setNewHeuristics(true)`; "MMold" seats are the default.

Behavior:
1. Create `GameServerImpl`, `server.newGame(numPlayers)`.
2. Create one AI per seat (default: MultiMaxAI, MultiMaxAI, MiniMaxAI, CraigAI).
   Each `ai.setGameServer(server)`. `ai.setName("...")`.
3. `server.assignPlayer(ai, ii)` for each seat (auto-starts the game).
4. Loop until `server.getGame().getState() == GAME_OVER`:
   - poll with small sleeps (or register a GameObserver; GUI-free).
5. After GAME_OVER, read `server.getMoveHistory()` → `getMoves()`,
   `size()`; `server.getMoveHistory().getGame()` → final `TigrisGame`;
   read `game.getPlayer(ii).getFinalVictoryPoints()` and `getNumTreasures()`.
6. Build the JSON record (Part A4 format) and append to the output file.
7. Optional `-dumpStates`: at each player move, snapshot `game.getBoard()`
   etc. into the record (for B2).

Notes:
- AIs call `gameServer.makeMove(this, move)` from their own worker
  threads; driver must tolerate moves made asynchronously — wait on
  `getMoveHistory().size()` increases or use a GameObserver that counts.
- CraigAI default `verbosity=1` → set `CraigAI.verbosity = 0` in driver.
- CraigAI `maxThinkMillis` — set via `setThinkTime(...)`.
- `assignPlayer` throws if all players aren't assigned when the game
  starts — assign in seat order 0..N-1; the last one starts it.

---

## Timeline sketch (what we expect, worst case)

1. **Day 1:** Part A pilot (30 games, all models). Measure lengths/win rates.
2. **Days 1–2:** Calibrate n; start Part A main run (background, log progress).
3. **While Part A runs:** Write B1/B2 extraction code (AIDriver + feature
   extractor), verify feature extraction on pilot games.
4. **After Part A completes:** B3 fit, B4 apply, B5 re-validation run.

---

## Success criteria summary

- **A:** Table of per-model win rates with CIs; declared "best model"
  (highest win rate, ≥1pp margin over second, if significant).
- **B:** Fitted weight values; deltas from current defaults; validation
  that the retrained best model performs at least as well as before on a
  fresh AI-only experiment (and that the previous best didn't regress).

*This plan is a reference; update as results come in.*
