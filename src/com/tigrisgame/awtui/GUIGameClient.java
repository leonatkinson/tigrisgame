/* File: GUIGameClient.java
 * Description:  GameObserver wrapper for GamePanel, subscribes to GameServer
 * Copyright (c) 2000-2007, Craig Moffitt.  All Rights Reserved.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

/* NOTES:
 * TODO. don't forget about moveEnabled on the GamePanel
 */

package com.tigrisgame.awtui;

import com.tigrisgame.rules.*;
import com.tigrisgame.util.PlayerScoreSorter;
import com.tigrisgame.util.ResourceLoader;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.Random;
import java.util.Vector;

public class GUIGameClient extends DefaultGameObserver 
    implements GameObserver, ActionListener
{
    JFrame _frame;
    JMenuBar _menuBar = new JMenuBar();

    /** logs victory-point awards into the game log as they happen,
     * so points earned by any seat (tiles, conflicts, monuments) show
     * up right away, next to the move that caused them.
     */
    private class VPLogger extends GameListenerAdapter
    {
	public void tileVPAwarded( int dynasty, Sphere sphere, Sphere sphere2 )
	{
	    String way = ( sphere2 != null && sphere2.isBlack() )
		? " (tile, black leader)" : " (tile)";
	    award( dynasty, 1, sphere, way );
	}

	public void conflictVPAwarded( int dynasty,
				       Sphere sphere, int num )
	{
	    award( dynasty, num, sphere, " (conflict)" );
	}

	public void monumentVPAwarded( int dynasty, Sphere sphere )
	{
	    award( dynasty, 1, sphere, " (monument)" );
	}

	private void award( int dynasty, int num,
			    Sphere sphere, String way )
	{
	    StringBuffer strbuf = new StringBuffer();
	    if ( dynasty >= 0 && _vpGame != null &&
		 dynasty < _vpGame.getNumPlayers() )
		strbuf.append( _gamePanel.getDynastyLabel( dynasty ) );
	    else
		strbuf.append( "Player " + dynasty );
	    strbuf.append( ": +" + num + " " +
			   sphere.toString().toLowerCase() + " VP" + way );

	    String msg = strbuf.toString();
	    if ( _collectingVP )
		_pendingVPs.addElement( msg );
	    else
		_gamePanel.logEvent( msg );
	}
    }

    private VPLogger _vpLogger = new VPLogger();
    private Vector _pendingVPs = new Vector();
    private boolean _collectingVP = false;
    // the game this session's listener is registered on; the private
    // _game in DefaultGameObserver can't be read from the inner class.
    private TigrisGame _vpGame = null;

    GamePanel _gamePanel = new GamePanel();
    //MoveHistoryPanel _moveHistoryPanel = new MoveHistoryPanel();
    //MoveHistory _moveHistory;
//     TextArea _chatArea = new TextArea("chat", 15, 100, TextArea.
// 				      SCROLLBARS_VERTICAL_ONLY);
    GameServer _gameServer;


    // AI used for hint suggestions (configured like opponent AI).
    private String _hintAiName = "MultiMaxAI";
    private volatile boolean _hintThinking = false;

    // settings used by the New Game menu item (set from command line).
    private int _newGameNumPlayers = 4;
    private int _newGameRequestedDynasty = 0;
    private String _newGameHumanName = null;
    private boolean _newGameRandomMap = false;
    private String _newGameAiName = "MultiMaxAI";

    // optional JSONL result log; null when result tracking is off.
    private GameResultTracker _resultTracker = null;

    // only one help dialog should be open at a time.
    private javax.swing.JDialog _helpDialog = null;

    // which seat the human occupies.  0 (Lion) by default; main
    // changes it from --dynasty / -Dtigris.dynasty.
    private int _humanDynasty = 0;

    // the first-turn greeting is logged once per game.
    private boolean _humanGreeted = false;

    static final String [] DYNASTY_NAMES = {
	"Lion", "Ox", "Eagle", "Dragon"
    };

    static String dynastyName( int dynasty )
    {
	if ( dynasty >= 0 && dynasty < DYNASTY_NAMES.length )
	    return DYNASTY_NAMES[ dynasty ];
	return "Unknown";
    }

    /** set which seat the human occupies and keep the panel's
     * log/conflict labels in sync.
     */
    void setHumanDynasty( int dynasty )
    {
	_humanDynasty = dynasty;
	_gamePanel.setHumanDynasty( dynasty );
    }

    /** seconds to pause (in the moveMade callback) after each
     * opponent move so the board change can be seen.  Set with
     * -Dtigris.delay=<seconds> (fractional values allowed, 0 turns
     * the pacing off); default 3.
     */
    double moveDelaySeconds = doubleProperty( "tigris.delay", 3.0 );

    public GUIGameClient( GameServer server )
    {
	// main replaces this with a randomly chosen name (or --name
	// value) before assigning the client to its seat.
	setName( "You" );

	_gameServer = server;
	//setLayout( new BorderLayout() );
	//add( BorderLayout.CENTER, _gamePanel );

	// hmm...  need to make the chat panel much smaller....
//  	Panel southPanel = new Panel();
//  	southPanel.setLayout( new BorderLayout() );
	//add( BorderLayout.SOUTH, _chatArea );

	// TODO
	// menu stuff for controlling game panel
	//setMenuBar();
	
	_gamePanel.addActionListener( this );



	_gamePanel.hintButton.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		new Thread() { public void run() { showHint(); } }.start();
	    }});

	// create a new frame.
	_frame = new JFrame("Tigris & Euphrates");

	_frame.add( _gamePanel );
	fillMenuBar();
	_frame.setJMenuBar( _menuBar );
	_frame.setSize( UIScale.scale( 625 ), UIScale.scale( 550 ) );
	GUIUtils.centerWindowOnScreen( _frame );
    }

    public GamePanel getGamePanel()
    {
	return _gamePanel;
    }

    public void setVisible( boolean value )
    {
	_frame.setVisible( value );
    }

    public void setTitle( String title )
    {
	_frame.setTitle( title );
    }

    public void fillMenuBar()
    {
	// scale the menu bar height and text with the rest of the UI.
	Font menuFont = UIScale.createFont( "Dialog", Font.PLAIN, 12 );

	JMenu gameMenu = new JMenu( "Game" );

	JMenuItem newItem = new JMenuItem("New Game");	
	JMenuItem saveLocalItem = new JMenuItem("Save Game");	
	JMenuItem loadItem = new JMenuItem("Load Game...");	
	JMenuItem exitItem = new JMenuItem("Exit");	
	JMenuItem undoItem = new JMenuItem("Undo");	

	newItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		showNewGameDialog();
	    }});
	saveLocalItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		saveGame();
	    }});
	loadItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		loadGameFromDialog();
	    }});
	exitItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		System.exit(0);
	    }});
	undoItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		new Thread(){ public void run() {
		    undoMoves( 1 );}}.start();
	    }});

	gameMenu.add( newItem );
	gameMenu.add( saveLocalItem );
	gameMenu.add( loadItem );
	gameMenu.add( undoItem );
	gameMenu.addSeparator();
	gameMenu.add( exitItem );

	_menuBar.add( gameMenu );

	JMenu optionsMenu = new JMenu( "Options" );

	JCheckBoxMenuItem gridItem =  
	    new JCheckBoxMenuItem("Show Grid",
				 _gamePanel.boardPanel.drawGrid );
	JCheckBoxMenuItem kingdomItem = 
	    new JCheckBoxMenuItem("Show Kingdoms",
				 _gamePanel.boardPanel.highlightKingdoms );
	JCheckBoxMenuItem lastActionItem = 
	    new JCheckBoxMenuItem("Show Last Action", 
				 _gamePanel.highlightLastAction );

	gridItem.addItemListener( new ItemListener() {
	    public void itemStateChanged(ItemEvent ae) {
		JCheckBoxMenuItem source = (JCheckBoxMenuItem) ae.getSource();
		_gamePanel.boardPanel.
		    setDrawGrid( source.getState() );
	    }});
	kingdomItem.addItemListener( new ItemListener() {
	    public void itemStateChanged(ItemEvent ae) {
		JCheckBoxMenuItem source = (JCheckBoxMenuItem) ae.getSource();
 		_gamePanel.boardPanel.setOutlineKingdoms( source.getState() );
	    }});
	lastActionItem.addItemListener( new ItemListener() {
	    public void itemStateChanged(ItemEvent ae) {
		JCheckBoxMenuItem source = (JCheckBoxMenuItem) ae.getSource();
 		_gamePanel.setHighlightLastAction( source.getState());
	    }});

	optionsMenu.add( gridItem );
	optionsMenu.add( kingdomItem );
	optionsMenu.add( lastActionItem );

	_menuBar.add( optionsMenu );

	JMenu helpMenu = new JMenu( "Help" );
	JMenuItem rulesItem = new JMenuItem( "Rules" );
	JMenuItem featuresItem = new JMenuItem( "Features" );
	JMenuItem strategyItem = new JMenuItem( "Strategy" );

	rulesItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		showHelpDialog( "Rules", rulesText() );
	    }});
	featuresItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		showHelpDialog( "Features", featuresText() );
	    }});
	strategyItem.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		showHelpDialog( "Strategy", strategyText() );
	    }});

	helpMenu.add( rulesItem );
	helpMenu.add( featuresItem );
	helpMenu.add( strategyItem );
	_menuBar.add( helpMenu );

	// apply the scaled font to the menu bar and every item.
	// (some AWT platforms look at the Menu's font, others at
	//  the MenuItem's font, so set both to be safe.)
	setMenuFont( _menuBar, menuFont );
    }

    /** apply a font recursively to a menu bar or menu. */
    private static void setMenuFont( Object menuObject, Font font )
    {
	if ( menuObject instanceof JComponent )
	    ((JComponent) menuObject).setFont( font );
	if ( menuObject instanceof JMenuBar ) {
	    JMenuBar menuBar = (JMenuBar) menuObject;
	    for ( int ii=0; ii<menuBar.getMenuCount(); ii++ )
		setMenuFont( menuBar.getMenu( ii ), font );
	}
	else if ( menuObject instanceof JMenu ) {
	    JMenu menu = (JMenu) menuObject;
	    for ( int ii=0; ii<menu.getItemCount(); ii++ )
		setMenuFont( menu.getItem( ii ), font );
	}
	else if ( menuObject instanceof JMenuItem ) {
	    ((JMenuItem) menuObject).setFont( font );
	}
    }


    private void showNewGameDialog()
    {
	NewGameDialog.NewGameSettings settings =
	    NewGameDialog.showDialog( _frame,
				      _newGameNumPlayers,
				      _newGameRequestedDynasty,
				      _newGameHumanName,
				      _newGameRandomMap,
				      _newGameAiName );
	if ( settings == null )
	    return;

	_newGameNumPlayers = settings.numPlayers;
	_newGameRequestedDynasty = settings.dynasty;
	_newGameHumanName = settings.humanName;
	_newGameRandomMap = settings.randomMap;
	_newGameAiName = settings.aiName;
	_hintAiName = settings.aiName;
	// make dialog-selected AI options apply to newly created AIs too.
	setAiProperty( "tigris.ai.actionDepth", settings.actionDepth );
	setAiProperty( "tigris.ai.trueDepth", settings.trueDepth );
	setAiProperty( "tigris.ai.prune", settings.prune );
	setAiProperty( "tigris.ai.keepProb", settings.keepProb );
	setAiProperty( "tigris.ai.thinkMillis", settings.thinkMillis );
	if ( settings.delay >= 0 )
	    moveDelaySeconds = settings.delay;

	new Thread(){ public void run() {
	    newGameFromMenu(); }}.start();
    }

    private void newGameFromMenu()
    {
	if ( ! ( _gameServer instanceof com.tigrisgame.rules.GameServerImpl ) ) {
	    _gamePanel.setStatusField( "Cannot start a new game: unsupported server." );
	    return;
	}
	com.tigrisgame.rules.GameServerImpl server =
	    (com.tigrisgame.rules.GameServerImpl) _gameServer;
	try {
	    try { server.abortGame(); } catch ( Exception e ) { /* ignore */ }

	    int numPlayers = _newGameNumPlayers;
	    if ( numPlayers < 2 || numPlayers > 4 )
		numPlayers = 4;
	    com.tigrisgame.rules.GameOptions options =
		new com.tigrisgame.rules.GameOptions( numPlayers );
	    options.randomMap = _newGameRandomMap;
	    server.newGame( options );

	    int humanDynasty = _newGameRequestedDynasty;
	    if ( humanDynasty < 0 || humanDynasty >= numPlayers )
		humanDynasty = 0;
	    setHumanDynasty( humanDynasty );

	    String [] playerNames =
		PlayerNames.choose( numPlayers, humanDynasty,
				    _newGameHumanName, new java.util.Random() );
	    setName( playerNames[ humanDynasty ] );

	    for ( int dynasty = 0; dynasty < numPlayers; dynasty ++ ) {
		if ( dynasty == humanDynasty ) {
		    server.assignPlayer( this, dynasty );
		    continue;
		}

		com.tigrisgame.rules.GameObserver ai =
		    createAI( server, _newGameAiName );
		((com.tigrisgame.rules.DefaultGameObserver) ai).
		    setName( playerNames[ dynasty ] );
		server.assignPlayer( ai, dynasty );
	    }

	    server.startGame();
	} catch ( Exception e ) {
	    e.printStackTrace();
	    _gamePanel.setStatusField( "New game failed: " + e.getMessage() );
	}
    }

    private void saveGame()
    {
	com.tigrisgame.rules.TigrisGame game = _gamePanel._game;
	if ( game == null ) {
	    _gamePanel.setStatusField( "No game to save." );
	    return;
	}

	String leader = "player";
	try {
	    leader = game.getPlayer( _humanDynasty ).getName();
	} catch ( Exception e ) {
	    // fall back to generic name
	}
	String dynasty = dynastyName( _humanDynasty );
	String stamp = new java.text.SimpleDateFormat( "yyyyMMdd-HHmmss" )
	    .format( new java.util.Date() );
	String filename = sanitizeForFilename( leader ) + "-" +
	    sanitizeForFilename( dynasty ) + "-" + stamp + ".save";

	JFileChooser fc = new JFileChooser();
	fc.setDialogTitle( "Save Game" );
	fc.setSelectedFile( new java.io.File( filename ) );
	if ( fc.showSaveDialog( _frame ) != JFileChooser.APPROVE_OPTION )
	    return;
	String path = fc.getSelectedFile().getPath();

	boolean ok = ResourceLoader.fileSaveObject( game, path );
	if ( ok ) {
	    _gamePanel.logEvent( "Game saved to " + path + "." );
	    _gamePanel.logEvent( "To resume later: java -jar dist/lib/tigrisgame.jar " +
				 path );
	    _gamePanel.setStatusField( "Saved game to " + path );
	} else {
	    _gamePanel.setStatusField( "Failed to save game to " + path );
	}
    }

    private void loadGameFromDialog()
    {
	JFileChooser fc = new JFileChooser();
	fc.setDialogTitle( "Load Game" );
	if ( fc.showOpenDialog( _frame ) != JFileChooser.APPROVE_OPTION )
	    return;
	final String path = fc.getSelectedFile().getPath();
	new Thread(){ public void run() {
	    loadGameFile( path ); }}.start();
    }

    private void loadGameFile( String path )
    {
	if ( ! ( _gameServer instanceof com.tigrisgame.rules.GameServerImpl ) ) {
	    _gamePanel.setStatusField( "Cannot load game: unsupported server." );
	    return;
	}
	com.tigrisgame.rules.GameServerImpl server =
	    (com.tigrisgame.rules.GameServerImpl) _gameServer;
	try {
	    try { server.abortGame(); } catch ( Exception e ) { /* ignore */ }

	    server.loadGame( path );

	    int numPlayers = server.getMoveHistory().getGame().getNumPlayers();
	    int humanDynasty = _humanDynasty;
	    if ( humanDynasty >= numPlayers ) {
		humanDynasty = 0;
		setHumanDynasty( humanDynasty );
	    }

	    // restore player names from the saved game when present.
	    String [] playerNames = new String[ numPlayers ];
	    for ( int i = 0; i < numPlayers; i++ ) {
		String n = null;
		try { n = server.getMoveHistory().getGame().getPlayer( i ).getName(); }
		catch ( Exception ex ) { /* ignore */ }
		if ( n == null || n.trim().length() == 0 )
		    n = "Player " + (i + 1);
		playerNames[ i ] = n;
	    }
	    setName( playerNames[ humanDynasty ] );

	    for ( int dynasty = 0; dynasty < numPlayers; dynasty ++ ) {
		if ( dynasty == humanDynasty ) {
		    server.assignPlayer( this, dynasty );
		    continue;
		}

		com.tigrisgame.rules.GameObserver ai =
		    createAI( server, _hintAiName );
		((com.tigrisgame.rules.DefaultGameObserver) ai).
		    setName( playerNames[ dynasty ] );
		server.assignPlayer( ai, dynasty );
	    }

	    _gamePanel.logEvent( "Loaded game from " + path + "." );
	    server.startGame();
	} catch ( Exception e ) {
	    e.printStackTrace();
	    _gamePanel.setStatusField( "Load failed: " + e.getMessage() );
	}
    }

    private static String sanitizeForFilename( String value )
    {
	if ( value == null )
	    return "unknown";
	String s = value.trim().toLowerCase();
	StringBuffer buf = new StringBuffer();
	for ( int i = 0; i < s.length(); i++ ) {
	    char c = s.charAt( i );
	    if ( (c >= 'a' && c <= 'z') ||
		 (c >= '0' && c <= '9') ||
		 c == '-' || c == '_' ) {
		buf.append( c );
	    } else if ( c == ' ' || c == '.' || c == '\t' ) {
		buf.append( '-' );
	    }
	    // skip other chars
	}
	String result = buf.toString();
	while ( result.indexOf( "--" ) >= 0 )
	    result = result.replace( "--", "-" );
	while ( result.startsWith( "-" ) )
	    result = result.substring( 1 );
	while ( result.endsWith( "-" ) )
	    result = result.substring( 0, result.length() - 1 );
	if ( result.length() == 0 )
	    return "unknown";
	return result;
    }
    public void undoMoves( int number )
    {
 	boolean oldMovesEnabled = _gamePanel.getMovesEnabled();
	_gamePanel.setMovesEnabled( false );
 	try {
 	    _gameServer.undoMoves( this, number );
 	} catch (ServerException se) {
 	    _gamePanel.setStatusField( se.getMessage() );
 	    _gamePanel.setMovesEnabled( oldMovesEnabled );
 	} catch (Exception e) {
 	    e.printStackTrace();
 	    _gamePanel.setStatusField( "Undo failed: " + e );
 	    _gamePanel.setMovesEnabled( oldMovesEnabled );
 	}
    }

    // **********************
    // Implement GameObserver
    // **********************
    
    public void gameStart( TigrisGame g )
    {
	super.gameStart( g );

	// record the start before any moves happen.  if this fails,
	// keep playing without result tracking.
	if ( _resultTracker != null ) {
	    try {
		_resultTracker.gameStarted();
	    }
	    catch ( IOException ioe ) {
		System.out.println( "Warning: could not record game start in " +
				    _resultTracker.getFile() + ": " +
				    ioe.getMessage());
	    }
	}

	// move history stuff ??
	//_moveHistory = new MoveHistory();
	//_moveHistoryPanel.setMoveHistory( _moveHistory );
	//_gameServer.observeGame( _moveHistory );

	// ASSUMES: that the move history will get all future calls
	// and only needs to be sent the game start,
	// if this is on a different thread as the server, that may not be the case.
	//_moveHistory.gameStart( g );
	_gamePanel.clearMoveLog();
	_gamePanel.setHumanDynasty( _humanDynasty );
	// listen on the view's game so VP awards log as they happen.
	_pendingVPs.removeAllElements();
	_vpGame = g;
	_humanGreeted = false;
	addGameListener( _vpLogger );
	_gamePanel.setGameView( g );
	_gamePanel.setMovesEnabled( false );
	_gamePanel.setPlayerView( g.getPlayer( _humanDynasty ) );
    }

    public void moveMade( Move move )
    {
	// VP awards fire from the view's replay of the move; collect
	// them so they log *after* the move line instead of before.
	_collectingVP = true;
	_pendingVPs.removeAllElements();
	try {
	    super.moveMade( move );
	}
	finally {
	    _collectingVP = false;
	}

	_gamePanel.logMove( move );
	for ( int ii=0; ii<_pendingVPs.size(); ii++ )
	    _gamePanel.logEvent( (String) _pendingVPs.elementAt(ii) );
	_pendingVPs.removeAllElements();

	_gamePanel.setGameView( getGame() );

	// pace the display for a human watching computer players:
	// pause after every move so the change to the board can be
	// seen (the human's own moves are shown with no pause).
	if ( move.getDynasty() != _humanDynasty && moveDelaySeconds > 0 ) {
	    try {
		Thread.sleep( (long)( moveDelaySeconds * 1000.0 ) );
	    }
	    catch ( InterruptedException ie ) {
		// fall through; just resume.
	    }
	}

	_gamePanel.setMovesEnabled( false );
    }

    public void showScreen( int dynasty, TileHolder tiles )
    {
	super.showScreen( dynasty, tiles );
	_gamePanel.setGameView( getGame() );
    }

    public void gameEnd( int [] order )
    {
	super.gameEnd( order );

	_gamePanel.setMovesEnabled( false );
	// refresh so the final state/score summary is shown even if the
	// last move update didn't render the game-over screen.
	_gamePanel.setGameView( getGame() );

	// order is null when a game is aborted, so leave the start
	// record incomplete in that case.
	if ( _resultTracker != null && order != null ) {
	    try {
		_resultTracker.gameEnded( humanWon() );
	    }
	    catch ( IOException ioe ) {
		System.out.println( "Warning: could not record game result in " +
				    _resultTracker.getFile() + ": " +
				    ioe.getMessage());
	    }
	}
// 	chatMsg( "The game has ended, finish order " + ArrayUtils.prettyPrint( order ));
    }

    /** true when the human player shares the best final score.
     * uses the same full four-sphere comparison as the game-over
     * screen, so an evenly matched game counts as a win.
     */
    private boolean humanWon()
    {
	TigrisGame game = _vpGame;
	if ( game == null )
	    game = getGame();
	if ( game == null || game.getNumPlayers() <= _humanDynasty )
	    return false;

	int [] human = game.getPlayer( _humanDynasty ).
	    getFinalVictoryPoints();
	for ( int ii=0; ii<game.getNumPlayers(); ii++ ) {
	    if ( ii == _humanDynasty )
		continue;
	    if ( PlayerScoreSorter.compare(
		     game.getPlayer( ii ).getFinalVictoryPoints(),
		     human ) > 0 )
		return false;
	}
	return true;
    }

    public void yourMove()
    {
	TigrisGame game = getGame();

	_gamePanel.setMovesEnabled( true );

	// update the context to the current game and player.
	//_moveHistoryPanel.setGameView( _game );

	_gamePanel.setGameView( game );
	// bind the panel to the real view-game player rather than a
	// clone: getGame() hands out a throwaway copy, so victory
	// points earned later (which mutate the real game) would
	// never show up until the screen got re-bound.
	if ( _vpGame != null )
	    _gamePanel.setPlayerView
		( _vpGame.getPlayer( _vpGame.getMoveDynasty()));
	else
	    _gamePanel.setPlayerView
		( game.getPlayer( game.getMoveDynasty()));

	// greet the human once, at the start of the first turn.
	if ( ! _humanGreeted && game != null &&
	     game.getMoveDynasty() == _humanDynasty ) {
	    TigrisGame view = ( _vpGame != null ) ? _vpGame : game;
	    Player human = view.getPlayer( _humanDynasty );
	    String name = ( human != null ) ? human.getName() : "You";
	    _gamePanel.logEvent( name + ", you rule the " +
				 dynastyName( _humanDynasty ) +
				 " dynasty!" );
	    _humanGreeted = true;
	}
    }

//     public void chatMsg( String msg )
//     {
// 	_chatArea.append( msg );
//     }

    // **********************
    // Implement ActionListener
    // **********************

    public void actionPerformed( ActionEvent ae )
    {
	if ( ae.getSource() instanceof Move ) {
	    Move move = (Move) ae.getSource();
	    try 
		{
		    _gameServer.makeMove( this, move );
		}
	    catch( IllegalMoveException ime )
		{
		    System.out.println("Illegal Move: " + ime.getMessage() );
		    _gamePanel.illegalMove( ime );
// 		    chatMsg( "Illegal Move: " + ime.getMessage() );
		    
		    // red colored sphere means illegal move.
		    // TODO ... what to do with this...
		    //playerLabel.setSphere( Sphere.RED );
		}
	    catch( Exception ex) {
		ex.printStackTrace();
	    }
	}
    }

    public static void main( String args[] ) throws Exception 
    {
	String saveFile = null;
	String resultsFile = null;
	String humanName = null;
	String dynastyArg = null;
	boolean randomMap = false;
	for ( int ii=0; ii<args.length; ii++ ) {
	    String arg = args[ii];
	    if ( arg.equals( "--results" ) ) {
		if ( ii + 1 < args.length )
		    resultsFile = args[ ++ii ];
		else
		    System.out.println( "Warning: --results needs a file path; " +
				       "game results will not be recorded." );
	    }
	    else if ( arg.startsWith( "--results=" ) ) {
		resultsFile = arg.substring( "--results=".length() );
	    }
	    else if ( arg.equals( "--name" ) ) {
		if ( ii + 1 < args.length )
		    humanName = args[ ++ii ];
		else
		    System.out.println( "Warning: --name needs a value; " +
				       "the human name will be chosen " +
				       "randomly." );
	    }
	    else if ( arg.startsWith( "--name=" ) ) {
		humanName = arg.substring( "--name=".length() );
	    }
	    else if ( arg.equals( "--dynasty" ) ) {
		if ( ii + 1 < args.length )
		    dynastyArg = args[ ++ii ];
		else
		    System.out.println( "Warning: --dynasty needs a value; " +
				       "using Lion." );
	    }
	    else if ( arg.startsWith( "--dynasty=" ) ) {
		dynastyArg = arg.substring( "--dynasty=".length() );
	    }
	    else if ( arg.equals( "--random-map" ) ) {
		randomMap = true;
	    }
	    else if ( arg.startsWith( "--random-map=" ) ) {
		String value = arg.substring( "--random-map=".length() );
		randomMap = value.equalsIgnoreCase( "true" ) ||
		    value.equalsIgnoreCase( "yes" ) ||
		    value.equals( "1" );
	    }
	    else if ( saveFile == null ) {
		saveFile = arg;
	    }
	    else {
		System.out.println( "Warning: ignoring extra argument " +
				   arg );
	    }
	}

	// also accept -Dtigris.* values for consistency with the other
	// GUI switches.
	if ( resultsFile == null )
	    resultsFile = System.getProperty( "tigris.results" );
	if ( humanName == null )
	    humanName = System.getProperty( "tigris.name" );
	if ( dynastyArg == null )
	    dynastyArg = System.getProperty( "tigris.dynasty" );
	if ( ! randomMap )
	    randomMap = Boolean.getBoolean( "tigris.randomMap" );

	if ( resultsFile != null ) {
	    resultsFile = resultsFile.trim();
	    if ( resultsFile.length() == 0 )
		resultsFile = null;
	}
	if ( humanName != null ) {
	    humanName = humanName.trim();
	    if ( humanName.length() == 0 )
		humanName = null;
	}

	int requestedDynasty = parseDynasty( dynastyArg );

	// remember command-line settings so the New Game menu item can
	// create the same kind of game.
	int newGameNumPlayers = intProperty( "tigris.players", 4 );
	if ( newGameNumPlayers < 2 || newGameNumPlayers > 4 )
	    newGameNumPlayers = 4;

	GameServerImpl server = new GameServerImpl();
	if ( saveFile != null ) {
	    if ( randomMap )
		System.out.println( "Warning: --random-map is ignored when " +
				   "loading a saved game." );
	    server.loadGame( saveFile );
	} else {
	    // how many seats?  the default is a 4 player game:
	    // you plus three computer opponents.  supported range [2..4].
	    int numPlayers = intProperty( "tigris.players", 4 );
	    if ( numPlayers < 2 || numPlayers > 4 ) {
		System.out.println("Warning: tigris.players=" + numPlayers +
				   " out of range [2..4], using 2.");
		numPlayers = 2;
	    }
	    com.tigrisgame.rules.GameOptions options =
		new com.tigrisgame.rules.GameOptions( numPlayers );
	    options.randomMap = randomMap;
	    server.newGame( options );
	}

	int numPlayers =
	    server.getMoveHistory().getGame().getNumPlayers();

	// the human's dynasty must exist in this game.  fall back to
	// Lion if a 2-player game was asked for Eagle or Dragon.
	int humanDynasty = requestedDynasty;
	if ( humanDynasty >= numPlayers ) {
	    System.out.println( "Warning: dynasty " + humanDynasty + " (" +
				dynastyName( humanDynasty ) +
				") does not exist in a " + numPlayers +
				" player game; using Lion (0)." );
	    humanDynasty = 0;
	}

	// default AI by seat count: MiniMaxAI is only fair head-to-head.
	// (-Dtigris.ai always wins if set explicitly.)
	String aiName = System.getProperty( "tigris.ai" );
	if ( aiName == null )
	    aiName = ( numPlayers == 2 ) ? "MiniMaxAI" : "MultiMaxAI";
	else
	    aiName = aiName.trim();

	if ( numPlayers > 2 && aiName.equalsIgnoreCase( "MiniMaxAI" ))
	    System.out.println("Warning: MiniMaxAI evaluates only the " +
			       "scores of players 0 and 1, which is not " +
			       "fair in a " + numPlayers + " player game.  " +
			       "Consider -Dtigris.ai=MultiMaxAI, which " +
			       "handles any number of players.");

	JFrame frame = new JFrame("Tigris & Euphrates");
	GUIGameClient client = new GUIGameClient( server );
	client._hintAiName = aiName;
	client._newGameAiName = aiName;
	client._newGameNumPlayers = newGameNumPlayers;
	client._newGameRequestedDynasty = requestedDynasty;
	client._newGameHumanName = humanName;
	client._newGameRandomMap = randomMap;
	client.setHumanDynasty( humanDynasty );

	// give every seat a unique name from the pool; --name lets the
	// human keep a specific name instead.
	String [] playerNames =
	    PlayerNames.choose( numPlayers, humanDynasty, humanName,
				new Random() );
	client.setName( playerNames[ humanDynasty ] );
	System.out.println( "You are " + playerNames[ humanDynasty ] +
			    " of the " + dynastyName( humanDynasty ) +
			    " dynasty." );

	if ( resultsFile != null ) {
	    client._resultTracker = new GameResultTracker( resultsFile );
	    System.out.println( "Recording game results to " + resultsFile );
	}
	frame.add( client._gamePanel );
	// attach the menu bar to the frame that is actually shown.
	// (the client constructor builds the menus on its own
	//  internal frame, which is never displayed when run
	//  from main.)
	frame.setJMenuBar( client._menuBar );

	// seat the human in the requested dynasty; every other seat is
	// an AI with its own randomly chosen name.
	for ( int dynasty = 0; dynasty < numPlayers; dynasty ++ ) {
	    if ( dynasty == humanDynasty ) {
		server.assignPlayer( client, dynasty );
		continue;
	    }

	    com.tigrisgame.rules.GameObserver ai = createAI( server, aiName );
	    // DefaultGameObserver.setName - the server copies this name
	    // into the Player record on assignPlayer().
	    ((com.tigrisgame.rules.DefaultGameObserver) ai).
		setName( playerNames[ dynasty ] );
	    server.assignPlayer( ai, dynasty );
	}
	
	frame.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
	// size the window to the components' preferred sizes, then trim
	// any leftover slack so the board opens with no extra space
	// around the map.
	frame.pack();
	client._gamePanel.tightenFrameToBoard( frame );
	GUIUtils.centerWindowOnScreen( frame );
	frame.setVisible( true );

	server.startGame();
    }

    // **********************
    // Hint
    // **********************

    private void showHint()
    {
	if ( ! _gamePanel.getMovesEnabled() || getGame() == null ) {
	    _gamePanel.logHint( "Hint: it's not your turn." );
	    return;
	}
	if ( _hintThinking ) {
	    _gamePanel.logHint( "Hint: already thinking..." );
	    return;
	}

	_hintThinking = true;
	try {
	    TigrisGame game = getGame();
	    if ( game == null || game.getState() == TigrisGame.GAME_OVER ) {
		_gamePanel.logHint( "Hint: no move available." );
		return;
	    }

	    _gamePanel.logHint( "Hint: thinking..." );

	    Move move = computeHintMove( game );
	    if ( move == null ) {
		_gamePanel.logHint( "Hint: no suggestion available." );
	    } else {
		String desc = describeMoveForHint( move, game );
		_gamePanel.logHint( "Hint: " + desc );
	    }
	}
	catch ( Throwable t ) {
	    t.printStackTrace();
	    _gamePanel.logHint( "Hint: failed (" + t.toString() + ")" );
	}
	finally {
	    _hintThinking = false;
	}
    }

    private Move computeHintMove( TigrisGame game )
    {
	com.tigrisgame.rules.GameObserver ai =
	    createAI( _gameServer, _hintAiName );

	if ( ai instanceof com.tigrisgame.ai.MiniMaxAI ) {
	    com.tigrisgame.ai.MiniMaxAI mm = (com.tigrisgame.ai.MiniMaxAI) ai;
	    return mm.miniMax( game );
	}
	if ( ai instanceof com.tigrisgame.ai.MultiMaxAI ) {
	    com.tigrisgame.ai.MultiMaxAI mm = (com.tigrisgame.ai.MultiMaxAI) ai;
	    return mm.miniMax( game );
	}
	if ( ai instanceof com.tigrisgame.ai.CraigAI ) {
	    com.tigrisgame.ai.CraigAI ca = (com.tigrisgame.ai.CraigAI) ai;
	    // CraigAI reads its game from the observer state.
	    ca.hintGame( (TigrisGame) game.clone() );
	    return ca.chooseMove();
	}

	return null;
    }

    private static String describeMoveForHint( Move move, TigrisGame game )
    {
	if ( move == null )
	    return "no move";

	StringBuffer strbuf = new StringBuffer();
	switch ( move.getType() )
	    {
	    case Move.POSITION_LEADER:
		strbuf.append( move.getSphere().toString().toLowerCase() +
			       " leader to " +
			       LocationImpl.formatLocation( move.getLocation() ));
		break;
	    case Move.PLACE_TILE:
		strbuf.append( move.getSphere().toString().toLowerCase() +
			       " tile at " +
			       LocationImpl.formatLocation( move.getLocation() ));
		break;
	    case Move.PLAY_CATASTROPHE:
		strbuf.append( "catastrophe at " +
			       LocationImpl.formatLocation( move.getLocation() ));
		break;
	    case Move.SWAP_TILES:
		strbuf.append( "swaps " + move.getTiles().getNumTiles() +
			       " tiles" );
		break;
	    case Move.CHOOSE_SPHERE:
		strbuf.append( "resolves conflict first for " +
			       move.getSphere().toString().toLowerCase() );
		break;
	    case Move.CHOOSE_SUPPORTERS:
		strbuf.append( "plays " + move.getTiles().getNumTiles() +
			       " supporter tile(s)" );
		break;
	    case Move.BUILD_MONUMENT:
		if ( move.getLocation() == null )
		    strbuf.append( "does not build a monument" );
		else
		    strbuf.append( "builds a " +
				   move.getSphere().toString().toLowerCase() +
				   "/" +
				   move.getSphere2().toString().toLowerCase() +
				   " monument at " +
				   LocationImpl.formatLocation(
				       move.getLocation() ));
		break;
	    case Move.CHOOSE_TREASURE:
		strbuf.append( "takes treasure from " +
			       LocationImpl.formatLocation( move.getLocation() ));
		break;
	    default:
		strbuf.append( Move.typeToString( move.getType() ));
		break;
	    }

	return strbuf.toString();
    }


    private void showHelpDialog( String title, String htmlBody )
    {
	if ( _helpDialog != null ) {
	    _helpDialog.dispose();
	    _helpDialog = null;
	}

	final javax.swing.JDialog dialog = new javax.swing.JDialog( _frame, title, false );
	dialog.setLayout( new BorderLayout() );

	int bodyPt = Math.max( 12, UIScale.scale( 12 ) );
	int h1Pt = Math.max( 16, UIScale.scale( 16 ) );
	int h2Pt = Math.max( 13, UIScale.scale( 13 ) );
	String html = "<html><head><style>"
	    + "body { font-family: Dialog, SansSerif, sans-serif; font-size: " + bodyPt + "pt; margin: 10px; }"
	    + "h1 { font-size: " + h1Pt + "pt; margin-top: 0; }"
	    + "h2 { font-size: " + h2Pt + "pt; margin-top: 14px; margin-bottom: 4px; }"
	    + "p { margin-top: 4px; margin-bottom: 8px; }"
	    + "ul { margin-top: 4px; margin-bottom: 8px; }"
	    + "li { margin-bottom: 4px; }"
	    + "code { font-family: Monospaced; }"
	    + "</style></head><body>" + htmlBody + "</body></html>";

	javax.swing.JEditorPane pane = new javax.swing.JEditorPane( "text/html", html );
	pane.setEditable( false );
	pane.setCaretPosition( 0 );
	pane.putClientProperty( javax.swing.JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE );
	pane.setFont( UIScale.createFont( "Dialog", Font.PLAIN, 12 ) );

	javax.swing.JScrollPane scroll = new javax.swing.JScrollPane( pane );
	scroll.setPreferredSize( new Dimension( UIScale.scale( 760 ), UIScale.scale( 560 ) ) );
	dialog.add( scroll, BorderLayout.CENTER );

	javax.swing.JButton close = new javax.swing.JButton( "Close" );
	close.setFont( UIScale.createFont( "Dialog", Font.PLAIN, 12 ) );
	close.addActionListener( new ActionListener() {
	    public void actionPerformed( ActionEvent ae ) {
		dialog.dispose();
		if ( _helpDialog == dialog )
		    _helpDialog = null;
	    }});
	javax.swing.JPanel south = new javax.swing.JPanel();
	south.add( close );
	dialog.add( south, BorderLayout.SOUTH );

	dialog.addWindowListener( new WindowAdapter() {
	    public void windowClosing( WindowEvent e ) {
		dialog.dispose();
		if ( _helpDialog == dialog )
		    _helpDialog = null;
	    }
	});
	dialog.pack();
	dialog.setLocationRelativeTo( _frame );
	_helpDialog = dialog;
	dialog.setVisible( true );
    }

    private static String rulesText()
    {
	return HelpContent.RULES;
    }

    private static String featuresText()
    {
	return HelpContent.FEATURES;
    }

    private static String strategyText()
    {
	return HelpContent.STRATEGY;
    }

    // **********************
    // AI configuration
    // **********************

    /** build the AI opponent for one seat.
     * <ul>
     * <li>tigris.ai = MiniMaxAI | MultiMaxAI | CraigAI -- passed in by
     *     main, which picks the default by player count</li>
     * <li>tigris.ai.actionDepth = N</li>
     * <li>tigris.ai.trueDepth = N</li>
     * <li>tigris.ai.prune = N</li>
     * <li>tigris.ai.keepProb = X</li>
     * <li>tigris.ai.thinkMillis = N (CraigAI only: wall-clock cut)</li>
     * </ul>
     */
    private static com.tigrisgame.rules.GameObserver
	createAI( GameServer gameServer, String aiName )
    {
	int actionDepth = intProperty( "tigris.ai.actionDepth", -1 );
	int trueDepth   = intProperty( "tigris.ai.trueDepth", -1 );
	int pruneSize   = intProperty( "tigris.ai.prune", -1 );
	double keepProb = doubleProperty( "tigris.ai.keepProb", -1 );

	if ( aiName.equalsIgnoreCase( "CraigAI" ) ) {
	    // CraigAI takes its game server in the constructor
	    // (it has no setGameServer).
	    com.tigrisgame.ai.CraigAI ai =
		new com.tigrisgame.ai.CraigAI( gameServer );
	    // CraigAI is time-limited, not node-limited: interpret
	    // actionDepth as its search depth and add a think-time switch.
	    if ( actionDepth >= 0 )
		ai.setThinkActionDepth( actionDepth );
	    int thinkMillis = intProperty( "tigris.ai.thinkMillis", -1 );
	    if ( thinkMillis >= 0 )
		ai.setThinkTime( thinkMillis );
	    return ai;
	}

	if ( aiName.equalsIgnoreCase( "MultiMaxAI" ) ) {
	    // MultiMaxAI() defaults are (2, 20, 80).
	    com.tigrisgame.ai.MultiMaxAI ai =
		( actionDepth < 0 && trueDepth < 0 && pruneSize < 0 ) ?
		new com.tigrisgame.ai.MultiMaxAI() :
		new com.tigrisgame.ai.MultiMaxAI
		    ( (actionDepth < 0) ? 2 : actionDepth,
		      (trueDepth < 0) ? 20 : trueDepth,
		      (pruneSize < 0) ? 80 : pruneSize );
	    ai.setGameServer( gameServer );
	    if ( keepProb >= 0 )
		ai.setKeepProb( keepProb );
	    return ai;
	}

	// default: MiniMaxAI.  class defaults are (2, 20, 80).
	com.tigrisgame.ai.MiniMaxAI ai =
	    ( actionDepth < 0 && trueDepth < 0 && pruneSize < 0 ) ?
	    new com.tigrisgame.ai.MiniMaxAI() :
	    new com.tigrisgame.ai.MiniMaxAI
		( null,
		  (actionDepth < 0) ? 2 : actionDepth,
		  (trueDepth < 0) ? 20 : trueDepth,
		  (pruneSize < 0) ? 80 : pruneSize );
	ai.setGameServer( gameServer );
	if ( keepProb >= 0 )
	    ai.setKeepProb( keepProb );
	return ai;
    }

    /** apply a dialog-selected AI tuning value; -1 means "unset". */
    private static void setAiProperty( String name, int value )
    {
	if ( value >= 0 )
	    System.setProperty( name, Integer.toString( value ) );
	else
	    System.clearProperty( name );
    }

    private static void setAiProperty( String name, double value )
    {
	if ( value >= 0 )
	    System.setProperty( name, Double.toString( value ) );
	else
	    System.clearProperty( name );
    }

    private static int intProperty( String name, int dflt )
    {
	String value = System.getProperty( name );
	if ( value == null )
	    return dflt;
	try {
	    return Integer.parseInt( value.trim() );
	}
	catch ( NumberFormatException nfe ) {
	    System.out.println("Warning: bad value for " + name +
			       "=\"" + value + "\", using " + dflt );
	    return dflt;
	}
    }

    private static double doubleProperty( String name, double dflt )
    {
	String value = System.getProperty( name );
	if ( value == null )
	    return dflt;
	try {
	    return Double.parseDouble( value.trim() );
	}
	catch ( NumberFormatException nfe ) {
	    System.out.println("Warning: bad value for " + name +
			       "=\"" + value + "\", using " + dflt );
	    return dflt;
	}
    }

    /** accept a dynasty as a number (0-3) or a name
     * (Lion, Ox, Eagle, Dragon).  defaults to Lion.
     */
    private static int parseDynasty( String value )
    {
	if ( value == null )
	    return 0;

	String text = value.trim();
	if ( text.length() == 0 )
	    return 0;
	if ( text.equalsIgnoreCase( "Lion" ) )
	    return 0;
	if ( text.equalsIgnoreCase( "Ox" ) )
	    return 1;
	if ( text.equalsIgnoreCase( "Eagle" ) )
	    return 2;
	if ( text.equalsIgnoreCase( "Dragon" ) )
	    return 3;

	try {
	    int dynasty = Integer.parseInt( text );
	    if ( dynasty >= 0 && dynasty < DYNASTY_NAMES.length )
		return dynasty;
	}
	catch ( NumberFormatException nfe ) {
	    // fall through to the warning below.
	}

	System.out.println( "Warning: unknown dynasty \"" + value +
			    "\"; using Lion (0)." );
	return 0;
    }
}
