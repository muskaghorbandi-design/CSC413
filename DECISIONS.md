# M8 Design Decisions

## 1\. Castling Rights

**Context:**
Before M8 my chess engine was missing King and rook movement history

**Options:**
The two options I considered were string and EnumSet.

**Decision:**
I used string KQkq in Game.java because it was simple to store,
remove and restore castling rights.

**How we'd know it's wrong:**
The test that would detect this problem is Kiwipete Perft test or
castlingUndoRestoresState() fails.

## 2\. En Passant

**Context:**
Before implementing en passant my engine could not track when a
pawn moves two squares.

**Options:**
The two possible approaches were store the target square or examine
the previous move.

**Decision:**
I stored enPassant Target in Game.java because it's easy to track when en
passant is available and restore it during undo.

**How we'd know it's wrong:**
I would know something was wrong if position 3 Perft test or
enPassantUndoRestoresState() fails.

## 3\. Move Representation and Undo

**Context:**
The original move record could not handle castling and en passant.

**Options:**
I could either create separate move classes or extend the existing move record

**Decision:**
I extended Move.java and updated Board.java and Game.java.Because I wanted to
keep the existing move structure while supporting special moves.

**How we'd know it's wrong:**
The implementation would be incorrect if the board, castling rights, or
en passnt target are not restored correctly after undo.
Test: perftRestoresGameState().







M9 Design Decisions



1\. GUI and Computer Opponent Integration

**Author:** Khushi Yadav



Context:

For M9, I needed to connect a computer opponent to our existing

Swing chess GUI.



Options:

I considered adding the computer logic directly into SwingView.java

or handling it through GameController.java.



Decision:

I chose GameController.java because I wanted to keep the GUI focused

on displaying the game and the controller focused on handling moves.

This also helped me reuse our existing code without changing too much.



How we'd know it's wrong:

I would know the design has a problem if the computer does not respond

after the player's move, makes an illegal move, or if Undo does not

work correctly.

## M9 Design Decision: Computer Opponent

**Author:**
Muska Ghorbandi

**Context:**
For M9, we needed to create a computer opponent that can play against a human.
The Computer must select legal chess moves.

**Options:**
I considered two options. The first option was to create a new move generator.
The second option was to reuse the existing game.legalMoves() method.

**Decision:**
I decided to use the existing legal move generator because the existing
generator already provides legal moves.There is no need to create the
same code again. Using this method reduces the possibility of bugs, and it
keeps the M8 implementation unchanged.
I used RandomOpponent.java to randomly select one move from the  list of legal
 moves.
When there are no legal moves, the computer returns Optional.empty() to
prevent errors during checkmate or stalemate.

**How We'd know it's wrong:**
We would know our implementation is wrong if the computer chooses an illegal
move, or the computer crashes during checkmate or stalemate, or if any of the
existing M8 tests fail.

Author: Khushi Yadav (khushiyadav-codes )

Context: For M9 I worked on connecting the computer opponent to our existing Swing GUI, adding different difficulty levels and implementing ChessMaster using the OpenAI API.

Options: I considered adding the computer logic directly into SwingView.java or using GameController.java. For ChessMaster I could either let the AI come up with its own moves or give it a list of legal moves.

Decision: I chose GameController.java because I wanted to keep the GUI and game logic separate. I added the difficulty selector, automatic computer turns and a message that shows when the computer is thinking. For ChessMaster I decided to give the AI a list of legal moves so it follows our existing chess rules. I used OpenAIOpponent.java and OpenAIChessService.java for the API integration.

How we'd know it's wrong: I would know something was wrong if the computer doesn't respond after the player's move, makes an illegal move or if the difficulty selection and Undo don't work properly.

API Setup

To use ChessMaster go to Run > Edit Configurations > Environment variables in IntelliJ and add OPENAI_API_KEY=YOUR_API_KEY.

I didn't include my API key in the repository because it's private and anyone could use it and charge my account. You would need your own API key with available credits to play ChessMaster or maybe I can share it to you privately and kill it later . Easy and Medium work without an API key.

## How Medium picks a move — Beo Delarosa (@Drose888888)

I put the scoring in `GreedyOpponent.java:11` so I could test it without opening Swing. The controller checks the move before playing it (`GameController.java:277`).

Medium takes the move worth the most points. If two moves tie, it goes with the first one. It only looks one move ahead, so it might grab a pawn and lose its queen right after.

The test in `GreedyOpponentTest.java:50` checked that picking a move didn't change the board, the turn, or the move history. It passed.
