# AI TODO List — refined (MultiMaxAI + shared; Craig & MiniMax excluded)

Items below are improvements hinted at in `src/com/tigrisgame/ai/` comments.
Craig/MiniMax items are excluded (opted out of).

## MultiMaxAI-specific

1. **Pre-score root moves before expanding** — `MultiMaxAI.java:1003`:
   "TODO. pre-score the moves based on some algorithm — this is what you know
   from the generation algorithm, BEFORE you copy the game, apply the move,
   and statically evaulate the new position." — cheap move ordering for search.

2. **Binomial distribution for assumed support probabilities** —
   `MultiMaxAI.java:1285`: "TODO: BINOMIAL DISTRIBUTION. (maybe whip out
   SAMPLING PROBS)" — `assignProbability()` uses a uniform approximation for
   assumed opponent support; a binomial model would be more accurate.

3. **Conflict probability tables** — `ExtConflictModule.java:736`:
   "TODO add other tables and adjust probability upwards!!" — missing tables in
   the external-conflict probability model (`DrawProbTable` exists, more are wanted).

## Shared (also used by Craig/MM — good for MM)

4. **Random space choice with seed** — `BetterMoveGenerator.java:186`: "TODO:
   pick a random space, hopefully with a settable random number seed" — swap/assume
   space picking is not seeded; minor.

5. **Fix `KingdomPair.hashCode()`** — `BetterMoveGenerator.java:208`: hashCode
   returns 0; with real hashes you get faster/correct hash behavior
   (perf issue in the search structures).

6. **Leader-move generation optimization** — `LegalMoveGenerator.java:284`:
   "one way to improve (fix) this is to put the spheres loop on the outside..." —
   `getLeaderMoves()` perf; benefits MM's leader-move expansion.

## Excluded (Craig/MiniMax — opted out)

- `CraigAI.java:495, 524, 855`; CraigAI's "in future, do true A-B search" note.
- `MiniMaxAI.java:1409` (binomial distribution).

---

## Notes on your two intuitions (vs. the code — neither is explicit today)

1. ~~Keeping all your leaders close to each other in one kingdom seems
   most efficient~~ **Tried (T24 refined retest): removed — regression
   at +1000 (-0.078 ±0.044; n=1000 actionDepth=2), inconclusive at
   +500 in both a 200-game run (+0.085 ±0.098) and a fresh 1000-game
   run (+0.033 ±0.044).** Reward for placing a leader into a
   kingdom where another of my leaders already exists; old
   adjacency-based implementation was unrelated/inactive. — Nothing in the heuristics *explicitly* values leader clustering
   or "one kingdom, many of my leaders". What exists:
   - `LeaderEval` — per leader on board: `leaderScore` (having a leader down) +
     `supportScore * adjacent red tiles` + `treasureScore * treasure-on-leader` +
     `potentialScore * empty adjacent land`. So leaders near other pieces get
     some credit — vaguely aligned, but it's about support/potential, not
     co-location of multiple leaders.
   - `VPEval` — rewards *VP efficiency* (lower-sphere concentration; its header
     NOTES in `VPEval.java` describe the "efficiency" model — more of the
     opposite of "concentrate my leaders").
   - `MonumentEval` — values *built* monuments (2×2 blocks around the last tile).
   A new factor in `LeaderEval` (e.g., "N of my leaders are in the same kingdom",
   from `Board.getLeaderSpaces`) would be a direct implementation of this.

2. ~~"A catastrophe cutting a kingdom to help internal/external
   conflicts"~~ **Tried (T25): removed — inconclusive (+0.040 ±0.098).**
   Refined T25 (catastrophe on a red support tile of an opponent leader
   with >=3 red supports) is equivalent to T18, since a leader has at
   most 4 orthogonal neighbours; T18 already regressed at +500 over
   1000 games (-0.057 ±0.044). Per user decision, the duplicate was not
   re-run. —
   ExtConflictModule models external-conflict probability tables (TODO #3 above),
   but the specific "catastrophe as a kingdom-cutting tool for internal or
   external conflicts" is not a static-eval concept today: the AIs score
   *outcomes* of moves (tiles, leaders, VP, monuments, treasures). Cat-over-tile
   moves exist (`BetterMoveGenerator.getCatOverTileMoves`) and the comment at
   `BetterMoveGenerator.java:244` notes blocking use, but they are not scored.
   A static factor could count "opponent leaders adjacent to a territory where a
   catastrophe of color X would cut" — the mechanics are in `ExtConflictModule`
   (external) and `Rules` (internal conflicts via leader meetings).

## Part C completed — trial summary

| # | Heuristic | Result (new vs old) | Verdict |
|---|---|-----------|---------|
| T1 | Binomial assumed-support probabilities (MultiMaxAI:1285) | 14/200 (7.0%, ±3.5pp) vs 186/200 (93.0%, ±3.5pp); diff -0.86 ±0.05 | **REMOVE** (regression) |
| T2 | Leader clustering ("leaders in one kingdom are efficient") | diff +0.03 ±0.10 (inconclusive) | **REMOVE** (inconclusive) |
| T3 | Pre-score root moves (MultiMaxAI:1003) | diff -0.005 ±0.10 (inconclusive) | **REMOVE** (inconclusive) |

All three removed (stock behavior restored; data in `analyze/ai_games_T{1,2,3}_*.jsonl`, analysis via `analyze_MMvsMM.py`).

## User intuition heuristic candidates (untested, tentative)

Grouped by mechanism.  All off by default; each needs a trial (200 games, ~20 s) when someone picks one.

### Hand-shape / spend
1. ~~Prefer a hand with a majority of tiles in one color~~ **Tried (T7): removed — regression (see trial log).** — `HandEval`:
   bonus ∝ max-color count in hand (a "spend-first" asset; VPEval already
   rewards VP-efficiency post-hoc — this biases the *resource* instead).
2. ~~Unless victory is assured, spend max tiles in conflicts~~ **Tried (T8 refined): kept permanent + default-on — maximum legal support on attack +500; diff +0.324 ±0.041; n=1000 actionDepth=2.** —
   own known support-color tiles; attacker only; no change to opponent hidden-support guessing.
3. ~~Prefer plays that score tiles for your lowest-count color~~ **Tried (T9 refined): removed — inconclusive (+0.016 ±0.044; n=1000 actionDepth=2).** — +500 for any legal move scoring current per-color VP for a pre-move lowest-tied color; no bonus if all tied.
4. ~~Prefer moves with multiple effects~~ **Tried (T10): removed — inconclusive (see trial log).** — (scored tile + leader reposition
   etc.) — needs effect analysis; skip initially or score via "touches ≥ 2
   features" in the evaluators.

### Conflict preferences
5. ~~Prefer attacks with your leader when you have ≥ +3 advantage~~ **Tried (T11): removed — inconclusive (see trial log).** —
   internal-conflict generation bias when ahead (user's "we have an
   advantage" — define: what +3? VP diff? support diff? ask).
6. ~~Never initiate a conflict unless you have a +3 advantage~~ **Tried (T12 refined): removed — regression (-0.092 ±0.044; n=1000 actionDepth=2).** — soft -500 when known support advantage < +3; no hidden opponent support guessing; no legality change.
7. ~~Early game (>75% tiles left in bag), 3 temple (red) tiles in hand →
   start internal conflict with a green leader~~ **Tried (T16 refined): removed —
   inconclusive (-0.015 ±0.044; n=1000 actionDepth=2).** +500 for root green placement starting an internal conflict with my green as attacker; bag >=90, >=3 red in hand, and my new board support + red hand must strictly exceed defender board support.
8. ~~Early game, 3 black or 3 green tiles in hand → place tiles near an
   opposing leader of the same color~~ **Tried (T17): removed —
   inconclusive (+0.025 ±0.098).**
9. ~~Prefer using catastrophe if an opponent adds >2 temples next to a leader~~ **Tried (T18 refined): removed — regression (-0.057 ±0.044; n=1000 actionDepth=2).** +500 for catastrophe on a red tile adjacent to an opponent leader with 3 or 4 adjacent red tiles, provided the tile does not also support one of my leaders.
10. ~~Avoid external conflicts early game~~ **Tried (T19 refined corrected): removed — inconclusive at both -500 (+0.026 ±0.044) and -1000 (-0.001 ±0.044; n=1000 actionDepth=2).** Original implementation was wrong; fresh penalty for root leader placement causing an internal conflict against a same-color opponent leader while bag >=90; all qualifying placements/repositions penalized.

### Opening patterns (user's "distinct patterns")
11. ~~Black + green leaders on neighboring edge (right angles) of a temple,
    turn 2: add the temple between them → 2x2 unit~~ **Tried (T13 refined corrected rerun): removed —
    inconclusive (diff -0.017 ±0.044; n=1000 actionDepth=2).** Three independent +1000 soft incentives: black leader first action, green leader right-angle next to a red treasure temple second action, red tile in the open space touching both leaders on first action of second turn; all three confirmed firing; earlier run invalid due to root/leader-lookup bugs.
12. ~~Prefer first-move leader placement at C6, J6, K11, G9; avoid corner
    temples B2, B16, H2, I15~~ **Tried (T14 refined): removed — inconclusive
    (+0.030 ±0.044; n=1000 actionDepth=2).** +500 for first-two-action leader placements not adjacent to a must-take corner treasure temple; all leader colors; orthogonal adjacency; any corner adjacency blocks the bonus.
13. ~~Prefer merchant (green) leader close to two treasures~~ **Tried (T15 refined): removed — regression (-0.049 ±0.044; n=1000 actionDepth=2).** +500 for green placement into a treasure kingdom with an empty-land path from its boundary to another treasure kingdom with at most four empty squares between; any other kingdom and any treasure qualify.
14. ~~Starting with 4 blue tiles: prefer blue monument at D15,D16,E14,E16~~
    **Tried (T20 refined re-run): removed — inconclusive (+0.008 ±0.044; n=1000 actionDepth=2).** +500 for blue tile placement or blue monument build at D15/D16/E14/E16 with >=4 blue tiles in current root hand.

### Connectivity / defense / pacing
15. ~~Avoid creating single-file lines of three tiles~~ **Tried (T21 refined retest): removed — inconclusive (+0.004 ±0.044; n=1000 actionDepth=2).** Old -500 same-color chain penalty was wrong/inactive; fresh +500 for root tile placement touching at least two orthogonal tiles in the same kingdom, any tile colors.
16. ~~Avoid creating open places on the board allowing opponent leaders
    to be placed touching ≥ 2 temples at the end of your turn~~ **Tried
    (T22 refined retest): removed — inconclusive (-0.008 ±0.044;
    n=1000 actionDepth=2).** -1000 for an end-of-turn red tile placement
    that leaves an empty legal leader gap between two red tiles in a
    kingdom containing one of my leaders.
17. ~~Prefer filling vacated spots of leaders following an internal
    conflict~~ **Tried (T23 refined retest): removed — inconclusive
    (+0.013 ±0.044; n=1000 actionDepth=2).** +500 for my next action
    placing a leader or tile in a spot vacated by an opponent leader I
    just removed in a conflict; opportunity expires after that action.
    Old implementation was unrelated/inactive.
18. ~~Prefer placing temple tiles and leaders next to river spaces~~
    **Tried (T26 refined retest): removed — inconclusive at +500
    (+0.012 ±0.044; n=1000 actionDepth=2), regression at +1000
    (-0.139 ±0.043; n=1000).** +500/+1000 for a root red tile
    placement or any leader placement adjacent to a water space. — terrain
    adjacency (`Space.isWater()`).
19. ~~Prefer keeping ≥ 1 leader off the board early game (>75% tiles
    left)~~ **Tried (T27 refined retest): removed — inconclusive
    (+0.012 ±0.044; n=1000 actionDepth=2).** -500 to place my last
    off-board leader while the bag has >=90 tiles; no penalty with >=2
    leaders off the board or for repositioning an on-board leader. —
    development pacing.
20. ~~Never trade tiles until late game (<75%)~~ **Tried (T28
    refined retest): removed — inconclusive (+0.008 ±0.044; n=1000
    actionDepth=2).** -500 to swap-tiles moves while the bag has >=90
    tiles. — swap pacing; related
    to BetterMoveGenerator:186.
21. ~~In late game (<75% left), prefer playing catastrophes~~ **Tried (T29 refined retest): removed — inconclusive (+0.005 ±0.044; n=1000 actionDepth=2).** +1000 root catastrophe when the bag has ≤29 tiles (≈25% post-deal); old T29 ran −500 over n=200 with diff −0.090 ±0.098 (regression); neither effect is demonstrated.
   HandEval scaling.
22. ~~Never build a monument unless you have 3 other tiles of the
    same color as the four tiles converted to a monument~~ **Tried (T30
    refined retest): removed — inconclusive (+0.009 ±0.044; n=1000
    actionDepth=2).** -1000 for root monument build when the kingdom
    would have fewer than 7 tiles of the monument's primary color (so
    <3 remain after monument). — monument precondition.
23. ~~Prefer building monuments as quickly as possible~~ **Tried (T31 refined retest): removed — inconclusive (+0.001 ±0.044; n=1000 actionDepth=2).** — BUILD_MONUMENT
    moves get a bonus when the heuristic is enabled.
24. **Combined T23+T26+T27 (T32): removed — regression (-0.058 ±0.044; n=1000 actionDepth=2).** All three independent soft bonuses active together with their original weights: T23 +500 vacate-spot fill, T26 +500 water adjacency, T27 -500 reserve-leader disincentive. Combined effect was worse than baseline; all three reverted.

## Remaining un-tried "other heuristic ideas" (from earlier TODO scan)

- ~~BetterMoveGenerator:186 (random space selection)~~ **Tried (T4, T5): removed.** (See trial log — no observable difference.)
- ~~BetterMoveGenerator:208~~ **Tried (T5): removed — diff +7.0 ms (≈1.7 SE), inconclusive.**
- ~~LegalMoveGenerator:284~~ **Tried (T6): removed — no evidence (diff +0.5 ms, SE ~4.1).**
- **ExtConflictModule:736** — dead code (no callers) — the TODO is moot;
  the mechanics ARE in `ExtConflictModule` if someone wants to reanimate it.

## Clarifications from the user (interpretations)

1. **#2 — "unless victory is assured" (re-read):**
   *"If for this conflict, if the player's count of supporting tiles means the
   player will win regardless of any support tiles played by the opponent,
   then don't play any support. Otherwise, play at least as many support
   tiles as would be necessary to make victory in this conflict 100% if
   possible. If fewer support tiles are available, play as many as are
   available."* — implement as: when unsure of winning (player can't force a
   100%-win support count given opponent's possible support), play the
   maximum support tiles available; when the count already guarantees the
   win, play zero.
2. **#5/#6 — "+3 advantage for your leader" (re-read):**
   *"By +3 advantage, I mean that the total of support on the board and in
   the hand is at least 3 greater than the support the opponent shows on the
   board."* — measure: (my board support + my hand support of that sphere)
   − opponent board support ≥ 3.
3. **#11 — black/green leaders on temple edge → 2x2 pattern:**
   *"Always apply it when more than 75% of the starting tiles remain in the
   bag. There's no other condition that would say not to apply it."* — the
   pattern applies whenever the bag is still > 75% at decision time (game
   start-ish).
4. **#4 — multi-effect moves:** *"Score placement + causing opponent leaders
   to be removed from the board."* — effect classes to combine: (a) tile
   placed + VP scored (adjacent to my leader or 2x2 for monument), (b) my
   leaders repositioned/moved (and opponent leaders removed), (c) conflicts
   started. Bonus via "touches ≥ 2 of these".
5. **#14 — "starting with four farmer (blue) tiles":**
   *"Always 4+ of initial blue tiles. The significance of the four spots is
   that they are the only place on the board that allows building a blue
   monument. Two starting temples are very close to these four spaces."* —
   trigger: 4+ blue tiles in the initial hand; target spots: D15,D16,E14,E16
   (only blue-monument-capable sites); adjust bias toward those spaces when
   opening.
6. **#17 vs #20: "Fill vacated leader spots after internal conflict" +
   "#17 (old TODO) "Prefer filling vacated spots of leaders following an
   internal conflict."** — user: "Two separate heuristics" — keep two
   factors: (a) after an internal conflict, prefer moves placing leaders in
   vacated spots; (b) general: avoid losing leaders' spots (old #18:
   "Prefer filling vacated spots of leaders following an internal
   conflict" — actually same thing... keep one).
