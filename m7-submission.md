\# M7 



Khushi Yadav  

CSC 413



1\. Group



I worked alone.



\## 2. Tools



I used ChatGPT,Claude and Gemini to generate the view. I did not record the exact model name for each run.



3\. Other view



My other view is TurnBoardView. It displays a bordered board in the terminal and rotates it toward the player whose turn it is.



To run it:



java -cp target/classes edu.sfsu.csc413.chess.Main turn



To run the Swing view:



java -cp target/classes edu.sfsu.csc413.chess.Main swing



4\. Runs



I compared three runs:



\- Run 1: m7-run-1, commit 2d260c1. This created SwingView and TurnView.

\- Run 2: m7-run-2, generation commit 2ec709f and branch tip be17e45. This created another SwingView and RotatingView. The Swing view included coordinates, move history, and extra buttons.

\- Run 3: m7-run-3, commit 5885f74. This created SwingView and TurnBoardView with a selected-square status label and legal destination count.



I chose run 3.



The general request was to add views while following AGENTS.md and keeping the existing model and controller unchanged. These are request summaries. The exact original run 1 and run 2 messages are not included here.



For run 3, I supplied the coding-agent instructions and added this requirement:



“In the Swing view, show the selected square and its number of legal destination squares in a status label.”



That instruction was committed in 1322f32.



The saved Git history is a chain: run 2 follows run 1, and run 3 follows run 2. The extra instruction banning the word runLoop from SwingView was committed after run 2’s generated code.



\## 5. AGENTS.md



I added the selected-square status instruction because I wanted the player to know which piece was selected and how many squares it could move to.



The view uses game.legalMoves() to get this information. It counts different destination squares, so multiple promotion choices on the same square count as one destination.



&#x20;6. Code review



The following references are in:



src/main/java/edu/sfsu/csc413/chess/view/SwingView.java



Line numbers refer to main at commit d3456e5.



\### Click handling — line 170



The click method stores the selected square and sends a move to the controller when the player clicks a destination.



The debugger followed e2 to e4 and confirmed that the controller received Move\[notation=e2e4]. A button check also confirmed that e2 to e5 was rejected.



I kept this because the view handles clicking while the controller handles the move.



\### Selection status — line 215



The refresh method reads legal moves and updates the selected-square label.



Checks showed two destinations for e2, zero for a blocked rook, and one destination for a pawn that could promote.



I kept this because it makes selection clearer without adding chess rules to the view.



\### Move history — line 146



The updateHistory method displays moves from game.history().



Playing e2e4 and e7e5 added two entries. Undo removed the latest entry.



I kept this because it helps players review the game.



These automated checks were performed by the assistant. I also completed the manual game-testing steps discussed in the conversation.



&#x20;7. Comparison



All three Swing views store the selected square in a field named selected:



\- Run 1: SwingView.java, line 38.

\- Run 2: SwingView.java, line 41.

\- Run 3: SwingView.java, line 33.



All three get legal moves from game.legalMoves():



\- Run 1 uses legalDestinations(), line 140.

\- Run 2 uses refresh(), line 181.

\- Run 3 uses refresh(), line 178.



All three use the default queen promotion from BoardView.java, line 70. GameController.java, line 120, handles adding the promotion choice when needed.



Run 1 is short and easy to read. Run 2 includes more features, especially coordinates and move history. Run 3 has the clearest selection status.



I chose run 3 because the selected-square label makes the game easier to follow, and its methods are easy to understand and adjust. I then added the history feature I liked from run 2.



\## 8. Applied idea



I used the move-history idea from my own run 2.



In run 2, SwingView.java, line 106, builds the history panel. Line 194 starts updating its contents.



In the final version, SwingView.java, line 130, creates the history panel, and line 146 updates it.



The change is saved in commit fc8727a:



M7: add move history to chosen Swing view



This was an AI-assisted change. The history displays each move and stays updated when Undo is used.



I also added the AI-assisted selected-square tooltip in commit 02b6655.



9\. Tests and debugger evidence



All 83 existing tests passed on each of the three run branches and on final main. The existing tests and protected files were unchanged.



Fool’s Mate, an illegal move, and Undo passed through each terminal view.



The assistant also checked the final Swing buttons without opening a desktop window. All 13 additional checks passed. They covered selection, tooltips, history, Undo, Fool’s Mate, promotion, and stalemate. These checks are separate from the 83 repository tests.



The review used JDK 25.0.5 and Maven 3.9.9. The wrapper could not download Maven in the review environment, so an installed copy of the same Maven version was used.



For debugger evidence, the assistant used the JDK debugger with the real Swing button handlers. 

The prediction was that clicking e2 would select it, clicking e4 would send e2e4, and Black would move next.



The debugger observed:



\- SwingView.java:171, first click: position = e2 and selected = null.

\- SwingView.java:171, second click: position = e4 and selected = e2.

\- GameController.java:71: action = Move\[notation=e2e4].

\- After the move: history = \[e2e4] and side to move = BLACK.



10\. By-hand change







Commit d3456e5 .” The tooltip code underneath !!



