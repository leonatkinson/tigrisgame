#!/bin/sh
java -Dtigris.results=game-results.jsonl -jar dist/lib/tigrisgame.jar "$@"
