/* File: PlayerNames.java
 * Description:  Chooses unique player names for a new game.
 * Licensed under the Academic Free License ("AFL") v. 3.0;
 * you may not use this file except in compliance with the License.
 * You should have received a copy of the License with this program;
 * you may alternatively obtain a copy online at:
 * http://www.opensource.org/licenses/afl-3.0.php
 * */

package com.tigrisgame.awtui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Picks one unique name per seat from a pool of Mesopotamian rulers.
 * The human player can keep a name supplied on the command line; when
 * that name is also in the pool it is removed so no opponent can pick
 * the same name.
 */
public final class PlayerNames
{
    static final String [] POOL = {
	"A\u2019annepada",
	"Amar-Sin",
	"Ashurbanipal",
	"Eannatum",
	"Enheduanna",
	"Enmebaragesi",
	"Entemena",
	"Gilgamesh",
	"Gudea",
	"Hammurabi",
	"Ibbi-Sin",
	"Ishbi-Erra",
	"Kubaba",
	"Lugalzagesi",
	"Manishtushu",
	"Mesannepada",
	"Nabonidus",
	"Nabopolassar",
	"Naram-Sin",
	"Nebuchadnezzar",
	"Puabi",
	"Rim-Sin",
	"Rimush",
	"Samsu-iluna",
	"Sargon",
	"Sennacherib",
	"Shamshi-Adad",
	"Shulgi",
	"Shu-Sin",
	"Ur-Nammu",
	"Ur-Nanshe",
	"Uruinimgina",
	"Utu-hengal"
    };

    private PlayerNames()
    {
    }

    /**
     * Choose a name for every seat.  If {@code humanName} is non-empty
     * the human's seat gets exactly that name; otherwise every seat,
     * including the human's, gets a random pool name.  All returned
     * names are unique (the override is compared case-insensitively
     * against the pool).
     */
    public static String [] choose( int numPlayers, int humanDynasty,
				    String humanName, Random random )
    {
	if ( numPlayers < 1 || numPlayers > POOL.length )
	    throw new IllegalArgumentException( "cannot name " + numPlayers +
						" players" );
	if ( humanDynasty < 0 || humanDynasty >= numPlayers )
	    throw new IllegalArgumentException( "human dynasty " +
						humanDynasty +
						" out of range" );

	if ( random == null )
	    random = new Random();

	String override = ( humanName == null ) ? null : humanName.trim();
	if ( override != null && override.length() == 0 )
	    override = null;

	List<String> available = new ArrayList<String>( Arrays.asList( POOL ));
	String [] names = new String[ numPlayers ];

	if ( override != null ) {
	    // keep the override from being chosen for an opponent, even
	    // if the capitalization differs.
	    for ( Iterator<String> ii = available.iterator(); ii.hasNext(); ) {
		if ( ii.next().equalsIgnoreCase( override ))
		    ii.remove();
	    }
	    names[ humanDynasty ] = override;
	}

	Collections.shuffle( available, random );

	int next = 0;
	for ( int seat = 0; seat < numPlayers; seat ++ ) {
	    if ( names[ seat ] == null )
		names[ seat ] = available.get( next ++ );
	}

	return names;
    }
}
