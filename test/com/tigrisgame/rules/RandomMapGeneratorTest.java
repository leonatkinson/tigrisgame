/* File: RandomMapGeneratorTest.java
 * Description: Tests for random map generation.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.rules;

import java.util.Random;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RandomMapGeneratorTest
{
    @Test
    public void testGeneratesSameRiverCountAndValidTemples()
    {
	Board2 board = new Board2();
	RandomMapGenerator.generate( board, new Random( 12345L ) );

	int rivers = 0;
	int temples = 0;
	for ( int rr=0; rr<board.getNumRows(); rr++ ) {
	    for ( int cc=0; cc<board.getNumCols(); cc++ ) {
		Space sp = board.getSpace( rr, cc );
		if ( sp.getTile() == null && sp.isWater() )
		    rivers++;
		if ( sp.hasTreasure() ) {
		    temples++;
		    assertFalse( "temple on river at " + rr + "," + cc,
				 isRiverCell( sp ) );
		    assertFalse( "temple adjacent to river at " + rr + "," + cc,
				 hasAdjacentRiver( board, rr, cc ) );
		}
	    }
	}

	assertEquals( 41, rivers );
	assertEquals( 10, temples );
    }

    private boolean isRiverCell( Space sp )
    {
	return sp.getTile() == null && sp.isWater();
    }

    private boolean hasAdjacentRiver( Board2 board, int row, int col )
    {
	int [][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
	for ( int dd=0; dd<dirs.length; dd++ ) {
	    Space sp = board.getSpace( row + dirs[dd][0], col + dirs[dd][1] );
	    if ( sp != null && sp.getTile() == null && sp.isWater() )
		return true;
	}
	return false;
    }
}
