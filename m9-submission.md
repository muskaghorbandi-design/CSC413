# M9 Submission

## 1. Group

- Muska Ghorbandi (@muskaghorbandi-design) made the ComputerOpponent interface and the random player for Easy.
- Khushi Yadav (@KhushiYadav-codes) added the game modes to Swing, added the OpenAI opponent, got the computer to take its turn, and worked on Undo.
- Beo Delarosa (@Drose888888) added move validation, the tests for both opponents, and the greedy player for Medium. He also hooked up Medium in Swing.

## 2. What we built

We wanted to be able to play chess without needing a second person. You can still play with a friend, or you can pick Human vs Computer before your first move. You play White and the computer plays Black.

Easy picks a random legal move. For Medium, we added a greedy player that looks at what it can capture or promote right away. If it can take a pawn or a queen, it'll take the queen.

For our stretch goal, we added Medium and a separate Human vs AI mode. Khushi connected it to OpenAI instead of Stockfish. Set `OPENAI_API_KEY` before starting the game to use it. This mode sends the side to move, move history, and legal move list to OpenAI. If the key is missing or the reply fails, Medium plays that turn instead.

To run it, open Git Bash in the project folder with JDK 25 installed and run

```bash
./mvnw package
java -jar target/chess-1.0-SNAPSHOT.jar swing
```

## 3. The check

All 111 tests passed with `./mvnw test`, including the M8 tests and perft. Our new tests are in `src/test/java/edu/sfsu/csc413/chess/engine/`.

`ComputerOpponentTest.java` checks things like rejecting a move after it's already been played. `GreedyOpponentTest.java` checks which move Medium picks and runs Easy against Medium. Every move in that game passed validation, and the turn switched after each move.

We also checked Undo in Swing. If you click it while the computer is thinking, it takes back your move and cancels the reply. If the computer already moved, it takes back both moves.

We tested Human vs AI with simulated replies. The game played the selected legal move, switched to Medium for an invalid reply or missing key, and ignored a reply after Undo. We didn't test a live API call.

## 4. What doesn't work

Medium doesn't think about what you'll do next. It might take a pawn with its queen even if you can take the queen right back. We didn't build Hard or test Stockfish. Human vs AI uses OpenAI and doesn't guarantee the best move.

&#x20;Individual Contribution — Khushi Yadav



&#x20;5. Tools



I used ChatGPT (GPT-6) to help me connect the computer opponent to the Swing GUI, fix Undo, and understand some Git commands. I also used it to troubleshoot issues and check my code.



6\. What It Broke



Originally, the game expected both players to be human. Adding a computer opponent meant I had to change how turns worked. I updated GameController.java to handle computer moves and Undo, and SwingView.java to add the game modes and difficulty options.



Files and lines: GameController.java (lines 68–120 and 186–200), SwingView.java (lines 27–31 and 55–80).



7\. Requests



I asked ChatGPT for help connecting the computer opponent to the GUI and fixing Undo. It gave me code suggestions and step-by-step instructions that I reviewed and tested.



8\. Review

Computer moves: In GameController.java (lines 90–120), I added logic to let the computer make a move after the player. I tested it in Easy mode and kept the logic in the controller because that's where moves are handled.

Undo: In GameController.java (lines 186–200), I updated Undo to cancel a pending computer move or take back both moves when needed. I tested it in the GUI and kept it in the controller to avoid putting game logic in SwingView.



## Beo Delarosa (@Drose888888)

### 5. Tools

I worked on checking computer moves and getting Medium to play. I used Codex (GPT-6.3 Astra) for coding and testing, along with Java 25, Maven, JUnit, and Git Bash.

### 6. What it broke

Medium was in the menu, but after White moved, Black just sat there. Only Easy was hooked up to the timer. I connected Medium in `GameController.java:98`. Both levels now use the same 300 ms timer. I also locked the settings after the first move in `SwingView.java:133` so you can't switch sides halfway through a turn.

### 7. Requests

I asked Codex to help me add a greedy computer opponent, connect Medium difficulty to the GUI, and make sure Undo still worked. I also asked it to add seven tests and check that the existing tests still passed. All 111 tests passed.

### 8. Review

One thing I checked was what happens if the computer tries to play the same move twice. The test in `ComputerOpponentTest.java:29` plays e2e4, then checks that move again. It gets rejected because it's Black's turn. I kept the check in `ComputerMoveValidator.java:7` so both levels use it.

I also wanted Medium to notice when a pawn can take a piece and become a queen in the same move. In `GreedyOpponentTest.java:21`, the pawn took the rook on b8 instead of going straight to a8. I kept the scoring in `GreedyOpponent.java:22` because it counts both the rook and the promotion.

All 111 tests passed, including my seven validator tests and seven greedy tests.

## Individual Contribution — Khushi Yadav

### 5. Tools

- ChatGPT: Helped with coding and fixing errors.
- IntelliJ IDEA: Used for running and debugging the game.
- OpenAI API (gpt-4o-mini): Used for the ChessMaster difficulty.
- Maven and JUnit: Used for automated testing.
- Git and GitHub: Version control and team integration.

### 6. What It Broke

The AI initially wasn't making any moves. The API returned
an error, so I had to change the model to gpt-4o-mini.

AI was coming up with its own moves instead of choosing
from the legal moves.

### 7. Requests

"its not moving"

I asked this when the AI was completely stuck, and we fixed
how the game waited for and read the response.

"I want ai to follow legal move set by me"

I asked this when the AI was making illegal moves, so we
updated the prompt to pass the list of legal moves and
force it to pick one from that list.

### 8. Review

Review 1: AI move selection

File: OpenAIOpponent.java

Verification:
Checked how the AI selects moves and confirmed that those
moves are legal.

Review 2: API integration

File: OpenAIChessService.java

Verification:
Checked whether the API connects properly, uses my API key,
and returns a valid response.

After my teammate merged the changes, I ran the integrated
version in IntelliJ with my own API key, ran the tests,
and confirmed ChessMaster was working.

Final testing results:

- Total tests: 111
- Failures: 0
- Errors: 0
- Skipped: 0
- Perft tests passed: 11

Individual commits:

- 502e141: Add Swing computer mode and difficulty selector.
- 59b4af8: Integrate computer opponent and fix undo.
- ece39cd: Validate computer moves before playing.
- 9e134d6: Document GUI and controller design decision.
- 8795587: Restore M8 decisions alongside GUI decision.
- dbf7d7e: Add individual GUI contribution submission.
- b25e42a: Update individual submission.
- 4c6e1b9: Complete computer opponent GUI, difficulty selection,
  ChessMaster AI integration and documentation.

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

Summary of my requests to ChatGPT:

- Help with implementing a random computer opponent
  using the existing legal move generator.
- Help with testing using JShell.
- Help with Git commands for merging team branches.

Results:

- Implemented and tested the computer opponent.
- Successfully integrated the team's code.
- All 111 tests passed.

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
