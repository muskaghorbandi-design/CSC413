&#x20;Individual Contribution — Khushi Yadav



&#x20;5. Tools



I used ChatGPT (GPT-6) to help me connect the computer opponent to the Swing GUI, fix Undo, and understand some Git commands. I also used it to troubleshoot issues and check my code.



6\. What It Broke



Originally, the game expected both players to be human. Adding a computer opponent meant I had to change how turns worked. I updated GameController.java to handle computer moves and Undo, and SwingView.java to add the game modes and difficulty options.



Files and lines: GameController.java (lines \_\_\_), SwingView.java (lines \_\_\_).



7\. Requests



I asked ChatGPT for help connecting the computer opponent to the GUI, fixing Undo, and pushing my changes to GitHub. It gave me code suggestions and step-by-step instructions that I reviewed and tested.



To complete: Add your actual ChatGPT requests word for word, along with what came back.

8\. Review

Computer moves: In GameController.java (lines \_\_\_), I added logic to let the computer make a move after the player. I tested it in Easy mode and kept the logic in the controller because that's where moves are handled.

Undo: In GameController.java (lines \_\_\_), I updated Undo to cancel a pending computer move or take back both moves when needed. I tested it in the GUI and kept it in the controller to avoid putting game logic in SwingView.



## Beo Delarosa (@Drose888888)

### 5. Tools

I worked on checking computer moves and getting Medium to play. I used Codex (GPT-6.3 Astra) for coding and testing, along with Java 25, Maven, JUnit, and Git Bash.

### 6. What it broke

Medium was in the menu, but after White moved, Black just sat there. Only Easy was hooked up to the timer. I connected Medium in `GameController.java:84`. Both levels now use the same 300 ms timer. I also locked the settings after the first move in `SwingView.java:132` so you can't switch sides halfway through a turn.

### 7. Requests

I asked Codex to help me add a greedy computer opponent, connect Medium difficulty to the GUI, and make sure Undo still worked. I also asked it to add seven tests and check that the existing tests still passed. All 111 tests passed.

### 8. Review

One thing I checked was what happens if the computer tries to play the same move twice. The test in `ComputerOpponentTest.java:29` plays e2e4, then checks that move again. It gets rejected because it's Black's turn. I kept the check in `ComputerMoveValidator.java:7` so both levels use it.

I also wanted Medium to notice when a pawn can take a piece and become a queen in the same move. In `GreedyOpponentTest.java:21`, the pawn took the rook on b8 instead of going straight to a8. I kept the scoring in `GreedyOpponent.java:22` because it counts both the rook and the promotion.

All 111 tests passed, including my seven validator tests and seven greedy tests.



## Individual Contribution — Muska Ghorbandi

### 5. Tools

- ChatGPT: coding assistance and troubleshooting.
- Java 25: computer opponent implementation.
- JShell: manual testing.
- Maven and JUnit: automated testing.
- Git and GitHub: version control and team integration.

### 6. What It Broke

Original assumption:
The chess game was designed for two human players.

Changes made:
- Created ComputerOpponent.java (lines 6–10).
- Created RandomOpponent.java (lines 13–23).
- Reused game.legalMoves() instead of creating
  another move generator.
- Added handling for checkmate and stalemate.
- Preserved the existing M8 implementation.

### 7. Requests

Topics of my requests to ChatGPT:
- Implementing a random computer opponent.
- Creating a computer opponent interface.
- Testing legal move selection using JShell.
- Testing checkmate and stalemate.
- Creating branches and integrating team members' code.

Results received:
- ComputerOpponent interface.
- RandomOpponent implementation.
- JShell testing commands.
- Git commands for committing, pushing, and merging.

Note: These are summaries of the requests,
not verbatim copies of the original prompts.

### 8. Review

Review 1: Legal move selection

File: RandomOpponent.java, lines 15–23.

Verification:
Tested the computer opponent using JShell.
Checked whether the selected move was included
in the list of legal moves.

Result:
The selected move was legal.

Decision:
Kept the existing legal move generator and
random selection implementation.

Review 2: Checkmate and stalemate

File: RandomOpponent.java, lines 17–19.

Verification:
Tested both checkmate and stalemate positions
using JShell.

Result:
Both returned Optional.empty().

Decision:
Kept the empty-list check to prevent errors
when no legal moves are available.

Final testing results:
- Total tests: 111
- Failures: 0
- Errors: 0
- Skipped: 0
- Perft tests passed: 11

Individual commits:
- 8ce36ba: Implement random computer opponent.
- 8c97f88: Document computer opponent design decision.
