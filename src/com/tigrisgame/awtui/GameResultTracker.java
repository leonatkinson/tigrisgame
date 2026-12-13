/* File: GameResultTracker.java
 * Description:  Optional JSONL log of game starts and results.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Appends one JSON line per game and rewrites that same line when the
 * game ends.  A line written at the start contains the start time and
 * null end/result fields; a completed line also contains the end time
 * and whether the human player won.  If the program exits before the
 * game ends, the incomplete line is left in place for later analysis.
 */
public class GameResultTracker
{
    private final File file;
    private long recordStart = -1;
    private String startedAt = null;

    public GameResultTracker( String path )
    {
	this( new File( path ) );
    }

    public GameResultTracker( File file )
    {
	this.file = file;
    }

    public File getFile()
    {
	return file;
    }

    /** append a new incomplete record for a starting game. */
    public synchronized void gameStarted() throws IOException
    {
	if ( startedAt != null )
	    return;

	String start = Instant.now().toString();
	RandomAccessFile raf = new RandomAccessFile( file, "rw" );
	try {
	    // make sure a previous run's incomplete line ends before
	    // this one begins.
	    long length = raf.length();
	    if ( length > 0 ) {
		raf.seek( length - 1 );
		if ( raf.read() != '\n' ) {
		    raf.seek( length );
		    raf.writeByte( '\n' );
		}
	    }

	    recordStart = raf.length();
	    raf.seek( recordStart );
	    writeRecord( raf, start, null, null );
	    startedAt = start;
	}
	finally {
	    raf.close();
	}
    }

    /** replace the current game's line with the completed record. */
    public synchronized void gameEnded( boolean humanWon ) throws IOException
    {
	if ( startedAt == null || recordStart < 0 )
	    return;

	RandomAccessFile raf = new RandomAccessFile( file, "rw" );
	try {
	    raf.seek( recordStart );
	    writeRecord( raf, startedAt, Instant.now().toString(),
			 Boolean.valueOf( humanWon ) );
	    // the game just finished is the last line; drop anything
	    // left over from the longer incomplete version.
	    raf.setLength( raf.getFilePointer() );
	}
	finally {
	    raf.close();
	    startedAt = null;
	    recordStart = -1;
	}
    }

    private static void writeRecord( RandomAccessFile raf, String start,
				     String end, Boolean humanWon )
	throws IOException
    {
	StringBuffer strbuf = new StringBuffer();
	strbuf.append( "{\"startedAt\":\"" ).append( start ).append( "\"," );
	strbuf.append( "\"endedAt\":" );
	if ( end == null )
	    strbuf.append( "null" );
	else
	    strbuf.append( "\"" ).append( end ).append( "\"" );
	strbuf.append( ",\"humanWon\":" );
	if ( humanWon == null )
	    strbuf.append( "null" );
	else
	    strbuf.append( humanWon.toString() );
	strbuf.append( "}\n" );

	raf.write( strbuf.toString().getBytes( StandardCharsets.UTF_8 ) );
    }
}
