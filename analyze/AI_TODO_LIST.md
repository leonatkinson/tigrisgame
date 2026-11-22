# AI TODO List — from source comments (as of commit 8654aba)

Possible improvement ideas lifted directly from comments in `src/com/tigrisgame/ai/`.

## Evaluation improvements (heuristics)

- **Monument opportunity / "blocked monument" factor** — `MonumentEval.java:57-58`:
  "assumes monuments are already built! to make this good, need to evaluate building
  monuments." — the user's question.  Add e.g. a per-player score for *opportunities to
  build* a monument next turn (opponent leader adjacent to a partially-built 2×2 block
  around it), or a weight for your own blocking of such opportunities.
- **Catastrophe-over-tile blocking** — `BetterMoveGenerator.java:244`: cat-over-tile moves
  note "some amount of use that a catastrophe can do — blocking (i.e. prevent a monument
  from being built, or build a wall)"; no static weight exists yet.  Connects to the above.
- `MonumentEval.java:72` — "would be better to grab something like board.getMonumentSpaces
  but that isn't implemented, so we do an extra 6 * O(spaces)" — the board lacks a monument-
  site accessor; any blocked-monument heuristic needs one (or the LegalMoveGenerator
  mechanics, which use `lastSpace`/`getUpperLeftSpace`).

## Search improvements (MultiMaxAI / MiniMaxAI)

- `MultiMaxAI.java:1003` — "pre-score the moves based on some algorithm, BEFORE you copy
  the game, apply the move, and statically evaluate the new position" — move ordering for
  search efficiency (may help any depth).
- `MultiMaxAI.java:1285`, `MiniMaxAI.java:1409` — "TODO: BINOMIAL DISTRIBUTION. (maybe whip
  out SAMPLING PROBS)" — `assignProbability()` uses a uniform approximation for assumed
  opponent support; a binomial model would be more accurate.
- `ExtConflictModule.java:736` — "TODO add other tables / and adjust probability upwards!!"
  — missing conflict-probability tables in the external conflict module.
- `CraigAI.java:495` — "TODO.. replace this with the more sophisticated prob measure." —
  conflict assume-node probabilities in CraigAI are uniform.
- `CraigAI.java:524` — "TODO: how 'bout a slightly more accurate method of calculating this."
  — conflict support probability in CraigAI.

## Move-generation

- `BetterMoveGenerator.java:186` — "TODO: pick a random space, hopefully with a settable
  random number seed." — some swap/move move generation picks from multiple spaces
  deterministically; seeded randomization would be nicer.
- `BetterMoveGenerator.java:208` — "TODO. fix hashcode and equals on Kingdom1 and Kingdom2"
  — `KingdomPair.hashCode()` returns 0; with distinct hashes you get faster/more accurate
  hash usage (perf bug in `BetterMoveGenerator`).

## Fundamental / structural

- `CraigAI` — `chooseMove()`: "in future, do true A-B search." — CraigAI currently uses
  plain expectimax-style evaluation with a think-time budget, no minimax tree.
- `LegalMoveGenerator.java:284` — "one way to improve (fix) this is to put the spheres loop
  on the outside" — `getLeaderMoves()` perf optimization.
- `CraigAI.java:855` — "TODO... remove from here and refactor to use from util package." —
  `binomialCoefficient`/`factoral` live in CraigAI instead of a util package.

## Likely next steps if any are picked

1. The monument-blocking factor (user's question) — doable in `LeaderEval`/`MonumentEval`
   (static), or deeper via `actionDepth` on MultiMaxAI/MiniMaxAI (MiniMaxAI depth ≥ 2 sees
   the opponent's next action).
2. Binomial conflict probabilities in `assignProbability` (MultiMaxAI/MiniMaxAI) — clean
   win-rate improvement if measured against Part A2 data.
3. Move ordering pre-scoring (MultiMaxAI:1003) — cheap perf gain for deeper searches.

Data for measuring these lives in `analyze/` (games + decision states).
