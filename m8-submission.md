# M8 Submission

## Group
Alone

## Tools
ChatGPT-GPT-6.2, Codex CLI-version 0.169.0,  Terminal and Maven, Stockfish 19.

## The Gap
Game.java was missing castling rights and en passant target, Move.java was 
missing special move representation, Board.java was missing applying and undoing
 special moves, MoveGenerator.java was missing generating legal castling and  
en passant moves. Before implementation I expected changes to Game.java,
Move.java, Board.java and MoveGeneratior.java.
After implementation all four files were changed, and Fen.java was also needed
to load castling rights and the en passant target.
 
## Requests
Request 1: Castling 90 passed, 4 failed.
I am working on CSC413 Milestone 8 on the m8-run-2 branch.
The AGENTS.md instructions are from M7. M8 requires changes to the chess engine and model.
Implement castling only for this step.
Requirements:
- Track all four castling rights.
- Remove rights when a king moves, a rook moves from its original square, or an original-square rook is captured.
- Require empty squares between the king and rook.
- Prevent castling out of, through, or into check.
- Move both the king and rook during castling.
- Restore the board and castling rights during undo.
- Load castling rights from FEN.
- Preserve existing public APIs and all existing tests.
- Do not implement en passant yet.
- Do not modify existing tests or pom.xml.
- Do not inspect or copy the main branch implementation.
- Do not switch branches, commit, or push.
Run ./mvnw test after making changes.
Explain the implementation and report the test results.

Request 2: En Passant 94 passed, 0 failed.
Continue working on CSC413 Milestone 8 on the m8-run-2 branch.
Castling is now implemented. Implement en passant only for this step.
Requirements:
- Track the en passant target after a pawn moves two squares.
- Allow en passant only on the immediately following move.
- Remove the captured pawn from its correct square.
- Prevent en passant if it leaves the moving player's king in check.
- Restore the captured pawn and previous en passant target during undo.
- Load the en passant target from FEN.
- Ensure Perft restores the board, side to move, move history, castling rights, and en passant target.
- Preserve the existing castling implementation.
- Preserve all existing tests and public APIs.
- Do not modify existing tests or pom.xml.
- Do not inspect or copy the main branch implementation.
- Do not switch branches, commit, or push.
Run ./mvnw test.
Explain how en passant state is stored and restored.
Report all test results and any remaining failures.

## The First Red
Commit: 759b755

Total tests: 94
Passed: 89
Failed: 5
Errors: 0

Position     Depth   Expected   Actual
Kiwipete     1       48         46
Kiwipete     2       2039       1865
Kiwipete     3       97862      86585
Position 3   3       2812       2810
Position 3   4       43238      43087
All 83 original tests passed.
All four starting position Perft tests passed.
Five Perft tests failed because castling and en passant were missing.
These results were recorded before implementing special moves.

## A Bug Perft Found
Position: Kiwipete
Depth: 2
Expected total: 2039
Actual total: 2038
First move: a2a4
Expected branch count: 44
Actual branch count: 43
Missing move: b4a3
 FEN after a2a4:r3k2r/p1ppqpb1/bn2pnp1/3PN3/Pp2P3/2N2Q1p/1PPBBPPP/R3K2R b
 KQkq a3 0 1 

Tool used: Stockfish 19
The problem was that the engine was missing an en passant move and the cause 
was that en passant had not been implemented, the way that i solve this was 
I added en passant target tracking, legal move generation, capture and undo.
The result was that the brunch count increased from 43 to 44, and all 11 Perft 
tests passed.

## Review
1:for Game.java(120-133) I checked saving castling rights and updating the en 
passant target.
2: for MoveGenerator(146-210) I checked and make sured castling is legal and the
king does not move through check.
3: for Board.java(101-119) I make sure that undo correctly restores special
moves.

## Comparison
| Feature | First Run (ChatGPT) | Second Run (Codex) |
|---|---|---|
| Castling rights | String | EnumSet |
| En passant | Position | Position |
| Undo | Separate history lists | PreviousState record |
| Perft tests | 11/11 | 11/11 |
| Total tests | 97/97 | 94/94 |

Both of my implementation passed all 11 preft tests.
My first implementation was tested in console and swing.
Also Codex uses an EnumSet for castling rights.
Codex groups previous states into one record which may undo easier to maintain.
My final main branch uses the first implementation. I preferred first
implementation because it tests three additional automated, and successfully
tested in console and swing, and passed 97 tests.
