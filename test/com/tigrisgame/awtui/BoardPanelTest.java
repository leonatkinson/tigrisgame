/* File: BoardPanelTest.java
 * Description:  Unit tests for BoardPanel sizing.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import com.tigrisgame.rules.Board;
import com.tigrisgame.rules.Space;
import com.tigrisgame.rules.StandardGame;
import com.tigrisgame.rules.TigrisReader;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BoardPanelTest
{
   @Test
   public void testSquareCellSize()
   {
      // the cell is limited by the shorter dimension, so rotating the
      // panel gives the same (square) cell size.
      int wide = BoardPanel.getSquareCellSize( 1000, 140, 11, 11, 10, 10 );
      int tall = BoardPanel.getSquareCellSize( 140, 1000, 11, 11, 10, 10 );
      assertEquals( 10, wide );
      assertEquals( wide, tall );

      // fewer rows/columns can make the other dimension the limit.
      assertEquals( 24,
		    BoardPanel.getSquareCellSize( 1000, 140, 5, 11, 10, 10 ));
      assertEquals( 24,
		    BoardPanel.getSquareCellSize( 140, 1000, 11, 5, 10, 10 ));

      // never smaller than one pixel, even when the panel is tiny.
      assertEquals( 1, BoardPanel.getSquareCellSize( 5, 5, 11, 11, 10, 10 ));
      assertEquals( 1, BoardPanel.getSquareCellSize( 0, 0, 11, 11, 10, 10 ));
   }

   @Test
   public void testRiverConnections()
   {
      Board board = new StandardGame( 4 ).getBoard();

      // north, east, south, west.  a5 stays an east-south elbow; a
      // second neighbor means no arm is added to the map border.
      assertArrayEquals( new boolean [] { false, true, true, false },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 0, 4 )) );
      // a horizontal run away from the border has just east and west
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 0, 6 )) );
      // a9 runs along the top edge with only a west neighbor, so it
      // bends north off the map rather than stopping at the center.
      assertArrayEquals( new boolean [] { true, false, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 0, 8 )) );
      // a lone east neighbor flows straight off the west edge
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 3, 0 )) );
      // d15..e16 form a 2x2 block against the east edge.  The vertical
      // rungs are dropped and both edge cells flow off the map.
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 3, 14 )) );
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 3, 15 )) );
      assertArrayEquals( new boolean [] { false, true, true, false },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 4, 14 )) );
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 4, 15 )) );
      // the inner river continues south from e15 to f15
      assertArrayEquals( new boolean [] { true, false, true, false },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 5, 14 )) );
   }

   @Test
   public void testContainsSpaceMatchesByPosition()
   {
      Board board = new StandardGame( 4 ).getBoard();
      // getSpace() builds a new Space each call, so identity comparison
      // would never match a region against its own spaces.
      Space [] region = new Space [] { board.getSpace( 3, 3 ),
				       board.getSpace( 4, 3 ) };
      assertTrue( BoardPanel.containsSpace(
		     region, board.getSpace( 3, 3 )) );
      assertTrue( BoardPanel.containsSpace(
		     region, board.getSpace( 4, 3 )) );
      assertFalse( BoardPanel.containsSpace(
		      region, board.getSpace( 3, 4 )) );
      assertFalse( BoardPanel.containsSpace(
		      region, board.getSpace( 2, 3 )) );
      assertFalse( BoardPanel.containsSpace( region, null ) );
   }

   @Test
   public void testRiverConnectionsInBottomEdgeBlock() throws Exception
   {
      // a two-row water band against the bottom edge should still read as
      // an east-west river in each row, not as a row of vertical stubs.
      String emptyRow = "................";
      String waterRow = "....~~~.........";
      String map = "11/16/" + emptyRow + "/" + emptyRow + "/" + emptyRow +
	 "/" + emptyRow + "/" + emptyRow + "/" + emptyRow + "/" +
	 emptyRow + "/" + emptyRow + "/" + emptyRow + "/" + waterRow +
	 "/" + waterRow + "/";
      Board board = new TigrisReader( map ).readBoard();
      // the lane on the border keeps its east/west flow and runs off the
      // south edge
      assertArrayEquals( new boolean [] { false, true, true, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 10, 5 )) );
      // the lane above keeps east/west but drops the rung between rows
      assertArrayEquals( new boolean [] { false, true, false, true },
			 BoardPanel.getRiverConnections(
			     board, board.getSpace( 9, 5 )) );
   }
}
