# Trials — revised results (game ranking)

Re-analysis of every trial's data with the **game's own ranking semantics**: per game, the winner is the seat(s) whose sorted final VP array (`Player.getFinalVictoryPoints()`) is lexicographically greatest (ties = joint winners); "avg_score" is the lowest final VP per seat.  Tool: `analyze/analyze_MMvsMM.py`.

## Revised summary table

| Trial | What was tested | Data | Wins (MMold / MMnew) | Diff | Recommended verdict |
|---|---|---|---|---|---|
| T1 | Binomial assumed-support probabilities (MultiMaxAI:1285) | (none found) | n/a | n/a | (no data file) |
| T2 | Leader clustering ("leaders in one kingdom are efficient") | `analyze/ai_games_T2_cluster.jsonl` | MMold 97/200, MMnew 103/200 | +0.030 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T3 | Pre-score root moves (MultiMaxAI:1003) | `analyze/ai_games_T3_prescore.jsonl` | MMold 100/200, MMnew 101/200 | +0.005 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T4 | Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186) | `analyze/ai_games_T4_randommove.jsonl` | MMold n/a, MMnew n/a | n/a (missing config) | INCONCLUSIVE (missing config) |
| T2-retry | LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186) | `analyze/ai_games_T2retry_leadercluster.jsonl` | MMold 5/10, MMnew 5/10 | +0.000 (approx 95%CI ±0.438) | INCONCLUSIVE (|diff| < CI margin) |
| T5 | Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208) | `analyze/ai_games_T4_randommove.jsonl` | MMold n/a, MMnew n/a | n/a (missing config) | INCONCLUSIVE (missing config) |
| T6 | Leader-move generation optimization (LegalMoveGenerator.java:284) | `analyze/ai_games_T6_leaderopt.jsonl` | MMold n/a, MMnew n/a | n/a (missing config) | INCONCLUSIVE (missing config) |
| T7 | Prefer a hand with a majority of tiles in one color (HandEval) | `analyze/ai_games_T7_handcolor.jsonl` | MMold 126/200, MMnew 74/200 | -0.260 (approx 95%CI ±0.095) | REMOVE the new heuristic (old wins by margin) |
| T8 | Spend max tiles in conflicts (HandEval) | `analyze/ai_games_T8_spend.jsonl` | MMold 138/200, MMnew 62/200 | -0.380 (approx 95%CI ±0.091) | REMOVE the new heuristic (old wins by margin) |
| T9 | Prefer plays that score tiles for your lowest-count color (HandEval) | `analyze/ai_games_T9_lowest.jsonl` | MMold 104/200, MMnew 98/200 | -0.030 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T10 | Prefer moves with multiple effects (HandEval) | `analyze/ai_games_T10_multi.jsonl` | MMold 105/200, MMnew 96/200 | -0.045 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T11 | Prefer attacks with your leader when you have ≥ +3 advantage (HandEval) | `analyze/ai_games_T11_attack.jsonl` | MMold 96/200, MMnew 105/200 | +0.045 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T12 | Never initiate a conflict unless you have a +3 advantage (HandEval) | `analyze/ai_games_T12_confadv.jsonl` | MMold 97/200, MMnew 105/200 | +0.040 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T13 | MultiMaxAI root-loop bonus: +500 to leader placements on `isTileSquare` temple-site spaces at the first move of the game (MMold 110/200 (0.550, ±0.069) vs MMnew 100/200 (0.500, ±0.069)) | `analyze/ai_games_T13_temple.jsonl` | MMold 107/200, MMnew 93/200 | -0.070 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T14 | MultiMaxAI root-loop bonus: leader placements on C6, J6, K11, G9 at `getActionNumber()==1` get +500; placements on corner-temple spots B2, B16, H2, I15 get −500 (MMold 100/200 (0.500, ±0.069) vs MMnew 108/200 (0.540, ±0.069)) | `analyze/ai_games_T14_openspots.jsonl` | MMold 98/200, MMnew 102/200 | +0.020 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T15 | LeaderEval.evaluatePlayer: green leader on the board with >=2 adjacent treasure spaces gets +500 (MMold 81/200 (0.405, ±0.068) vs MMnew 124/200 (0.620, ±0.067)) | `analyze/ai_games_T15_merchant.jsonl` | MMold 84/200, MMnew 116/200 | +0.160 (approx 95%CI ±0.097) | KEEP the new heuristic (new config wins by margin) |
| T16 | MultiMaxAI root-loop bonus: +500 to red tile placements when the bag holds >=75% of the total tiles, the player holds >=3 red tiles in hand and their green leader is on the board (MMold 102/200 (0.510, ±0.069) vs MMnew 112/200 (0.560, ±0.069)) | `analyze/ai_games_T16_earlyred.jsonl` | MMold 100/200, MMnew 100/200 | +0.000 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T17 | MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069)) | `analyze/ai_games_T17_earlyplacement.jsonl` | MMold 96/200, MMnew 104/200 | +0.040 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T18 | MultiMaxAI root-loop bonus: +500 to catastrophe moves when one of the player's leaders on the board has >=3 red tiles adjacent (opponent added >2 temples next to the leader) (MMold 98/200 (0.490, ±0.069) vs MMnew 109/200 (0.545, ±0.069)) | `analyze/ai_games_T18_catblock.jsonl` | MMold 103/200, MMnew 97/200 | -0.030 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T19 | MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 95/200 (0.475, ±0.069) vs MMnew 117/200 (0.585, ±0.068)) | `analyze/ai_games_T19_earlyext.jsonl` | MMold 96/200, MMnew 106/200 | +0.050 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T20 | MultiMaxAI root-loop bonus: +500 to blue tiles placed at D15, D16, E14 or E16 when the player holds >=4 blue tiles in hand (MMold 109/200 (0.545, ±0.069) vs MMnew 97/200 (0.485, ±0.069)) | `analyze/ai_games_T20_bluespots.jsonl` | MMold 106/200, MMnew 94/200 | -0.060 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T21 | MultiMaxAI root-loop penalty: -500 to tile placements that complete a 3-in-a-row line of their color (intuition #15) (MMold 90/200 (0.450, ±0.069) vs MMnew 119/200 (0.595, ±0.068)) | `analyze/ai_games_T21_3inrow.jsonl` | MMold 93/200, MMnew 108/200 | +0.075 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T22 | MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 97/200 (0.485, ±0.069) vs MMnew 106/200 (0.530, ±0.069)) | `analyze/ai_games_T22_openplaces.jsonl` | MMold 93/200, MMnew 108/200 | +0.075 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T23 | MultiMaxAI root-loop bonus: +500 to leader placement moves when the player's leader of that color is not on the board (MMold 101/200 (0.505, ±0.069) vs MMnew 107/200 (0.535, ±0.069)) | `analyze/ai_games_T23_leadervacated.jsonl` | MMold 98/200, MMnew 102/200 | +0.020 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T24 | LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (MMold 103/200 (0.515, ±0.069) vs MMnew 102/200 (0.510, ±0.069)) | `analyze/ai_games_T24_leadercluster.jsonl` | MMold 95/200, MMnew 105/200 | +0.050 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T25 | MultiMaxAI root-loop bonus: +500 to catastrophe moves when any leader on the board has >=3 adjacent red tiles (MMold 101/200 (0.505, ±0.069) vs MMnew 109/200 (0.545, ±0.069)) | `analyze/ai_games_T25_catconflict.jsonl` | MMold 102/200, MMnew 98/200 | -0.020 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T26 | MultiMaxAI root-loop bonus: +500 to red tile placements or leader placements adjacent to a water space (intuition #18) (MMold 105/200 (0.525, ±0.069) vs MMnew 100/200 (0.500, ±0.069)) | `analyze/ai_games_T26_river.jsonl` | MMold 95/200, MMnew 105/200 | +0.050 (approx 95%CI ±0.098) | INCONCLUSIVE — check score deltas above |
| T27 | MultiMaxAI root-loop penalty: -500 to leader placement moves when the bag holds >=75% of total tiles (MMold 106/200 (0.530, ±0.069) vs MMnew 103/200 (0.515, ±0.069)) | `analyze/ai_games_T27_leaderoffboard.jsonl` | MMold 98/200, MMnew 102/200 | +0.020 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T28 | MultiMaxAI root-loop penalty: -500 to swap-tiles moves when the bag holds >=75% of total tiles (intuition #20) (MMold 102/200 (0.510, ±0.069) vs MMnew 105/200 (0.525, ±0.069)) | `analyze/ai_games_T28_notradeearly.jsonl` | MMold 98/200, MMnew 102/200 | +0.020 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T29 | MultiMaxAI root-loop penalty: -500 to catastrophe moves when the bag holds <75% of the total tiles (intuition #21) (MMold 113/200 (0.565, ±0.069) vs MMnew 95/200 (0.475, ±0.069)) | `analyze/ai_games_T29_latecats.jsonl` | MMold 96/200, MMnew 105/200 | +0.045 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |
| T30 | MultiMaxAI root-loop penalty: -500 to monument builds without 3+ tiles of the build color in hand (intuition #22) (MMold 104/200 (0.520, ±0.069) vs MMnew 104/200 (0.520, ±0.069)) | `analyze/ai_games_T30_monumentprecond.jsonl` | MMold 111/200, MMnew 91/200 | -0.100 (approx 95%CI ±0.098) | REMOVE the new heuristic (old wins by margin) |
| T31 | MultiMaxAI root-loop bonus: +500 to BUILD_MONUMENT moves when the heuristic is enabled (MMold 104/200 (0.520, ±0.069) vs MMnew 106/200 (0.530, ±0.069)) | `analyze/ai_games_T31_monuments.jsonl` | MMold 97/200, MMnew 104/200 | +0.035 (approx 95%CI ±0.098) | INCONCLUSIVE (|diff| < CI margin) |

## Trial sections

## T1 — Binomial assumed-support probabilities (MultiMaxAI:1285)

What we were testing: Binomial assumed-support probabilities (MultiMaxAI:1285)

Data: (none found)

Original log row: `MMold 186/200 (0.930, ±0.035) vs MMnew 14/200 (0.070, ±0.035); diff -0.860 ±0.050` | `REMOVED — regression`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T2 — Leader clustering ("leaders in one kingdom are efficient")

What we were testing: Leader clustering ("leaders in one kingdom are efficient")

User intuition (exact text, AI_TODO_LIST.md): Keeping all your leaders close to each other in one kingdom seems
   most efficient

Data: `analyze/ai_games_T2_cluster.jsonl`

Original log row: `MMold 103/200 (0.515, ±0.069) vs MMnew 109/200 (0.545, ±0.069); diff +0.030 ±0.098` | `REMOVED — inconclusive`

Revised result: wins MMold 97/200, MMnew 103/200; winrate diff +0.030 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T3 — Pre-score root moves (MultiMaxAI:1003)

What we were testing: Pre-score root moves (MultiMaxAI:1003)

Data: `analyze/ai_games_T3_prescore.jsonl`

Original log row: `MMold 104/200 (0.520, ±0.069) vs MMnew 103/200 (0.515, ±0.069); diff -0.005 ±0.098` | `REMOVED — inconclusive`

Revised result: wins MMold 100/200, MMnew 101/200; winrate diff +0.005 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T4 — Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186)

What we were testing: Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186)

Data: `analyze/ai_games_T4_randommove.jsonl`

Original log row: `even games (flag off) n=30: elapsed 69.6±28.3 ms, 178.4±17.6 moves, score 42.2±6.7; odd games (flag on) n=30: 73.0±13.5 ms, 181.6±15.6, score 42.5±5.8` | `REMOVED — inconclusive (MM seats always top; no difference)`

Revised result: wins MMold n/a, MMnew n/a; winrate diff n/a (missing config)

Revised verdict: INCONCLUSIVE (missing config)

## T2-retry — LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186)

What we were testing: LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186)

Data: `analyze/ai_games_T2retry_leadercluster.jsonl`

Original log row: `` | `diff −0.800 ±0.263 — REMOVED (old wins by margin; n=10, deep search)`

Revised result: wins MMold 5/10, MMnew 5/10; winrate diff +0.000 (approx 95%CI ±0.438)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T5 — Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208)

What we were testing: Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208)

Data: `analyze/ai_games_T4_randommove.jsonl`

Original log row: `60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump` | `REMOVED — no A/B data (perf trial)`

Revised result: wins MMold n/a, MMnew n/a; winrate diff n/a (missing config)

Revised verdict: INCONCLUSIVE (missing config)

## T6 — Leader-move generation optimization (LegalMoveGenerator.java:284)

What we were testing: Leader-move generation optimization (LegalMoveGenerator.java:284)

Data: `analyze/ai_games_T6_leaderopt.jsonl`

Original log row: `60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump` | `REMOVED — no A/B data (perf trial)`

Revised result: wins MMold n/a, MMnew n/a; winrate diff n/a (missing config)

Revised verdict: INCONCLUSIVE (missing config)

## T7 — Prefer a hand with a majority of tiles in one color (HandEval)

What we were testing: Prefer a hand with a majority of tiles in one color (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer a hand with a majority of tiles in one color

Data: `analyze/ai_games_T7_handcolor.jsonl`

Original log row: `diff −0.225 ±0.095 — regression` | `REMOVED — regression`

Revised result: wins MMold 126/200, MMnew 74/200; winrate diff -0.260 (approx 95%CI ±0.095)

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T8 — Spend max tiles in conflicts (HandEval)

What we were testing: Spend max tiles in conflicts (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Unless victory is assured, spend max tiles in conflicts

Data: `analyze/ai_games_T8_spend.jsonl`

Original log row: `diff −0.315 ±0.093 — regression` | `REMOVED — regression`

Revised result: wins MMold 138/200, MMnew 62/200; winrate diff -0.380 (approx 95%CI ±0.091)

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T9 — Prefer plays that score tiles for your lowest-count color (HandEval)

What we were testing: Prefer plays that score tiles for your lowest-count color (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer plays that score tiles for your lowest-count color

Data: `analyze/ai_games_T9_lowest.jsonl`

Original log row: `diff −0.150 ±0.097 — regression` | `REMOVED — regression`

Revised result: wins MMold 104/200, MMnew 98/200; winrate diff -0.030 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T10 — Prefer moves with multiple effects (HandEval)

What we were testing: Prefer moves with multiple effects (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer moves with multiple effects

Data: `analyze/ai_games_T10_multi.jsonl`

Original log row: `diff −0.005 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 105/200, MMnew 96/200; winrate diff -0.045 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T11 — Prefer attacks with your leader when you have ≥ +3 advantage (HandEval)

What we were testing: Prefer attacks with your leader when you have ≥ +3 advantage (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer attacks with your leader when you have ≥ +3 advantage
User clarification when questioned: By +3 advantage, I mean that the total of support on the board and in
   the hand is at least 3 greater than the support the opponent shows on the
   board.

Data: `analyze/ai_games_T11_attack.jsonl`

Original log row: `diff +0.010 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 96/200, MMnew 105/200; winrate diff +0.045 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T12 — Never initiate a conflict unless you have a +3 advantage (HandEval)

What we were testing: Never initiate a conflict unless you have a +3 advantage (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Never initiate a conflict unless you have a +3 advantage
User clarification when questioned: By +3 advantage, I mean that the total of support on the board and in
   the hand is at least 3 greater than the support the opponent shows on the
   board.

Data: `analyze/ai_games_T12_confadv.jsonl`

Original log row: `diff +0.095 ±0.097 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 97/200, MMnew 105/200; winrate diff +0.040 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T13 — MultiMaxAI root-loop bonus: +500 to leader placements on `isTileSquare` temple-site spaces at the first move of the game (MMold 110/200 (0.550, ±0.069) vs MMnew 100/200 (0.500, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to leader placements on `isTileSquare` temple-site spaces at the first move of the game (MMold 110/200 (0.550, ±0.069) vs MMnew 100/200 (0.500, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Black + green leaders on neighboring edge (right angles) of a temple,
    turn 2: add the temple between them → 2x2 unit
User clarification when questioned: Always apply it when more than 75% of the starting tiles remain in the
   bag. There's no other condition that would say not to apply it.

Data: `analyze/ai_games_T13_temple.jsonl`

Original log row: `diff −0.050 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 107/200, MMnew 93/200; winrate diff -0.070 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T14 — MultiMaxAI root-loop bonus: leader placements on C6, J6, K11, G9 at `getActionNumber()==1` get +500; placements on corner-temple spots B2, B16, H2, I15 get −500 (MMold 100/200 (0.500, ±0.069) vs MMnew 108/200 (0.540, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: leader placements on C6, J6, K11, G9 at `getActionNumber()==1` get +500; placements on corner-temple spots B2, B16, H2, I15 get −500 (MMold 100/200 (0.500, ±0.069) vs MMnew 108/200 (0.540, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer first-move leader placement at C6, J6, K11, G9; avoid corner
    temples B2, B16, H2, I15

Data: `analyze/ai_games_T14_openspots.jsonl`

Original log row: `diff +0.040 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 98/200, MMnew 102/200; winrate diff +0.020 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T15 — LeaderEval.evaluatePlayer: green leader on the board with >=2 adjacent treasure spaces gets +500 (MMold 81/200 (0.405, ±0.068) vs MMnew 124/200 (0.620, ±0.067))

What we were testing: LeaderEval.evaluatePlayer: green leader on the board with >=2 adjacent treasure spaces gets +500 (MMold 81/200 (0.405, ±0.068) vs MMnew 124/200 (0.620, ±0.067))

User intuition (exact text, AI_TODO_LIST.md): Prefer merchant (green) leader close to two treasures

Data: `analyze/ai_games_T15_merchant.jsonl`

Original log row: `diff +0.215 ±0.096 — significant (excludes 0)` | `KEEP (heuristic retained)`

Revised result: wins MMold 84/200, MMnew 116/200; winrate diff +0.160 (approx 95%CI ±0.097)

Revised verdict: KEEP the new heuristic (new config wins by margin)

## T16 — MultiMaxAI root-loop bonus: +500 to red tile placements when the bag holds >=75% of the total tiles, the player holds >=3 red tiles in hand and their green leader is on the board (MMold 102/200 (0.510, ±0.069) vs MMnew 112/200 (0.560, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to red tile placements when the bag holds >=75% of the total tiles, the player holds >=3 red tiles in hand and their green leader is on the board (MMold 102/200 (0.510, ±0.069) vs MMnew 112/200 (0.560, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Early game (>75% tiles left in bag), 3 temple (red) tiles in hand →
   start internal conflict with a green leader

Data: `analyze/ai_games_T16_earlyred.jsonl`

Original log row: `diff +0.050 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 100/200, MMnew 100/200; winrate diff +0.000 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T17 — MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Early game, 3 black or 3 green tiles in hand → place tiles near an
   opposing leader of the same color

Data: `analyze/ai_games_T17_earlyplacement.jsonl`

Original log row: `diff +0.025 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 96/200, MMnew 104/200; winrate diff +0.040 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T18 — MultiMaxAI root-loop bonus: +500 to catastrophe moves when one of the player's leaders on the board has >=3 red tiles adjacent (opponent added >2 temples next to the leader) (MMold 98/200 (0.490, ±0.069) vs MMnew 109/200 (0.545, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to catastrophe moves when one of the player's leaders on the board has >=3 red tiles adjacent (opponent added >2 temples next to the leader) (MMold 98/200 (0.490, ±0.069) vs MMnew 109/200 (0.545, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer using catastrophe if an opponent adds >2 temples next to a leader

Data: `analyze/ai_games_T18_catblock.jsonl`

Original log row: `diff +0.055 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 103/200, MMnew 97/200; winrate diff -0.030 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T19 — MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 95/200 (0.475, ±0.069) vs MMnew 117/200 (0.585, ±0.068))

What we were testing: MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 95/200 (0.475, ±0.069) vs MMnew 117/200 (0.585, ±0.068))

User intuition (exact text, AI_TODO_LIST.md): Avoid external conflicts early game

Data: `analyze/ai_games_T19_earlyext.jsonl`

Original log row: `diff +0.110 ±0.097 — significant (CI excludes 0)` | `KEEP (heuristic retained)`

Revised result: wins MMold 96/200, MMnew 106/200; winrate diff +0.050 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T20 — MultiMaxAI root-loop bonus: +500 to blue tiles placed at D15, D16, E14 or E16 when the player holds >=4 blue tiles in hand (MMold 109/200 (0.545, ±0.069) vs MMnew 97/200 (0.485, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to blue tiles placed at D15, D16, E14 or E16 when the player holds >=4 blue tiles in hand (MMold 109/200 (0.545, ±0.069) vs MMnew 97/200 (0.485, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Starting with 4 blue tiles: prefer blue monument at D15,D16,E14,E16
User clarification when questioned: Always 4+ of initial blue tiles. The significance of the four spots is
   that they are the only place on the board that allows building a blue
   monument. Two starting temples are very close to these four spaces.

Data: `analyze/ai_games_T20_bluespots.jsonl`

Original log row: `diff -0.060 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 106/200, MMnew 94/200; winrate diff -0.060 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T21 — MultiMaxAI root-loop penalty: -500 to tile placements that complete a 3-in-a-row line of their color (intuition #15) (MMold 90/200 (0.450, ±0.069) vs MMnew 119/200 (0.595, ±0.068))

What we were testing: MultiMaxAI root-loop penalty: -500 to tile placements that complete a 3-in-a-row line of their color (intuition #15) (MMold 90/200 (0.450, ±0.069) vs MMnew 119/200 (0.595, ±0.068))

User intuition (exact text, AI_TODO_LIST.md): Avoid creating single-file lines of three tiles

Data: `analyze/ai_games_T21_3inrow.jsonl`

Original log row: `diff +0.145 ±0.097 — significant (CI excludes 0)` | `KEEP (heuristic retained)`

Revised result: wins MMold 93/200, MMnew 108/200; winrate diff +0.075 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T22 — MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 97/200 (0.485, ±0.069) vs MMnew 106/200 (0.530, ±0.069))

What we were testing: MultiMaxAI root-loop penalty: -500 to red tile placements adjacent to opponent leaders when the bag holds >=75% of total tiles (MMold 97/200 (0.485, ±0.069) vs MMnew 106/200 (0.530, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Avoid creating open places on the board allowing opponent leaders
    to be placed touching ≥ 2 temples at the end of your turn

Data: `analyze/ai_games_T22_openplaces.jsonl`

Original log row: `diff +0.045 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 93/200, MMnew 108/200; winrate diff +0.075 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T23 — MultiMaxAI root-loop bonus: +500 to leader placement moves when the player's leader of that color is not on the board (MMold 101/200 (0.505, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to leader placement moves when the player's leader of that color is not on the board (MMold 101/200 (0.505, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer filling vacated spots of leaders following an internal
    conflict

Data: `analyze/ai_games_T23_leadervacated.jsonl`

Original log row: `diff +0.030 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 98/200, MMnew 102/200; winrate diff +0.020 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T24 — LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (MMold 103/200 (0.515, ±0.069) vs MMnew 102/200 (0.510, ±0.069))

What we were testing: LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (MMold 103/200 (0.515, ±0.069) vs MMnew 102/200 (0.510, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Keeping all your leaders close to each other in one kingdom seems
   most efficient

Data: `analyze/ai_games_T24_leadercluster.jsonl`

Original log row: `diff -0.005 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 95/200, MMnew 105/200; winrate diff +0.050 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T25 — MultiMaxAI root-loop bonus: +500 to catastrophe moves when any leader on the board has >=3 adjacent red tiles (MMold 101/200 (0.505, ±0.069) vs MMnew 109/200 (0.545, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to catastrophe moves when any leader on the board has >=3 adjacent red tiles (MMold 101/200 (0.505, ±0.069) vs MMnew 109/200 (0.545, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): "A catastrophe cutting a kingdom to help internal/external
   conflicts"

Data: `analyze/ai_games_T25_catconflict.jsonl`

Original log row: `diff +0.040 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 102/200, MMnew 98/200; winrate diff -0.020 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T26 — MultiMaxAI root-loop bonus: +500 to red tile placements or leader placements adjacent to a water space (intuition #18) (MMold 105/200 (0.525, ±0.069) vs MMnew 100/200 (0.500, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to red tile placements or leader placements adjacent to a water space (intuition #18) (MMold 105/200 (0.525, ±0.069) vs MMnew 100/200 (0.500, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer placing temple tiles and leaders next to river spaces

Data: `analyze/ai_games_T26_river.jsonl`

Original log row: `diff -0.025 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 95/200, MMnew 105/200; winrate diff +0.050 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE — check score deltas above

## T27 — MultiMaxAI root-loop penalty: -500 to leader placement moves when the bag holds >=75% of total tiles (MMold 106/200 (0.530, ±0.069) vs MMnew 103/200 (0.515, ±0.069))

What we were testing: MultiMaxAI root-loop penalty: -500 to leader placement moves when the bag holds >=75% of total tiles (MMold 106/200 (0.530, ±0.069) vs MMnew 103/200 (0.515, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer keeping ≥ 1 leader off the board early game (>75% tiles
    left)

Data: `analyze/ai_games_T27_leaderoffboard.jsonl`

Original log row: `diff -0.015 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 98/200, MMnew 102/200; winrate diff +0.020 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T28 — MultiMaxAI root-loop penalty: -500 to swap-tiles moves when the bag holds >=75% of total tiles (intuition #20) (MMold 102/200 (0.510, ±0.069) vs MMnew 105/200 (0.525, ±0.069))

What we were testing: MultiMaxAI root-loop penalty: -500 to swap-tiles moves when the bag holds >=75% of total tiles (intuition #20) (MMold 102/200 (0.510, ±0.069) vs MMnew 105/200 (0.525, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Never trade tiles until late game (<75%)

Data: `analyze/ai_games_T28_notradeearly.jsonl`

Original log row: `diff +0.015 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 98/200, MMnew 102/200; winrate diff +0.020 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T29 — MultiMaxAI root-loop penalty: -500 to catastrophe moves when the bag holds <75% of the total tiles (intuition #21) (MMold 113/200 (0.565, ±0.069) vs MMnew 95/200 (0.475, ±0.069))

What we were testing: MultiMaxAI root-loop penalty: -500 to catastrophe moves when the bag holds <75% of the total tiles (intuition #21) (MMold 113/200 (0.565, ±0.069) vs MMnew 95/200 (0.475, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): In late game (<75% left), prefer playing catastrophes

Data: `analyze/ai_games_T29_latecats.jsonl`

Original log row: `diff -0.090 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 96/200, MMnew 105/200; winrate diff +0.045 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)

## T30 — MultiMaxAI root-loop penalty: -500 to monument builds without 3+ tiles of the build color in hand (intuition #22) (MMold 104/200 (0.520, ±0.069) vs MMnew 104/200 (0.520, ±0.069))

What we were testing: MultiMaxAI root-loop penalty: -500 to monument builds without 3+ tiles of the build color in hand (intuition #22) (MMold 104/200 (0.520, ±0.069) vs MMnew 104/200 (0.520, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Never build a monument unless you have 3 other tiles of the
    same color as the four tiles converted to a monument

Data: `analyze/ai_games_T30_monumentprecond.jsonl`

Original log row: `diff +0.000 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 111/200, MMnew 91/200; winrate diff -0.100 (approx 95%CI ±0.098)

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T31 — MultiMaxAI root-loop bonus: +500 to BUILD_MONUMENT moves when the heuristic is enabled (MMold 104/200 (0.520, ±0.069) vs MMnew 106/200 (0.530, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to BUILD_MONUMENT moves when the heuristic is enabled (MMold 104/200 (0.520, ±0.069) vs MMnew 106/200 (0.530, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Prefer building monuments as quickly as possible

Data: `analyze/ai_games_T31_monuments.jsonl`

Original log row: `diff +0.010 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 97/200, MMnew 104/200; winrate diff +0.035 (approx 95%CI ±0.098)

Revised verdict: INCONCLUSIVE (|diff| < CI margin)
