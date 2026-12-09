/* File: ArrayUtilsTest.java
 * Description:  Unit tests for ArrayUtils.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.util;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ArrayUtilsTest
{
   // simple comparator used to exercise the sorting helpers.
   private static class IntSorter implements ArrayUtils.Sorter
   {
      public boolean lteq( Object obj1, Object obj2 )
      {
	 return ((Integer) obj1).intValue() <= ((Integer) obj2).intValue();
      }
   }

   @Test
   public void testSortAscending()
   {
      Object [] values = new Object [] { new Integer(3), new Integer(1),
					new Integer(2) };
      ArrayUtils.sortAscending( values, new IntSorter() );
      assertEquals( new Integer(1), values[0] );
      assertEquals( new Integer(2), values[1] );
      assertEquals( new Integer(3), values[2] );
   }

   @Test
   public void testSortDescending()
   {
      Object [] values = new Object [] { new Integer(1), new Integer(3),
					new Integer(2) };
      ArrayUtils.sortDescending( values, new IntSorter() );
      assertEquals( new Integer(3), values[0] );
      assertEquals( new Integer(2), values[1] );
      assertEquals( new Integer(1), values[2] );
   }

   @Test
   public void testTrimToSize()
   {
      Object [] trimmed = ArrayUtils.trimToSize(
	 new String [] { "a", "b", "c" }, 2 );
      assertEquals( 2, trimmed.length );
      assertEquals( "a", trimmed[0] );
      assertEquals( "b", trimmed[1] );

      // asking for more than is available keeps the whole array.
      assertEquals( 3, ArrayUtils.trimToSize(
		       new String [] { "a", "b", "c" }, 10 ).length );
   }

   @Test
   public void testMergeArrays()
   {
      Object [] merged = ArrayUtils.mergeArrays(
	 new String [] { "a", "b" }, new String [] { "c" } );
      assertArrayEquals( new Object [] { "a", "b", "c" }, merged );

      // null arrays are treated as empty.
      Object [] onlySecond = ArrayUtils.mergeArrays(
	 null, new String [] { "x" } );
      assertArrayEquals( new Object [] { "x" }, onlySecond );
      assertEquals( 0, ArrayUtils.mergeArrays( null, null ).length );
   }

   @Test
   public void testRandomize()
   {
      Object [] original = new Object [] { "a", "b", "c", "d" };
      Object [] randomized = ArrayUtils.randomize( original );

      // the input is untouched and the output is a permutation.
      assertArrayEquals( new Object [] { "a", "b", "c", "d" }, original );
      assertEquals( original.length, randomized.length );
      for ( int ii=0; ii<original.length; ii++ )
	 assertTrue( ArrayUtils.contains( original[ii], randomized ));
   }

   @Test
   public void testContains()
   {
      Object [] values = new Object [] { "a", "b" };
      assertTrue( ArrayUtils.contains( "b", values ));
      assertFalse( ArrayUtils.contains( "z", values ));
      assertFalse( ArrayUtils.contains( null, values ));
      assertFalse( ArrayUtils.contains( "a", null ));
   }

   @Test
   public void testIndexOf()
   {
      int [] values = new int [] { 4, 5, 6 };
      assertEquals( 0, ArrayUtils.indexOf( 4, values ));
      assertEquals( 2, ArrayUtils.indexOf( 6, values ));
      assertEquals( -1, ArrayUtils.indexOf( 7, values ));
      assertEquals( -1, ArrayUtils.indexOf( 4, null ));
   }

   @Test
   public void testFill()
   {
      double [] values = new double [] { 0.0, 0.0, 0.0 };
      ArrayUtils.fill( values, 2.5 );
      assertEquals( 2.5, values[0], 0.0 );
      assertEquals( 2.5, values[1], 0.0 );
      assertEquals( 2.5, values[2], 0.0 );
   }

   @Test
   public void testSum()
   {
      int [] sum = ArrayUtils.sum( new int [] { 1, 2, 3 },
				   new int [] { 10, 20, 30 } );
      assertArrayEquals( new int [] { 11, 22, 33 }, sum );
   }

   @Test
   public void testPrettyPrint()
   {
      assertEquals( "[1, 2, 3]",
		    ArrayUtils.prettyPrint( new int [] { 1, 2, 3 } ));
      assertEquals( "[null array]", ArrayUtils.prettyPrint( (int []) null ));
      assertEquals( "[empty array]",
		    ArrayUtils.prettyPrint( new int [] { } ));
      assertEquals( "[true, false]",
		    ArrayUtils.prettyPrint( new boolean [] { true, false } ));
   }
}
