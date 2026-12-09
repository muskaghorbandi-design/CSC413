\# M9 Submission



\## Individual Contribution  Khushi Yadav



\### What I Implemented



For M9, I mainly worked on the Swing GUI and connecting it to the computer opponent. I added an option for players to choose between Human vs Human and Human vs Computer. I also added three difficulty options: Easy, Medium, and Hard.



For Easy mode, I connected the RandomOpponent to GameController.java so that the computer makes a move after the player. I also added move validation to make sure the computer only plays legal moves and worked on the Undo button so players can take back their moves when playing against the computer.



\### Design Decisions



I decided to handle the computer moves in GameController.java instead of putting everything in SwingView\\.java. I thought this made more sense because SwingView is mainly for showing the game, while GameController handles what happens when someone makes a move. I also wanted to keep most of our existing code the same instead of changing things that were already working.



\### Testing



I ran the Maven tests, and all 97 tests passed in that run. I also opened the Swing GUI and tested Easy mode by making a move and checking if the computer responded. I checked the Undo button as well to make sure it worked with the computer opponent.



\### Remaining Work



The Easy difficulty is working, but Medium and Hard still need to be connected. The options are already in the GUI, so once my teammates' implementations are available, I can connect them through GameController and test whether everything works together.



