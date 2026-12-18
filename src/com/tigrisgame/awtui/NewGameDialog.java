/* File: NewGameDialog.java
 * Description: Modal AWT form for starting a new game.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Checkbox;
import java.awt.Choice;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;
import java.awt.Point;
import java.awt.SystemColor;
import java.awt.TextArea;
import java.awt.TextField;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/** Modal dialog used by the New Game menu item. */
final class NewGameDialog extends Dialog
    implements ActionListener
{
    static final class NewGameSettings
    {
	int numPlayers;
	int dynasty;
	String humanName;
	boolean randomMap;
	String aiName;
	double delay;
	int actionDepth;
	int trueDepth;
	int prune;
	double keepProb;
	int thinkMillis;
    }

    private static final Font FORM_FONT =
	UIScale.createFont( "Dialog", Font.PLAIN, 12 );
    private static final Font HELP_FONT =
	UIScale.createFont( "Dialog", Font.BOLD, 10 );
    private static final Font TIP_FONT =
	UIScale.createFont( "Dialog", Font.PLAIN, 12 );

    // Help wording is taken from the README command-line switch table.
    private static final String HELP_PLAYERS =
	"(GUI, new games only) number of seats, 2-4 (default 4). " +
	"The human takes the selected dynasty; every other seat is an " +
	"AI opponent.";
    private static final String HELP_NAME =
	"(GUI) set the human player's name instead of choosing one " +
	"randomly. -Dtigris.name=<name> is equivalent. " +
	"Leave blank for random choice.";
    private static final String HELP_DYNASTY =
	"(GUI) choose the human player's dynasty: Lion/0 (default), " +
	"Ox/1, Eagle/2, or Dragon/3. " +
	"-Dtigris.dynasty=<dynasty> is equivalent";
    private static final String HELP_RANDOM_MAP =
	"--random-map (or -Dtigris.randomMap=true) generates a random " +
	"board layout with the same number of river cells as the default " +
	"map; rivers grow by random walks from the board edge and avoid " +
	"2x2/parallel runs most of the time. The map always keeps 10 " +
	"starting temples: the four * temples stay within three spaces " +
	"of their corners and no two temples are closer than two spaces " +
	"apart, and temples are never placed on (or next to) a river.";
    private static final String HELP_AI =
	"choose the AI opponent class (default: MiniMaxAI for 2 players, " +
	"MultiMaxAI for 3-4 players)";
    private static final String HELP_DELAY =
	"(GUI) seconds to pause after each opponent move so you can see " +
	"the change to the board (default 3; fractions allowed, " +
	"0 turns pacing off)";
    private static final String HELP_ACTION_DEPTH =
	"how many full actions deep the AI searches " +
	"(default 2 for both MiniMaxAI and MultiMaxAI)";
    private static final String HELP_TRUE_DEPTH =
	"how many total moves (plies) deep the AI searches " +
	"(default 20 for both MiniMaxAI and MultiMaxAI)";
    private static final String HELP_PRUNE =
	"branch factor: candidate moves kept per node " +
	"(default 80; 1000 ~= unlimited) -- for MultiMaxAI, values above " +
	"~150 are a no-op";
    private static final String HELP_KEEP_PROB =
	"prune assumed opponent support hands below probability X " +
	"(default 0.001; mostly meaningful for MultiMaxAI)";
    private static final String HELP_THINK_MILLIS =
	"(CraigAI only) wall-clock think time per move (default 30000)";

    private final Choice playersChoice = new Choice();
    private final TextField nameField = new TextField( 20 );
    private final Choice dynastyChoice = new Choice();
    private final Checkbox randomMapBox = new Checkbox( "Random map" );
    private final Choice aiChoice = new Choice();
    private final TextField delayField = new TextField( 8 );
    private final TextField actionDepthField = new TextField( 8 );
    private final TextField trueDepthField = new TextField( 8 );
    private final TextField pruneField = new TextField( 8 );
    private final TextField keepProbField = new TextField( 8 );
    private final TextField thinkMillisField = new TextField( 8 );

    private final Label message = new Label( " " );
    private final List<HelpLabel> helpLabels = new ArrayList<HelpLabel>();

    private boolean started = false;
    private NewGameSettings settings = null;

    private final String initialName;
    private final boolean initialRandomMap;
    private final String initialDelay;
    private final String initialActionDepth;
    private final String initialTrueDepth;
    private final String initialPrune;
    private final String initialKeepProb;
    private final String initialThinkMillis;
    private final int initialPlayers;
    private final int initialDynasty;
    private final String initialAiName;

    private NewGameDialog( Frame parent, int numPlayers, int dynasty,
			   String humanName, boolean randomMap, String aiName )
    {
	super( parent, "New Game", true );

	initialPlayers = ( numPlayers >= 2 && numPlayers <= 4 ) ? numPlayers : 4;
	initialDynasty = ( dynasty >= 0 && dynasty < 4 ) ? dynasty : 0;
	initialName = ( humanName == null ) ? "" : humanName.trim();
	initialRandomMap = randomMap;
	initialAiName = validAiName( aiName, initialPlayers );
	initialDelay = prop( "tigris.delay", "3" );
	initialActionDepth = prop( "tigris.ai.actionDepth", "2" );
	initialTrueDepth = prop( "tigris.ai.trueDepth", "20" );
	initialPrune = prop( "tigris.ai.prune", "80" );
	initialKeepProb = prop( "tigris.ai.keepProb", "0.001" );
	initialThinkMillis = prop( "tigris.ai.thinkMillis", "30000" );

	for ( int ii=2; ii<=4; ii++ )
	    playersChoice.addItem( Integer.toString( ii ) );
	String [] dynasties = { "Lion", "Ox", "Eagle", "Dragon" };
	for ( int ii=0; ii<dynasties.length; ii++ )
	    dynastyChoice.addItem( dynasties[ii] );
	for ( int ii=0; ii<AI_NAMES.length; ii++ )
	    aiChoice.addItem( AI_NAMES[ii] );

	playersChoice.addItemListener( new ItemListener() {
	    public void itemStateChanged( ItemEvent e ) {
		if ( e.getStateChange() == ItemEvent.SELECTED )
		    updateAiChoices();
	    }
	});

	setLayout( new BorderLayout() );
	add( buildForm(), BorderLayout.CENTER );

	Panel buttons = new Panel();
	Button startButton = new Button( "Start" );
	Button resetButton = new Button( "Reset" );
	Button cancelButton = new Button( "Cancel" );
	startButton.setFont( FORM_FONT );
	resetButton.setFont( FORM_FONT );
	cancelButton.setFont( FORM_FONT );
	startButton.addActionListener( this );
	resetButton.addActionListener( this );
	cancelButton.addActionListener( this );
	buttons.add( startButton );
	buttons.add( resetButton );
	buttons.add( cancelButton );
	add( buttons, BorderLayout.SOUTH );

	addWindowListener( new WindowAdapter() {
	    public void windowClosing( WindowEvent e ) { dispose(); }
	});

	resetToInitialValues();
	pack();
	setLocationRelativeTo( parent );
    }

    static NewGameSettings showDialog( Frame parent, int numPlayers,
				       int dynasty, String humanName,
				       boolean randomMap, String aiName )
    {
	NewGameDialog dialog = new NewGameDialog( parent, numPlayers, dynasty,
						 humanName, randomMap, aiName );
	dialog.setVisible( true );
	return dialog.started ? dialog.settings : null;
    }

    public void dispose()
    {
	for ( HelpLabel help : helpLabels )
	    help.disposeTip();
	super.dispose();
    }

    private Panel buildForm()
    {
	Panel panel = new Panel( new GridBagLayout() );
	GridBagConstraints c = new GridBagConstraints();
	c.insets = new Insets( UIScale.scale( 3 ), UIScale.scale( 5 ),
			       UIScale.scale( 3 ), UIScale.scale( 5 ) );
	c.anchor = GridBagConstraints.WEST;

	int row = 0;
	addRow( panel, c, row++, "Players:", playersChoice, HELP_PLAYERS );
	addRow( panel, c, row++, "Leader name:", nameField, HELP_NAME );
	addRow( panel, c, row++, "Dynasty:", dynastyChoice, HELP_DYNASTY );
	addRow( panel, c, row++, "", randomMapBox, HELP_RANDOM_MAP );
	addRow( panel, c, row++, "AI:", aiChoice, HELP_AI );
	addRow( panel, c, row++, "Move delay (s):", delayField, HELP_DELAY );
	addRow( panel, c, row++, "AI action depth:", actionDepthField,
		HELP_ACTION_DEPTH );
	addRow( panel, c, row++, "AI true depth:", trueDepthField,
		HELP_TRUE_DEPTH );
	addRow( panel, c, row++, "AI prune:", pruneField, HELP_PRUNE );
	addRow( panel, c, row++, "AI keep prob:", keepProbField,
		HELP_KEEP_PROB );
	addRow( panel, c, row++, "CraigAI ms:", thinkMillisField,
		HELP_THINK_MILLIS );

	c.gridx = 0;
	c.gridy = row;
	c.gridwidth = 3;
	c.fill = GridBagConstraints.HORIZONTAL;
	message.setFont( FORM_FONT );
	panel.add( message, c );
	return panel;
    }

    private void addRow( Panel panel, GridBagConstraints c, int row,
			 String label, Component comp, String help )
    {
	Label textLabel = new Label( label );
	textLabel.setFont( FORM_FONT );
	comp.setFont( FORM_FONT );
	HelpLabel helpLabel = new HelpLabel( help );
	helpLabels.add( helpLabel );

	c.gridwidth = 1;
	c.gridx = 0;
	c.gridy = row;
	panel.add( textLabel, c );
	c.gridx = 1;
	panel.add( comp, c );
	c.gridx = 2;
	panel.add( helpLabel, c );
    }

    /** A scaled "?" label whose hover window shows README help text. */
    private final class HelpLabel extends Label
    {
	private final Window tipWindow;

	HelpLabel( String help )
	{
	    super( "?" );
	    setFont( HELP_FONT );
	    setForeground( Color.blue );

	    tipWindow = new Window( NewGameDialog.this );
	    tipWindow.setFocusableWindowState( false );
	    tipWindow.setLayout( new BorderLayout() );
	    String wrapped = wrap( help, 50 );
	    int rows = Math.max( 2, wrapped.split( "\n", -1 ).length );
	    TextArea text = new TextArea( wrapped, rows, 50,
					  TextArea.SCROLLBARS_NONE );
	    text.setEditable( false );
	    text.setFont( TIP_FONT );
	    text.setBackground( SystemColor.info );
	    tipWindow.add( text, BorderLayout.CENTER );
	    tipWindow.pack();

	    addMouseListener( new MouseAdapter() {
		public void mouseEntered( MouseEvent e ) { showTip(); }
		public void mouseExited( MouseEvent e ) { hideTip(); }
	    });
	}

	private void showTip()
	{
	    Point at = getLocationOnScreen();
	    int x = at.x + getWidth();
	    int y = at.y - ( tipWindow.getHeight() / 2 );
	    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
	    x = Math.max( 0, Math.min( x, screen.width - tipWindow.getWidth() ));
	    y = Math.max( 0, Math.min( y, screen.height - tipWindow.getHeight() ));
	    tipWindow.setLocation( x, y );
	    tipWindow.setVisible( true );
	    tipWindow.toFront();
	}

	private void hideTip()
	{
	    tipWindow.setVisible( false );
	}

	void disposeTip()
	{
	    hideTip();
	    tipWindow.dispose();
	}

	private String wrap( String text, int width )
	{
	    StringBuilder out = new StringBuilder();
	    int column = 0;
	    String [] words = text.split( " " );
	    for ( int ii=0; ii<words.length; ii++ ) {
		String word = words[ii];
		if ( column > 0 && column + word.length() + 1 > width ) {
		    out.append( '\n' );
		    column = 0;
		}
		else if ( column > 0 ) {
		    out.append( ' ' );
		    column ++;
		}
		out.append( word );
		column += word.length();
	    }
	    return out.toString();
	}
    }

    private static final String [] AI_NAMES = {
	"MiniMaxAI", "MultiMaxAI", "CraigAI"
    };

    private static String prop( String name, String dflt )
    {
	String value = System.getProperty( name );
	return ( value == null ) ? dflt : value.trim();
    }

    private static String validAiName( String aiName, int numPlayers )
    {
	if ( numPlayers > 2 && aiName != null &&
	     aiName.equalsIgnoreCase( "MiniMaxAI" ) )
	    return "MultiMaxAI";
	if ( aiName != null ) {
	    for ( int ii=0; ii<AI_NAMES.length; ii++ )
		if ( aiName.equalsIgnoreCase( AI_NAMES[ii] ) )
		    return AI_NAMES[ii];
	}
	return ( numPlayers == 2 ) ? "MiniMaxAI" : "MultiMaxAI";
    }

    private void resetToInitialValues()
    {
	playersChoice.select( Integer.toString( initialPlayers ) );
	nameField.setText( initialName );
	dynastyChoice.select( initialDynasty );
	randomMapBox.setState( initialRandomMap );
	aiChoice.select( validAiName( initialAiName, initialPlayers ) );
	delayField.setText( initialDelay );
	actionDepthField.setText( initialActionDepth );
	trueDepthField.setText( initialTrueDepth );
	pruneField.setText( initialPrune );
	keepProbField.setText( initialKeepProb );
	thinkMillisField.setText( initialThinkMillis );
	updateAiChoices();
	message.setText( " " );
    }

    /** MiniMaxAI is only valid for 2-player games. */
    private void updateAiChoices()
    {
	int numPlayers = Integer.parseInt( playersChoice.getSelectedItem() );
	String selected = aiChoice.getSelectedItem();
	if ( selected == null )
	    selected = "MultiMaxAI";

	if ( numPlayers > 2 ) {
	    for ( int ii=0; ii<aiChoice.getItemCount(); ii++ )
		if ( aiChoice.getItem( ii ).equals( "MiniMaxAI" ) ) {
		    aiChoice.remove( ii );
		    break;
		}
	    if ( selected.equals( "MiniMaxAI" ) ) {
		aiChoice.select( "MultiMaxAI" );
		message.setText( "MiniMaxAI requires exactly 2 players." );
	    }
	} else {
	    boolean found = false;
	    for ( int ii=0; ii<aiChoice.getItemCount(); ii++ )
		if ( aiChoice.getItem( ii ).equals( "MiniMaxAI" ) )
		    found = true;
	    if ( ! found )
		aiChoice.add( "MiniMaxAI" );
	}
    }

    public void actionPerformed( ActionEvent ae )
    {
	String command = ae.getActionCommand();
	if ( command.equals( "Cancel" ) ) {
	    dispose();
	    return;
	}
	if ( command.equals( "Reset" ) ) {
	    resetToInitialValues();
	    return;
	}
	if ( ! command.equals( "Start" ) )
	    return;

	updateAiChoices();
	NewGameSettings s = new NewGameSettings();
	try {
	    s.numPlayers = Integer.parseInt( playersChoice.getSelectedItem() );
	    s.dynasty = dynastyChoice.getSelectedIndex();
	    s.humanName = nameField.getText().trim();
	    if ( s.humanName.length() == 0 )
		s.humanName = null;
	    s.randomMap = randomMapBox.getState();
	    s.aiName = aiChoice.getSelectedItem();
	    s.delay = parseDouble( delayField.getText(), 3.0 );
	    s.actionDepth = parseInt( actionDepthField.getText(), 2 );
	    s.trueDepth = parseInt( trueDepthField.getText(), 20 );
	    s.prune = parseInt( pruneField.getText(), 80 );
	    s.keepProb = parseDouble( keepProbField.getText(), 0.001 );
	    s.thinkMillis = parseInt( thinkMillisField.getText(), 30000 );
	} catch ( NumberFormatException nfe ) {
	    message.setText( "Invalid number: " + nfe.getMessage() );
	    return;
	}

	settings = s;
	started = true;
	dispose();
    }

    private static int parseInt( String text, int dflt )
    {
	if ( text == null || text.trim().length() == 0 )
	    return dflt;
	return Integer.parseInt( text.trim() );
    }

    private static double parseDouble( String text, double dflt )
    {
	if ( text == null || text.trim().length() == 0 )
	    return dflt;
	return Double.parseDouble( text.trim() );
    }
}
