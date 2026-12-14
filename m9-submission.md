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

