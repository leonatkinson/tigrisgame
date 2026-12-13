/* File: PlayerNamesTest.java
 * Description:  Unit tests for random player-name selection.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlayerNamesTest
{
   @Test
   public void testPoolHasNoDuplicates()
   {
      Set<String> unique = new HashSet<String>( Arrays.asList(
						    PlayerNames.POOL ));
      assertEquals( PlayerNames.POOL.length, unique.size() );
   }

   @Test
   public void testChoosesUniqueNamesFromThePool()
   {
      List<String> pool = Arrays.asList( PlayerNames.POOL );
      for ( int seed = 0; seed < 20; seed ++ ) {
	 String [] names = PlayerNames.choose( 4, 0, null,
					       new Random( seed ));
	 assertEquals( 4, names.length );
	 assertEquals( 4, new HashSet<String>( Arrays.asList( names )).size() );
	 for ( int ii = 0; ii < names.length; ii ++ )
	    assertTrue( pool.contains( names[ ii ] ));
      }
   }

   @Test
   public void testHumanNameOverrideIsKept()
   {
      String [] names = PlayerNames.choose( 4, 2, "Sargon",
					    new Random( 1234 ));
      assertEquals( "Sargon", names[ 2 ] );

      // the override is not handed to an opponent, even if it is in
      // the pool with different capitalization.
      for ( int ii = 0; ii < names.length; ii ++ ) {
	 if ( ii != 2 )
	    assertFalse( "Sargon".equalsIgnoreCase( names[ ii ] ));
      }
   }

   @Test
   public void testOverrideOutsideThePool()
   {
      String [] names = PlayerNames.choose( 3, 1, "My Ruler",
					    new Random( 7 ));
      assertEquals( "My Ruler", names[ 1 ] );
      assertEquals( 3, new HashSet<String>( Arrays.asList( names )).size() );
   }
}
