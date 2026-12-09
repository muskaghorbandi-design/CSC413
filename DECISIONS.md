&#x20;M9 Design Decisions



1\. GUI and Computer Opponent Integration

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

