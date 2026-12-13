# Restoring MultiMaxAI strategy A/B testing

This document explains how to recreate the old-vs-new AI strategy testing
framework that was used during the 1.3 development work.  It assumes you
have this source tree, but **not** the git history, the old `analyze/`
folder, or any previous trial scripts.

The reusable AI-only game runner is still present:

```
src/com/tigrisgame/ai/AIDriver.java
```

The A/B-specific pieces were removed from the game code:

* `MultiMaxAI` has no trial on/off switch.
* `AIDriver` has no `MMold` / `MMnew` seat assignment.
* The old `analyze/analyze_MMvsMM.py` result analyzer is gone.

This document gives the steps and code needed to restore all three.

---

## 1. What the A/B test measures

The test compares two configurations of the same AI class:

* **MMold** — the current default MultiMaxAI behavior.
* **MMnew** — exactly the same code plus one new candidate heuristic.

Both configurations play in the *same* four-player game.  Each game has
two MMold seats and two MMnew seats, with seat parity swapped every
other game:

```
even game:  MMold-0, MMnew-1, MMold-2, MMnew-3
odd game:   MMnew-0, MMold-1, MMnew-2, MMold-3
```

This gives each configuration two seats per game and averages out seat
position.  All four seats use the same game seed, so tile order,
starting player, and all random events are identical for both
configurations.

Use one candidate heuristic per trial.  The standard trial was 1000
games at `actionDepth=2`; the running game defaults are now also
`actionDepth=2`, `trueDepth=20`, `prune=80`, and `keepProb=0.001`.

---

## 2. How AIDriver works today

`AIDriver` runs complete games without a GUI and appends one JSON object
per game to an output file.

### 2.1 Main loop

`main()` reads these system properties:

| Property | Default | Meaning |
|---|---:|---|
| `ai.games` | 10 | Number of games to run |
| `ai.seed` | current time | Base seed; game `g` uses `baseSeed + 1000000*g` |
| `ai.out` | `/tmp/opencode/ai_games.jsonl` | Game-record output; opened in append mode |
| `ai.timeoutMs` | 600000 | Per-game timeout in milliseconds |
| `ai.dumpStates` | 0 | Nonzero enables state replay/dump |
| `ai.statesOut` | `/tmp/opencode/ai_states.jsonl` | State-dump output |
| `ai.debug` | 0 | Nonzero prints periodic state/size messages |
| `ai.experiment` | empty | Seat/model selection: `MMvsC`, `MMvM`, or mixed default |
| `ai.actionDepth` | 2 | MultiMaxAI action-depth override |
| `ai.trueDepth` | 20 | MultiMaxAI true-depth override |
| `ai.prune` | 80 | MultiMaxAI candidate-cap override |

`tigris.ai.threads` is a separate property read directly by the AI
classes; the trials used `-Dtigris.ai.threads=32`.

Important: `ai.actionDepth` is an **AIDriver** property.  It is not the
GUI's `tigris.ai.actionDepth` property.  The command-line A/B protocol
used `-Dai.actionDepth=2`.

For each game, `runGame()`:

1. Creates `GameOptions(4)` and sets `opts.seed` to
   `baseSeed + 1000000L * g`.
2. Creates a `GameServerImpl` and starts a four-player game.
3. Assigns AI observers to all four seats.
4. Calls `server.startGame()`.
5. Polls the move history every 25 ms until the game state is
   `GAME_OVER` or the elapsed time exceeds `ai.timeoutMs`.

The timeout message mentions "no progress", but the current code checks
total elapsed game time.  Treat a timeout record as invalid for strategy
analysis.

### 2.2 Model selection

With no `ai.experiment`, the seats are:

```
CraigAI-0, MiniMaxAI-1, MultiMaxAI-2, CraigAI-3
```

`ai.experiment=MMvsC` alternates MultiMaxAI and CraigAI seats.
`ai.experiment=MMvM` gives every seat to MultiMaxAI.  The A/B framework
used a new value, `MMvsMM`, described below.

`makeAI()` constructs each seat's AI:

* `CraigAI`: think time 5000 ms, think action depth 2.
* `MiniMaxAI`: no-arg constructor, currently `(2, 20, 80)`.
* `MultiMaxAI`: no-arg constructor, currently `(2, 20, 80)`, then the
  `ai.actionDepth`, `ai.trueDepth`, and `ai.prune` properties are applied.

The A/B version of `makeAI()` additionally toggled the candidate
heuristic on for `MMnew` and off for `MMold`.

### 2.3 Game-record JSON

Each output line contains:

```text
{
  "game": g,
  "seed": gameSeed,
  "threadsProp": "...",
  "seats": ["..."],
  "moves": ["..."],
  "moveCount": n,
  "elapsedMs": n,
  "status": "over" | "timeout",
  "standings": [
    {
      "dynasty": 0,
      "seat": "...",
      "total": n,
      "vps": [a,b,c,d],
      "treasures": n
    }, ...
  ]
}
```

`vps` is `Player.getFinalVictoryPoints()`: the four final color scores
after treasure assignment, sorted ascending, so index 0 is the player's
lowest color score.  This is the authoritative game-ranking value.
`total` is a convenience sum of all four `vps` values plus treasures;
**do not use it to decide the winner**.  The game's displayed score is
the lowest final VP, i.e. `vps[0]`.

### 2.4 Optional state dump

With `-Dai.dumpStates=1`, after each game AIDriver replays the recorded
moves on a fresh `StandardGame` and writes one line per decision state
to `ai.statesOut`.  Each line includes the four MultiMaxAI evaluator
vectors (`evA` through `evD`), current VP, treasure counts, hand tiles,
and, on the last line, final scores.  This is for evaluator/feature work,
not needed for ordinary A/B win-rate trials.

---

## 3. Restore the MultiMaxAI candidate switch

The A/B test must change only MMnew, without maintaining two AI classes.
Add a flag and setter to `MultiMaxAI`.

### 3.1 Add the field

Near the other instance fields, add:

```java
   /** Trial flag for the A/B candidate; off = MMold behavior. */
   boolean newHeuristics = false;
```

### 3.2 Add the setter

Near `setSearchParams`, add:

```java
   public void setNewHeuristics( boolean on )
   {
      newHeuristics = on;
   }
```

All permanently accepted heuristics must remain unconditional.  Only
the candidate behavior should consult `newHeuristics`.

---

## 4. Add the candidate heuristic

The safest pattern is a helper method that returns a score adjustment
for one root move.  Most trials were root-only.  A root-only helper
should look like this:

```java
   int candidateBonus( MM_Info info, MM_Move mmMove, int lead )
   {
       // MMnew only; root only; no effect in deeper search.
       if ( !newHeuristics || info == null || info.trueDepth != 0 ||
            mmMove == null || mmMove.move == null )
           return 0;

       Move move = mmMove.move;
       // Test the move.  Return a positive bonus or negative penalty
       // for this candidate; otherwise return 0.
       return 0;
   }
```

Use `lead` as the player index and `info.mmGame.game` as the game state
**before** the candidate move is applied.  If the rule needs the state
after the move, it can be applied temporarily with `applyMove()` and
then undone with `undoMove()`, but make sure every path undoes the move.

Do not change move legality.  These trials were soft score adjustments
only.

---

## 5. Wire the candidate into both root-search paths

This is the most important implementation detail.  The root search has
two paths:

1. the ordinary sequential loop in `miniMax()`;
2. `searchRootMovesParallel()`, used when `tigris.ai.threads > 1`.

With the standard `-Dtigris.ai.threads=32`, the parallel path is the one
that normally runs.  If only the sequential loop is patched, the trial
will silently do nothing.

### 5.1 Sequential root loop

Find the block that currently looks like this:

```java
	int attackSupportBonus =
	    maxLegalAttackSupportBonus( moveArray[ii], moveArray,
					wasAttackSupport, lead );
	if ( result.score[lead] + attackSupportBonus >
	     bestResult.score[lead] ) {
	    bestResult.score = result.score.clone();
	    bestResult.score[lead] += attackSupportBonus;
	    bestResult.next = result;
	    bestResult.move = moveArray[ii].move;
	}
```

Change it to add the candidate:

```java
	int attackSupportBonus =
	    maxLegalAttackSupportBonus( moveArray[ii], moveArray,
					wasAttackSupport, lead );
	int candidate =
	    candidateBonus( info, moveArray[ii], lead );
	if ( result.score[lead] + attackSupportBonus + candidate >
	     bestResult.score[lead] ) {
	    bestResult.score = result.score.clone();
	    bestResult.score[lead] +=
		attackSupportBonus + candidate;
	    bestResult.next = result;
	    bestResult.move = moveArray[ii].move;
	}
```

### 5.2 Parallel root loop

In `searchRootMovesParallel()`, find the per-move block that currently
looks like this:

```java
			int attackSupportBonus =
			    maxLegalAttackSupportBonus(
				moveArray[ ii ], moveArray,
				wasAttackSupport, lead );
			if ( r.score[ lead ] + attackSupportBonus >
			     res.score[ lead ] ) {
			    res.score = r.score.clone();
			    res.score[ lead ] += attackSupportBonus;
			    res.move = moveArray[ ii ].move;
			    res.next = r;
			}
```

Change it to:

```java
			int attackSupportBonus =
			    maxLegalAttackSupportBonus(
				moveArray[ ii ], moveArray,
				wasAttackSupport, lead );
			int candidate =
			    candidateBonus( threadInfo,
					    moveArray[ ii ], lead );
			if ( r.score[ lead ] + attackSupportBonus +
			     candidate > res.score[ lead ] ) {
			    res.score = r.score.clone();
			    res.score[ lead ] +=
				attackSupportBonus + candidate;
			    res.move = moveArray[ ii ].move;
			    res.next = r;
			}
```

The `res.score` array must be a clone of the child score before adding
the root adjustment; otherwise the bonus leaks into sibling moves or
into the stored search result.

---

## 6. Restore MMold/MMnew in AIDriver

### 6.1 Seat assignment

In `runGame()`, inside the `for ( int ii = 0; ii < 4; ii++ )` loop,
add an `MMvsMM` branch between `MMvsC` and `MMvM`:

```java
	    } else if ( exp.equals( "MMvsMM" ) ) {
		// Two MMold and two MMnew seats per game.
		// Even games: old,new,old,new.
		// Odd games: new,old,new,old.
		boolean newSeat = ( g % 2 == 0 ) ?
		    ( ii % 2 == 1 ) : ( ii % 2 == 0 );
		model = newSeat ? "MMnew" : "MMold";
	    } else if ( exp.equals( "MMvM" ) ) {
```

The existing `MMvM` branch remains after it.  The seat names become
`MMold-0`, `MMnew-1`, etc., because the surrounding code appends
`"-" + ii`.

### 6.2 AI construction

In `makeAI()`, after the MultiMaxAI search parameters are set and
before `return ai`, add:

```java
	if ( name.equals( "MMnew" ) )
	    ai.setNewHeuristics( true );
	else if ( name.equals( "MMold" ) )
	    ai.setNewHeuristics( false );
```

`makeAI()` already falls through to MultiMaxAI for names other than
`CraigAI` and `MiniMaxAI`, so these two labels need no separate class.

---

## 7. Restore the analyzer

Create `analyze/analyze_MMvsMM.py` with the following content.  It uses
only the Python 3 standard library.

```python
#!/usr/bin/env python3
"""A/B analysis for MultiMaxAI heuristic trials (old vs new).

Reads MMvsMM JSONL.  The winner is the seat (or seats, for a joint
win) whose sorted final-VP array is lexicographically greatest.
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
    arrays = [(s["seat"], s["vps"]) for s in standings]
    if not arrays:
        return []
    best = max(arr for _, arr in arrays)
    return [seat for seat, arr in arrays if arr == best]


def analyze(path):
    games = [json.loads(line) for line in open(path) if line.strip()]
    wins = collections.Counter()
    games_for = collections.Counter()
    seat_wins = collections.Counter()
    seat_games = collections.Counter()
    score_sum = collections.Counter()
    score_n = collections.Counter()

    for game in games:
        standings = game["standings"]
        winners = set(game_winners(standings))
        for s in standings:
            config = config_of(s["seat"])
            seat_games[s["seat"]] += 1
            score_sum[config] += min(s["vps"])
            score_n[config] += 1
            if s["seat"] in winners:
                seat_wins[s["seat"]] += 1
        for config in set(config_of(s["seat"]) for s in standings):
            games_for[config] += 1
            if any(config_of(s["seat"]) == config and
                   s["seat"] in winners for s in standings):
                wins[config] += 1
    return dict(games=games, wins=wins, games_for=games_for,
                seat_wins=seat_wins, seat_games=seat_games,
                score_sum=score_sum, score_n=score_n)


def ci(w, n):
    if n == 0:
        return 0.0
    p = w / n
    return 1.96 * math.sqrt(p * (1 - p) / n)


def verdict(r):
    games_for = r["games_for"]
    wins = r["wins"]
    out = []
    n_old, w_old = games_for["MMold"], wins["MMold"]
    n_new, w_new = games_for["MMnew"], wins["MMnew"]
    out.append(f"wins: MMold {w_old}/{n_old}, MMnew {w_new}/{n_new}")
    out.append("avg_score(min final VP): MMold "
               f"{r['score_sum']['MMold']/r['score_n']['MMold']:.2f}, "
               "MMnew "
               f"{r['score_sum']['MMnew']/r['score_n']['MMnew']:.2f}")
    if n_old and n_new:
        old_rate, new_rate = w_old / n_old, w_new / n_new
        diff = new_rate - old_rate
        se = math.sqrt(old_rate * (1 - old_rate) / n_old +
                       new_rate * (1 - new_rate) / n_new)
        margin = 1.96 * se
        out.append(f"winrate diff (new - old): {diff:+.3f} "
                   f"(approx 95%CI ±{margin:.3f})")
        if diff > margin and diff > 0:
            out.append("verdict: KEEP the new heuristic "
                       "(new config wins by margin)")
        elif diff < -margin and diff < 0:
            out.append("verdict: REMOVE the new heuristic "
                       "(old wins by margin)")
        else:
            out.append("verdict: INCONCLUSIVE (|diff| < CI margin)")
    else:
        out.append("verdict: INCONCLUSIVE (missing config)")
    return "\n".join(out)


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else \
        "/tmp/opencode/ai_games_MMvsMM.jsonl"
    r = analyze(path)
    print(f"games: {len(r['games'])}")
    print(f"{'config':<8}{'wins':>6}{'games':>6}{'winrate':>9}"
          f"{'95%CI':>8}  avg_score")
    for config in ["MMold", "MMnew"]:
        n = r["games_for"][config]
        w = r["wins"][config]
        print(f"{config:<8}{w:>6}{n:>6}{w/n if n else 0:>9.3f}"
              f"{ci(w, n):>8.3f}  "
              f"{r['score_sum'][config]/r['score_n'][config]:.2f}")
    print("\nper seat:")
    for seat in sorted(r["seat_wins"]):
        if seat.startswith("MM"):
            print(f"  {seat:<8}{r['seat_wins'][seat]:>4}/"
                  f"{r['seat_games'][seat]:<4} = "
                  f"{r['seat_wins'][seat]/r['seat_games'][seat]:.3f}")
    print()
    print(verdict(r))


if __name__ == "__main__":
    main()
```

### Scoring rules the analyzer enforces

* `Player.getFinalVictoryPoints()` assigns treasures to colors and sorts
  the four final color scores ascending.  Compare these arrays
  lexicographically from index 0 upward, exactly as
  `PlayerScoreSorter.lteq()` does.
* The greatest array wins.  If arrays are identical, all tied seats are
  joint winners; do not apply the dynasty-order tiebreak used by some
  display paths.
* A configuration "wins" a game if **any** of its two seats is a joint
  winner.  In a joint-winner game both configurations can receive a
  win, so the two win counts need not sum to the game count.
* `avg_score` is the mean over seats of `min(vps)`, the player's lowest
  final color score.  It is not `total`, and it is not the mean of all
  four colors.

---

## 8. Standard trial protocol

### 8.1 Before running

1. State one hypothesis and change one thing.  Decide the bonus/penalty
   and whether it is root-only or applies deeper.
2. Implement the candidate behind `newHeuristics` and wire both root
   paths as above.
3. Build:

   ```bash
   ant jar
   ```

4. Run a short debug batch, usually 10 games, with temporary counters or
   log markers proving the candidate actually fires.  Verify there are
   no `Warning: Move` messages.  A heuristic that never fires cannot be
   evaluated by the trial.

### 8.2 Full run

Create the output directory and remove any old file first, because
AIDriver appends:

```bash
mkdir -p /tmp/opencode
rm -f /tmp/opencode/ai_games_TRIAL.jsonl /tmp/opencode/TRIAL.log
nohup java -Xmx3g \
  -Dtigris.ai.threads=32 \
  -Dai.experiment=MMvsMM \
  -Dai.games=1000 \
  -Dai.actionDepth=2 \
  -Dai.out=/tmp/opencode/ai_games_TRIAL.jsonl \
  -Dai.timeoutMs=3600000 \
  -cp class com.tigrisgame.ai.AIDriver \
  > /tmp/opencode/TRIAL.log 2>&1 &
echo $!
```

Notes:

* `-Dai.actionDepth=2` is required for the standard trial depth.
* `-Dtigris.ai.threads=32` enables the parallel root path.
* Add `-Dai.seed=S` if you want the whole run to be reproducible.
  Without it, the base seed is the current time.
* 1000 games took roughly 50–55 minutes in the original environment.
  Use the background process ID to wait for completion.

### 8.3 Validate before analyzing

Check all of the following:

```bash
wc -l /tmp/opencode/ai_games_TRIAL.jsonl
grep -c "Warning: Move" /tmp/opencode/TRIAL.log
grep -c '"status":"timeout"' /tmp/opencode/ai_games_TRIAL.jsonl
grep -c '"error"' /tmp/opencode/ai_games_TRIAL.jsonl
tail -2 /tmp/opencode/TRIAL.log
```

The line count must equal the requested game count, and all three
problem checks should be zero.  Do not silently discard bad games;
rerun or explain them.

### 8.4 Analyze

```bash
python3 analyze/analyze_MMvsMM.py /tmp/opencode/ai_games_TRIAL.jsonl
```

The script prints per-config wins, win rates, 95% CI half-widths,
per-seat rates, average lowest final VP, and a verdict.

Decision rule:

* Keep only if the new-minus-old win-rate difference is positive **and**
  larger than the CI margin.
* Remove if the difference is negative and larger in magnitude than the
  CI margin.
* Otherwise the result is inconclusive; the heuristic is not kept.

If the candidate is kept, make it unconditional in the normal AI code
and remove its dependence on the trial flag.  If it is rejected, delete
the candidate code.  Preserve the JSONL and a short trial note so the
result can be audited later.

### 8.5 Avoid optional-stopping bias

A promising short run should not be extended until it happens to cross
the significance threshold.  That biases the result upward.  Either:

* run a fresh, pre-sized confirmation batch and judge it on its own;
  or
* pre-commit to a final total, add exactly that many games, and never
  extend again.

The first option is cleaner and was the preferred method.

---

## 9. Confidence intervals and required game counts

The analyzer uses a normal approximation to the binomial standard
error.

For one configuration with win rate `p` over `n` games:

```
SE(p)   = sqrt(p * (1 - p) / n)
95% CI  = p ± 1.96 * SE(p)
```

For the difference `d = p_new - p_old`:

```
SE(d) = sqrt(p_old*(1-p_old)/n_old + p_new*(1-p_new)/n_new)
95% CI margin = 1.96 * SE(d)
```

Near `p = 0.5` with `n` games per configuration, the margin simplifies
to:

```
margin ≈ 1.96 * sqrt(0.5 / n)
```

Useful reference points:

| Games per configuration | Approx. 95% CI margin | Runtime at ~53 min/1000 |
|---:|---:|---:|
| 200 | ±0.098 | ~11 min |
| 1,000 | ±0.044 | ~53 min |
| 2,000 | ±0.031 | ~1.8 h |
| 4,000 | ±0.022 | ~3.5 h |
| 8,000 | ±0.016 | ~7.1 h |

Because both configurations play every game, `n` here is the number of
games in the file, not twice that number.

### Planning for a meaningful effect

Do not choose a sample size by treating a noisy observed difference as
the true effect.  First choose the smallest true effect worth detecting.
For 80% power at a two-sided 5% test, an approximation near `p = 0.5`
is:

```
n ≈ (1.96 + 0.8416)^2 * 0.5 / d^2
```

where `d` is the true win-rate difference:

| True effect `d` | Games needed for ~80% power |
|---:|---:|
| 0.010 | ~39,000 |
| 0.020 | ~9,800 |
| 0.030 | ~4,400 |
| 0.040 | ~2,500 |
| 0.050 | ~1,600 |

Chasing a tiny effect such as +0.008 can require tens of thousands of
games.  A more useful stopping rule is often: decide that effects below
+0.02 or +0.03 are not worth keeping, test for that threshold, and
treat smaller point estimates as neutral.

These intervals are approximations: both configurations share the same
games, seat assignments, and joint-winner outcomes, so the two binomial
counts are not perfectly independent.  They were adequate for the
keep/remove decision because the acceptance rule required the observed
difference to clear the interval, not merely to have a positive sign.

---

## 10. Removing the framework again

When testing is finished:

1. Resolve every candidate: accepted candidates become unconditional
   default behavior; rejected candidates are deleted.
2. Delete `newHeuristics` and `setNewHeuristics()` from `MultiMaxAI`.
3. Remove the `MMvsMM` branch from `runGame()` and the `MMnew`/`MMold`
   toggles from `makeAI()`.
4. Remove any temporary debug markers.
5. Keep `AIDriver.java`; it remains a useful AI-only game generator.
6. Archive the analyzer and trial data, or leave this document in
   place so the framework can be restored again.

After those steps the source returns to the state this document
describes: one default MultiMaxAI implementation, no trial conditionals,
and a reusable AI-only driver.

---

## 11. Turn order: does starting position matter?

The archived `analyze/ai_games_*.jsonl` trial data can also answer a
question unrelated to any heuristic: whether the starting position in
the four-player turn order carries an advantage.  The analysis pooled
all 38 archived trial files (39,300 completed games).  The engine
randomizes the starting dynasty, so the starting player was recovered
from the first move of each game, and every seat was mapped to its
relative turn position (first through fourth).  Winners use the game's
own ranking: the lexicographically greatest sorted final-VP array,
with joint winners split.

### Result

| Starting position | Win rate | 95% CI | Difference from 1st |
|---|---:|---:|---:|
| 1st | 26.29% | ±0.44 pp | — |
| 2nd | 25.76% | ±0.43 pp | −0.53 pp (z = −1.7) |
| 3rd | 25.14% | ±0.43 pp | −1.15 pp (z = −3.7) |
| 4th | 22.81% | ±0.41 pp | −3.48 pp (z = −11.3) |

Joint winners were only 1.2% of games; the sole-winner rates are nearly
identical (25.99 / 25.46 / 24.83 / 22.51%).  The same direction appears
with the raw `total` score (25.7 / 25.3 / 25.4 / 23.6%), and the fourth
seat was below the mean of the first three in 36 of the 38 files.

So first is modestly better than the field, second is statistically
indistinguishable from first, and fourth is clearly disadvantaged.

### Why the gradient appears

It is not simply that the first player is stronger.  The engine ends
the game at the end of a player's turn, so the final round is
truncated.  In every game the primary-turn counts were either equal for
all four players or a prefix of the order received exactly one extra
turn; the first seat was never behind the fourth.

The player who takes the final turn wins far more often:

| Final-turn pattern | 1st | 2nd | 3rd | 4th |
|---|---:|---:|---:|---:|
| 1st gets extra turn and moves last | **41.0%** | 18.9% | 20.6% | 19.6% |
| 2nd moves last (1st/2nd get extra) | 22.5% | **39.6%** | 18.8% | 19.2% |
| 3rd moves last (1st–3rd get extra) | 21.7% | 22.0% | **39.4%** | 16.9% |
| 4th moves last (all turns equal) | 19.6% | 22.4% | 22.1% | **35.9%** |

The last mover wins 39.0% of games overall.  Each of the four
patterns occurs roughly a quarter of the time, so every starting
position is last equally often.  The asymmetry comes from the extra
turns: the first seat is last in 25% of games and gets an extra
non-final turn in another 50%; the fourth seat is last in 25% and gets
no extra turn in the other 75%.

When all four players get equal turns, the fourth seat (the last mover)
actually does best at 35.9%.  That confirms the aggregate "first is
best" result is mostly an artefact of the truncated final round, not an
intrinsic advantage of moving first.

### Implication

The historical A/B heuristic results are not biased by this effect:
the starting dynasty is random, and the `MMold`/`MMnew` assignments
appear almost exactly 50/50 in every relative position.  The
inconclusive trial outcomes are therefore not explained by turn order.

If the positional effect is to be removed from the engine, the thing to
address is the truncated final round and the last-turn advantage.
Equalizing turns alone would remove the extra-turn asymmetry, but the
last mover would then always be the fourth seat and would carry a large
advantage; fully removing it would require changing how the final turn
or final scoring is handled.
