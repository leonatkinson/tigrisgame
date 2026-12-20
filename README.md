# leonatkinson/tigrisgame

A fork of the Tigris & Euphrates computer game — a Java/AWT computer
adaptation of the classic Reiner Knizia board game. It can be played
with a graphical client against one to three built-in computer
opponents (`MiniMaxAI`, `MultiMaxAI` or `CraigAI`), or solitaire in a
text-only client.

The original game, Copyright (c) 2000-2007, Craig Moffitt, is
licensed under the Academic Free License ("AFL") v. 3.0 — the full
license text is in the `LICENSE` file at the project root. This
repository (`leonatkinson/tigrisgame`) contains modifications made
after that release, governed by the same license; see the Change Log
below for what changed.

The original repository is at https://sourceforge.net/projects/tigrisgame/

## Requirements

* Java (the build is routinely run on OpenJDK 21 and 25; any JDK or JRE
  that can run compiled `.class` files at those versions works)
* [Apache Ant](http://ant.apache.org/) 1.10.x for building from source

## Building

```bash
ant compile     # compile into ./class
ant jar         # build dist/lib/tigrisgame.jar (includes compile)
```

## Running

### Graphical client (recommended)

![Game Interface](./screenshots/game-start.png)

```bash
java -jar dist/lib/tigrisgame.jar              # default: 4 players, you vs. 3 computer opponents
java -jar dist/lib/tigrisgame.jar <savefile>   # resume a saved game
```

or through Ant:

```bash
ant run                      # runs the GUI client from the freshly built jar
ant run -Drunargs=<savefile> # run with a saved-game file
```

The default `run` target runs `com.tigrisgame.awtui.GUIGameClient`.
You can run the text client instead with
`ant run -Drunclass=com.tigrisgame.textui.TextGameClient`.

### Text-only client

```bash
java -cp dist/lib/tigrisgame.jar com.tigrisgame.textui.TextGameClient
```

This is a 1-player solitaire game. Type `help` at the prompt for the
command list, `help <command>` for details on a single command, and
`help move` to see the move syntax for the current game state.

### Command-line switches

| Switch                                       | Effect                                                                                                                                                       |
| -------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `-Dtigris.scale=N`                           | (GUI) override the automatic UI scaling with a factor `N`, e.g. `-Dtigris.scale=2.5`                                                                         |
| `<savefile>` argument                        | (GUI) load a previously saved game instead of starting a new one                                                                                             |
| `-Dtigris.players=N`                         | (GUI, new games only) number of seats, 2–4 (default 4). The human takes the selected dynasty; every other seat is an AI opponent.                              |
| `--name <name>`                              | (GUI) set the human player's name instead of choosing one randomly. `-Dtigris.name=<name>` is equivalent                                                      |
| `--dynasty <dynasty>`                        | (GUI) choose the human player's dynasty: `Lion`/`0` (default), `Ox`/`1`, `Eagle`/`2`, or `Dragon`/`3`. `-Dtigris.dynasty=<dynasty>` is equivalent             |
| `-Dtigris.delay=S`                           | (GUI) seconds to pause after each opponent move so you can see the change to the board (default 3; fractions allowed, `0` turns pacing off)                  |
| `--results <file>`                           | (GUI) append one JSON line per game to `<file>` and update it when the game ends; off by default. `-Dtigris.results=<file>` is equivalent                    |
| `-Dtigris.ai=MiniMaxAI\|MultiMaxAI\|CraigAI` | choose the AI opponent class (default: `MiniMaxAI` for 2 players, `MultiMaxAI` for 3–4 players)                                                              |
| `-Dtigris.ai.actionDepth=N`                  | how many full actions deep the AI searches (default 2 for both MiniMaxAI and MultiMaxAI)                                                                       |
| `-Dtigris.ai.trueDepth=N`                    | how many total moves (plies) deep the AI searches (default 20 for both MiniMaxAI and MultiMaxAI)                                                              |
| `-Dtigris.ai.prune=N`                        | branch factor: candidate moves kept per node (default 80; 1000 ≈ unlimited) — for MultiMaxAI, values above ~150 are a no-op                                                                                  |
| `-Dtigris.ai.keepProb=X`                     | prune assumed opponent support hands below probability X (default 0.001; mostly meaningful for MultiMaxAI)                                                    |
| `-Dtigris.ai.thinkMillis=N`                  | (**CraigAI only**) wall-clock think time per move (default 30000)                                                                                            |
| `-Dtigris.ai.threads=N`                      | (**MultiMaxAI and CraigAI**) worker threads for root-level parallel search: each root move/decision is evaluated on its own cloned game state (default `Runtime.getRuntime().availableProcessors()`, floored at 1; MiniMaxAI accepts it too but gains little at equal depth because alpha-beta prunes the root serially) |

Example — a deeper, wider search:

```bash
java -Dtigris.ai.actionDepth=3 -Dtigris.ai.prune=200 -jar dist/lib/tigrisgame.jar
```

Note that the AI has **no time cutoff** — larger depths and prune
sizes can make it think noticeably longer per move (alpha–beta pruning
helps, but a 3-deep, wide search can take tens of seconds).  The ten
evaluation weights (treasure bonus, monument score, support score,
etc. — see `ai/MiniMaxAI.setEvalWeights()`) are also tunable per class
if you want to experiment with its "personality", but they are not
exposed via properties (the in-class defaults were numerically tuned).

### GUI Game Settings

![Game Settings](./screenshots/game-settings.png)


### Player names and dynasty

Every game assigns each seat a unique random name from a pool of 33
Mesopotamian rulers.  The human player is named this way too, unless
you keep a specific name:

```bash
java -jar dist/lib/tigrisgame.jar --name "Leon"
```

The human plays the **Lion** dynasty by default.  Choose another with
`--dynasty Ox`, `--dynasty Eagle`, `--dynasty Dragon`, or the numbers
`0`–`3`:

```bash
java -Dtigris.players=4 -jar dist/lib/tigrisgame.jar --dynasty Eagle
```

The requested dynasty must exist in the game: a 3-player game has
Lion, Ox and Eagle, and only a 4-player game has Dragon.  An unknown
value, or one that does not fit the table size, falls back to Lion
with a warning.  On the human player's first turn the game log greets
you with **<name>, you rule the <dynasty> dynasty!**  Move and
victory-point lines in the game log, and the conflict text, identify
players by dynasty name and mark your seat with ** (you)**.  The
game-over score summary marks your line with ** (you)** too.

### Game result tracking

Result tracking is off by default.  Pass `--results <file>` to append
a JSON line for each game:

```bash
java -jar dist/lib/tigrisgame.jar --results game-results.jsonl
```

The file is created if it does not exist, and games are appended to
any existing records.  When a game starts, the line contains the start
time and null end/result fields:

```json
{"startedAt":"2026-12-13T16:04:05.123456Z","endedAt":null,"humanWon":null}
```

When the game ends, that same line is replaced with the completed
record:

```json
{"startedAt":"2026-12-13T16:04:05.123456Z","endedAt":"2026-12-13T16:31:42.654321Z","humanWon":true}
```

`humanWon` is true when the human player is among the winners; a
shared victory counts as a win.  If you close the game before it ends,
the line is left unchanged with `endedAt` and `humanWon` still null,
so incomplete games are easy to separate from completed ones.  The
same option can be set with `-Dtigris.results=<file>`.

### Multi-player games

The default game is a 4-player game: the human player and three
computer opponents.  Use `-Dtigris.players=2` or `=3` to shrink the
table; with 2 players the default AI switches to `MiniMaxAI`
(head-to-head play), while 3–4 player games default to `MultiMaxAI`.
Each AI seat is an independent instance configured by the
`-Dtigris.ai.*` properties above.  Every seat gets a unique random
name (see **Player names and dynasty** above), and the human's dynasty
is configurable.

The **starting player is chosen at random** — you don't always move
first.  If a computer goes first you will see its moves in the game
log, paced by `-Dtigris.delay`; the teal roster icon shows whose turn
it is.  (If a fixed seed is used in custom setups, the same seed
always yields the same first player.)

One caveat: `MiniMaxAI` scores positions as *player 0 minus
player 1*, so it only plays correctly in 2-player games — the program
prints a warning if you select it for larger games; use `-Dtigris.ai=MultiMaxAI`
or `-Dtigris.ai=CraigAI` for 3–4 player games, as those evaluate
every seat's position.  CraigAI thinks for a bounded number of
milliseconds rather than by search size, so it is the cheapest
opponent to run (see `-Dtigris.ai.thinkMillis`).

By default the GUI measures your screen and scales a 1080p display to
1.0×, 4K to 2.0×, etc. (rounded to the nearest 0.25 and clamped to
1–4). This scaling applies to the window size, all in-game fonts and
panels, and the menu bar and menu item text. Use `-Dtigris.scale` if
the automatic detection gets it wrong for your display configuration.

Example combining both:

```bash
java -Dtigris.scale=2.5 -jar dist/lib/tigrisgame.jar mygame.tigris
```

---

## The GUI — a user's guide

### Screen layout

```
+---------------------------------------------------+
|                        |  player labels (status)  |
|                        |  selection panel         |
|      game board        |   (current selection     |
|   (11 rows x 16 cols,  |    and instructions)     |
|    water, kingdoms)    |                          |
|                        |  Tile Bag  |  OK / Cancel|
+------------------------+--------------------------+
|     player screen (your tiles, leaders, VP)       |
+---------------------------------------------------+
```

* **Board (center)** — columns are numbered along the top and bottom,
  rows are lettered along the sides (an 11×16 board). Together they
  give each space an address (e.g. `a1`), which is also the format the
  text client uses.
  Highlights show your **last action** (yellow) and, during conflicts,
  the tiles involved (red = attacker, green = defender).
* **Player screen (bottom)** — shows your current hand of tiles, your
  leaders in play, treasure counts, and your four victory-point
  tallies (one per color, treasures assigned to the best ones). You
  **select tiles and leaders here** by clicking on them.
* **Right panel** — the player roster at the top; the selection panel
  prompts you for what the game needs next; the **Tile Bag** button
  shows tiles remaining and is also the way to start a tile swap.
  * *Roster* — the icon's color marks the seat's state: gray is
    waiting, teal is the seat whose move it is, and magenta means one
    of that seat's decisions (e.g. conflict support) is pending.
  * *Game log* — everything the prompts say and every move made is
    appended to a scrolling log (newest at the bottom, which is kept
    in view). Opponent moves are spelled out, e.g.
    `Computer 1: blue tile at c5`, so you can follow play; the scroll
    back to review earlier turns. To watch comfortably, set a pacing
    delay with `-Dtigris.delay` (default 3 seconds after each
    opponent move).


* *Game*
  * **New Game** — open a modal form prefilled from the command-line
    settings; change players, leader name, dynasty, random map, AI and
    AI tuning options, then choose Start
  * **Save Game** — choose where to save the game (the filename is
    prefilled with your leader, dynasty and a timestamp); the game log
    shows the saved path and how to resume it
  * **Load Game...** — open a saved game file
  * **Undo** — undo moves back to the point where it is your turn
  * **Exit**
* *Options*
  * **Show Grid** — draw the coordinate labels around the board
  * **Show Kingdoms** — number and outline all kingdoms on the board
  * **Show Last Action** — highlight the space of the last move played
* *Help*

### Making moves

Each turn has **two actions**. The selection panel always tells you
what the game is waiting for. Moves are made by clicking: first select
something in your player screen (or the Tile Bag button), then click a
destination on the board.

* **Place a tile** — click a tile in your player screen, then click a
  board space.
* **Position a leader** — click a leader in your player screen, then
  click a board space. Clicking the empty leader slot instead
  *withdraws* the leader back to your hand.
* **Play a catastrophe** — click the catastrophe slot, then click a
  board space.
* **Swap tiles** — click the **Tile Bag** button, then click the tiles
  you want to give back, then press **OK**. **Cancel** abandons the
  swap.
* **Cancel** during a normal action just clears your current
  selection.

When it is not your turn (or the AI is thinking), moves are disabled
and the selection panel explains what is happening — e.g. during
conflicts or undo requests.

### Conflicts

When two kingdoms merge and leaders of the same color meet, a conflict
starts. The selection panel switches to a conflict view showing both
sides' board support and screen (hand) support.

* The **attacker** first, then the **defender**, may support their
  leader by clicking matching tiles in their hand and confirming with
  **OK**. (The English variant rules are enforced: you cannot dump
  support tiles that cannot possibly tie or win.)
* Next, the defender(s) choose the **order** in which the tied
  conflicts resolve by clicking a tile or leader of the desired color.
* Losers have their leaders removed; monuments on losing temples may
  lose points.

### Treasures

If ending your action leaves a kingdom with two or more treasures and
a green (trader) leader, the trader's owner is prompted to take a
treasure: simply click the space holding it.

### Monuments

After you place a tile that completes a 2×2 square of four plain
tiles, the game enters the *Build Monument* phase. You may either
build or decline:

1. **Click a board space** — the upper-left corner of where the
   monument should go.
2. **Click a tile on the board** to choose the monument's *second*
   sphere color. (The first sphere is the color of the tile you just
   placed.)
3. Or press **Cancel** to decline building.

The rules engine enforces:

* the monument square must include the tile you just played,
* both spheres must be different colors,
* at least one of them must match the color of the last tile you
  placed,
* no duplicate monument types (sphere combinations) may already exist.

Monument victory points are awarded at the end of your turn; any
leaders orphaned by the monument placement are removed.

### Undoing moves

Choose *Game → Undo*. The game undoes at least one move and continues
undoing until it is your turn again, so you can step back past
computer moves without repeated undo requests.

### End of game

The game ends when the tile bag runs out or fewer than three
treasures remain on the board. Final scores (victory points in each
of the four colors, best color counting) appear in the player list on
the right.

---

## Text client cheat sheet

Commands: `help`, `rules`, `list`, `save <filename>`, `show`, `prompt`,
`move`, `undo <n>`, `quit`. `/` is shorthand for `show`.

Colors: `B`lack (King), `R`ed (Priest), bl`U`e (Farmer), `G`reen
(Trader). Spaces: `<letter><number>`, e.g. `c5`.

Move syntax by game state (also shown by `help move`):

| State          | Moves                                                                                             |
| -------------- | ------------------------------------------------------------------------------------------------- |
| your action    | `leader <color> <space>`, `tile <color> <space>`, `catastrophe <space>`, `swap <color> <num> ...` |
| treasure       | `<space>`                                                                                         |
| support        | `<number>` of matching tiles                                                                      |
| conflict order | `<color>`                                                                                         |
| monument       | `none`, `<color>`, or `<color> <space>`                                                           |

Shorthand (no spaces, case-insensitive): `Tb3`, `Lkc10`, `Cf10`,
`S1200` (swap 1 black, 2 red, 0 blue, 0 green).

---

## Project layout

```
build.xml                 Ant build file
src/com/tigrisgame/
    awtui/                AWT graphical interface
        icons/            dynasty and tile-type icon artwork
    textui/               plain-text interface
    rules/                game server, board, moves, conflict resolution
    ai/                   computer opponents (MiniMaxAI, MultiMaxAI, ...)
    util/                 helpers (saves, resource loading, sorting)
test/com/tigrisgame/
    util/                 JUnit tests, mirroring the src packages
                          (run with `ant test`)
lib/                      local dependency jars (JUnit, JaCoCo;
                          gitignored, see Testing)
coverage/                 JaCoCo reports (built by `ant coverage`)
dist/lib/tigrisgame.jar   runnable jar (built by `ant jar`)
```

## Testing

Unit tests live under `test/`, mirroring the package structure of
`src/`, and run with JUnit through Ant:

```
ant test
```

The `test` target compiles the production and test sources, then runs
every `*Test.java` found under `test/` (it uses a batch test, so new
test classes are picked up automatically). Results are printed to the
console, and the build fails if any test fails or errors.

Code coverage is collected with JaCoCo:

```
ant coverage
```

This runs the same test suite with the JaCoCo agent and writes the
execution data and reports to `coverage/`: HTML at
`coverage/html/index.html`, plus `jacoco.xml` and `jacoco.csv`.

JUnit is not bundled with the project. The build looks for `junit.jar`
(and any companion jars, such as hamcrest) in `lib/` by default, or in
`$JUNIT_HOME` when that environment variable is set. JUnit 4.13.2 with
hamcrest-core 1.3 works; to fetch them into `lib/`:

```
mkdir -p lib
curl -L -o lib/junit.jar \
  https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
curl -L -o lib/hamcrest-core.jar \
  https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar
```

Coverage also needs `jacocoant.jar` in the same directory (or
`$JUNIT_HOME`). It is inside the JaCoCo distribution:

```
curl -L -o /tmp/jacoco.zip \
  https://repo1.maven.org/maven2/org/jacoco/jacoco/0.8.16/jacoco-0.8.16.zip
unzip -p /tmp/jacoco.zip lib/jacocoant.jar > lib/jacocoant.jar
```

Jars are gitignored, so a fresh checkout needs them downloaded again
(or `JUNIT_HOME` pointed at an existing JUnit installation).

## Troubleshooting

* **Everything looks tiny on a 4K screen** — run with an explicit
  scale (e.g. `java -Dtigris.scale=2.5 -jar dist/lib/tigrisgame.jar`).
* **`ant run` fails with a manifest error** — rebuild the manifest
  with `ant jar`; `src/MANIFEST.MF` must exist with
  `Main-Class: com.tigrisgame.awtui.GUIGameClient`.
* **Windows / Cygwin** — `setup.cygwin.bash` sets up the environment
  variables (`SWING_HOME`, `LOG4J_HOME`) used by the historical class
  path in `build.xml`; on modern JDKs the default paths suffice and
  those variables are simply ignored.

---

## Opponent AI Models

All three opponents are `GameObserver`s that think in a background
thread, but they differ substantially in architecture, philosophy,
and maturity.

### MiniMaxAI — two-player minimax, alpha–beta, tuned evaluator

*Search:* Depth-limited minimax over a tree of cloned games. Two depth
axes (`maxActionDepth`, the number of full actions, plus
`maxTrueDepth`, a total ply cap) and a branch-factor cap
(`maxPruneSize`, 80 best moves kept per node, pre-sorted by
"promisingness"). Has **alpha–beta pruning** (`useAlphaBeta = true`).

*Hidden information:* When a conflict reaches a support decision under
a shrouded hand, it branches over "assumed" hands (0 … n matching
tiles the player could reveal), assigns each a probability, prunes
assumptions below `keepProb` (0.1%), and lets the minimax treat them
like normal opponent moves.

*Evaluation:* Composite — `VPEval + LeaderEval + MonumentEval +
HandEval` (plus `WinnerEval` at game over). These weights are the
result of hill-climbing tuning (`G44s0`: e.g. treasure bonus 2811,
monument score 2580).

*Limitation:* Its evaluation is literally
`score(player0) − score(player1)`, so it is only correct in 2-player
games (hence the warning and the 2-player-only default).

### MultiMaxAI — the multi-player generalization

Structurally a sibling of MiniMaxAI (same `MM_Info`/`MM_Move`
machinery, action/true depth, prune size, `keepProb`, chance-branching
with assumed hands, same tuned weights). Key differences:

* **N-player correct.** `evaluateGame()` builds a full per-player
  score array and converts it into relative standings: *my score × 2 −
  1st − 2nd* — explicitly reasoning that 1st wants to pull away from
  2nd, and 3rd is happy to throw points at 4th. This king-making-aware
  formulation is the right shape for Tigris & Euphrates.
* **No alpha–beta** — it does not apply cleanly when scores are not
  2-player zero-sum, so searches rely on the prune cap and depth
  limits.
* Slightly shallower defaults (1 action / 10 plies / 80 prune) vs.
  MiniMax's fixed 2/20/80.
* Verified-info subtlety: MiniMax's `generateAssumeMoves` has a fast
  path that computes guaranteed win amounts for the attacker when the
  defender's hand is fully known (which it is "without swap or
  depth>3"); MultiMax relies on the generic assumption machinery.

### CraigAI — the original: time-limited expected-value search

Marked "First AI implementation" and built differently in every
respect:

* **Time-driven, not node-driven.** Thinks until `maxThinkMillis`
  (30 s) expires, then throws `ForceMoveException` to unwind the
  current branch and returns the best move found so far. Adjustable
  via `setThinkTime()`/`setThinkActionDepth()`. There is no prune-size
  cap — instead it bounds support moves to "go hard or go home":
  attacker plays 0 or max, defender ties or nothing.
* **Enumeration + relative scoring, no minimax.** For each possible
  move it clones the game and evaluates recursively; at the depth cut
  it just calls the static evaluator rather than switching
  perspective. Best move = highest score *for the currently moving
  player* — a greedy "each seat maximizes its own score" model rather
  than explicit opposition play, which is cheap and surprisingly
  reasonable in multi-player games. Scoring is per-player **relative
  to the table average** (`score − avg`).
* **Probability, but cruder.** Full expected-value branching over
  revealed support tiles using a **binomial distribution** over an
  estimated per-tile likelihood (a TODO admits it wants the better
  probability model the Max AIs have), and it even tracks the standard
  deviation (for logging).
* **Lean evaluation.** Only `VPEval` — no leader/monument/hand
  compounding.

### Practical summary

|                  | MiniMaxAI                  | MultiMaxAI                            | CraigAI                             |
| ---------------- | -------------------------- | ------------------------------------- | ----------------------------------- |
| Players          | 2 only                     | 2–4                                   | 2–4                                 |
| Opposition model | true minimax, alpha–beta   | minimax, no alpha–beta (multi-player) | greedy per-seat maximization        |
| Cut condition    | depth + branch cap         | depth + branch cap                    | wall-clock + depth                  |
| Chance model     | assumed hands, `keepProb`  | assumed hands, `keepProb`             | binomial expectation                |
| Evaluation       | 4-module composite (tuned) | same composite                        | VP only                             |
| Typical cost     | heaviest (deep, wide)      | heavy but shallower                   | bounded by seconds, large branching |
| Default when     | `-Dtigris.players=2`       | `tigris.players=3,4` (default 4)      | only when explicitly selected       |

One integration note: only MiniMaxAI and MultiMaxAI are configurable
through the `-Dtigris.ai.*` depth/prune/probability switches. CraigAI
takes the game server in its constructor (it has no `setGameServer`)
and is bounded by `-Dtigris.ai.thinkMillis` and

### Tuning the AI Opponents

The AI behavior is controlled by the following command‑line switches (see the **Command‑line switches** table). Adjusting them will make the opponents stronger or faster.

- **`-Dtigris.ai.actionDepth=N`** – number of full actions the AI looks ahead.
  Default: 2 for both MiniMaxAI and MultiMaxAI.  Raise to 3–4 for deeper planning.

- **`-Dtigris.ai.trueDepth=N`** – total plies (half‑moves) searched.
  Default: 20 for both MiniMaxAI and MultiMaxAI.  Larger values increase depth exponentially.

- **`-Dtigris.ai.prune=N`** – maximum candidate moves kept at each node.
  Default: 80 (MiniMaxAI/MultiMaxAI).  Set to 200–500 or 1000 for “unlimited” to explore more possibilities.

  Note: this cap matters differently for each AI.  `MiniMaxAI` combines it with
  alpha–beta pruning (and now move ordering), so a smaller `prune` mainly trims
  the frontier; `MultiMaxAI` has no alpha–beta cutoffs, so `prune` is the
  *only* thing bounding its search tree — lowering it (e.g. to 80–200) is the
  most effective way to keep `MultiMaxAI` fast at deeper `actionDepth`.

  Empirical rule of thumb for `MultiMaxAI`: the move generator naturally
  produces fewer than ~150 candidates per node, so `prune` values above ~150
  are effectively a no-op — depth 3 at `prune=1000` takes the same ~6 s as
  `prune=200`.  You must drop below ~150 (try `prune=80`–`120`) to get any
  speed benefit.  Depth 4 is not practical for `MultiMaxAI` at any prune.

- **`-Dtigris.ai.keepProb=X`** – for MultiMaxAI, probability threshold below which assumed opponent support hands are pruned.
  Default: 0.001.  Lower it to 0.0001 to let the AI consider even rarer hands.

- **`-Dtigris.ai.thinkMillis=N`** – only for CraigAI, wall‑clock time the AI spends per move.
  Default: 30000 ms.  Reduce to speed up play or increase for a tougher CraigAI.

**Example – a stronger MiniMaxAI**

```bash
java -Dtigris.ai.actionDepth=3 -Dtigris.ai.trueDepth=25 -Dtigris.ai.prune=300 -jar dist/lib/tigrisgame.jar
```

**Example – a stronger MultiMaxAI**

```bash
java -Dtigris.ai.actionDepth=3 -Dtigris.ai.trueDepth=25 -Dtigris.ai.prune=200 -Dtigris.ai.keepProb=0.0001 -jar dist/lib/tigrisgame.jar
```

Remember that higher values mean longer thinking times per move.  Balance the parameters to keep gameplay enjoyable while giving the AI a competitive edge.
`-Dtigris.ai.actionDepth` instead; it was written first, and the Max
family was created specifically to supersede it.

---

## Change Log

* **1.0** - Original Craig Moffitt Release circa 2007.
* **1.1** - Modifications by Leon Aktinson
  * automatic UI scaling for HiDPI/4K displays, with a
    `-Dtigris.scale` override (fonts, panels, tile sizes, menu text)
  * fixed the menu bar never appearing (`main()` was showing a frame
    without the menus) and scaled the menu fonts
  * fixed the `MiniMaxAI()` default constructor passing its two search
    depth arguments swapped, which limited the opponent to a 2-ply
    search
  * selectable opponent: `-Dtigris.ai=MiniMaxAI|MultiMaxAI|CraigAI`
    with configurable search parameters (`-Dtigris.ai.*`)
  * 2–4 player games (`-Dtigris.players`, default 4): you at seat 0
    ("You"), AI opponents named "Computer 1"…, seat-count-aware AI
    defaults plus a warning when `MiniMaxAI` is used with 3+ players
  * restored `src/MANIFEST.MF` so `ant jar` produces a runnable jar
  * player roster icons drawn with dedicated state colors that don't
    collide with any tile, terrain, or sphere color, and that stay
    distinguishable under common color-vision deficiencies — neutral
    gray waiting, teal seat to move, magenta pending decision, with
    the dynasty glyph picking black or white for contrast
  * the game-over screen now shows the real results instead of a
    "scores..." placeholder: each player's actual score (lowest
    sphere total after treasure assignment) with the per-sphere
    breakdown, best score listed first
  * a scrollable game log: every move (yours and the computers',
    described in words) and every prompt is appended in the
    selection panel, newest at the bottom and auto-scrolled into
    view; victory-point awards (tiles, conflicts, monuments) are
    logged too, right under the move that earned them, e.g.
    "You: +1 red VP (tile)"; `-Dtigris.delay=S` adds a pause
    (default 3 seconds) after each opponent move so a human can
    follow the play
  * fixed victory-point tokens on your own screen not updating
    after your first move of the game (the panel was re-bound to a
    throwaway copy of the game each time your turn came up, so
    points earned later never appeared until the next turn)
  * the starting player is chosen at random instead of always being
    seat 0
  * added `README.md` and the plain-text `LICENSE` (AFL 3.0)
* **1.2** - Performance Improvements
  * MultiMaxAI thinking now runs on multiple worker threads (root-level
    parallel search): each root move is evaluated independently on its
    own cloned game state.  Scales near-linearly with `-Dtigris.ai.threads`
    (default: `Runtime.getRuntime().availableProcessors()`, floored at 1;
    ~5.5x speedup with 8 threads).  Set `-Dtigris.ai.threads=1` to force
    sequential behaviour, or `-Dtigris.ai.threads=N` to pick N,
    e.g. `-Dtigris.ai.threads=4`.
  * CraigAI thinking now runs on multiple worker threads too (same
    root-level parallel search as MultiMaxAI): each root decision is
    evaluated on its own cloned game state.  Measured ~3.5x speedup
    with 8 threads at actionDepth=2 (~576 ms -> ~165 ms).
  * MiniMaxAI accepts `-Dtigris.ai.threads` as well, but gains little
    at equal depth: alpha-beta prunes the root serially, so parallel
    workers re-explore nodes sequential pruning would have cut.
  * Add move ordering to MiniMaxAI.generateMoves(): pre-score root
    candidates with the static evaluator and try best moves first, so
    alpha-beta gets a strong opening bound and prunes weak branches
    throughout the tree.
  * Document that MultiMaxAI's prune cap is its only search bound
    (values above ~150 are a no-op since the generator naturally emits
    fewer candidates) and that depth 4 is impractical for MultiMaxAI.
* **1.3 - Opponent AI Improvement**
  * The opponent makes smarter guesses about hidden tiles when
    judging conflicts, based on which tiles have already been seen.
  * The opponent values positions where its leaders are grouped
    together in one kingdom.
  * The opponent's background thinking is cleaned up after each move,
    making long games smoother and more reliable.
  * The opponent checks possible moves more carefully before choosing,
    making it stronger.  This adds thinking time; in testing, total
    game time increased about 138% (a performance penalty).
  * When attacking, the opponent uses all legal supporting tiles
    available, even when not needed to win, which can help renew its
    hand.
  * Default opponents now use deeper search settings, making them
    stronger but potentially slower to move.
  * Many other playing strategies were tested extensively.  The
    evidence and trial notes were saved in the `analyze/` folder,
    which has now been removed; they remain available in the
    repository history.
* **1.4 Miscellaneous Improvements**
  * Fixed final scoring to follow the official tie rules: tied
    players are compared by their second-lowest sphere, then the
    third, and so on.  Players evenly matched in all four spheres
    now share the victory instead of being separated by dynasty
    order, and the game-over summary ranks and marks winners using
    the full four-sphere comparison rather than only the lowest
    sphere.
  * Added a JUnit test suite and an `ant test` target: tests live
    under `test/`, are discovered automatically, and use JUnit from
    `lib/` (or `$JUNIT_HOME`).  Includes an example
    `ArrayUtilsTest` and a Testing section in the README.
  * Added code coverage with JaCoCo: `ant coverage` runs the test
    suite with the JaCoCo agent and writes HTML, XML and CSV reports
    to `coverage/`.
  * Board tiles now keep a fixed 1:1 aspect ratio when the window is
    resized (the map is centered in any extra space), and the window
    opens sized to the map with no extra margin around it.  The
    default starting size is a bit larger for readability.
  * Made the game log more compact and readable: move/event lines are
    marked with a bullet, player prompts with an arrow, and
    continuation lines are indented.
  * Added a **Hint** button (above **OK**, left of the **Tile Bag**).
    On the human player's turn it runs the configured opponent AI in
    the background and logs a suggested best move to the game log
    (`Hint: ...`), using the same AI type and search settings as the
    configured opponent.
* **1.5 Visual Improvements, Random Maps, Win/Loss Tracking**
  * Replaced the geometric dynasty glyphs with monochrome public-domain
    lion, ox, eagle and dragon illustrations (`0 = lion`, `1 = ox`,
    `2 = eagle`, `3 = dragon`).  The artwork is bundled as transparent
    PNG masks and tinted at draw time — gold for leaders on the board
    and white for the roster state icons; drawing is clipped to the
    leader oval.  The denser lion artwork has 10%
    extra transparent margin so it does not overpower the other
    three.  The original glyphs remain as a fallback if an icon
    cannot be loaded.
  * Board tiles now show a white type symbol: blue farm, green
    market, black palace, red temple.  The symbols are drawn only on
    the board; the tile hand and conflict panels keep the plain
    coloured tiles.  Treasure markers are now gold and are drawn on
    top of the tile symbol, so a treasure on a temple sits over the
    temple artwork.  The tile icons are permissively licensed rather
    than public domain; sources and licences are recorded in
    `src/com/tigrisgame/awtui/icons/README.md`.
  * Monuments now fill their four spaces with the primary sphere
    colour, show the secondary sphere colour as a centred
    normal-tile-sized square, and draw a white obelisk symbol on top
    of that square.
  * Added optional game-result tracking: start the GUI with
    `--results <file>` (or `-Dtigris.results=<file>`) to append a
    JSON line per game.  The line is rewritten when the game ends
    with the end timestamp and whether the human player won; games
    closed early remain as incomplete lines.
  * Every seat now gets a unique random name from a pool of 33
    Mesopotamian rulers at the start of a game; `--name <name>` (or
    `-Dtigris.name`) keeps a specific human name, and
    `--dynasty <dynasty>` (or `-Dtigris.dynasty`) selects the human's
    dynasty (Lion by default, plus Ox/Eagle/Dragon or 0–3).  The game
    log greets the human on their first turn with
    **<name>, you rule the <dynasty> dynasty!**  Move and
    victory-point lines in the game log, and the conflict text, now use
    dynasty names instead of player names, with " (you)" marking the
    human's seat.  The game-over score summary also marks the human's
    line with " (you)".
  * River squares now draw as a centered half-width blue band with
    rounded corners that joins neighboring water squares (including blue
    farm tiles), so straight runs, elbows, tees and crossings flow
    together.  Dead ends stop at the cell center.  A two-by-two water
    block against a border (d15–e16 on the default map) runs as parallel
    lanes with no rung between them, and the edge lane flows off the map.
    Otherwise only a square with a single water neighbor reaches a border:
    one facing it continues straight off, while one running along it
    (a9) bends off.  Corners such as a5 keep their two-way elbow.
  * Turn prompts for treasure selection, conflict order and monument
    placement now stay visible instead of being replaced by the generic
    "click on a leader, tile..." instruction.
  * `--random-map` (or `-Dtigris.randomMap=true`) generates a random
    board layout with the same number of river cells as the default map;
    rivers grow by random walks from the board edge and avoid 2x2/parallel
    runs most of the time.  The map always keeps 10 starting temples: the
    four `*` temples stay within three spaces of their corners and no two
    temples are closer than two spaces apart, and temples are never placed
    on (or next to) a river.
* **1.6 Undo, Save, Load, New Game, Help**
  * Random maps now keep temples off the map edge and require at least
    three spaces between any two temples (Chebyshev distance >= 4).
    Temples are placed before rivers are grown so rivers cannot occupy
    or border a temple space.
  * Undo is now a single **Undo** menu item with no opponent-approval
    prompt: it undoes at least one move and continues until it is the
    human player's turn again.  `makeMove`/`undoMoves` are synchronized
    on the server and AIs skip sending a move after an abort, preventing
    stale AI moves from racing with an undo.
  * Removed the disabled "Save (Server View)" menu stub.  **Save Game**
    now opens a save dialog prefilled with a filename named after the
    leader, dynasty and timestamp (for example
    `gilgamesh-lion-20261218-171522.save`), logs the filename, and reminds
    the player how to resume.  **Load Game...** opens a load dialog and
    restores saved player names.  `play.sh` forwards arguments so a
    saved game can be resumed with `./play.sh <savefile>`.
  * Added a **New Game** menu item with a modal form prefilled from the
    command-line settings (player count, leader name, dynasty, random
    map, AI class and AI tuning options). The form honors the UI scale
    factor, shows the documented defaults when no command-line value is
    set, and provides a hoverable `?` for each option with the README
    help text. Start / Reset / Cancel buttons were provided and
    MiniMaxAI is not offered for 3+ player games.
  * Added a **Help** menu with **Rules**, **Features** and **Strategy**.
    Each opens a scrollable styled help dialog (only one open at a time).
    Rules are derived from the game's source behavior (component
    inventory, setup, object, playing, leaders, tiles, catastrophes,
    tile exchange, treasure and end of game).  Features describes the
    app options, how to make plays, hint behavior, and standard vs.
    random maps.  Strategy explains how the built-in AIs decide moves and
    gives basic play advice.  Help text is kept in source so it is
    bundled in the jar with no runtime file dependency.
  * Converted the desktop GUI from AWT to Swing (frames/dialogs/menus,
    file choosers, panels and controls), keeping the existing game board
    rendering and workflow while using Swing components for the UI.

