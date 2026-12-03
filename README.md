# Minereaper - a quick overview
Minereaper is an extension of Minesweeper, with two primary additional components: 
an opponent, and power-ups. You, as the player, compete against a computer opponent
to finish your game faster without clicking any mines. There are two new types of tiles,
as well: the radar scan and the fog bomb. The radar scan uncovers a few safe tiles on your
map, and the fog bomb covers a few tiles on your opponent's map. Unfortunately, your opponent
has access to those same power-ups. You can also choose what difficulty you'd like to play at!
The easiest difficulty has the smallest grid, the lowest mine density, and the easiest computer 
opponent. The hardest difficulty has the largest grid, the highest mine density, and the 
hardest computer opponent. 
# OOP Design Patterns
There are four main design patterns in place in this codebase: the Builder, Factory, Observer, 
and Strategy Patterns.
1. **Builder (GridBuilder)**  
The builder pattern is used for grid construction. It allows us to easy construct grids of
a certain size, randomly disperse a certain number of mines and randomly disperse power-ups.
It was especially for configuring grids of specific difficulties.
2. **Factory (TileFactory, PlayerStrategyFactory, PowerUpFactory)**  
In order to fully take advantage of dependency injection, we used three factories.
The TileFactory is primarily used by the GridBuilder to populate the cells of the grid
(tiles). The PowerUpFactory allows for the creation of both singular and batch power-ups,
which is primarily leveraged in the test classes and main class. The PlayerStrategyFactory
is used to create the actual players (their corresponding strategies, really).
3. **Observer (GameObserver)**
The observer pattern was used to push state changes from the game, as well as power-up notifications
to UI components and test observers (isolates main game logic from Swing framework).
ObservableMinereaper is the subject/publisher, maintaining a list of observers, and notifying
them upon three core events: the board is updated, a power-up is activated, and the game is over.
TestObserver and MinereaperFrame actually define what happens when these events are triggered.
4. **Strategy (Easy, Medium, and Hard Computer Strategies; Human Strategy)**
Strategies were implemented for each kind of player: easy, medium, and hard computer players, along
with the human player. PlayerStrategy is the base abstract class for the HumanPlayerStrategy and
ComputerPlayerStrategy classes, and ComputerPlayerStrategy is the base abstract class for Easy, Medium
and Hard Computer Player Strategies, which differ in how they calculate their next target tile.
