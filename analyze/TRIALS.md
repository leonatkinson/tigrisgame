# Trials — revised results (game ranking)

Re-analysis of every trial's data with the **game's own ranking semantics**: per game, the winner is the seat(s) whose sorted final VP array (`Player.getFinalVictoryPoints()`) is lexicographically greatest (ties = joint winners); "avg_score" is the lowest final VP per seat.  Tool: `analyze/analyze_MMvsMM.py`.

## Revised summary table

| Trial | What was tested | Data | Wins (MMold / MMnew) | Diff | Recommended verdict |
|---|---|---|---|---|---|
| T1 | Binomial assumed-support probabilities (MultiMaxAI:1285) | (none found) | n/a | n/a | (no data file) |
| T2 | Leader clustering ("leaders in one kingdom are efficient") — T2 retest: LeaderEval.leaderKingdomBonus (+500 * maxCluster, cluster = number of player's on-board leaders sharing one Kingdom via board.getKingdomNum; distinct from T24's adjacency-based clusters); actionDepth=1, games=4000, multiplier 500 | `analyze/ai_games_T2_kingdoms.jsonl` | MMold 1872/4000, MMnew 2134/4000 | +0.065 (approx 95%CI ±0.022) | KEEP the new heuristic (new config wins by margin) |
| T3 | Pre-score root moves (MultiMaxAI:1003; static ordering before trimming; standard n=1000 actionDepth=2 corrected game-ranking scoring) | `analyze/ai_games_T3_prescore.jsonl` | MMold 365/1000, MMnew 639/1000 | +0.274 ±0.042 | KEEP the new heuristic (new config wins by margin) |
| T4 | Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186; random move/space within each kingdom pair; MMnew trial only) | `analyze/ai_games_T4_randommove.jsonl` | MMold 528/1000, MMnew 479/1000 | -0.049 ±0.044 | REMOVED — regression (old wins by margin) |
| T2-retry | LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186) | (none found) | n/a | n/a | (no data file) |
| T5 | Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208) | (none found) | n/a | n/a | (no data file) |
| T6 | Leader-move generation optimization (LegalMoveGenerator.java:284) | (none found) | n/a | n/a | (no data file) |
| T7 | Prefer a hand with 5+ known tiles in one color + lower-count-first ordering (refined combined T7; MMnew trial only) | `analyze/ai_games_T7_handcolor.jsonl` | MMold 495/1000, MMnew 509/1000 | +0.014 ±0.044 | REMOVED — inconclusive (|diff| < CI margin) |
| T8 | Spend max legal support on attack +500 (refined T8; attacker only; permanent/default-on part of MMold) | `analyze/ai_games_T8_spend.jsonl` | MMold 344/1000, MMnew 668/1000 | +0.324 ±0.041 | KEEP the new heuristic (new config wins by margin) |
| T9 | Prefer plays that score tiles for your lowest-count color (refined T9; +500) | `analyze/ai_games_T9_lowest.jsonl` | MMold 499/1000, MMnew 515/1000 | +0.016 ±0.044 | REMOVED — inconclusive (|diff| < CI margin) |
| T10 | Prefer moves with multiple effects (HandEval) | (none found) | n/a | n/a | (no data file) |
| T11 | Prefer attacks with your leader when you have ≥ +3 advantage (HandEval) | (none found) | n/a | n/a | (no data file) |
| T12 | Never initiate a conflict unless you have a +3 advantage (refined T12 soft -500; no hidden opponent support guessing) | `analyze/ai_games_T12_confadv.jsonl` | MMold 553/1000, MMnew 461/1000 | -0.092 ±0.044 | REMOVED — regression (old wins by margin) |
| T13 | Refined opening incentives: +1000 black leader on my first action, +1000 green leader on a right-angle neighbor of a red treasure temple on my second action, +1000 red tile in the open space touching both leaders on my first action of my second turn (corrected rerun) | `analyze/ai_games_T13_refixed.jsonl` | MMold 516/1000, MMnew 499/1000 | -0.017 ±0.044 | REMOVED — inconclusive |
| T14 | Refined opening preference: +500 for leader placements in my first two opening actions when not adjacent to a must-take corner treasure temple | `analyze/ai_games_T14_refined.jsonl` | MMold 490/1000, MMnew 520/1000 | +0.030 ±0.044 | REMOVED — inconclusive |
| T15 | Refined merchant-kingdom proximity: +500 for green leader placement when its treasure kingdom has an empty-land boundary within four empty squares of any other treasure kingdom | `analyze/ai_games_T15_treasurenear.jsonl` | MMold 530/1000, MMnew 481/1000 | -0.049 ±0.044 | REMOVED — regression (old wins by margin) |
| T16 | Refined early green internal-conflict opening: +500 for a root green leader placement that starts an internal conflict with my green as attacker | `analyze/ai_games_T16_earlygreen.jsonl` | MMold 513/1000, MMnew 498/1000 | -0.015 ±0.044 | REMOVED — inconclusive |
| T17 | MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069)) | (none found) | n/a | n/a | (no data file) |
| T18 | Refined anti-support catastrophe: +500 for a root catastrophe on a red tile adjacent to an opponent leader with 3 or 4 adjacent red tiles | `analyze/ai_games_T18_redsupport.jsonl` | MMold 533/1000, MMnew 476/1000 | -0.057 ±0.044 | REMOVED — regression (old wins by margin) |
| T19 | Refined early internal-conflict avoidance: penalty for a root leader placement that causes an internal conflict with a same-color opponent leader | `analyze/ai_games_T19_internalavoid.jsonl` (-500); `analyze/ai_games_T19_internalavoid_m1000.jsonl` (-1000) | -500: MMold 493/1000, MMnew 519/1000; -1000: MMold 503/1000, MMnew 502/1000 | -500: +0.026 ±0.044; -1000: -0.001 ±0.044 | REMOVED — inconclusive at both -500 and -1000 |
| T20 | Refined blue-monument opening spots: +500 for blue tile placement or blue monument build at D15, D16, E14 or E16 while holding >=4 blue tiles | `analyze/ai_games_T20_bluespots_refined.jsonl` | MMold 502/1000, MMnew 510/1000 | +0.008 ±0.044 | REMOVED — inconclusive |
| T21 | Refined kingdom-touch reward: +500 for a root tile placement touching at least two orthogonal tiles in the same kingdom | `analyze/ai_games_T21_kingdomtouch.jsonl` | MMold 503/1000, MMnew 507/1000 | +0.004 ±0.044 | REMOVED — inconclusive |
| T22 | Refined end-of-turn red gap penalty: -1000 for a red tile placement that ends my turn and creates a legal leader gap between two red tiles in a kingdom where I have a leader | `analyze/ai_games_T22_redgap.jsonl` | MMold 508/1000, MMnew 500/1000 | -0.008 ±0.044 | REMOVED — inconclusive |
| T23 | Refined vacated-leader-spot fill: +500 for my next action when it fills the spot of an opponent leader I just removed in a conflict | `analyze/ai_games_T23_fillvacated.jsonl` | MMold 499/1000, MMnew 512/1000 | +0.013 ±0.044 | REMOVED — inconclusive |
| T24 | Refined leader-kingdom placement reward: bonus for placing a leader into a kingdom where I already have another leader | `analyze/ai_games_T24_leaderkingdom.jsonl` (+1000); `analyze/ai_games_T24_leaderkingdom_500.jsonl` (+500, n=200); `analyze/ai_games_T24_leaderkingdom_500_full.jsonl` (+500, fresh n=1000) | +1000: MMold 543/1000, MMnew 465/1000; +500 n=200: MMold 92/200, MMnew 109/200; +500 n=1000: MMold 488/1000, MMnew 521/1000 | +1000: -0.078 ±0.044; +500 n=200: +0.085 ±0.098; +500 n=1000: +0.033 ±0.044 | REMOVED — regression at +1000; inconclusive at +500 |
| T25 | Refined catastrophe-on-opponent-support reward: +500 for a root catastrophe on a red tile supporting another player's leader with >=3 supporting red tiles (equivalent to T18) | `analyze/ai_games_T18_redsupport.jsonl` (same rule as T18; no new run) | MMold 533/1000, MMnew 476/1000 (T18) | -0.057 ±0.044 (T18) | NOT RE-RUN — duplicate of T18 (regression) |
| T26 | Refined river-adjacency reward: +500 for a red tile placement or any leader placement adjacent to a water space | `analyze/ai_games_T26_river_full.jsonl` (+500); `analyze/ai_games_T26_river_1000.jsonl` (+1000) | +500: MMold 500/1000, MMnew 512/1000; +1000: MMold 575/1000, MMnew 436/1000 | +500: +0.012 ±0.044; +1000: -0.139 ±0.043 | REMOVED — inconclusive at +500; regression at +1000 |
| T27 | Refined reserve-leader disincentive: -500 to place my last off-board leader while bag is early (>=90) | `analyze/ai_games_T27_reserve.jsonl` | MMold 499/1000, MMnew 511/1000 | +0.012 ±0.044 | REMOVED — inconclusive |
| T28 | Refined early swap-tiles disincentive: -500 to swap-tiles moves while bag is early (>=90) | `analyze/ai_games_T28_notrade.jsonl` | MMold 506/1000, MMnew 514/1000 | +0.008 ±0.044 | REMOVED — inconclusive |
| T29 | Refined late-game catastrophe incentive: +1000 for a root catastrophe when the bag holds ≤25% of the post-deal starting count (≤29 tiles) | `analyze/ai_games_T29_latecats.jsonl` | MMold 501/1000, MMnew 506/1000 | +0.005 ±0.044 | REMOVED — inconclusive |
| T30 | Refined monument-color precondition: -1000 for root monument build when the kingdom would have fewer than 3 primary-color tiles remaining | `analyze/ai_games_T30_monument.jsonl` | MMold 498/1000, MMnew 507/1000 | +0.009 ±0.044 | REMOVED — inconclusive |
| T31 | Refined monument-building incentive: +500 for root BUILD_MONUMENT moves | `analyze/ai_games_T31_monuments.jsonl` | MMold 504/1000, MMnew 505/1000 | +0.001 ±0.044 | REMOVED — inconclusive |
| T32 | Combined T23+T26+T27 independent bonuses | `analyze/ai_games_T32_combined.jsonl` | MMold 537/1000, MMnew 479/1000 | -0.058 ±0.044 | REMOVED — regression (old wins by margin) |

## Trial sections

## T1 — Binomial assumed-support probabilities (MultiMaxAI:1285)

What we were testing: Binomial assumed-support probabilities (MultiMaxAI:1285)

Data: (none found)

Original log row: `MMold 186/200 (0.930, ±0.035) vs MMnew 14/200 (0.070, ±0.035); diff -0.860 ±0.050` | `REMOVED — regression`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T2 — Leader clustering ("leaders in one kingdom are efficient") — T2 retest: LeaderEval.leaderKingdomBonus (+500 * maxCluster, cluster = number of player's on-board leaders sharing one Kingdom via board.getKingdomNum; distinct from T24's adjacency-based clusters); actionDepth=1, games=4000, multiplier 500

What we were testing: Leader clustering ("leaders in one kingdom are efficient") — T2 retest: LeaderEval.leaderKingdomBonus (+500 * maxCluster, cluster = number of player's on-board leaders sharing one Kingdom via board.getKingdomNum; distinct from T24's adjacency-based clusters); actionDepth=1, games=4000, multiplier 500

User intuition (exact text, AI_TODO_LIST.md): Keeping all your leaders close to each other in one kingdom seems
   most efficient

Data: `analyze/ai_games_T2_kingdoms.jsonl`

Original log row: `diff +0.065 ±0.022 — significant (CI excludes 0)` | `KEEP (heuristic retained)`

Revised result: wins MMold 1872/4000, MMnew 2134/4000; winrate diff +0.065 (approx 95%CI ±0.022)

Revised verdict: KEEP the new heuristic (new config wins by margin)

## T3 — Pre-score root moves (MultiMaxAI:1003)

What we were testing: Pre-score root moves (MultiMaxAI:1003; static ordering before trimming; standard n=1000 actionDepth=2 corrected game-ranking scoring)

Data: `analyze/ai_games_T3_prescore.jsonl`

Original log row: `diff +0.274 ±0.042 — significant (CI excludes 0)` | `KEEP permanent + default-on (part of MMold)`

Revised result: wins MMold 365/1000, MMnew 639/1000; winrate diff +0.274 (approx 95%CI ±0.042)

Revised verdict: KEEP the new heuristic (new config wins by margin)

## T4 — Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186)

What we were testing: Random space selection in `getPairwiseConflictMoves` (BetterMoveGenerator:186; random move/space within each kingdom pair; MMnew trial only)

Data: `analyze/ai_games_T4_randommove.jsonl`

Original log row: `diff -0.049 ±0.044 — regression` | `REMOVED — regression (old wins by margin)`

Revised result: wins MMold 528/1000, MMnew 479/1000; winrate diff -0.049 (approx 95%CI ±0.044); avg_score MMold 6.22, MMnew 6.10

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T2-retry — LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186)

What we were testing: LeaderEval: +500 * (# adjacent clusters) when 2+ of my leaders are on the board and adjacent (intuition #1); MMold 9/10 (0.900, ±0.186), MMnew 1/10 (0.100, ±0.186)

Data: (none found)

Original log row: `` | `diff −0.800 ±0.263 — REMOVED (old wins by margin; n=10, deep search)`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T5 — Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208)

What we were testing: Fix `KingdomPair.hashCode()` (BetterMoveGenerator.java:208)

Data: (none found)

Original log row: `60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump` | `REMOVED — no A/B data (perf trial)`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T6 — Leader-move generation optimization (LegalMoveGenerator.java:284)

What we were testing: Leader-move generation optimization (LegalMoveGenerator.java:284)

Data: (none found)

Original log row: `60 games dumped (seats: plain MultiMaxAI-0..3); no A/B win data in dump` | `REMOVED — no A/B data (perf trial)`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T7 — Prefer a hand with 5+ known tiles in one color + lower-count-first ordering (refined combined T7; MMnew trial only)

What we were testing: Prefer a hand with 5+ known tiles in one color + lower-count-first ordering (HandEval +500 when known hand has 5+ in one color, any color; known hand only; ordering-only on equal score: currently 1-2 before 3-5+; no move made illegal)

User intuition (exact text, AI_TODO_LIST.md): Prefer a hand with a majority of tiles in one color

Data: `analyze/ai_games_T7_handcolor.jsonl`

Original log row: `diff +0.014 ±0.044 — inconclusive` | `REMOVED — inconclusive (|diff| < CI margin)`

Revised result: wins MMold 495/1000, MMnew 509/1000; winrate diff +0.014 (approx 95%CI ±0.044); avg_score MMold 6.14, MMnew 6.21

Revised verdict: INCONCLUSIVE (|diff| < CI margin); trial code removed

## T8 — Spend max legal support on attack +500 (refined T8; attacker only; permanent/default-on part of MMold)

What we were testing: Attacker-only own support spending; all known hand tiles means maximum legal support, not non-support tiles; own known support-color tiles in Conflict.getSupportSphere() (red/temples for internal; conflict color for external); maximum legal support generated; +500 for maximum legal support move; no change to opponent hidden-support guessing; legality wins over 'all tiles'

User intuition (exact text, AI_TODO_LIST.md): Unless victory is assured, spend max tiles in conflicts

Data: `analyze/ai_games_T8_spend.jsonl`

Original log row: `diff +0.324 ±0.041 — significant` | `KEEP permanent + default-on`

Revised result: wins MMold 344/1000, MMnew 668/1000; winrate diff +0.324 (approx 95%CI ±0.041); avg_score MMold 5.31, MMnew 5.90

Revised verdict: KEEP the new heuristic (new config wins by margin)
## T9 — Prefer plays that score tiles for your lowest-count color (refined T9; +500)

What we were testing: Current per-color victory points before candidate; compare lowest-tied colors; +500 when any legal move increases current per-color VP for a color that was lowest-tied before the move; all totals tied => no boost; 1-3 lowest-tied colors => boost any; MMnew trial only on top of T8

User intuition (exact text, AI_TODO_LIST.md): Prefer plays that score tiles for your lowest-count color

Data: `analyze/ai_games_T9_lowest.jsonl`

Original log row: `diff +0.016 ±0.044 — inconclusive` | `REMOVED — inconclusive (|diff| < CI margin)`

Revised result: wins MMold 499/1000, MMnew 515/1000; winrate diff +0.016 (approx 95%CI ±0.044); avg_score MMold 5.14, MMnew 5.25

Revised verdict: INCONCLUSIVE (|diff| < CI margin); trial code removed
## T10 — Prefer moves with multiple effects (HandEval)

What we were testing: Prefer moves with multiple effects (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer moves with multiple effects

Data: (none found)

Original log row: `diff −0.005 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T11 — Prefer attacks with your leader when you have ≥ +3 advantage (HandEval)

What we were testing: Prefer attacks with your leader when you have ≥ +3 advantage (HandEval)

User intuition (exact text, AI_TODO_LIST.md): Prefer attacks with your leader when you have ≥ +3 advantage
User clarification when questioned: By +3 advantage, I mean that the total of support on the board and in
   the hand is at least 3 greater than the support the opponent shows on the
   board.

Data: (none found)

Original log row: `diff +0.010 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T12 — Never initiate a conflict unless you have a +3 advantage (refined T12 soft -500; no hidden opponent support guessing)

What we were testing: Prefer not to initiate a conflict when known support advantage < +3; known support = own board + own known support-sphere hand + own screen - defender board - defender screen; no hidden/opponent support guessing; -500 once at WAIT_ATTACK_SUPPORT before own support; no legality change; MMnew trial only on top of T8/T1/T2/T3

User intuition (exact text, AI_TODO_LIST.md): Never initiate a conflict unless you have a +3 advantage
User clarification when questioned: By +3 advantage, I mean that the total of support on the board and in
   the hand is at least 3 greater than the support the opponent shows on
   the board.
User clarification for refined T12: no hidden opponent support guessing; known support only; -500 starting value; soft preference, not hard filter.

Data: `analyze/ai_games_T12_confadv.jsonl`

Original log row: `diff -0.092 ±0.044 — regression` | `REMOVED — regression (old wins by margin)`

Revised result: wins MMold 553/1000, MMnew 461/1000; winrate diff -0.092 (approx 95%CI ±0.044); avg_score MMold 5.25, MMnew 5.11

Revised verdict: REMOVE the new heuristic (old wins by margin)
## T13 — Refined first-two-turn opening incentives (three independent +1000 MMnew-only soft bonuses; corrected rerun)

What we were testing: Three independent soft +1000 incentives: (1) black leader on my first action; (2) green leader on my second action as a right-angle neighbor of an adjacent red treasure temple, forming a diagonal open space; (3) red tile in that open space adjacent to both of my leaders on my first action of my second turn. No hard filtering, no connected-sequence requirement, and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Black + green leaders on neighboring edge (right angles) of a temple,
    turn 2: add the temple between them → 2x2 unit
User refinement: three +1000 incentives; "temple" means an adjacent red tile with treasure; black/green should be on nearby sides, not opposite sides; third play rewards red support for both leaders if the space is still open.

Corrected rerun note: the earlier `analyze/ai_games_T13_opening.jsonl` run was invalid because the root check happened after `applyMove()` incremented `trueDepth`, and placed leaders were looked up through `Player.getLeader()` after the player object had removed them. This rerun evaluates before applying the move and looks up leaders on the board by dynasty/sphere. Debug confirmed all three incentives fired.

Data: `analyze/ai_games_T13_refixed.jsonl`

Original log row: `diff −0.050 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 516/1000, MMnew 499/1000; winrate diff -0.017 (approx 95%CI ±0.044); avg_score MMold 5.15, MMnew 5.09

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T14 — Refined opening preference away from corner temples (+500 soft bonus)

What we were testing: +500 for leader-placement moves only in my first two opening actions when the target space is not orthogonally adjacent to a must-take corner treasure temple. All leader colors are checked. A placement adjacent to any corner temple gets no bonus even if it also touches a non-corner red temple. No hard filtering and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Prefer first-move leader placement at C6, J6, K11, G9; avoid corner
    temples B2, B16, H2, I15
User refinement: use only the first two opening actions; the four corner temples are the must-take treasure tiles; adjacency means orthogonal adjacency to the temple tile.

Data: `analyze/ai_games_T14_refined.jsonl`

Original log row: `diff +0.040 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 490/1000, MMnew 520/1000; winrate diff +0.030 (approx 95%CI ±0.044); avg_score MMold 5.13, MMnew 5.16

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T15 — Refined merchant-kingdom proximity (+500 soft bonus)

What we were testing: +500 for legal green leader placement moves anytime. After placement, the resulting kingdom must contain a treasure, and an empty boundary square of that kingdom must be connected by an empty-land orthogonal path to a space of another treasure-bearing kingdom with at most four empty squares strictly between the endpoints (maximum five steps). Other kingdom may be mine or opponent's; any treasure qualifies. No hard filtering and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Prefer merchant (green) leader close to two treasures
User refinement: place green leader into a treasure kingdom whose boundary is within four spaces of another treasure kingdom; measure the shortest path through empty land; four empty squares strictly between endpoints.

Data: `analyze/ai_games_T15_treasurenear.jsonl`

Original log row: `diff +0.215 ±0.096 — significant (excludes 0)` | `KEEP (heuristic retained)` (old approximation only)

Revised result: wins MMold 530/1000, MMnew 481/1000; winrate diff -0.049 (approx 95%CI ±0.044); avg_score MMold 5.18, MMnew 5.15

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T16 — Refined early green internal-conflict opening (+500 soft bonus)

What we were testing: +500 for legal green leader placement moves at root only. Early game means the bag still holds at least 90 tiles (75% of the 119-tile post-deal bag, rounded up). I must hold at least 3 red tiles in hand. The placement must start an internal conflict with my green leader as attacker against any same-color defender leader. The safety check requires my maximum support (red tiles adjacent to the new green location plus all my red hand tiles) to strictly exceed the defender's board support (red tiles adjacent to the defender). Ties block the bonus. No hidden opponent hand guessing, no hard filtering, and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Early game (>75% tiles left in bag), 3 temple (red) tiles in hand →
   start internal conflict with a green leader
User refinement: use the post-deal bag threshold (>=90 tiles); reward green leader placement that starts the internal conflict; ignore opponent hand support; ties must not qualify.

Data: `analyze/ai_games_T16_earlygreen.jsonl`

Original log row: `diff +0.050 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 513/1000, MMnew 498/1000; winrate diff -0.015 (approx 95%CI ±0.044); avg_score MMold 5.16, MMnew 5.15

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T17 — MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

What we were testing: MultiMaxAI root-loop bonus: +500 to black/green tile placements adjacent to the opponent's leader of the same color when the bag holds >=75% of total tiles and the player holds >=3 tiles of that color in hand (MMold 102/200 (0.510, ±0.069) vs MMnew 107/200 (0.535, ±0.069))

User intuition (exact text, AI_TODO_LIST.md): Early game, 3 black or 3 green tiles in hand → place tiles near an
   opposing leader of the same color

Data: (none found)

Original log row: `diff +0.025 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins n/a; winrate diff n/a

Revised verdict: (no data file)

## T18 — Refined anti-support catastrophe (+500 soft bonus)

What we were testing: +500 for legal root catastrophe moves placed on a red tile that is orthogonally adjacent to an opposing dynasty's leader with exactly 3 or 4 orthogonally adjacent red tiles. The target red tile must not also be orthogonally adjacent to any of my leaders currently on the board. All qualifying moves get the bonus; no penalty elsewhere, no hard filtering, and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Prefer using catastrophe if an opponent adds >2 temples next to a leader
User refinement: opponent leader with 3 or 4 adjacent red tiles; catastrophe on one of those red tiles; do not use it if that red tile also supports one of my leaders; orthogonal adjacency only.

Data: `analyze/ai_games_T18_redsupport.jsonl`

Original log row: `diff +0.055 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 533/1000, MMnew 476/1000; winrate diff -0.057 (approx 95%CI ±0.044); avg_score MMold 5.19, MMnew 5.12

Revised verdict: REMOVE the new heuristic (old wins by margin)

## T19 — Refined early internal-conflict avoidance (soft penalty)

What we were testing: a soft penalty on legal root POSITION_LEADER moves by me that cause an internal conflict while the bag still has at least 90 tiles. Qualification uses the actual game state after applying the move: the conflict must be internal, my newly placed/repositioned leader must be the attacker, and the defender must be an opponent leader of the same color. Both initial placement from hand and later repositioning count. All qualifying moves receive the same penalty; no legality change and no other search changes.

User intuition (exact text, AI_TODO_LIST.md): Avoid external conflicts early game
User refinement: the original implementation was wrong; avoid causing internal conflicts by leader placement when the bag still has at least 75% of the established post-deal starting count (>=90 tiles).

Corrected trial note: current source had no active T19 hook despite the old log saying it was retained, so this trial added a fresh MMnew-only root hook. Debug confirmed the penalty fired.

Data: `analyze/ai_games_T19_internalavoid.jsonl` (-500); `analyze/ai_games_T19_internalavoid_m1000.jsonl` (-1000)

Original log row: `diff +0.110 ±0.097 — significant (CI excludes 0)` | `KEEP` (old/wrong implementation only)

-500 result: wins MMold 493/1000, MMnew 519/1000; winrate diff +0.026 (approx 95%CI ±0.044); avg_score MMold 5.08, MMnew 5.11

-1000 rerun: same logic with the penalty doubled to -1000. Debug confirmed the penalty fired (1247 hits in 10 games); full 1000-game run had 0 move warnings. Wins MMold 503/1000, MMnew 502/1000; winrate diff -0.001 (approx 95%CI ±0.044); avg_score MMold 5.12, MMnew 5.10.

Verdict: REMOVE the new heuristic (inconclusive at both -500 and -1000; |diff| < CI margin)

## T20 — Refined blue-monument opening spots (+500 soft bonus)

What we were testing: +500 on legal root moves by me that are either blue tile placements or blue monument builds at D15, D16, E14, or E16 while my current root hand has at least 4 blue tiles. Coordinates use the codebase format row letter + column number: D15=(3,14), D16=(3,15), E14=(4,13), E16=(4,15). All qualifying moves get the bonus; no hard filtering, no penalty elsewhere, and no legality change.

User intuition (exact text, AI_TODO_LIST.md): Starting with 4 blue tiles: prefer blue monument at D15,D16,E14,E16
User clarification when questioned: Always 4+ of initial blue tiles. The significance of the four spots is
   that they are the only place on the board that allows building a blue
   monument. Two starting temples are very close to these four spaces.
User refinement for this re-run: reward both blue tile placement and blue monument build moves; check the current root hand for >=4 blue tiles.

Data: `analyze/ai_games_T20_bluespots_refined.jsonl`

Original log row: `diff -0.060 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 502/1000, MMnew 510/1000; winrate diff +0.008 (approx 95%CI ±0.044); avg_score MMold 5.16, MMnew 5.16

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T21 — Refined kingdom-touch reward (+500 soft bonus)

What we were testing: +500 on legal root PLACE_TILE moves by me when the destination touches at least two orthogonally adjacent tiles that belong to the same kingdom. Touched tile colors do not matter. This is a simple adjacency pattern only; no actual catastrophe articulation analysis is performed. All qualifying moves get the bonus; no legality change and no penalty elsewhere.

User intuition (exact text, AI_TODO_LIST.md): Avoid creating single-file lines of three tiles
User refinement: placing a tile that touches two others orthogonally is safer than placing one that touches only one tile, so reward the two-touch placement when the touched tiles are in the same kingdom.

Corrected retest note: the old implementation was an unconditional -500 penalty for same-color three-tile chains, was not active in current source, and did not match this refined strategy. This retest used a fresh MMnew-only root hook; debug confirmed the bonus fired.

Data: `analyze/ai_games_T21_kingdomtouch.jsonl`

Original log row: `diff +0.145 ±0.097 — significant (CI excludes 0)` | `KEEP` (old/wrong implementation only)

Revised result: wins MMold 503/1000, MMnew 507/1000; winrate diff +0.004 (approx 95%CI ±0.044); avg_score MMold 5.11, MMnew 5.16

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T22 — Refined end-of-turn red gap penalty (-1000 soft penalty)

What we were testing: -1000 on legal root PLACE_TILE moves by me that use a red tile, end my turn, and create an empty legal leader gap orthogonally between the placed red tile and another red tile, when the placed red tile becomes part of a kingdom that already contains one of my leaders (any color). "Ends my turn" means the post-move game state is still WAIT_ACTION but the action dynasty is no longer mine. The gap is any empty non-river space orthogonally adjacent to the placed red tile and also orthogonally adjacent to another red tile on the board; it must not join two kingdoms. Flat -1000 once per qualifying move; no legality change.

User intuition (exact text, AI_TODO_LIST.md): Avoid creating open places on the board allowing opponent leaders
    to be placed touching ≥ 2 temples at the end of your turn
User refinement: apply only to an action that ends the turn; disincentive placing a red tile orthogonal to another red tile with an empty space between them, forming a spot where a leader could drop in for two support; only when the red tile becomes part of a kingdom in which the player already has a leader. Trial requested at -1000.

Data: `analyze/ai_games_T22_redgap.jsonl`

Original log row: `diff +0.045 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old approximation only)

Revised result: wins MMold 508/1000, MMnew 500/1000; winrate diff -0.008 (approx 95%CI ±0.044); avg_score MMold 5.11, MMnew 5.14

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T23 — Refined vacated-leader-spot fill (+500 soft bonus)

What we were testing: +500 on my next action when I fill the spot vacated by an opponent leader I just removed in a conflict. The filled move may be a leader placement or a tile placement at that exact location. Only conflict wins create the opportunity; orphan removals do not. The vacated location is remembered from the actual conflict resolution (an opponent leader disappears while a conflict is active), and the bonus applies only to my immediately following action. If another player acts first, or I use the action without filling, the opportunity is cleared. Multiple displaced spots allow any matching spot with a flat +500 once. No legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Prefer filling vacated spots of leaders following an internal
    conflict
User refinement: after displacing an opponent leader, fill the empty spot with either one of my leaders or a tile; this prevents opponents from placing their leaders in that likely well-supported spot. Trial requested at +500.

Corrected trial note: the old T23 implementation rewarded leader placements when that leader was not on the board, which was unrelated to the stated intuition and was not active in current source. This retest added a fresh MMnew-only root hook; debug confirmed the spot was recorded and the bonus fired.

Data: `analyze/ai_games_T23_fillvacated.jsonl`

Original log row: `diff +0.030 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old/wrong implementation only)

Revised result: wins MMold 499/1000, MMnew 512/1000; winrate diff +0.013 (approx 95%CI ±0.044); avg_score MMold 5.16, MMnew 5.14

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T24 — Refined leader-kingdom placement reward (+1000 soft bonus)

What we were testing: +1000 on legal root POSITION_LEADER moves by me when the destination joins a kingdom that already contains another of my leaders (any color). The leader being placed or repositioned itself is excluded from the "another leader" check. Flat +1000 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Keeping all your leaders close to each other in one kingdom seems
   most efficient
User refinement: reward placing a leader into a kingdom where an existing leader of mine is already present; this keeps all leaders together in one kingdom and avoids awkward side effects. Trial requested at +1000.

Corrected trial note: the old T24 implementation was an adjacency-based LeaderEval clustering bonus, which was not active in current source and did not match the refined placement reward. This retest added a fresh MMnew-only root hook; debug confirmed the bonus fired.

Data: `analyze/ai_games_T24_leaderkingdom.jsonl`

Original log row: `diff -0.005 ±0.098 — inconclusive` | `REMOVED — inconclusive` (old implementation only)

Revised result (+1000): wins MMold 543/1000, MMnew 465/1000; winrate diff -0.078 (approx 95%CI ±0.044); avg_score MMold 5.16, MMnew 5.04

+500 rerun: same logic with the bonus halved to +500, only 200 games. Wins MMold 92/200, MMnew 109/200; winrate diff +0.085 (approx 95%CI ±0.098); avg_score MMold 5.19, MMnew 5.25.

+500 fresh full run: because extending the 200-game run would introduce optional-stopping bias, we ran a fresh 1000 games at +500 and judged it on its own. Wins MMold 488/1000, MMnew 521/1000; winrate diff +0.033 (approx 95%CI ±0.044); avg_score MMold 5.19, MMnew 5.19. The earlier +0.085 result did not replicate.

Revised verdict: REMOVE the new heuristic (regression at +1000; inconclusive at +500 in both the 200-game and the fresh 1000-game runs; neither exceeds the CI margin in favor of keeping it)

## T25 — Refined catastrophe-on-opponent-support reward (equivalent to T18; not re-run)

What was requested: +500 to a root catastrophe placed on a red tile that supports another player's leader, where that leader has at least three red tiles supporting it. Trial setup was 1000 games at actionDepth 2.

Why it was not run: a leader has at most 4 orthogonal neighbours, so "at least three red tiles" is the same as T18's "exactly 3 or 4". T18 already tested this rule at +500 over 1000 games at actionDepth 2, including the guard that the target red tile must not also support one of my leaders. It regressed.

User intuition (exact text, AI_TODO_LIST.md): "A catastrophe cutting a kingdom to help internal/external
   conflicts"

Data: `analyze/ai_games_T18_redsupport.jsonl` (T18, same rule)

Original old-T25 log row: `diff +0.040 ±0.098 — inconclusive` | `REMOVED — inconclusive` (older, broader rule: any catastrophe when any leader had >=3 adjacent red tiles)

T18 result: wins MMold 533/1000, MMnew 476/1000; winrate diff -0.057 (approx 95%CI ±0.044); avg_score MMold 5.19, MMnew 5.12

Revised verdict: NOT RE-RUN (duplicate of T18). T18's regression is treated as the answer.

## T26 — Refined river-adjacency reward (+500 soft bonus)

What we were testing: +500 on legal root moves by me when the destination is orthogonally adjacent to a water (river) space. Qualifying moves are red-sphere PLACE_TILE moves and any POSITION_LEADER move. Flat +500 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Prefer placing temple tiles and leaders next to river spaces

Data: `analyze/ai_games_T26_river_full.jsonl`

Original log row (old n=200 implementation): `diff -0.025 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result (+500): wins MMold 500/1000, MMnew 512/1000; winrate diff +0.012 (approx 95%CI ±0.044); avg_score MMold 5.00, MMnew 5.00

+1000 rerun: identical logic with the bonus doubled to +1000, fresh 1000 games. Wins MMold 575/1000, MMnew 436/1000; winrate diff -0.139 (approx 95%CI ±0.043); avg_score MMold 4.99, MMnew 4.84.

Revised verdict: REMOVE the new heuristic (inconclusive at +500; clear regression at +1000)

## T27 — Refined reserve-leader disincentive (-500 soft penalty)

What we were testing: -500 on legal root POSITION_LEADER moves by me that place a leader from my hand while the bag still holds at least 90 tiles (the established post-deal early-game threshold). The penalty applies only when exactly one of my leaders is currently off the board, so the move would leave none in reserve. No penalty when two or more leaders are off the board; no penalty for repositioning a leader already on the board (the reserve is unchanged). Leader color does not matter. Flat -500 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Prefer keeping ≥ 1 leader off the board early game (>75% tiles
    left)
User refinement: only penalize when I have exactly one leader off the board so the placement would empty the reserve; no penalty if I still have at least two off the board; any leader color.

Data: `analyze/ai_games_T27_reserve.jsonl`

Original log row (old n=200 implementation): `diff -0.015 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 499/1000, MMnew 511/1000; winrate diff +0.012 (approx 95%CI ±0.044); avg_score MMold 5.15, MMnew 5.18

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T28 — Refined early swap-tiles disincentive (-500 soft penalty)

What we were testing: -500 on legal root SWAP_TILES action moves by me while the bag still holds at least 90 tiles (the established post-deal early-game threshold). Flat -500 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Never trade tiles until late game (<75%)

Data: `analyze/ai_games_T28_notrade.jsonl`

Original log row (old n=200 implementation): `diff +0.015 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 506/1000, MMnew 514/1000; winrate diff +0.008 (approx 95%CI ±0.044); avg_score MMold 5.09, MMnew 5.13

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T29 — Refined late-game catastrophe incentive (+1000 soft bonus)

What we were testing: +1000 on legal root CATASTROPHE moves by me when the bag still holds at most 25% of the post-deal starting count (≤29 tiles out of the 119-tile post-deal bag, i.e. the late-game threshold). Flat +1000 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): In late game (<75% left), prefer playing catastrophes

Data: `analyze/ai_games_T29_latecats.jsonl`

Original log row (old T29 −500, n=200): `diff -0.090 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 501/1000, MMnew 506/1000; winrate diff +0.005 (approx 95%CI ±0.044); avg_score MMold 5.19, MMnew 5.15

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin; earlier −0.090 penalty also did not replicate as a positive)

## T30 — Refined monument-color precondition (-1000 soft penalty)

What we were testing: -1000 on legal root BUILD_MONUMENT moves by me when the kingdom where the monument is built has fewer than 7 tiles of the monument's primary color (i.e., after removing the 4 monument tiles, fewer than 3 of that color would remain). The aim is to avoid building a monument when it would leave a kingdom vulnerable to external conflict in that color. Flat -1000 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Never build a monument unless you have 3 other tiles of the
    same color as the four tiles converted to a monument
User refinement: check the kingdom's count of the monument's primary color before building; if fewer than 7 total (so <3 remain after monument), apply -1000 penalty.

Data: `analyze/ai_games_T30_monument.jsonl`

Original log row (old n=200 implementation, T30 intuition #22): `diff +0.000 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 498/1000, MMnew 507/1000; winrate diff +0.009 (approx 95%CI ±0.044); avg_score MMold 5.13, MMnew 5.12

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T31 — Refined monument-building incentive (+500 soft bonus)

What we were testing: +500 on legal root BUILD_MONUMENT moves by me. Flat +500 once; no legality change and no deeper-search changes.

User intuition (exact text, AI_TODO_LIST.md): Prefer building monuments as quickly as possible

Data: `analyze/ai_games_T31_monuments.jsonl`

Original log row (old n=200 implementation): `diff +0.010 ±0.098 — inconclusive` | `REMOVED — inconclusive`

Revised result: wins MMold 504/1000, MMnew 505/1000; winrate diff +0.001 (approx 95%CI ±0.044); avg_score MMold 5.14, MMnew 5.16

Revised verdict: REMOVE the new heuristic (inconclusive; |diff| < CI margin)

## T32 — Combined T23+T26+T27 (independent soft bonuses)

What we were testing: all three prior heuristics enabled together with their original formulations and weights, each computed independently and summed:
- T23: +500 for my next action when it fills the spot of an opponent leader I just removed in a conflict (leader or tile at that exact location; the opportunity expires after that action).
- T26: +500 for a red tile placement or any leader placement adjacent to a water space.
- T27: −500 for placing my last off-board leader from hand while the bag holds at least 90 tiles (exactly one leader off board).
No legality changes and no deeper-search changes; all three were on for MMnew and off for MMold.

User intuition: “Run a new Trial 32 that combines T23, T26 and T27. 1000 games. Action Depth 2. Use original weights.”

Implementation note: T23 uses its original conflict-resolution tracking, not a root-search approximation; debug confirmed all three bonuses fired (T23: 347 spots / 275 hits; T26: 9872 hits; T27: 1571 hits in 10 games).

Data: `analyze/ai_games_T32_combined.jsonl`

Result: wins MMold 537/1000, MMnew 479/1000; winrate diff -0.058 (approx 95%CI ±0.044); avg_score MMold 5.04, MMnew 4.94

Verdict: REMOVE the combined heuristic set (regression; old wins by margin)
