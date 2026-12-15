/* File: TigrisGraphicsTest.java
 * Description: Unit tests for procedural river drawing.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TigrisGraphicsTest
{
    private static final int SIZE = 40;

    private BufferedImage drawRiver( boolean north, boolean east,
				     boolean south, boolean west )
    {
	BufferedImage image = new BufferedImage( SIZE, SIZE,
						BufferedImage.TYPE_INT_RGB );
	Graphics g = image.getGraphics();
	g.setColor( TigrisGraphics.landColor );
	g.fillRect( 0, 0, SIZE, SIZE );
	TigrisGraphics.drawWater( 0, 0, SIZE, SIZE,
				   north, east, south, west, g );
	g.dispose();
	return image;
    }

    private void assertColor( BufferedImage image, int x, int y,
			      int expected )
    {
	assertEquals( expected, image.getRGB( x, y ));
    }

    private void assertWater( BufferedImage image, int x, int y )
    {
	assertColor( image, x, y, TigrisGraphics.waterColor.getRGB() );
    }

    private void assertLand( BufferedImage image, int x, int y )
    {
	assertColor( image, x, y, TigrisGraphics.landColor.getRGB() );
    }

    @Test
    public void testVerticalRiverFillsMiddleHalf()
    {
	BufferedImage image = drawRiver( true, false, true, false );
	assertWater( image, 20, 0 );
	assertWater( image, 20, 39 );
	assertWater( image, 20, 20 );
	assertLand( image, 9, 20 );
	assertWater( image, 10, 20 );
	assertWater( image, 29, 20 );
	assertLand( image, 30, 20 );
    }

    @Test
    public void testElbowAndTeeAndCross()
    {
	BufferedImage elbow = drawRiver( true, true, false, false );
	assertWater( elbow, 20, 0 );
	assertWater( elbow, 39, 20 );
	assertWater( elbow, 20, 20 );
	assertLand( elbow, 20, 39 );
	assertLand( elbow, 0, 20 );
	// the unconnected corner is rounded, not square
	assertLand( elbow, 11, 29 );
	assertWater( elbow, 20, 29 );

	BufferedImage tee = drawRiver( true, true, false, true );
	assertWater( tee, 20, 0 );
	assertWater( tee, 0, 20 );
	assertWater( tee, 39, 20 );
	assertLand( tee, 20, 39 );

	BufferedImage cross = drawRiver( true, true, true, true );
	assertWater( cross, 20, 0 );
	assertWater( cross, 20, 39 );
	assertWater( cross, 0, 20 );
	assertWater( cross, 39, 20 );
	assertLand( cross, 0, 0 );
    }

    @Test
    public void testDeadEndAndPondStopAtCenter()
    {
	BufferedImage deadEnd = drawRiver( false, true, false, false );
	assertWater( deadEnd, 39, 20 );
	assertWater( deadEnd, 20, 20 );
	assertLand( deadEnd, 0, 20 );
	assertLand( deadEnd, 20, 0 );
	assertLand( deadEnd, 10, 10 );
	assertLand( deadEnd, 10, 29 );

	BufferedImage pond = drawRiver( false, false, false, false );
	assertWater( pond, 20, 20 );
	assertWater( pond, 20, 10 );
	assertWater( pond, 10, 20 );
	assertLand( pond, 10, 10 );
	assertLand( pond, 20, 0 );
	assertLand( pond, 20, 39 );
	assertLand( pond, 0, 20 );
	assertLand( pond, 39, 20 );
    }
}
