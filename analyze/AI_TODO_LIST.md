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

1. **"Keeping all your leaders close to each other in one kingdom seems most
   efficient."** — Nothing in the heuristics *explicitly* values leader clustering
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

2. **"A catastrophe cutting a kingdom to help internal/external conflicts."** —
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
|---|---|---|---|
| T1 | Binomial assumed-support probabilities (MultiMaxAI:1285) | 14/200 (7.0%, ±3.5pp) vs 186/200 (93.0%, ±3.5pp); diff -0.86 ±0.05 | **REMOVE** (regression) |
| T2 | Leader clustering ("leaders in one kingdom are efficient") | diff +0.03 ±0.10 (inconclusive) | **REMOVE** (inconclusive) |
| T3 | Pre-score root moves (MultiMaxAI:1003) | diff -0.005 ±0.10 (inconclusive) | **REMOVE** (inconclusive) |

All three removed (clean stock behavior; data in `analyze/ai_games_T{1,2,3}_*.jsonl`,
analysis in `analyze_MMvsMM.py`).

## User intuition heuristic candidates (untested, tentative)

Grouped by mechanism.  All off by default (`newHeuristics`-gated where a
flag is added).  Data via MMvsMM trials when someone picks one.

### Hand-shape / spend-oriented
1. **Prefer a hand with a majority of tiles in one color.** — `HandEval`:
   bonus ∝ max-color count in hand (hand is a "spend" asset; VPEval already
   rewards VP efficiency — this rewards the *resource*).
2. **Unless victory is assured, spend max tiles in conflicts.** — don't
   save tiles for the end; go all-in on conflicts when losing (commit
   resource to conflict resolution).
3. **Prefer plays that score tiles for your lowest-count color.** —
   `VPEval` rewards VP-efficiency post-hoc; this biases *placements* toward
   the lowest sphere's leader — stronger "drain the weak sphere" policy.
4. **Prefer moves with multiple effects** (score + leader reposition etc.) —
   hard: needs move-effect analysis; skip initially or score via "move
   touches >=2 features" in the evaluators.

### Conflict / war preferences
5. **Prefer attacks with your leader when you have ≥ +3 advantage.** —
   internal-conflict generation bias when ahead.
6. **Never initiate a conflict unless you have a +3 advantage.** —
   conflict initiation penalty vs advantage; related to 5 — pick ONE.
7. **Early game, with 3 temple (red) tiles in hand, prefer starting an
   internal conflict with a green leader.** — HandEval: "3 red tiles +
   green leader → start internal conflict".
8. **Early game, with 3 black or 3 green tiles in hand, prefer placing
   tiles near an opposing leader of the same color** (to trigger external
   conflict). — reversed bait idea; needs "same-color leader in hand".
9. **Prefer using catastrophe if an opponent adds >2 temples next to a
   leader** — the user's own intuition; the ExtConflictModule TODO
   (#3 above) is the mechanics area.
10. **Avoid external conflicts early game.** — downside of 2/8 above.

### Monroe/development opening patterns (user's patterns — no single
consistent rule yet, they say decide)
11. **Black + green leaders on neighboring edge (right angles) of a temple,
    turn 2: add the temple between them → 2x2 unit.** — pattern:
    open up temple sites when you have the two leaders.
12. **Prefer first-move leader placement at C6, J6, K11, G9; avoid corner
    temples B2, B16, H2, I15.** — opening-spot bias (statistically: do any of
    these spaces correlate with win rate? testable via states data!) — note:
    the user said "don't make this a rule; maybe do this 75% of the time"
    for #11.
13. **Prefer placing your merchant (green) leader close to two treasures.**
    — leader-position bias near treasures (`LeaderEval` treasureSupport
    exists; extend for "2+ treasures").
14. **If starting with 4 blue tiles, prefer building a blue monument at
    D15,D16,E14,E16.** — specific pattern, low frequency, hard to test.
15. **Avoid creating single-file lines of three tiles.** — connectivity
    pattern: penalty for 3-in-a-row in the same color/direction.
16. **Avoid creating open places allowing opponent leaders to be placed
    touching ≥ 2 temples at end of your turn.** — defensive: count board
    spaces where opponent leader could complete temple contact; penalty.
17. **Prefer filling vacated spots of leaders following an internal
    conflict.** — opportunism after conflict resolution.

### Tempo / tempo + spacing
18. **Prefer keeping at least one leader off the board early (>75% tiles
    left).** —development-pacing: don't lose leaders early.
19. **Prefer placing temple tiles and leaders next to river spaces.** —
    terrain-adjacency bias (board.getAdjacentSpaces with isWater()).
20. **Prefer filling vacated spots of leaders following an internal
    conflict.** (dup — see 17; skip).
21. **Never trade tiles until late game (<75%).** — swap-move pacing:
    BetterMoveGenerator:186 unseeded random space — related; easy trial.
22. **In late game (<75%), prefer playing catastrophes.** — HandEval:
    scale catastrophe use late game.
23. **Prefer placing your merchant leader close to two treasures** (dup 13).
24. **Never build a monument unless you have three other tiles of the
    same color as the four tiles being converted to a monument.** —
    monument precondition: 3 of the 2x2-block's tiles are your color.

### Clarifying questions for the user (low priority — ask after finishing the files)
- **#11:** user said "maybe do this 75% of the time" — clarify: always prefer,
  but skip when ? (e.g.,opponent has a better option?). Or is it noise?
- **#2:** "Unless victory is assured" — who's "your" winner? The score lead?
  (define "assured" as predicted win rate > 80%?)
- **#4:** "more than one effect" — clarify: define effect classes (scored
  tile, leader moved, conflict triggered, VP change...).
- **#5/#6:** "≥ +3 advantage for your leader" — advantage measured how?
  (conflict support advantage score delta? VP differential?)
- **#14:** "If starting with four farmer (blue) tiles" — always, or 4+ of
  your starting 5-8? Prefer D15,D16,E14,E16 — anything special about it?
- **#18/#17 overlap** — same idea, two framings; keep one.
- **#10/#2 overlap** — both "avoid conflicts early" — same trial; combine.

## Remaining un-tried "other heuristic ideas" (from earlier TODO scan)

- MultiMaxAI:1003 (pre-score root moves) — TRIED (T3), removed.
- BetterMoveGenerator:186 — pick a random space (unseeded), sigh — UI
  plcher for swap-move generation, pick `spaces.elementAt(0)` — trivial
  side effect, trial (200 games ≈ 20s).
- BetterMoveGenerator:208 — fix `KingdomPair` hashCode (returns 0);
  hashSet/hashMap usage — check callers first.
- LegalMoveGenerator:284 — leader-move generation optimization.
- ExtConflictModule:736 — DEAD CODE (no callers); the TODO is moot — note it.
