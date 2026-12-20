/* File: TigrisGraphics.java
 * Description:  Graphics algorithms for drawing icons and colors in awt.
 * Copyright (c) 2000-2007, Craig Moffitt.  All Rights Reserved.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import com.tigrisgame.rules.Leader;
import com.tigrisgame.rules.Monument;
import com.tigrisgame.rules.Sphere;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class TigrisGraphics
{
    Graphics m_g;

    private static final String ICON_PATH =
	"/com/tigrisgame/awtui/icons/";
    private static final String [] dynastyIconNames = {
	"dynasty-0-lion.png",
	"dynasty-1-ox.png",
	"dynasty-2-eagle.png",
	"dynasty-3-dragon.png"
    };
    // indexed by Sphere colour code: black palace, red temple,
    // blue farm, green market.
    private static final String [] tileIconNames = {
	"tile-black-palace.png",
	"tile-red-temple.png",
	"tile-blue-farm.png",
	"tile-green-market.png"
    };
    private static final String monumentIconName = "monument.png";
    private static BufferedImage [] dynastyIconMasks;
    private static BufferedImage [] tileIconMasks;
    private static BufferedImage monumentIconMask;
    private static boolean dynastyIconsLoaded = false;
    private static boolean tileIconsLoaded = false;
    private static boolean monumentIconLoaded = false;
    private static final Map<String, BufferedImage> iconCache =
	new HashMap<String, BufferedImage>();

    // COLORS
    // XXXTileColor is the background color of the tile (background)
    // XXXOffColor is the color of the writing of the tile (foreground)
    
    public static final Color
	waterColor       = new Color( 0x6666CC ),
	landColor        = new Color( 0xFFCC99 ),
	gridColor        = new Color( 0x333333 ), 
	monBgColor       = new Color( 0xCC9966 ),
	catColor         = new Color( 0xFF3333 ),
	catBgColor       = new Color( 0xCCCCCC ),
	blackTileColor   = new Color( 0x333333 ), 
	blackOffColor    = new Color( 0xFFCC33 ),
	redTileColor     = new Color( 0xFF3333 ),
	redOffColor      = new Color( 0x333333 ),
	greenTileColor   = new Color( 0x339933 ),
	greenOffColor    = new Color( 0x333333 ),
	blueTileColor    = new Color( 0x0000CC ),
	blueOffColor     = new Color( 0x99CCCC ),//new Color( 0x99CCFF ),
	treasureColor    = new Color( 0xFFCC33 ),
	treasureOffColor = new Color( 0x333333 ),
	// one shape colour for every dynasty token on the board, so the
	// portrait masks read as a set rather than changing colour with
	// the sphere beneath them.
	leaderGlyphColor = new Color( 0xFFCC33 ),
	// roster icon colors.  Chosen to (a) stay clear of every tile,
	// terrain, and sphere color, and (b) remain distinguishable from
	// each other under common color-vision deficiencies: a neutral
	// gray plus two chromatic hues on opposite sides of gray that
	// differ in both hue and lightness (no red/green pairing).
	rosterIdleColor     = new Color( 0x6F6F78 ),
	rosterActiveColor   = new Color( 0x00A0B0 ),
	rosterDecisionColor = new Color( 0xCC3399 );

    public TigrisGraphics()
    {
    }

    public TigrisGraphics( Graphics g )
    {
	m_g = g;
    }

    // COLOR METHODS
    public static Color getForegroundColor( Sphere sp )
    {
	Color color;
	if ( sp.isBlack() )
	    {
		color = blackOffColor;
	    }
	else if ( sp.isRed() )
	    {
		color = redOffColor;
	    }
	else if ( sp.isBlue() )
	    {
		color = blueOffColor;
	    }
	else if ( sp.isGreen() )
	    {
		color = greenOffColor;
	    }
	else 
	    {
		// no known color for sphere !!
		color = null;
	    }
	return color;
    }
    public static Color getBackgroundColor( Sphere sp )
    {
	Color color;

	if ( sp.isBlack() )
	    {
		color = blackTileColor;
	    }
	else if ( sp.isRed() )
	    {
		color = redTileColor;
	    }
	else if ( sp.isBlue() )
	    {
		color = blueTileColor;
	    }
	else if ( sp.isGreen() )
	    {
		color = greenTileColor;
	    }
	else 
	    {
		// no known color for sphere !!
		color = null;
	    }
	return color;
    }

    // DRAW METHODS
    public void drawTile( int x, int y, int width, int height, Sphere tile )
    {
	drawTile( x,y,width,height, tile, m_g );
    }

    public void drawBoardTile( int x, int y, int width, int height,
			       Sphere tile )
    {
	drawBoardTile( x,y,width,height, tile, m_g );
    }

    public static void drawTile( int x, int y, int width, int height,
				 Sphere tile, Graphics g  )
    {
	// how much away from the square we draw the tile
	final int tilePad = 0; //cm used to be 1.
	
	if ( tile == null )
	    return;

	g.setColor( getBackgroundColor( tile ) );
	//g.fillRect( x+tilePad,y+tilePad,
	//	    width-2*tilePad,height-2*tilePad );

	g.fill3DRect( x+tilePad,y+tilePad,
		      width-2*tilePad,height-2*tilePad, true );

	// no outline
	//g.setColor( getForegroundColor( tile ) );
	//g.drawRect( x+tilePad,y+tilePad,
	//	    width-2*tilePad -1,height-2*tilePad -1);

	// 2nd rect one pixel inside first
	//g.drawRect( x+tilePad+1,y+tilePad+1,
	//width-2*tilePad -3,height-2*tilePad -3);
    }

    /** draw a board tile: the coloured square plus the white symbol for
     * its type (black palace, red temple, blue farm, green market).
     * The hand and conflict panels keep the plain tile so the symbols
     * are only used on the board.
     */
    public static void drawBoardTile( int x, int y, int width, int height,
				      Sphere tile, Graphics g )
    {
	drawTile( x, y, width, height, tile, g );
	drawTileSymbol( x, y, width, height, tile, g );
    }

    /** draw the rasterized tile-type symbol in white, if it is
     * available.  The mask already includes its own transparent
     * margin, so it fits inside the coloured tile.
     */
    private static void drawTileSymbol( int x, int y, int width, int height,
					Sphere tile, Graphics g )
    {
	if ( tile == null || width <= 0 || height <= 0 )
	    return;

	int index = tile.getColorCode();
	if ( index < 0 || index >= tileIconNames.length )
	    return;

	loadTileIcons();
	if ( tileIconMasks == null || tileIconMasks[ index ] == null )
	    return;

	int side = Math.min( width, height );
	Color oldColor = g.getColor();
	g.setColor( Color.white );
	BufferedImage tinted = tintIcon(
	    tileIconMasks[ index ], side, side, Color.white,
	    "tile:" + index + ":" + side );
	g.drawImage( tinted,
		     x + ( width - side ) / 2,
		     y + ( height - side ) / 2, null );
	g.setColor( oldColor );
    }

    public void drawLeader(int x,
			   int y,
			   int width,
			   int height,
			   Leader leader )
    {
	drawLeader( x,y,width,height,leader,m_g);
    }

    public static void drawLeader(int x,
				  int y,
				  int width,
				  int height,
				  Leader leader, 
				  Graphics g)
    {
	if ( leader == null )
	    return;

	Color bgColor = getBackgroundColor( leader.getSphere() );

	g.setColor( bgColor );
	g.fillOval( x,y,width,height );

	// black outline of circle
	//g.setColor( Color.black );
	//g.drawOval( x, y, width, height );

	// slightly smaller circle.
	//g.drawOval( x + width/8,
	//	    y + width/8,
	//	    width-width/4,
	//	    height-height/4 );	

	g.setColor( leaderGlyphColor );

	Graphics2D g2 = (Graphics2D) g;
	Shape oldClip = g2.getClip();
	g2.clip( new Ellipse2D.Float( x, y, width, height ) );
	try {
	    drawLeaderGlyph( x, y, width, height, leader.getDynasty(), g );
	}
	finally {
	    g2.setClip( oldClip );
	}
    }

    /** draw the dynasty glyph (circle, triangle, square, or X) inside
     * an already-painted leader oval.  Shared by drawLeader() and
     * drawLeaderIcon().
     */
    private static void drawLeaderGlyph(int x,
					int y,
					int width,
					int height,
					int dynasty,
					Graphics g)
    {
	if ( drawDynastyIcon( x, y, width, height, dynasty, g ) )
	    return;

	// fallback: the original geometric glyphs
	switch ( dynasty )
	    {
	    case 0:
		/*
		g.drawOval( x+ width/4,
			    y,
			    width/2,
			    height/2);
		g.drawOval( x+width/4,
			    y+height/2,
			    width/2,
			    height/2);
		*/
		g.drawOval( x+ width/4,
			    y,
			    width/2,
			    (height*5)/8);
		g.drawOval( x+width/4,
			    y+(3*height)/8,
			    width/2,
			    (height*5)/8);
		break;
	    case 1:
		Polygon triangle = new Polygon( new int[]{ x+width/2, x+(width*7)/8, x+width/8},
						new int[]{y, y+height/2, y+height/2},3);
		g.drawPolygon( triangle );
		g.drawLine( x+width/2, y, x+width/2, y+height );
		break;
	    case 2:
		// this rectangle is an attempt to inscribe the circle of the leader.
		// is assumes 3/10 ~= 1-1/sqrt(2) = .707
		g.drawRect( x+(3*width)/20, y+(3*height)/20, (width*7)/10, (height*7)/10);
		g.drawRect( x+(10*width)/20, y+(10*height)/20, (width*7)/20, (height*7)/20);
		break;
	    case 3:
		// draw an X that touches the circle.
		// also assumes 3/10 ~= 1-1/sqrt(3)
		g.drawLine( x+(3*width)/20,y+(3*height)/20,x+(17*width)/20, y+(17*height)/20 );
		g.drawLine( x+(3*width)/20, y+(17*height)/20,x+(17*width)/20,y+(3*height)/20);
		break;
	    default:
		break;
	    }
    }

    /** load one set of icon masks from the jar/classpath. */
    private static BufferedImage [] loadIconMasks( String [] names )
    {
	BufferedImage [] masks = new BufferedImage[ names.length ];
	for ( int ii = 0; ii < names.length; ii++ ) {
	    InputStream in = TigrisGraphics.class.getResourceAsStream(
		ICON_PATH + names[ ii ] );
	    if ( in == null )
		continue;
	    try {
		masks[ ii ] = ImageIO.read( in );
	    }
	    catch ( IOException ioe ) {
		masks[ ii ] = null;
	    }
	    finally {
		try {
		    in.close();
		}
		catch ( IOException ioe ) {
		}
	    }
	}
	return masks;
    }

    /** load the dynasty icon masks from the jar/classpath once. */
    private static void loadDynastyIcons()
    {
	if ( dynastyIconsLoaded )
	    return;

	dynastyIconsLoaded = true;
	dynastyIconMasks = loadIconMasks( dynastyIconNames );
    }

    /** load the tile-type icon masks from the jar/classpath once. */
    private static void loadTileIcons()
    {
	if ( tileIconsLoaded )
	    return;

	tileIconsLoaded = true;
	tileIconMasks = loadIconMasks( tileIconNames );
    }

    /** load the monument icon mask from the jar/classpath once. */
    private static void loadMonumentIcon()
    {
	if ( monumentIconLoaded )
	    return;

	monumentIconLoaded = true;
	BufferedImage [] masks =
	    loadIconMasks( new String [] { monumentIconName } );
	monumentIconMask = masks[ 0 ];
    }

    /** scale and tint one icon mask for the current draw size and
     * colour.  The mask is cached so repeated repaints do not rescale
     * or recolour it every time.
     */
    private static BufferedImage tintIcon( BufferedImage mask,
					   int width,
					   int height,
					   Color color,
					   String key )
    {
	BufferedImage tinted = iconCache.get( key );
	if ( tinted != null )
	    return tinted;

	tinted = new BufferedImage( width, height,
				    BufferedImage.TYPE_INT_ARGB );
	Graphics2D g2 = tinted.createGraphics();
	g2.setRenderingHint( RenderingHints.KEY_INTERPOLATION,
			     RenderingHints.VALUE_INTERPOLATION_BICUBIC );
	g2.setRenderingHint( RenderingHints.KEY_RENDERING,
			     RenderingHints.VALUE_RENDER_QUALITY );
	g2.setRenderingHint( RenderingHints.KEY_ANTIALIASING,
			     RenderingHints.VALUE_ANTIALIAS_ON );
	g2.drawImage( mask, 0, 0, width, height, null );
	g2.setComposite( AlphaComposite.SrcIn );
	g2.setColor( color );
	g2.fillRect( 0, 0, width, height );
	g2.dispose();

	if ( iconCache.size() > 256 )
	    iconCache.clear();
	iconCache.put( key, tinted );
	return tinted;
    }

    /** draw the rasterized dynasty icon if it is available.  Returns
     * false when the image is missing so the caller can fall back to
     * the geometric glyphs.
     */
    private static boolean drawDynastyIcon( int x,
					    int y,
					    int width,
					    int height,
					    int dynasty,
					    Graphics g )
    {
	if ( width <= 0 || height <= 0 ||
	     dynasty < 0 || dynasty >= dynastyIconNames.length )
	    return false;

	loadDynastyIcons();
	if ( dynastyIconMasks == null ||
	     dynastyIconMasks[ dynasty ] == null )
	    return false;

	Color color = g.getColor();
	if ( color == null )
	    color = Color.black;

	BufferedImage tinted = tintIcon(
	    dynastyIconMasks[ dynasty ], width, height, color,
	    "dynasty:" + dynasty + ":" + width + "x" + height + ":"
	    + color.getRGB() );
	g.drawImage( tinted, x, y, null );
	return true;
    }

    /** draw a leader icon with explicit colors, for places like the
     * player roster where the sphere's own colors would conflict with
     * its state meaning there (green = your move, blue = your action
     * decision, black = waiting, red = illegal).  Used by PlayerLabel
     * with one of the roster colors as the background.
     */
    public static void drawLeaderIcon(int x,
				      int y,
				      int width,
				      int height,
				      Leader leader,
				      Color bgColor,
				      Graphics g)
    {
	if ( leader == null )
	    return;

	g.setColor( bgColor );
	g.fillOval( x, y, width, height );

	// the roster states stay white; the background colour alone
	// carries the waiting / to-move / decision meaning there.
	g.setColor( Color.white );

	Graphics2D g2 = (Graphics2D) g;
	Shape oldClip = g2.getClip();
	g2.clip( new Ellipse2D.Float( x, y, width, height ) );
	try {
	    drawLeaderGlyph( x, y, width, height, leader.getDynasty(), g );
	}
	finally {
	    g2.setClip( oldClip );
	}
    }

    public void drawMonument(int x,
			     int y,
			     int width,
			     int height,
			     Monument mon )
    {
	drawMonument( x,y,width,height, mon, m_g);
    }

    public static void drawMonument(int x,
				    int y,
				    int width,
				    int height,
				    Monument mon,
				    Graphics g)
    {
	// the whole four-space area takes the monument's primary colour.
	g.setColor( getBackgroundColor( mon.getFirstSphere() ));
	g.fill3DRect( x, y, width, height, true );

	// the secondary colour is a normal-tile-sized square in the middle.
	int side = Math.min( width, height ) / 2;
	int symbolX = x + ( width - side ) / 2;
	int symbolY = y + ( height - side ) / 2;

	g.setColor( getBackgroundColor( mon.getSecondSphere() ));
	g.fill3DRect( symbolX, symbolY, side, side, true );

	drawMonumentSymbol( symbolX, symbolY, side, side, g );
    }

    /** draw the rasterized monument symbol in white, if available. */
    private static void drawMonumentSymbol( int x, int y, int width, int height,
					    Graphics g )
    {
	if ( width <= 0 || height <= 0 )
	    return;

	loadMonumentIcon();
	if ( monumentIconMask == null )
	    return;

	int side = Math.min( width, height );
	BufferedImage tinted = tintIcon(
	    monumentIconMask, side, side, Color.white,
	    "monument:" + side );
	g.drawImage( tinted,
		     x + ( width - side ) / 2,
		     y + ( height - side ) / 2, null );
    }

    public void drawCatastrophe(int x,
				int y,
				int width,
				int height)
	
    {
	drawCatastrophe( x,y,width,height, m_g);
    }
    public static void drawCatastrophe(int x,
				       int y,
				       int width,
				       int height,
				       Graphics g)
    {
	g.setColor( catBgColor );
	//g.fill3DRect( x, y, width,height,false);
	g.fillRect( x, y, width,height );
	//g.fillRect( x+width/4, y+height/4, width/2,height/2 );
	g.setColor( catColor );
	// X that takes up half the square
	//g.drawLine( x+width/4, y+height/4, x+width*3/4-1, y+height*3/4-1 );
	//g.drawLine( x+width*3/4-1, y+height/4, x+width/4, y+height*3/4-1);
	// X that takes up all the square
	g.drawLine( x, y, x+width-1, y+height-1 );
	g.drawLine( x+width-1, y, x, y+height-1);
    }

    public void drawJoinMarker(int x,
			       int y,
			       int width,
			       int height)
			       
    {
	drawJoinMarker( x,y,width,height, m_g);
    }

    // IS WIDTH TOO BIG??  MAYBE WIDTH - 1 ??
    public static void drawJoinMarker(int x,
				      int y,
				      int width,
				      int height,
				      Graphics g)
    {
	g.setColor( Color.white );
	g.fillRect( x, y, width,height );

	// Left hand of "handshake" is on the bottom
	int [] leftX = new int[] { x, x,
				   x+width*3/10,
				   x+width*6/10,
				   x+width*8/10,
				   x+width*6/10 };
	int [] leftY = new int[] { y + height*4/10,
				   y + height*7/10,
				   y + height*7/10,
				   y + height*8/10,
				   y + height*6/10,
				   y + height*4/10 };
	// Right hand of "handshake" is on top
	int [] rightX = new int[] { x + width,
				    x + width*6/10,
				    x + width*5/10,
				    x + width*3/10,
				    x + width*4/10,
				    x + width*6/10,
				    x + width*15/20,
				    x + width };
	int [] rightY = new int [] { y,
				     y + height*3/10,
				     y + height*3/10,
				     y + height*5/10,
				     y + height*6/10,
				     y + height*4/10,
				     y + height*11/20,
				     y + height*3/10 };

	g.setColor( redTileColor );	
	g.fillRect( x,y,width,height );

	g.setColor( treasureColor );
	g.fillRect( x,y,width,height );
	//g.fillOval( x + width/8, y + height/8,
	//width*3/4, height*3/4 );
	
	g.setColor( landColor );
	g.fillPolygon( leftX, leftY, 6 );
	g.setColor( Color.black );
	g.drawPolygon( leftX, leftY, 6 );

	g.setColor( monBgColor );
	g.fillPolygon( rightX, rightY, 8 );
	g.setColor( Color.black );
	g.drawPolygon( rightX, rightY, 8 );

	// draw the "finger" grooves.
	g.drawLine( x + width*13/20, y + height*15/20,
		    x + width*11/20, y + height*13/20 );
	g.drawLine( x + width*14/20, y + height*14/20,
		    x + width*12/20, y + height*12/20 );
	g.drawLine( x + width*15/20, y + height*13/20,
		    x + width*13/20, y + height*11/20 );
    }

    public void drawLand(int x,
			  int y,
			  int width,
			  int height)
    {
	drawLand( x,y,width,height, m_g);
    }

    public static void drawLand(int x,
				int y,
				int width,
				int height,
				Graphics g)
    {
	g.setColor( landColor );
	g.fill3DRect( x,y,width, height, true );
    }

    public void drawWater(int x,
			  int y,
			  int width,
			  int height)
    {
	drawWater( x,y,width,height, m_g);
    }

    public void drawWater(int x,
			  int y,
			  int width,
			  int height,
			  boolean north,
			  boolean east,
			  boolean south,
			  boolean west)
    {
	drawWater( x,y,width,height,north,east,south,west, m_g);
    }

    public static void drawWater(int x,
				 int y,
				 int width,
				 int height,
				 Graphics g)
    {
	// A water square with no connections is a small centered pond.
	drawWater( x,y,width,height,false,false,false,false,g );
    }

    /** Draw a river through the middle half of a square.  Each flag says
     *  whether the river reaches that edge of the square, so a run of
     *  adjacent water squares forms one continuous band with bars, elbows,
     *  tees and crossings falling out of the combination of arms.
     */
    public static void drawWater(int x,
				 int y,
				 int width,
				 int height,
				 boolean north,
				 boolean east,
				 boolean south,
				 boolean west,
				 Graphics g)
    {
	int bandWidth  = Math.max( 1, width / 2 );
	int bandHeight = Math.max( 1, height / 2 );
	int left = x + (width - bandWidth) / 2;
	int top  = y + (height - bandHeight) / 2;
	// Round the corners of the bend.  Arms painted afterwards cover
	// the corners on connected sides, so straight runs and crossings
	// stay square while elbows and dead ends get the radius.
	int radius = Math.min( bandWidth, bandHeight ) / 4;

	g.setColor( waterColor );
	if ( g instanceof Graphics2D ) {
	    Graphics2D g2d = (Graphics2D) g;
	    Object oldAA = g2d.getRenderingHint(
		RenderingHints.KEY_ANTIALIASING );
	    g2d.setRenderingHint( RenderingHints.KEY_ANTIALIASING,
				  RenderingHints.VALUE_ANTIALIAS_ON );
	    g2d.fillRoundRect( left, top, bandWidth, bandHeight,
			       radius * 2, radius * 2 );
	    g2d.setRenderingHint( RenderingHints.KEY_ANTIALIASING, oldAA );
	}
	else
	    g.fillRect( left, top, bandWidth, bandHeight );

	// Arms run from the center of the square to its edge.  They cover
	// only the half of the rounded center that they flow through, so
	// corners on unconnected sides keep their radius.
	int centerX = left + bandWidth / 2;
	int centerY = top + bandHeight / 2;
	if ( north )
	    g.fillRect( left, y, bandWidth, centerY - y );
	if ( south )
	    g.fillRect( left, centerY, bandWidth, y + height - centerY );
	if ( west )
	    g.fillRect( x, top, centerX - x, bandHeight );
	if ( east )
	    g.fillRect( centerX, top, x + width - centerX, bandHeight );
    }

    public void drawTreasure(int x,
			     int y,
			     int width,
			     int height)
	
    {
	drawTreasure(x,y,width,height, m_g);
    }
    
    // x,y,width,height define the size of the square that the treasure is on.
    // Drawn after the tile so the golden box sits on top of the tile-type
    // symbol, including the temple.
    public static void drawTreasure(int x,
				    int y,
				    int width,
				    int height,
				    Graphics g)
    {
	g.setColor( treasureColor );
	g.fill3DRect( x+width/4, y+height/4, width/2, height/2, true );
	g.setColor( Color.black );
    }

    public void drawCenteredString(int x,
				   int y,
				   int width,
				   int height,
				   String str)
    {
	drawCenteredString( x, y, width,height, str, m_g );
    }

    // this method takes a rectangular region defined by {x,y,width,height}
    // and attempts to center the text given by string str
    // font and color are set before hand.
    public static void drawCenteredString(int x,
					  int y,
					  int width,
					  int height,
					  String str,
					  Graphics g)
    {
	FontMetrics font = g.getFontMetrics();

	int xPad;
	int yPad;

	xPad = ( width - font.stringWidth( str ) );
	if ( xPad != 0 )
	    xPad /= 2;
	    
	yPad = ( height - font.getAscent() ); // font.getHeight() );
	if ( yPad != 0 )
	    yPad /= 2;

	g.drawString( str, x + xPad, y + height - yPad );
    }

    public static void main( String args [] )
    {
	javax.swing.JFrame f = new javax.swing.JFrame();
	f.add( new javax.swing.JPanel() {
	    protected void paintComponent( Graphics g ) {
		super.paintComponent(g);
		drawJoinMarker(0,0,getWidth(), getHeight(), g);
	    }});
	f.setSize( 200, 200 );
	f.setDefaultCloseOperation( javax.swing.JFrame.EXIT_ON_CLOSE );
	f.setVisible( true );
    }
}









