/* File: BoardPanelTest.java
 * Description:  Unit tests for BoardPanel sizing.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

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
}
