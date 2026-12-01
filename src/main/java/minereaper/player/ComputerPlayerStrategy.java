package minereaper.player;

import minereaper.Grid;
import minereaper.Tile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class ComputerPlayerStrategy extends PlayerStrategy {
    protected static final int UNEXPLORED_TILE_PLACEHOLDER = 100;
    protected static final int REVEALED_TILE_MARKER = -1;
    protected static final int KNOWN_MINE = -2;
    protected static final int KNOWN_SAFE = -3;

    protected boolean firstTurn = true;
    protected final List<Tile> revealedTiles = new ArrayList<>();
    protected final int[][] adjacentTiles;
    protected Tile targetTile;

    public ComputerPlayerStrategy(String computerName, Grid grid) {
        super(computerName, grid);
        adjacentTiles = new int[grid.getWidth()][grid.getHeight()];
        for (int[] row : adjacentTiles) {
            Arrays.fill(row, UNEXPLORED_TILE_PLACEHOLDER); //unreasonably high number so that they algorithmically dont get picked
        }
    }

    @Override
    public void makeMove(PlayerStrategy opponent) {
        if (isDefeated()) return;
        syncWithGrid();

        if (firstTurn) {
            makeFirstMove(opponent);
            return;
        }

        Tile target = calculateNextTarget();
        if (target == null) return;

        int xCoord = targetTile.getxCoord();
        int yCoord = targetTile.getyCoord();

        handleRevealTile(xCoord, yCoord, opponent);
    }

    private void makeFirstMove(PlayerStrategy opponent) {
        int x = random.nextInt(grid.getWidth());
        int y = random.nextInt(grid.getHeight());
        handleRevealTile(x, y, opponent);
    }

    protected void analyzeBoard() {} //the actual difficulties override

    protected Tile calculateNextTarget() {
        if (targetTile != null && !targetTile.isRevealed()) {
            return targetTile;
        }

        leastBombTile();
        if (targetTile != null && !targetTile.isRevealed()) {
            return targetTile;
        }

        return pickFallbackUnrevealedTile();
    }

    protected Tile pickFallbackUnrevealedTile() {
        List<Tile> availableTiles = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (!tile.isRevealed()&& (adjacentTiles[x][y] != KNOWN_MINE)) {
                    availableTiles.add(tile);
                }
            }
        }
        if (availableTiles.isEmpty()) return null;
        return availableTiles.get(random.nextInt(availableTiles.size()));
    }

    protected void leastBombTile() {
        targetTile = null;
        int leastAdjacentBombs = UNEXPLORED_TILE_PLACEHOLDER;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                int value = adjacentTiles[x][y];
                if (value >= 0 && value < leastAdjacentBombs) {
                    targetTile = grid.getTile(x, y);
                    leastAdjacentBombs = value;
                }
            }
        }
    }

    protected void addAdjacentTiles(int x, int y) {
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

    protected void addAdjacentBombNumToTile(int x, int y, int val) {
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

    public void syncWithGrid() {
        for (int[] row : adjacentTiles) {
            Arrays.fill(row, UNEXPLORED_TILE_PLACEHOLDER);
        }
        revealedTiles.clear();

        boolean anyRevealed = false;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (tile.isRevealed() && !tile.isMine()) {
                    anyRevealed = true;
                    revealedTiles.add(tile);
                    addAdjacentTiles(x, y);
                }
                else if (tile.isRevealed()) {
                    adjacentTiles[x][y] = KNOWN_MINE;
                }
            }
        }

        firstTurn = !anyRevealed;
        analyzeBoard();
        leastBombTile();
    }
}
