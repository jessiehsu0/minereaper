package minereaper.player;

import minereaper.Grid;
import minereaper.Minereaper;
import minereaper.Tile;
import minereaper.powerup.IPowerUp;
import org.slf4j.Logger;

import java.util.*;

public class ComputerPlayer extends Player {
    private static final Random random = new Random();
    static Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);
    private static final String DEFAULT_COMPUTER_PLAYER_NAME = "Computa";
    private static final int UNEXPLORED_TILE_PLACEHOLDER = 100;
    private boolean firstTurn = true;
    private List<Tile> revealedTiles = new ArrayList<>();
    private final int[][] adjacentTiles;
//            = new int[grid.getWidth()+1][grid.getHeight()+1]; //TODO: replace this w the actual grid size
    private Tile leastBombTile;

    public ComputerPlayer(Grid grid) {
        super(DEFAULT_COMPUTER_PLAYER_NAME, grid);
        adjacentTiles = new int[grid.getWidth()][grid.getHeight()];
        for (int[] row : adjacentTiles) {
            Arrays.fill(row, UNEXPLORED_TILE_PLACEHOLDER); //unreasonably high number so that they algorithmically dont get picked
        }
    }

    public void makeMove(Player opponent) {
        if (isDefeated()) return;
        if (firstTurn) {
            makeFirstMove(opponent);
            return;
        }
        handleRevealTile(leastBombTile, opponent);
        addAdjacentTiles(leastBombTile.getxCoord(), leastBombTile.getyCoord());
        revealedTiles.add(leastBombTile);
        leastBombTile();
     }

    private void makeFirstMove(Player opponent) {
        int x = random.nextInt(grid.getWidth());
        int y = random.nextInt(grid.getHeight());
        handleRevealTile(grid.getTile(x,y), opponent);
        addAdjacentTiles(x,y);
        leastBombTile();
        firstTurn = false;
        revealedTiles.add(grid.getTile(x, y));
    }

    private void leastBombTile() {
        leastBombTile = null;
        int leastAdjacentTiles = UNEXPLORED_TILE_PLACEHOLDER;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                int value = adjacentTiles[x][y];
                if (value >= 0 && value < leastAdjacentTiles) {
                    leastBombTile = grid.getTile(x, y);
                    leastAdjacentTiles = value;
                }
            }
        }
    }

    private void addAdjacentTiles(int x, int y) {
        adjacentTiles[x][y] = -1; //revealed
        int numMines = grid.getTile(x, y).getAdjacentMines();

        addAdjacentBombNumToTile(x-1,y+1,numMines);
        addAdjacentBombNumToTile(x,y+1,numMines);
        addAdjacentBombNumToTile(x+1,y+1,numMines);
        addAdjacentBombNumToTile(x-1,y,numMines);
        addAdjacentBombNumToTile(x+1,y,numMines);
        addAdjacentBombNumToTile(x-1,y-1,numMines);
        addAdjacentBombNumToTile(x,y-1,numMines);
        addAdjacentBombNumToTile(x+1,y-1,numMines);
    }

    private void addAdjacentBombNumToTile(int x, int y, int val) {
        if (x < 0 || x >= grid.getWidth() || y < 0 || y >= grid.getHeight()) { //if its out of bounds
            return;
        }
        int tileNum = adjacentTiles[x][y];
        if (tileNum > -1) {
            if (tileNum < UNEXPLORED_TILE_PLACEHOLDER) {
                adjacentTiles[x][y] += val; //oh my god this is so jank im gonna kill myself
            }
            else {
                adjacentTiles[x][y] = val;
            }
        }
    }

     // TODO: this should change with varying levels of computer difficulty
    public void handleRevealTile(Tile target, Player opponent) {
        boolean safe = target.revealIsSafe();
        int x = target.getxCoord();
        int y = target.getyCoord();
        adjacentTiles[x][y] = -1;

        if (!safe) {
            isDefeated = true;
            logger.info("KABOOM! " + name + " hit a mine at " + "(" + x + ", " + y + ").");
        } else {
            logger.info(name + " revealed a safe tile at (" + x + ", " + y + ").");
            if (target.hasPowerUp()) {
                IPowerUp powerUp = target.getPowerUp();
                powerUp.execute(this, opponent);
                target.setPowerUp(null);
            }
        }
    }
}
