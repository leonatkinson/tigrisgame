package com.tigrisgame.ai;

import com.tigrisgame.rules.*;

import java.io.PrintStream;

/**
 * AI-only driver: runs games where every seat is an AI observer.
 * No GUI is created.  Each finished game is appended to the output
 * file as one JSON line.
 *
 * Usage:
 *   java -cp class com.tigrisgame.ai.AIDriver \
 *     [-ai.games N] [-ai.seed S] [-ai.out file] [-ai.timeoutMs M]
 *
 * Each game uses GameOptions with a deterministic seed (base + 1e6*g).
 * Seats: [CraigAI-0, MiniMaxAI-1, MultiMaxAI-2, CraigAI-3]
 * (all three models present in every game).
 *
 * Written in 2007 style (tabs, no fancy features).
 */
public class AIDriver
{
    // last game's moves and final scores, for dumpStates replay.
    static Move[] lastMoves = new Move[0];
    static int[] lastFinalScores = new int[4];

    public static void main( String[] args ) throws Exception
    {
        int games = intProp( "ai.games", 10 );
        long baseSeed = longProp( "ai.seed", System.currentTimeMillis() );
        String out = stringProp( "ai.out", "/tmp/opencode/ai_games.jsonl" );
        long timeoutMs = intProp( "ai.timeoutMs", 600000 );

        CraigAI.verbosity = 0;
        MiniMaxAI.verbosity = 0;
        MultiMaxAI.verbosity = 0;

        PrintStream outw = new PrintStream(
            new java.io.FileOutputStream( out, true ), true );
        String statesOut = stringProp( "ai.statesOut",
				       "/tmp/opencode/ai_states.jsonl" );
        PrintStream outStates = new PrintStream(
            new java.io.FileOutputStream( statesOut, true ), true );

        long t0 = System.currentTimeMillis();
        for ( int g = 0; g < games; g++ ) {
            String rec;
            try {
                rec = runGame( g, baseSeed, timeoutMs );
            }
            catch ( Throwable t ) {
                t.printStackTrace();
                rec = "{\"game\":" + g + ",\"error\":\"" +
                      t.toString().replace("\"", "'") + "\"}";
            }
            outw.println( rec );
            if ( intProp( "ai.dumpStates", 0 ) != 0 )
                dumpStates( g, gameSeedOf( g, baseSeed ), outStates );
            outStates.flush();
            System.out.println( "game " + g + " done ("
                + ( System.currentTimeMillis() - t0 ) + " ms elapsed)" );
        }
        outw.close();
        System.out.println( "done: " + games + " games in "
            + ( System.currentTimeMillis() - t0 ) + " ms, out=" + out );
    }

    static String runGame( int g, long baseSeed, long timeoutMs )
        throws Exception
    {
        long gameSeed = baseSeed + 1000000L * g;

        GameOptions opts = new GameOptions( 4 );
        opts.seed = gameSeed;
        GameServerImpl server = new GameServerImpl();
        server.newGame( opts );

        String[] models = { "CraigAI", "MiniMaxAI", "MultiMaxAI", "CraigAI" };
        String exp = stringProp( "ai.experiment", "" );
        String[] seats = new String[ 4 ];
        for ( int ii = 0; ii < 4; ii++ ) {
            String model;
            if ( exp.equals( "MMvsC" ) ) {
                // alternating: even games MM-0,C-1,MM-2,C-3;
                // odd games C-0,MM-1,C-2,MM-3
                boolean isMM = ( g % 2 == 0 ) ? ( ii % 2 == 0 ) : ( ii % 2 == 1 );
                model = isMM ? "MultiMaxAI" : "CraigAI";
            } else if ( exp.equals( "MMvsMM" ) ) {
                // Part C A/B: even games MMold-0,MMnew-1,MMold-2,MMnew-3;
                // odd games MMnew-0,MMold-1,MMnew-2,MMold-3.
                // Each config gets 2 seats per game, seat parity
                // averaged out.  "MMnew" = MultiMaxAI with the trial
                // heuristic enabled (setNewHeuristics(true)).
                boolean newSeat = ( g % 2 == 0 ) ? ( ii % 2 == 1 )
                                                : ( ii % 2 == 0 );
                model = newSeat ? "MMnew" : "MMold";
            } else if ( exp.equals( "MMvM" ) ) {
                // all-MM baseline: 4 MultiMaxAI seats (the Part C A/B
                // mode uses MMvsMM; this is the pure speed baseline).
                model = "MultiMaxAI";
            } else {
                model = models[ ii ];
            }
            seats[ ii ] = model + "-" + ii;
            GameObserver ai = makeAI( model, server );
            server.assignPlayer( ai, ii );
        }
        server.startGame();

        long t0 = System.currentTimeMillis();
        boolean timedOut = false;
        long lastProgress = t0;
        int lastSize = 0;
        int debugStep = 0;
        while ( true ) {
            int size = server.getMoveHistory().size();
            int state = server.getMoveHistory().getGame().getState();
            if ( size != lastSize ) { lastProgress = t0; lastSize = size; }
            if ( intProp( "ai.debug", 0 ) != 0 && debugStep++ % 20 == 0 )
                System.err.println( "game " + g + ": state=" + state
                    + " size=" + size );
            if ( state == TigrisGame.GAME_OVER )
                break;
            if ( System.currentTimeMillis() - t0 > timeoutMs ) {
                timedOut = true;
                System.err.println( "TIMEOUT game " + g + " (no progress in "
                    + ( System.currentTimeMillis() - lastProgress ) + " ms)" );
                break;
            }
            Thread.sleep( 25 );
        }
        long elapsed = System.currentTimeMillis() - t0;

        StringBuffer sb = new StringBuffer();
        sb.append( "{\"game\":" ).append( g )
          .append( ",\"seed\":" ).append( gameSeed )
          .append( ",\"threadsProp\":\"").append( System.getProperty("tigris.ai.threads", "default") ).append("\"" )
          .append( ",\"seats\":[" ).append( jsonStrArray( seats ) ).append( "]" )
          .append( ",\"moves\":[" );
        Move[] moves = server.getMoveHistory().getMoves();
        for ( int ii = 1; ii < moves.length; ii++ ) {  // skip the dummy
            if ( ii > 1 ) sb.append( "," );
            sb.append( "\"").append( moves[ ii ].toString().replace("\"", "'") ).append( "\"" );
        }
        sb.append( "],\"moveCount\":" ).append( moves.length - 1 )
          .append( ",\"elapsedMs\":" ).append( elapsed )
          .append( ",\"status\":\"" ).append( timedOut ? "timeout" : "over" ).append( "\"" )
          .append( ",\"standings\":[" );

        TigrisGame finalGame = server.getMoveHistory().getGame();
        for ( int ii = 0; ii < 4; ii++ ) {
            Player p = finalGame.getPlayer( ii );
            int[] vps = p.getFinalVictoryPoints();
            int total = p.getNumTreasures();
            for ( int ss = 0; ss < vps.length; ss++ )
                total += vps[ ss ];
            if ( ii > 0 ) sb.append( "," );
            sb.append( "{\"dynasty\":" ).append( ii )
              .append( ",\"seat\":\"").append( seats[ ii ] ).append("\"" )
              .append( ",\"total\":" ).append( total )
              .append( ",\"vps\":[" );
            for ( int ss = 0; ss < vps.length; ss++ ) {
                if ( ss > 0 ) sb.append( "," );
                sb.append( vps[ ss ] );
            }
            sb.append( "],\"treasures\":" ).append( p.getNumTreasures() ).append( "}" );
        }
        sb.append( "]}" );

        // stash for dumpStates (Part B data mining)
        lastMoves = moves;
        for ( int ii = 0; ii < 4; ii++ ) {
            Player p = finalGame.getPlayer( ii );
            int[] vps = p.getFinalVictoryPoints();
            int total = p.getNumTreasures();
            for ( int ss = 0; ss < vps.length; ss++ )
                total += vps[ ss ];
            lastFinalScores[ii] = total;
        }
        return sb.toString();
    }

    static String jsonStrArray( String[] arr )
    {
        StringBuffer sb = new StringBuffer();
        for ( int ii = 0; ii < arr.length; ii++ ) {
            if ( ii > 0 ) sb.append( "," );
            sb.append( "\"").append( arr[ ii ] ).append( "\"" );
        }
        return sb.toString();
    }

    static GameObserver makeAI( String name, GameServerImpl server )
    {
        if ( name.equals( "CraigAI" ) ) {
            CraigAI ai = new CraigAI();
            ai.gameServer = server;  // CraigAI has no setGameServer()
            ai.setThinkTime( 5000 );      // down from the 30s default
            ai.setThinkActionDepth( 2 );
            return ai;
        }
        if ( name.equals( "MiniMaxAI" ) ) {
            MiniMaxAI ai = new MiniMaxAI();  // (2, 20, 80) GUI defaults
            ai.setGameServer( server );
            return ai;
        }
        MultiMaxAI ai = new MultiMaxAI();    // (1, 10, 80) GUI defaults
        ai.setGameServer( server );
        ai.t2Bonus = intProp( "ai.t2Bonus", 500 );
        ai.setSearchParams( intProp( "ai.actionDepth", 1 ),
                             intProp( "ai.trueDepth", 10 ),
                             intProp( "ai.prune", 80 ) );
        if ( name.equals( "MMnew" ) )
            ai.setNewHeuristics( true );  // new trial candidate (T15/T19/T21 are default)
        else if ( name.equals( "MMold" ) )
            ai.setNewHeuristics( false );  // A/B: updated old (T15/T19/T21 default behavior)
        return ai;
    }

    static int intProp( String name, int dflt )
    {
        String v = System.getProperty( name );
        if ( v == null ) return dflt;
        try { return Integer.parseInt( v.trim() ); }
        catch ( NumberFormatException nfe ) { return dflt; }
    }

    static long longProp( String name, long dflt )
    {
        String v = System.getProperty( name );
        if ( v == null ) return dflt;
        try { return Long.parseLong( v.trim() ); }
        catch ( NumberFormatException nfe ) { return dflt; }
    }

    static long gameSeedOf( int g, long baseSeed )
    {
	return baseSeed + 1000000L * g;
    }

    /** Replay the recorded moves on a fresh game and dump one JSON
     * line per decision state: MultiMaxAI evaluator values (evA..evD,
     * what the static evaluators compute) plus raw features (vp, tr,
     * hand).  Final scores appended on the last line of each game.
     * Output goes to -Dai.statesOut (default /tmp/opencode/ai_states.jsonl). */
    static void dumpStates( int game, long gameSeed, PrintStream out )
    {
	GameOptions opts = new GameOptions( 4 );
	opts.seed = gameSeed;
	StandardGame g = new StandardGame( opts );
	Sphere[] spheres = Sphere.getSpheres();
	MultiMaxAI mm = new MultiMaxAI();   // for evaluator values

	int n = lastMoves.length;
	for ( int ii = 1; ii < n; ii++ ) {
	    int turn = g.getMoveDynasty();
	    int action = g.getActionNumber();

	    StringBuffer sb = new StringBuffer();
	    sb.append( "{\"game\":" ).append( game )
	      .append( ",\"turn\":" ).append( turn )
	      .append( ",\"action\":" ).append( action );
	    dumpIntArray( sb, "evA", mm.evalA.evaluate( g ) );
	    dumpIntArray( sb, "evB", mm.evalB.evaluate( g ) );
	    dumpIntArray( sb, "evC", mm.evalC.evaluate( g ) );
	    dumpIntArray( sb, "evD", mm.evalD.evaluate( g ) );
	    int[] vps = new int[4];
	    for ( int q = 0; q < 4; q++ )
		vps[q] = g.getPlayer( q ).getVictoryPoints();
	    dumpIntArray( sb, "vp", vps );
	    int[] tr = new int[4];
	    for ( int q = 0; q < 4; q++ )
		tr[q] = g.getPlayer( q ).getNumTreasures();
	    dumpIntArray( sb, "tr", tr );
	    int[] hand = new int[16];
	    for ( int q = 0; q < 4; q++ )
		for ( int ss = 0; ss < 4; ss++ )
		    hand[ q * 4 + ss ] =
			g.getPlayer( q ).getNumTiles( spheres[ ss ] );
	    dumpIntArray( sb, "hand", hand );
	    if ( ii == n - 1 )
		dumpIntArray( sb, "final", lastFinalScores );
	    sb.append( "}\n" );
	    out.print( sb );

	    try {
		g.makeMove( lastMoves[ ii ] );
	    }
	    catch ( IllegalMoveException ime ) {
		System.err.println( "dumpStates: illegal move at idx " + ii );
		return;
	    }
	}
    }

    static void dumpIntArray( StringBuffer sb, String name, int[] arr )
    {
	sb.append( ",\"" ).append( name ).append( "\":[" );
	for ( int ii = 0; ii < arr.length; ii++ ) {
	    if ( ii > 0 ) sb.append( "," );
	    sb.append( arr[ ii ] );
	}
	sb.append( "]" );
    }

    static String stringProp( String name, String dflt )
    {
        String v = System.getProperty( name );
        return ( v == null ) ? dflt : v;
    }
}
