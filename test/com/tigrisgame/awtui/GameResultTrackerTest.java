/* File: GameResultTrackerTest.java
 * Description:  Unit tests for the optional JSONL game result log.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GameResultTrackerTest
{
   private static File tempFile() throws Exception
   {
      File file = File.createTempFile( "tigris-results", ".jsonl" );
      file.deleteOnExit();
      return file;
   }

   @Test
   public void testStartWritesIncompleteLine()
      throws Exception
   {
      File file = tempFile();
      GameResultTracker tracker = new GameResultTracker( file );

      tracker.gameStarted();

      List<String> lines = Files.readAllLines( file.toPath(),
					       StandardCharsets.UTF_8 );
      assertEquals( 1, lines.size() );
      assertTrue( lines.get( 0 ).contains( "\"startedAt\":\"" ));
      assertTrue( lines.get( 0 ).contains( "\"endedAt\":null" ));
      assertTrue( lines.get( 0 ).contains( "\"humanWon\":null" ));
   }

   @Test
   public void testEndReplacesTheSameLine()
      throws Exception
   {
      File file = tempFile();
      GameResultTracker tracker = new GameResultTracker( file );

      tracker.gameStarted();
      tracker.gameEnded( true );

      List<String> lines = Files.readAllLines( file.toPath(),
					       StandardCharsets.UTF_8 );
      assertEquals( 1, lines.size() );
      assertTrue( lines.get( 0 ).contains( "\"startedAt\":\"" ));
      assertTrue( lines.get( 0 ).contains( "\"endedAt\":\"" ));
      assertTrue( lines.get( 0 ).contains( "\"humanWon\":true" ));
      assertFalse( lines.get( 0 ).contains( "null" ));
   }

   @Test
   public void testIncompleteGameStaysAndNextGameAppends()
      throws Exception
   {
      File file = tempFile();

      // first game starts but the process exits before gameEnded().
      new GameResultTracker( file ).gameStarted();

      // a later run starts and finishes another game.
      GameResultTracker second = new GameResultTracker( file );
      second.gameStarted();
      second.gameEnded( false );

      List<String> lines = Files.readAllLines( file.toPath(),
					       StandardCharsets.UTF_8 );
      assertEquals( 2, lines.size() );
      assertTrue( lines.get( 0 ).contains( "\"humanWon\":null" ));
      assertTrue( lines.get( 1 ).contains( "\"humanWon\":false" ));
   }

   @Test
   public void testAppendAfterExistingUnterminatedLine()
      throws Exception
   {
      File file = tempFile();
      Files.write( file.toPath(), "existing".getBytes( StandardCharsets.UTF_8 ));

      GameResultTracker tracker = new GameResultTracker( file );
      tracker.gameStarted();

      List<String> lines = Files.readAllLines( file.toPath(),
					       StandardCharsets.UTF_8 );
      assertEquals( 2, lines.size() );
      assertEquals( "existing", lines.get( 0 ));
      assertTrue( lines.get( 1 ).contains( "\"startedAt\":\"" ));
   }
}
