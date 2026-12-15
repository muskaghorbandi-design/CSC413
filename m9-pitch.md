M9 Pitch - Computer Opponent



1\. Group



Name : Muska Git hub :muskaghorbandi-design - Computer opponent logic and random move selection.

\- Name :Khushi git hub Khushi Yadav-codes - Swing GUI and automatic computer turns.

\- Name : Drose888888 - Move validation, game ending conditions and testing.



All three of us will work together on the API integration for the stretch goal.



2\. The Idea



We want to add a computer opponent to our chess game so we can play without needing another person.



3\. Why It's Interesting



We thought it would be cool to play against the computer in the chess game we made. We also want to learn how to make the computer choose its own moves and eventually connect an API to our game.



4\. Base Goal



Our base goal is to have a working computer opponent in Swing. The computer will pick a random legal move and automatically take its turn after the player moves.



5\. Stretch Goal



If our base game works, we want to add selectable difficulty levels using greedy move selection and the Stockfish API. All three of us will work together on this part.



6\. How You'll Know It Works



We'll simulate 100 games and check that every move the computer makes is legal. We'll also test that the turns switch properly and the computer stops when the game is over.



For the stretch goal, we'll test the different difficulties, see if Stockfish can find a checkmate and make sure the moves it returns are legal.



7\. What It Breaks



Right now our game expects players to enter their own moves. We need to change that so the computer can make its own moves without someone clicking on the board.



We'll probably work with SwingView, GameController, Game and MoveGenerator. We'll also add new classes for the computer opponent while keeping our existing chess rules.



8\. Risk



We might run into problems with the computer taking its turn or switching turns properly. The API might also be unavailable or take too long to respond.



If we cant get the API working, we'll still have our base computer opponent working without it, which we can show on demo day.

