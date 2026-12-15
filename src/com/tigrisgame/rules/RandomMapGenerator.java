/* File: RandomMapGenerator.java
 * Description: Generates a random board map with connected rivers.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.rules;

import java.util.ArrayList;
import java.util.Random;

/** Builds a random river layout on a standard-sized board. */
public final class RandomMapGenerator
{
    private static final int [][] DIRS = {
	{ -1, 0 }, // north
	{ 0, 1 },  // east
	{ 1, 0 },  // south
	{ 0, -1 }  // west
    };

    private RandomMapGenerator() {}

    public static void generate( Board2 board, Random rand )
    {
	int rows = board.getNumRows();
	int cols = board.getNumCols();
	int targetRivers = countDefaultRiverCells();

	boolean [][] river = new boolean[ rows ][ cols ];
	for ( int attempt=0; attempt<50; attempt++ ) {
	    clear( river, rows, cols );
	    placeRivers( river, rows, cols, targetRivers, rand );
	    if ( allCornerZonesHaveTempleSpace( river, rows, cols ) )
		break;
	}

	TempleSpot [] temples = defaultTempleSpots();
	placeTemples( river, rows, cols, temples, rand );

	applyToBoard( board, river, rows, cols, temples );
    }

    static int countDefaultRiverCells()
    {
	Board2 board = new Board2();
	int count = 0;
	for ( int rr=0; rr<board.getNumRows(); rr++ )
	    for ( int cc=0; cc<board.getNumCols(); cc++ )
		if ( board.getSpace( rr, cc ).isWater() )
		    count++;
	return count;
    }

    private static final class TempleSpot
    {
	int row;
	int col;
	boolean mustTake;
	// for '*' temples: the corner this temple belongs to.
	// 0=top-left, 1=top-right, 2=bottom-left, 3=bottom-right, -1=not a corner temple.
	int corner;

	TempleSpot( int row, int col, boolean mustTake, int corner )
	{
	    this.row = row;
	    this.col = col;
	    this.mustTake = mustTake;
	    this.corner = corner;
	}
    }

    private static TempleSpot [] defaultTempleSpots()
    {
	Board2 board = new Board2();
	ArrayList spots = new ArrayList();
	String map = Board2.DEFAULT_BOARD_STR;
	String [] parts = map.split( "/" );
	for ( int rr=0; rr<board.getNumRows(); rr++ ) {
	    String line = parts[ rr + 2 ];
	    for ( int cc=0; cc<line.length(); cc++ ) {
		char ch = line.charAt( cc );
		if ( ch == '+' )
		    spots.add( new TempleSpot( rr, cc, false, -1 ) );
		else if ( ch == '*' )
		    spots.add( new TempleSpot( rr, cc, true,
			cornerFor( rr, cc, board.getNumRows(),
				   board.getNumCols() ) ) );
	    }
	}
	TempleSpot [] result = new TempleSpot[ spots.size() ];
	for ( int ii=0; ii<spots.size(); ii++ )
	    result[ii] = (TempleSpot) spots.get( ii );
	return result;
    }

    private static int cornerFor( int row, int col, int rows, int cols )
    {
	boolean top = row < rows / 2;
	boolean left = col < cols / 2;
	if ( top && left ) return 0;
	if ( top && ! left ) return 1;
	if ( ! top && left ) return 2;
	return 3;
    }

    private static void placeRivers( boolean [][] river, int rows, int cols,
				     int targetRivers, Random rand )
    {
	int placed = 0;
	int attempts = 0;
	while ( placed < targetRivers && attempts < targetRivers * 200 ) {
	    attempts++;
	    int [] start = randomEdgeCell( rows, cols, rand );
	    if ( river[start[0]][start[1]] )
		continue;
	    if ( isParallelRisk( river, rows, cols, start[0], start[1],
				 -1, -1, -1 ) && rand.nextInt( 100 ) < 75 )
		continue;

	    river[start[0]][start[1]] = true;
	    placed++;

	    int row = start[0];
	    int col = start[1];
	    int primaryDir = -1;
	    int prevRow = -1;
	    int prevCol = -1;

	    int walkSteps = 0;
	    while ( placed < targetRivers && walkSteps < rows * cols ) {
		walkSteps++;
		int [] move = pickRiverMove( river, rows, cols,
					     row, col, prevRow, prevCol,
					     primaryDir, rand );
		if ( move == null )
		    break;
		if ( move[0] < 0 || move[0] >= rows ||
		     move[1] < 0 || move[1] >= cols ) {
		    // walked off the map: stop this river.
		    break;
		}
		if ( river[move[0]][move[1]] )
		    break;

		prevRow = row;
		prevCol = col;
		row = move[0];
		col = move[1];
		river[row][col] = true;
		placed++;
		if ( primaryDir == -1 )
		    primaryDir = move[2];
	    }
	}

	// Safety net: if we got unlucky, fill remaining cells one by one
	// without creating 2x2 blocks where possible.
	int safety = 0;
	while ( placed < targetRivers && safety < rows * cols * 20 ) {
	    safety++;
	    int rr = rand.nextInt( rows );
	    int cc = rand.nextInt( cols );
	    if ( river[rr][cc] )
		continue;
	    if ( creates2x2( river, rows, cols, rr, cc ) && safety < rows * cols * 10 )
		continue;
	    river[rr][cc] = true;
	    placed++;
	}
    }

    private static void clear( boolean [][] cells, int rows, int cols )
    {
	for ( int rr=0; rr<rows; rr++ )
	    for ( int cc=0; cc<cols; cc++ )
		cells[rr][cc] = false;
    }

    private static boolean allCornerZonesHaveTempleSpace( boolean [][] river,
							  int rows, int cols )
    {
	for ( int corner=0; corner<4; corner++ )
	    if ( ! hasCornerTempleSpace( river, rows, cols, corner ) )
		return false;
	return true;
    }

    private static boolean hasCornerTempleSpace( boolean [][] river, int rows, int cols,
						 int corner )
    {
	int rMin = (corner == 0 || corner == 1) ? 0 : rows - 4;
	int rMax = (corner == 0 || corner == 1) ? 3 : rows - 1;
	int cMin = (corner == 0 || corner == 2) ? 0 : cols - 4;
	int cMax = (corner == 0 || corner == 2) ? 3 : cols - 1;
	for ( int rr=rMin; rr<=rMax; rr++ )
	    for ( int cc=cMin; cc<=cMax; cc++ )
		if ( ! isOnOrAdjacentToRiver( river, rows, cols, rr, cc ) )
		    return true;
	return false;
    }

    private static int [] randomEdgeCell( int rows, int cols, Random rand )
    {
	int side = rand.nextInt( 4 );
	switch ( side ) {
	case 0: return new int [] { 0, rand.nextInt( cols ) };
	case 1: return new int [] { rows - 1, rand.nextInt( cols ) };
	case 2: return new int [] { rand.nextInt( rows ), 0 };
	default: return new int [] { rand.nextInt( rows ), cols - 1 };
	}
    }

    private static int [] pickRiverMove( boolean [][] river, int rows, int cols,
					 int row, int col,
					 int prevRow, int prevCol,
					 int primaryDir, Random rand )
    {
	ArrayList choices = new ArrayList();
	for ( int dir=0; dir<DIRS.length; dir++ ) {
	    if ( isForbidden( primaryDir, dir ) )
		continue;
	    int nr = row + DIRS[dir][0];
	    int nc = col + DIRS[dir][1];
	    if ( nr < 0 || nr >= rows || nc < 0 || nc >= cols ) {
		// off-map move is allowed as a choice: it ends this river.
		choices.add( new int [] { nr, nc, dir, 1 } );
		continue;
	    }
	    if ( nr == prevRow && nc == prevCol )
		continue;
	    if ( river[nr][nc] )
		continue;
	    int weight = 1;
	    if ( primaryDir != -1 && dir == primaryDir )
		weight = 3;
	    choices.add( new int [] { nr, nc, dir, weight } );
	}
	if ( choices.isEmpty() )
	    return null;

	// Try several weighted picks, applying the 75% parallel rejection.
	for ( int attempt=0; attempt<20; attempt++ ) {
	    int [] pick = weightedPick( choices, rand );
	    int nr = pick[0];
	    int nc = pick[1];
	    int dir = pick[2];
	    if ( nr < 0 || nr >= rows || nc < 0 || nc >= cols )
		return pick;
	    if ( isParallelRisk( river, rows, cols, nr, nc, row, col, dir ) &&
		 rand.nextInt( 100 ) < 75 ) {
		continue;
	    }
	    return pick;
	}

	// Fall back to any in-bounds non-river choice, then any choice.
	for ( int ii=0; ii<choices.size(); ii++ ) {
	    int [] pick = (int []) choices.get( ii );
	    if ( pick[0] >= 0 && pick[0] < rows &&
		 pick[1] >= 0 && pick[1] < cols &&
		 ! river[pick[0]][pick[1]] )
		return pick;
	}
	return (int []) choices.get( rand.nextInt( choices.size() ) );
    }

    private static boolean isForbidden( int primaryDir, int dir )
    {
	if ( primaryDir == -1 )
	    return false;
	// opposite of north(0) is south(2), east(1) is west(3)
	return dir == ((primaryDir + 2) % 4);
    }

    private static int [] weightedPick( ArrayList choices, Random rand )
    {
	int total = 0;
	for ( int ii=0; ii<choices.size(); ii++ )
	    total += ((int []) choices.get( ii ))[3];
	int roll = rand.nextInt( total );
	for ( int ii=0; ii<choices.size(); ii++ ) {
	    int [] pick = (int []) choices.get( ii );
	    roll -= pick[3];
	    if ( roll < 0 )
		return pick;
	}
	return (int []) choices.get( choices.size() - 1 );
    }

    private static boolean isParallelRisk( boolean [][] river, int rows, int cols,
					   int row, int col,
					   int prevRow, int prevCol,
					   int dir )
    {
	if ( creates2x2( river, rows, cols, row, col ) )
	    return true;

	// adjacent to existing river on both sides of movement direction.
	if ( dir == 1 || dir == 3 ) { // east or west: check north/south sides
	    boolean northRiver = isRiver( river, rows, cols, row - 1, col )
		&& ! (row - 1 == prevRow && col == prevCol);
	    boolean southRiver = isRiver( river, rows, cols, row + 1, col )
		&& ! (row + 1 == prevRow && col == prevCol);
	    return northRiver && southRiver;
	}
	if ( dir == 0 || dir == 2 ) { // north or south: check east/west sides
	    boolean eastRiver = isRiver( river, rows, cols, row, col + 1 )
		&& ! (row == prevRow && col + 1 == prevCol);
	    boolean westRiver = isRiver( river, rows, cols, row, col - 1 )
		&& ! (row == prevRow && col - 1 == prevCol);
	    return eastRiver && westRiver;
	}

	// start cell (dir unknown): reject if touches existing river on two opposite sides.
	boolean northRiver = isRiver( river, rows, cols, row - 1, col );
	boolean southRiver = isRiver( river, rows, cols, row + 1, col );
	boolean eastRiver = isRiver( river, rows, cols, row, col + 1 );
	boolean westRiver = isRiver( river, rows, cols, row, col - 1 );
	return (northRiver && southRiver) || (eastRiver && westRiver);
    }

    private static boolean creates2x2( boolean [][] river, int rows, int cols,
				       int row, int col )
    {
	for ( int r0=row-1; r0<=row; r0++ ) {
	    for ( int c0=col-1; c0<=col; c0++ ) {
		if ( r0 < 0 || c0 < 0 || r0+1 >= rows || c0+1 >= cols )
		    continue;
		int count = 0;
		for ( int rr=r0; rr<=r0+1; rr++ )
		    for ( int cc=c0; cc<=c0+1; cc++ )
			if ( (rr == row && cc == col) || river[rr][cc] )
			    count++;
		if ( count == 4 )
		    return true;
	    }
	}
	return false;
    }

    private static boolean isRiver( boolean [][] river, int rows, int cols,
				    int row, int col )
    {
	if ( row < 0 || row >= rows || col < 0 || col >= cols )
	    return false;
	return river[row][col];
    }

    private static void placeTemples( boolean [][] river, int rows, int cols,
				      TempleSpot [] temples, Random rand )
    {
	boolean [][] valid = new boolean[ rows ][ cols ];
	for ( int rr=0; rr<rows; rr++ )
	    for ( int cc=0; cc<cols; cc++ )
		valid[rr][cc] = ! isOnOrAdjacentToRiver( river, rows, cols, rr, cc );

	// Randomized construction with restarts: corner (*) temples first so the
	// corners are never taken by a regular temple.
	for ( int attempt=0; attempt<500; attempt++ ) {
	    if ( tryPlaceTemples( valid, rows, cols, temples, rand ) )
		return;
	}

	// Deterministic fallback: same construction without randomness, and if
	// that still fails keep the original positions that are already valid.
	for ( int attempt=0; attempt<200; attempt++ ) {
	    if ( tryPlaceTemplesDeterministic( valid, rows, cols, temples ) )
		return;
	}
	restoreBestTemples( valid, rows, cols, temples );
    }

    private static boolean tryPlaceTemples( boolean [][] valid, int rows, int cols,
					    TempleSpot [] temples, Random rand )
    {
	boolean [][] blocked = new boolean[ rows ][ cols ];
	int [] order = templeOrder( temples );
	for ( int oi=0; oi<order.length; oi++ ) {
	    TempleSpot spot = temples[ order[oi] ];
	    ArrayList candidates = new ArrayList();
	    for ( int rr=0; rr<rows; rr++ ) {
		for ( int cc=0; cc<cols; cc++ ) {
		    if ( ! valid[rr][cc] || blocked[rr][cc] )
			continue;
		    if ( spot.corner >= 0 &&
			 ! isWithinCorner( rr, cc, spot.corner, rows, cols ) )
			continue;
		    candidates.add( new int [] { rr, cc } );
		}
	    }
	    if ( candidates.isEmpty() )
		return false;
	    int [] pick = (int []) candidates.get( rand.nextInt( candidates.size() ) );
	    spot.row = pick[0];
	    spot.col = pick[1];
	    blockAround( blocked, rows, cols, pick[0], pick[1] );
	}
	return true;
    }

    private static boolean tryPlaceTemplesDeterministic( boolean [][] valid, int rows, int cols,
							 TempleSpot [] temples )
    {
	boolean [][] blocked = new boolean[ rows ][ cols ];
	int [] order = templeOrder( temples );
	for ( int oi=0; oi<order.length; oi++ ) {
	    TempleSpot spot = temples[ order[oi] ];
	    boolean placed = false;
	    for ( int rr=0; rr<rows && ! placed; rr++ ) {
		for ( int cc=0; cc<cols && ! placed; cc++ ) {
		    if ( ! valid[rr][cc] || blocked[rr][cc] )
			continue;
		    if ( spot.corner >= 0 &&
			 ! isWithinCorner( rr, cc, spot.corner, rows, cols ) )
			continue;
		    spot.row = rr;
		    spot.col = cc;
		    blockAround( blocked, rows, cols, rr, cc );
		    placed = true;
		}
	    }
	    if ( ! placed )
		return false;
	}
	return true;
    }

    private static int [] templeOrder( TempleSpot [] temples )
    {
	// corner temples first; stable within each group.
	int [] order = new int[ temples.length ];
	int next = 0;
	for ( int ii=0; ii<temples.length; ii++ )
	    if ( temples[ii].corner >= 0 )
		order[ next++ ] = ii;
	for ( int ii=0; ii<temples.length; ii++ )
	    if ( temples[ii].corner < 0 )
		order[ next++ ] = ii;
	return order;
    }

    private static void blockAround( boolean [][] blocked, int rows, int cols,
				     int row, int col )
    {
	// temples must be at least 3 apart (Chebyshev), so keep a 2-cell radius clear.
	for ( int rr=row-2; rr<=row+2; rr++ ) {
	    if ( rr < 0 || rr >= rows )
		continue;
	    for ( int cc=col-2; cc<=col+2; cc++ ) {
		if ( cc < 0 || cc >= cols )
		    continue;
		blocked[rr][cc] = true;
	    }
	}
    }

    private static void restoreBestTemples( boolean [][] valid, int rows, int cols,
					    TempleSpot [] temples )
    {
	// Last resort: keep valid positions, move every invalid temple to the
	// first free cell that is at least not on/next to a river.
	boolean [][] occupied = new boolean[ rows ][ cols ];
	for ( int ii=0; ii<temples.length; ii++ )
	    occupied[temples[ii].row][temples[ii].col] = true;
	for ( int ii=0; ii<temples.length; ii++ ) {
	    TempleSpot spot = temples[ii];
	    if ( valid[spot.row][spot.col] )
		continue;
	    occupied[spot.row][spot.col] = false;
	    boolean placed = false;
	    for ( int rr=0; rr<rows && ! placed; rr++ ) {
		for ( int cc=0; cc<cols && ! placed; cc++ ) {
		    if ( ! valid[rr][cc] || occupied[rr][cc] )
			continue;
		    if ( spot.corner >= 0 &&
			 ! isWithinCorner( rr, cc, spot.corner, rows, cols ) )
			continue;
		    spot.row = rr;
		    spot.col = cc;
		    occupied[rr][cc] = true;
		    placed = true;
		}
	    }
	    if ( ! placed )
		occupied[spot.row][spot.col] = true;
	}
    }

    private static boolean isWithinCorner( int row, int col, int corner,
					   int rows, int cols )
    {
	boolean rowOk;
	boolean colOk;
	if ( corner == 0 || corner == 1 )
	    rowOk = row <= 3;
	else
	    rowOk = row >= rows - 4;
	if ( corner == 0 || corner == 2 )
	    colOk = col <= 3;
	else
	    colOk = col >= cols - 4;
	return rowOk && colOk;
    }

    private static boolean isOnOrAdjacentToRiver( boolean [][] river,
						  int rows, int cols,
						  int row, int col )
    {
	if ( isRiver( river, rows, cols, row, col ) )
	    return true;
	for ( int dir=0; dir<DIRS.length; dir++ ) {
	    int nr = row + DIRS[dir][0];
	    int nc = col + DIRS[dir][1];
	    if ( isRiver( river, rows, cols, nr, nc ) )
		return true;
	}
	return false;
    }

    private static void applyToBoard( Board2 board, boolean [][] river,
				      int rows, int cols,
				      TempleSpot [] temples )
    {
	// emptyLocation() preserves existing water, so set the terrain
	// directly when rebuilding the whole map.
	for ( int rr=0; rr<rows; rr++ )
	    for ( int cc=0; cc<cols; cc++ )
		board.m_spaces[rr][cc] = river[rr][cc]
		    ? Space2.EMPTY_WATER : Space2.EMPTY_LAND;

	for ( int ii=0; ii<temples.length; ii++ ) {
	    TempleSpot spot = temples[ii];
	    LocationImpl loc = new LocationImpl( spot.row, spot.col );
	    board.putTile( loc, Sphere.RED );
	    board.putTreasure( loc, spot.mustTake );
	}

	board.updateKingdoms();
    }
}
