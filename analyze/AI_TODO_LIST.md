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
