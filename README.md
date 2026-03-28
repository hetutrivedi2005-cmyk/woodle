# Woodle 

Wordle but with multiplayer. Built this as a Java learning project to understand
how networking, threads and file I/O actually work together in a real program.

## What it is

A word guessing game where you get 6 attempts to guess a hidden 5-letter word.
Each guess tells you which letters are correct, which are in the wrong spot,
and which aren't in the word at all.

Can be played solo with a GUI or with friends on the same network in multiplayer mode.

## How to run

**Single player**
```
javac src/GameLogic.java src/ScoreManager.java src/gameGUI.java
java -cp src GameGUI
```

**Multiplayer**
```
# Terminal 1 - start server
javac src/*.java
java -cp src Server

# Terminal 2, 3, 4 - players connect
java -cp src Client
```

## How multiplayer works

One person runs the server, everyone else connects as clients. All players
get the same word. First one to guess it wins. Supports up to 4 players
at a time, 15 seconds per guess.

Scores get saved to scores.txt after each game.

## What I learned building this

- Java Sockets and ServerSocket for networking
- Multithreading with Runnable and synchronized
- File I/O for saving and loading the leaderboard
- Collections and ArrayList for managing word lists and player connections
- Java Swing for building the GUI

## Files
```
src/
├── GameLogic.java       — word checking and hint logic
├── ScoreManager.java    — leaderboard save and load
├── Server.java          — hosts the multiplayer game
├── clienthandler.java   — handles one player per thread
├── Client.java          — terminal client for multiplayer
└── gameGUI.java         — single player GUI
words.txt                — word list
```

## Built with

Java — no external libraries, just standard JDK