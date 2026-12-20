package com.tigrisgame.awtui;

/** Generated from src/com/tigrisgame/awtui/help/*.html at build time. */
public final class HelpContent {
    private HelpContent() {}
    public static final String RULES =
        "<h1>Rules</h1>\n" +
        "<p>This summary is based on this program's source code. It describes how the game is implemented here.</p>\n" +
        "\n" +
        "<h2>component inventory</h2>\n" +
        "<ul>\n" +
        "  <li><b>Board:</b> 11 rows by 16 columns. Spaces are land or river.</li>\n" +
        "  <li><b>Civilization tiles:</b> 57 red (temples), 36 blue (farms), 30 green (markets), 30 black (settlements). 10 red temple tiles start on the board: 6 normal temples and 4 temples that begin with a treasure marker.</li>\n" +
        "  <li><b>Treasure markers:</b> 4 treasures are placed on those 4 marked temple spaces at the start.</li>\n" +
        "  <li><b>Per dynasty/player (2-4 players):</b> 4 leaders (one each of black, red, blue, green), 2 catastrophe tiles, and a hand of 6 civilization tiles drawn from the bag.</li>\n" +
        "  <li><b>Monuments:</b> a monument covers a 2x2 square of same-color tiles and shows two different colors. Each color pair can exist only once.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>setup</h2>\n" +
        "<ul>\n" +
        "  <li>Choose 2-4 dynasties. Each dynasty receives 4 leaders, 2 catastrophes, and 6 random tiles from the bag.</li>\n" +
        "  <li>Use the standard board, or generate a random map if selected. The board starts with rivers and 10 temples; 4 of those temples hold treasures.</li>\n" +
        "  <li>A starting player is chosen at random. Play proceeds in seat order.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>object</h2>\n" +
        "<ul>\n" +
        "  <li>Earn victory points in four colors: red, green, blue, and black. Treasures count as wild points.</li>\n" +
        "  <li>At the end, your score is determined by your weakest color after treasures are applied as flexible points.</li>\n" +
        "  <li>The player with the strongest weakest-color result wins. If all compared color totals are equal, the result is a tie.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>playing</h2>\n" +
        "<ul>\n" +
        "  <li>On your turn you take 2 actions. An action is one of: place a leader, place a civilization tile, play a catastrophe, or exchange tiles.</li>\n" +
        "  <li>Some moves are follow-ups, not actions: choosing conflict order, committing support, building a monument, or taking a treasure.</li>\n" +
        "  <li>Tile placement legality: blue (farm) tiles may only be placed on river spaces; non-blue tiles may only be placed on land spaces; a tile cannot be placed on an occupied space; a tile may not join three or more kingdoms into one.</li>\n" +
        "  <li>Kingdoms are connected groups of occupied spaces. Leaders and tiles in the same connected group belong to the same kingdom.</li>\n" +
        "  <li>After your 2 actions and any required follow-ups, monument points are awarded for your turn, you draw back up to 6 tiles, and play passes to the next player.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>playing a leader</h2>\n" +
        "<ul>\n" +
        "  <li>You may place a leader from your hand onto an empty land space, or withdraw one of your leaders from the board back to hand.</li>\n" +
        "  <li>A leader must be placed adjacent to at least one red temple tile.</li>\n" +
        "  <li>A leader cannot be placed on a river, on an occupied space, or where it would join two kingdoms.</li>\n" +
        "  <li>A kingdom may contain only one leader of each color.</li>\n" +
        "  <li><b>Internal conflict:</b> if you place a leader into a kingdom that already has a leader of the same color, those two leaders conflict. Both sides count board support (matching-color tiles adjacent to their leader in that leader's kingdom), then may commit matching-color support tiles from hand. Higher total wins; the defender wins ties. The losing leader returns to its owner's hand. The winner gains 1 red point.</li>\n" +
        "  <li><b>External conflict:</b> if a tile joins kingdoms that contain leaders of the same color, those matching leaders conflict. The player who caused the join chooses conflict order when more than one color conflicts. Resolution uses the conflict color for board support and hand support. The losing leader returns to hand; losing-side tiles of that color in the losing kingdom are removed (except supporting red tiles adjacent to a leader and tiles with a treasure). The winner gains 1 point for the conflict plus 1 point per removed tile.</li>\n" +
        "  <li><b>Orphaned leader:</b> a leader no longer adjacent to any red temple tile is removed from the board and returned to its owner.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>placing a tile</h2>\n" +
        "<ul>\n" +
        "  <li>Place a civilization tile from your hand onto a legal empty space (blue on river, others on land).</li>\n" +
        "  <li>When a tile is added to a kingdom, it may award 1 point: if that kingdom has a leader of the tile's color, that leader's dynasty gains 1 point of that color; otherwise if the kingdom has a black leader, that black leader's dynasty gains 1 point of the tile's color; if neither leader is present, no point is awarded.</li>\n" +
        "  <li>A tile that joins kingdoms may trigger external conflicts before the action is completed.</li>\n" +
        "  <li>After placement, if the tile creates a legal 2x2 same-color square that can form a monument, the active player may build one. The monument must include the last placed space, use two different colors, include the color of the placed tile, and the chosen color pair must not already exist on the board.</li>\n" +
        "  <li>If the affected kingdom ends up with more than one treasure and has a green leader, a treasure must be chosen.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>playing a catastrophe</h2>\n" +
        "<ul>\n" +
        "  <li>Each player has 2 catastrophe tiles for the whole game.</li>\n" +
        "  <li>A catastrophe may be placed on an empty tile space that does not contain a leader, monument, or treasure.</li>\n" +
        "  <li>Catastrophes block spaces and can break kingdom connections. This may orphan leaders.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>exchange tiles</h2>\n" +
        "<ul>\n" +
        "  <li>As an action, you may exchange selected tiles from your hand.</li>\n" +
        "  <li>The selected tiles are removed from your hand and replaced by drawing from the tile bag (when available).</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>taking treasure</h2>\n" +
        "<ul>\n" +
        "  <li>When a kingdom contains more than one treasure, the dynasty whose green leader is in that kingdom selects one treasure from that kingdom.</li>\n" +
        "  <li>If any treasure in that kingdom is marked as a corner/must-take treasure, one of those must-take treasures must be selected.</li>\n" +
        "  <li>Taking a treasure gives 1 treasure point. Treasures are wild when calculating final score.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>end of game</h2>\n" +
        "<ul>\n" +
        "  <li>The game ends at the end of a turn when the tile bag was exhausted and players could not be fully refilled, or when only 2 or fewer treasures remain on the board.</li>\n" +
        "  <li><b>Monument points:</b> at the end of each player's turn, for each monument in a kingdom where that player has a leader matching one of the monument's colors, that player gains 1 point in that matching color.</li>\n" +
        "  <li><b>Final scoring:</b> compare players by their color totals with treasures acting as flexible points. The winner is the player whose weakest color is highest (then next-weakest, and so on). Exact ties are possible.</li>\n" +
        "</ul>\n" +
        "";
    public static final String FEATURES =
        "<h1>Features</h1>\n" +
        "\n" +
        "<h2>Options and Menus</h2>\n" +
        "<ul>\n" +
        "  <li><b>Game &gt; New Game:</b> opens a form for starting a fresh game. Options are prefilled from command-line/default values.\n" +
        "    <ul>\n" +
        "      <li><b>Players:</b> 2-4 (human takes the selected dynasty; other seats are AI).</li>\n" +
        "      <li><b>Leader name:</b> set your name, or leave blank for a random historical name.</li>\n" +
        "      <li><b>Dynasty:</b> Lion, Ox, Eagle, or Dragon.</li>\n" +
        "      <li><b>Random map:</b> generate a random board instead of the standard map.</li>\n" +
        "      <li><b>AI:</b> MiniMaxAI, MultiMaxAI, or CraigAI. MiniMaxAI is only available for 2-player games.</li>\n" +
        "      <li><b>Move delay / AI tuning:</b> action depth, true depth, prune, keep prob, and CraigAI ms (hover the <b>?</b> for details).</li>\n" +
        "    </ul>\n" +
        "  </li>\n" +
        "  <li><b>Game &gt; Save Game:</b> save to a chosen file (default name includes leader, dynasty, timestamp).</li>\n" +
        "  <li><b>Game &gt; Load Game...:</b> load a saved game file.</li>\n" +
        "  <li><b>Game &gt; Undo:</b> undo moves back to the point where it is your turn.</li>\n" +
        "  <li><b>Options &gt; Show Grid / Show Kingdoms / Show Last Action:</b> visual overlays on the board.</li>\n" +
        "  <li><b>Help &gt; Rules / Features / Strategy:</b> opens this help dialog.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>How to Make Plays</h2>\n" +
        "<ul>\n" +
        "  <li>Select a piece in your hand/player panel (leader, civilization tile, or catastrophe), then click a board space to place it.</li>\n" +
        "  <li><b>Placing a leader:</b> select the leader, then click a legal empty land space adjacent to a red temple. You may also withdraw a leader from the board back to your hand as a leader move when legal.</li>\n" +
        "  <li><b>Placing a tile:</b> select a tile from your hand, then click a legal empty space (blue tiles on river, others on land).</li>\n" +
        "  <li><b>Playing a catastrophe:</b> select a catastrophe, then click a legal empty space (not on a leader, monument, or treasure).</li>\n" +
        "  <li><b>Exchanging tiles:</b> select the tiles you want to exchange and confirm the exchange action as prompted by the UI.</li>\n" +
        "  <li><b>Follow-up decisions:</b> for conflicts, support, monument, or treasure choices, use the selection/status panels and click the requested board space or choice. The status text describes what is expected.</li>\n" +
        "  <li>The game log records moves, points, conflicts, and game events.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>Hint</h2>\n" +
        "<ul>\n" +
        "  <li>Press the <b>Hint</b> button during your turn to ask the computer for a suggestion.</li>\n" +
        "  <li>The hint is computed by the configured AI using the current game state and search settings.</li>\n" +
        "  <li>The suggested move is written to the game log; it is not played automatically.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>Standard vs Random Maps</h2>\n" +
        "<ul>\n" +
        "  <li><b>Standard map:</b> the built-in board layout.</li>\n" +
        "  <li><b>Random map:</b> available from New Game (or <code>--random-map</code> / <code>-Dtigris.randomMap=true</code> for a new game). Random maps keep the same number of river cells as the standard map (41) and always include 10 starting temples: 6 normal temples and 4 treasure temples. The four treasure temples are placed near the corners, temples are not placed on the map edge, temples are spaced apart, and temples are not placed on or adjacent to rivers.</li>\n" +
        "  <li>Random map settings are ignored when loading a saved game.</li>\n" +
        "</ul>\n" +
        "";
    public static final String STRATEGY =
        "<h1>Strategy</h1>\n" +
        "\n" +
        "<h2>How the AIs Play</h2>\n" +
        "<ul>\n" +
        "  <li>All computer opponents follow the same game rules and choose from legal moves.</li>\n" +
        "  <li><b>MiniMaxAI (2-player default):</b> searches future moves using minimax-style lookahead. It limits search by action depth, true depth, and branch pruning. It evaluates positions with heuristics including final-win state, victory-point efficiency, hand value (including unused catastrophes), leader/board/monument/conflict factors, and move ordering.</li>\n" +
        "  <li><b>MultiMaxAI (3-4 player default):</b> searches similarly but is designed for multi-player games (no 2-player alpha-beta assumption). It uses the same tuning knobs; prune size matters a lot because there is no alpha-beta cutoff.</li>\n" +
        "  <li><b>CraigAI:</b> time-limited AI. It evaluates candidate moves by simulated/expected point outcome and picks the best-scoring choice within its think-time budget. It can evaluate root choices in parallel.</li>\n" +
        "</ul>\n" +
        "\n" +
        "<h2>Basic Advice (Derived from AI Priorities)</h2>\n" +
        "<ul>\n" +
        "  <li><b>Protect your weakest color.</b> Final score is based on your weakest color, not just total points; balanced scoring is usually stronger than over-investing in one color.</li>\n" +
        "  <li><b>Treat treasures as flexible points.</b> A kingdom with multiple treasures is valuable, especially when you control or can gain the green leader.</li>\n" +
        "  <li><b>Place leaders where they can score safely.</b> Leaders need adjacent red temples and should sit in kingdoms where matching tiles will be played.</li>\n" +
        "  <li><b>Watch kingdom connections.</b> Joining kingdoms can trigger external conflicts; place tiles/leaders so conflicts favor your support and color.</li>\n" +
        "  <li><b>Keep support tiles for key conflicts.</b> Winning a conflict can gain points and remove opponent tiles, but spent support is also lost.</li>\n" +
        "  <li><b>Build and contest monuments.</b> Monuments generate end-of-turn points for matching leaders in the same kingdom.</li>\n" +
        "  <li><b>Use catastrophes carefully.</b> They are scarce (2 per player) and are best for breaking dangerous kingdoms, blocking monument setups, or protecting your scoring position.</li>\n" +
        "  <li><b>Avoid easy gifts.</b> Before placing a tile or joining kingdoms, check whether it gives an opponent a monument, treasure, or favorable conflict.</li>\n" +
        "</ul>\n" +
        "";
}
