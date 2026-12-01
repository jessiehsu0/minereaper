package minereaper.player;

import minereaper.Grid;
import minereaper.Tile;

import java.util.*;

public class ComputerPlayer extends Player {
    private static final Random random = new Random();
    private static final String DEFAULT_COMPUTER_PLAYER_NAME = "Computa";
    private static final int UNEXPLORED_TILE_PLACEHOLDER = 100;
    private static final int REVEALED_TILE_MARKER = -1;

    private boolean firstTurn = true;
    private final List<Tile> revealedTiles = new ArrayList<>();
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

    @Override
    public void makeMove(Player opponent) {
        if (isDefeated()) return;

        if (firstTurn) {
            makeFirstMove(opponent);
            return;
        }

        Tile target = calculateNextTarget();
        if (target == null) return;

        int xCoord = leastBombTile.getxCoord();
        int yCoord = leastBombTile.getyCoord();

        handleRevealTile(xCoord, yCoord, opponent);
        if (isDefeated()) return;

        adjacentTiles[xCoord][yCoord] = REVEALED_TILE_MARKER;
        addAdjacentTiles(xCoord, yCoord);
        if (!revealedTiles.contains(target)) {
            revealedTiles.add(target);
        }
        recomputeLeastBombTile();
     }

    private void makeFirstMove(Player opponent) {
        int x = random.nextInt(grid.getWidth());
        int y = random.nextInt(grid.getHeight());
        Tile firstTile = grid.getTile(x, y);

        handleRevealTile(x, y, opponent);
        firstTurn = false;
        if (isDefeated()) return;

        adjacentTiles[x][y] = REVEALED_TILE_MARKER;
        if (!revealedTiles.contains(firstTile)) {
            revealedTiles.add(firstTile);
        }
        addAdjacentTiles(x,y);
        recomputeLeastBombTile();
    }

    private Tile calculateNextTarget() {
        if (leastBombTile != null && !leastBombTile.isRevealed()) {
            return leastBombTile;
        }

        recomputeLeastBombTile();
        if (leastBombTile != null && !leastBombTile.isRevealed()) {
            return leastBombTile;
        }

        return pickFallbackUnrevealedTile();
    }

    private void recomputeLeastBombTile() {
        leastBombTile = null;
        int lowestRiskScore = UNEXPLORED_TILE_PLACEHOLDER;

        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                int score = adjacentTiles[x][y];
                if (!tile.isRevealed() && score >= 0 && score < lowestRiskScore) {
                    lowestRiskScore = score;
                    leastBombTile = tile;
                }
            }
        }
    }

    private Tile pickFallbackUnrevealedTile() {
        List<Tile> availableTiles = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (!tile.isRevealed()) {
                    availableTiles.add(tile);
                }
            }
        }
        if (availableTiles.isEmpty()) return null;
        return availableTiles.get(random.nextInt(availableTiles.size()));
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
            }
        }

        firstTurn = !anyRevealed;
        recomputeLeastBombTile();
    }
}
