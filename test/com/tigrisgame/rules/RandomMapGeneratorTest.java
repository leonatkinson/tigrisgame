/* File: RandomMapGeneratorTest.java
 * Description: Tests for random map generation.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.rules;

import java.util.ArrayList;
import java.util.List;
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

	assertValidRandomMap( board );
    }

    @Test
    public void testTempleConstraintsHoldAcrossSeeds()
    {
	long [] seeds = { 0L, 1L, 2L, 7L, 42L, 99L, 12345L, 999999L };
	for ( int ii=0; ii<seeds.length; ii++ ) {
	    Board2 board = new Board2();
	    RandomMapGenerator.generate( board, new Random( seeds[ii] ) );
	    assertValidRandomMap( board, seeds[ii] );
	}
    }

    private void assertValidRandomMap( Board2 board )
    {
	assertValidRandomMap( board, -1L );
    }

    private void assertValidRandomMap( Board2 board, long seed )
    {
	String ctx = seed < 0 ? "" : " seed=" + seed;
	int rivers = 0;
	List<int []> temples = new ArrayList<int []>();
	List<int []> mustTakeTemples = new ArrayList<int []>();
	for ( int rr=0; rr<board.getNumRows(); rr++ ) {
	    for ( int cc=0; cc<board.getNumCols(); cc++ ) {
		Space sp = board.getSpace( rr, cc );
		if ( isRiverCell( sp ) )
		    rivers++;
		if ( sp.hasTreasure() ) {
		    temples.add( new int [] { rr, cc } );
		    if ( sp.hasMustTakeTreasure() )
			mustTakeTemples.add( new int [] { rr, cc } );
		    assertFalse( "temple on river at " + rr + "," + cc + ctx,
				 isRiverCell( sp ) );
		    assertFalse( "temple adjacent to river at " + rr + "," + cc + ctx,
				 hasAdjacentRiver( board, rr, cc ) );
		    assertTrue( "temple on map edge at " + rr + "," + cc + ctx,
				rr > 0 && rr < board.getNumRows() - 1 &&
				cc > 0 && cc < board.getNumCols() - 1 );
		}
	    }
	}

	assertEquals( "river count" + ctx, 41, rivers );
	assertEquals( "temple count" + ctx, 10, temples.size() );
	assertEquals( "must-take temple count" + ctx, 4, mustTakeTemples.size() );

	// The four * temples must be near corners: within 3 spaces of both
	// edges that form their corner.
	assertCornerTemples( mustTakeTemples, board.getNumRows(), board.getNumCols(), ctx );

	// No two temples may be closer than two spaces away from each other.
	for ( int ii=0; ii<temples.size(); ii++ ) {
	    for ( int jj=ii+1; jj<temples.size(); jj++ ) {
		int dist = chebyshev( temples.get( ii ), temples.get( jj ) );
		assertTrue( "temples too close (" + dist + ") at " +
			    temples.get( ii )[0] + "," + temples.get( ii )[1] +
			    " and " + temples.get( jj )[0] + "," + temples.get( jj )[1] + ctx,
			    dist >= 4 );
	    }
	}
    }

    private void assertCornerTemples( List<int []> mustTakeTemples, int rows, int cols, String ctx )
    {
	boolean topLeft = false;
	boolean topRight = false;
	boolean bottomLeft = false;
	boolean bottomRight = false;
	for ( int ii=0; ii<mustTakeTemples.size(); ii++ ) {
	    int rr = mustTakeTemples.get( ii )[0];
	    int cc = mustTakeTemples.get( ii )[1];
	    boolean top = rr <= 3;
	    boolean bottom = rr >= rows - 4;
	    boolean left = cc <= 3;
	    boolean right = cc >= cols - 4;
	    if ( top && left ) topLeft = true;
	    if ( top && right ) topRight = true;
	    if ( bottom && left ) bottomLeft = true;
	    if ( bottom && right ) bottomRight = true;
	}
	assertTrue( "missing top-left * temple" + ctx, topLeft );
	assertTrue( "missing top-right * temple" + ctx, topRight );
	assertTrue( "missing bottom-left * temple" + ctx, bottomLeft );
	assertTrue( "missing bottom-right * temple" + ctx, bottomRight );
    }

    private int chebyshev( int [] a, int [] b )
    {
	return Math.max( Math.abs( a[0] - b[0] ), Math.abs( a[1] - b[1] ) );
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
