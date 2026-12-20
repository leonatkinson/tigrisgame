/* File: SelectionPanel.java
 * Description:  Panel showing an icon of the current selection.
 * Copyright (c) 2000-2007, Craig Moffitt.  All Rights Reserved.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import com.tigrisgame.rules.*;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class SelectionPanel extends JPanel
{
    private JLabel _topText = new JLabel();
    // running game log; everything (moves and instructions) is
    // appended to the bottom, and the view auto-scrolls to follow.
    private JTextArea _bottomText = new JTextArea( "", 1, 1 );
    private JScrollPane _bottomScroll = new JScrollPane( _bottomText,
	JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
	JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );
    // instructions are re-set on every screen update; only log them
    // when the prompt text actually changes, so repeated resets
    // (even interleaved with move entries) do not spam the log.
    private String _lastInstruction = "";
    // only log selection prompts when it is the player's turn to act.
    private boolean _logPrompts = false;
    // the prompt currently at the end of the log (so it can be
    // removed once the player acts or the turn ends).
    private String _loggedPromptText = null;
    private TigrisIcon _selectedIcon = new TigrisIcon();
    private Object _selectedObject;
    private int _tileWidth, _tileHeight;

    public SelectionPanel()
    {
	super( new BorderLayout() );
	JPanel northPanel = new JPanel( new BorderLayout() );
	Font uiFont = UIScale.createFont( "Dialog", Font.PLAIN, 12 );
	_topText.setFont( uiFont );
	_bottomText.setFont( uiFont );
	_bottomText.setEditable( false );
	_bottomText.setLineWrap( true );
	_bottomText.setWrapStyleWord( true );
	_topText.setOpaque( true );
	_topText.setBackground( TigrisGraphics.landColor );
	_topText.setForeground( TigrisGraphics.blackTileColor );
	northPanel.setBackground( TigrisGraphics.landColor );
	setBackground( TigrisGraphics.landColor );
	northPanel.add( BorderLayout.NORTH, _topText );
	northPanel.add( BorderLayout.CENTER, _selectedIcon );
	add( BorderLayout.NORTH, northPanel );
	add( BorderLayout.CENTER, _bottomScroll );
    }

    public void setSelectedObject( Object obj )
    {
	_selectedIcon.setSelectedObject( obj );
	_selectedObject = obj;
	updateBottomText();
    }

    public void setTopText( String topText )
    {
	_topText.setText( topText );
    }

    /** show an instruction prompt: appended to the log only when the
     * prompt changes (these are re-set constantly by screen updates).
     */
    public void setBottomText( String bottomText )
    {
	if ( bottomText == null )
	    return;
	// always remember the latest prompt, but only write it to the
	// log when prompts are enabled (the human's turn).
	if ( bottomText.equals( _lastInstruction ) )
	    return;
	_lastInstruction = bottomText;
	if ( ! _logPrompts )
	    return;
	logToBottom( "\u2192", bottomText );
    }

    /** log a status/prompt message immediately (used for explicit
     *  status messages such as undo requests).
     */
    public void setStatusText( String msg )
    {
	if ( msg == null || msg.equals( _lastInstruction ) )
	    return;
	_lastInstruction = msg;
	logToBottom( "\u2192", msg );
    }

    /** show a persistent info message (not removed like a turn prompt). */
    public void setInfoText( String msg )
    {
	if ( msg == null || msg.equals( _lastInstruction ) )
	    return;
	removeLoggedPrompt();
	_lastInstruction = msg;
	String block = formatBlock( "\u2022", msg );
	_bottomText.append( block );
	_bottomText.setCaretPosition( _bottomText.getText().length() );
    }

    /** always log a message (game moves etc.) to the bottom of the
     * log.
     */
    public void logMessage( String msg )
    {
	if ( msg == null )
	    return;
	logToBottom( "\u2022", msg );
    }

    private void logToBottom( String prefix, String msg )
    {
	// prompts should not linger: remove any previous prompt when a
	// new prompt replaces it or when a non-prompt entry is logged.
	removeLoggedPrompt();

	String block = formatBlock( prefix, msg );
	_bottomText.append( block );
	if ( "\u2192".equals( prefix ) )
	    _loggedPromptText = block;
	// keep the newest (bottom) entries visible.
	_bottomText.setCaretPosition( _bottomText.getText().length() );
    }

    private String formatBlock( String prefix, String msg )
    {
	StringBuffer buf = new StringBuffer();
	String[] lines = msg.split( "\n", -1 );
	for ( int i = 0; i < lines.length; i++ ) {
	    if ( i == 0 )
		buf.append( prefix + " " + lines[i] );
	    else
		buf.append( "  " + lines[i] );
	    buf.append( "\n" );
	}
	return buf.toString();
    }

    /** remove the last logged prompt, if any (used once the player
     *  acts or the turn ends so prompts don't linger in the log).
     */
    public void removeLoggedPrompt()
    {
	if ( _loggedPromptText == null )
	    return;
	String text = _bottomText.getText();
	if ( text.endsWith( _loggedPromptText ) ) {
	    String newText = text.substring
		( 0, text.length() - _loggedPromptText.length() );
	    _bottomText.setText( newText );
	    _bottomText.setCaretPosition( newText.length() );
	}
	_loggedPromptText = null;
    }

    /** start a fresh log (called at the start of each game). */
    public void clearBottomText()
    {
	_lastInstruction = "";
	_logPrompts = false;
	_loggedPromptText = null;
	_bottomText.setText( "" );
	_bottomText.setCaretPosition( 0 );
    }

    /** enable/disable logging of player prompts.  when re-enabled,
     *  the next prompt update is logged so the player sees what to do.
     */
    public void setPromptsEnabled( boolean enabled )
    {
	_logPrompts = enabled;
	if ( ! enabled ) {
	    // turn ended/disabled: drop the prompt so the log stays clean.
	    removeLoggedPrompt();
	} else {
	    // allow the next prompt to be logged even if the text is
	    // unchanged (it was suppressed while moves were disabled).
	    _lastInstruction = "";
	}
    }

    public void setTileSize( int width, int height )
    {
	_tileWidth = width;
	_tileHeight = height;
	_selectedIcon.setTileSize( width, height );
    }

    public void updateBottomText()
    {
	if ( _selectedObject == null ) {
	    setBottomText("click on a leader, tile, catastrophe, " +
			  "or click the tile bag to swap" );	    
	} else if ( _selectedObject instanceof Catastrophe ) {
	    setBottomText("catastrophe selected, click on the board to place it");
	} else if ( _selectedObject instanceof Tile ) {
	    Tile tile = (Tile) _selectedObject;
	    setBottomText( tile.toString().toLowerCase() + 
			   " tile selected, click on the board to place it");
	} else if ( _selectedObject instanceof Leader ) {
	    Leader lead = (Leader) _selectedObject;
	    setBottomText( (new Sphere( lead.getSphere() )
			    .toString().toLowerCase()) + 
			   " tile selected, click on the board to place it");
	} else if ( _selectedObject instanceof TileBag ) {
	    TileBag tiles = (TileBag) _selectedObject;
	    StringBuffer strbuf = new StringBuffer("swapping tiles \n{");
	    Sphere [] spheres = Sphere.getSpheres();
	    boolean first = true;
	    for ( int ss=0; ss<spheres.length; ss++) {
		int tnum = tiles.getNumTiles( spheres[ss] );
		if ( tnum > 0 ) {
		    if ( ! first ) {
			strbuf.append(",");
		    }
		    strbuf.append( " " + tnum + " " + 
				   spheres[ss].toString().toLowerCase() );
		    first = false;
		}
	    }
	    if ( tiles.getNumTiles() == 0 )
		strbuf.append(" None ");

	    strbuf.append("}");
	    strbuf.append(" \nclick more tiles, ok, tilebag, or cancel");
	    setBottomText( strbuf.toString() );
	} 
    }
//      public Dimension getMinimumSize()
//      {
//  	Dimension minSize = new Dimension(3,3);
//  	return minSize;
//      }
    
//      public Dimension getPreferredSize()
//      {
//  	return getMinimumSize();
//      }
}

