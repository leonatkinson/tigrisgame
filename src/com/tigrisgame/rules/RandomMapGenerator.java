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

	// Temples are placed first: they need free space that is not on,
	// and not next to, water, so the rivers are grown around them.
	TempleSpot [] temples = defaultTempleSpots();
	for ( int attempt=0; attempt<100; attempt++ )
	    if ( placeTemples( rows, cols, temples, rand ) )
		break;

	boolean [][] reserved = templeReserve( temples, rows, cols );
	boolean [][] river = new boolean[ rows ][ cols ];
	placeRivers( river, reserved, rows, cols, targetRivers, rand );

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

    private static void placeRivers( boolean [][] river, boolean [][] reserved,
				     int rows, int cols,
				     int targetRivers, Random rand )
    {
	int placed = 0;
	int attempts = 0;
	while ( placed < targetRivers && attempts < targetRivers * 200 ) {
	    attempts++;
	    int [] start = randomEdgeCell( reserved, rows, cols, rand );
	    if ( start == null || river[start[0]][start[1]] )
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
		int [] move = pickRiverMove( river, reserved, rows, cols,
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
	    if ( river[rr][cc] || reserved[rr][cc] )
		continue;
	    if ( creates2x2( river, rows, cols, rr, cc ) && safety < rows * cols * 10 )
		continue;
	    river[rr][cc] = true;
	    placed++;
	}
    }

    /** Cells a river may not enter: the temples and their 4-neighbors. */
    private static boolean [][] templeReserve( TempleSpot [] temples,
					       int rows, int cols )
    {
	boolean [][] reserved = new boolean[ rows ][ cols ];
	for ( int ii=0; ii<temples.length; ii++ ) {
	    TempleSpot spot = temples[ii];
	    reserved[spot.row][spot.col] = true;
	    for ( int dir=0; dir<DIRS.length; dir++ ) {
		int rr = spot.row + DIRS[dir][0];
		int cc = spot.col + DIRS[dir][1];
		if ( rr >= 0 && rr < rows && cc >= 0 && cc < cols )
		    reserved[rr][cc] = true;
	    }
	}
	return reserved;
    }

    /** Temples are never placed on the outer edge of the map. */
    private static boolean isInterior( int row, int col, int rows, int cols )
    {
	return row > 0 && row < rows - 1 && col > 0 && col < cols - 1;
    }

    private static int [] randomEdgeCell( boolean [][] reserved,
					  int rows, int cols, Random rand )
    {
	ArrayList cells = new ArrayList();
	for ( int cc=0; cc<cols; cc++ ) {
	    if ( ! reserved[0][cc] )
		cells.add( new int [] { 0, cc } );
	    if ( ! reserved[rows-1][cc] )
		cells.add( new int [] { rows-1, cc } );
	}
	for ( int rr=1; rr<rows-1; rr++ ) {
	    if ( ! reserved[rr][0] )
		cells.add( new int [] { rr, 0 } );
	    if ( ! reserved[rr][cols-1] )
		cells.add( new int [] { rr, cols-1 } );
	}
	if ( cells.isEmpty() )
	    return null;
	return (int []) cells.get( rand.nextInt( cells.size() ) );
    }

    private static int [] pickRiverMove( boolean [][] river, boolean [][] reserved,
					 int rows, int cols,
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
	    if ( river[nr][nc] || reserved[nr][nc] )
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
		 ! river[pick[0]][pick[1]] && ! reserved[pick[0]][pick[1]] )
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

    private static boolean placeTemples( int rows, int cols,
					 TempleSpot [] temples, Random rand )
    {
	// Greedy placement with restarts; on the empty board this succeeds
	// almost immediately.  Separation is Chebyshev distance >= 4.
	for ( int attempt=0; attempt<100; attempt++ ) {
	    boolean [][] used = new boolean[ rows ][ cols ];
	    if ( placeTemplesGreedy( rows, cols, temples, used, rand ) )
		return true;
	}
	return false;
    }

    private static boolean placeTemplesGreedy( int rows, int cols,
					       TempleSpot [] temples,
					       boolean [][] used, Random rand )
    {
	// corner (*) temples first so a regular temple cannot take a corner.
	for ( int pass=0; pass<2; pass++ ) {
	    for ( int ii=0; ii<temples.length; ii++ ) {
		TempleSpot spot = temples[ii];
		if ( (pass == 0) != (spot.corner >= 0) )
		    continue;
		ArrayList candidates = new ArrayList();
		for ( int rr=0; rr<rows; rr++ ) {
		    for ( int cc=0; cc<cols; cc++ ) {
			if ( used[rr][cc] || ! isInterior( rr, cc, rows, cols ) )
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
		markAround( used, rows, cols, pick[0], pick[1] );
	    }
	}
	return true;
    }

    private static void markAround( boolean [][] used, int rows, int cols,
				    int row, int col )
    {
	// temples must be more than two spaces apart (Chebyshev distance
	// at least 4), so keep a 3-cell radius clear.
	for ( int rr=row-3; rr<=row+3; rr++ ) {
	    if ( rr < 0 || rr >= rows )
		continue;
	    for ( int cc=col-3; cc<=col+3; cc++ ) {
		if ( cc < 0 || cc >= cols )
		    continue;
		used[rr][cc] = true;
	    }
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
