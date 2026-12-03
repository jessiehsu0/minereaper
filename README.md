# OOP Design Patterns
The Builder, Factory, Observer, and Strategy Pattern are currently in place right now. 
There is a Tile Factory class that is responsible for building the tiles within the grid, 
and this is used in conjunction with the GridBuilder to construct the grids for the minereaper game (we may
expand to more complicated grids eventually so the builder pattern is especially useful there).
The Strategy Pattern is being used for the power ups as well as the player strategies, allowing for further variation in the 
behavior of the opponent while still being a part of the PlayerStrategy class- it'll come in handy once we add in more variations
of power ups and difficulties into the game.
