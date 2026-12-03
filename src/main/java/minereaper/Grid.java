package minereaper;

import minereaper.powerup.IPowerUp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Grid {
    private static final Random random = new Random();

    private int width;
    private int height;
    private Tile[][] tiles;

    private Grid() {}

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("    ");
        for (int x = 0; x < width; x++) {
            sb.append(x).append(" ");
        }
        sb.append("\n");

        sb.append("   ").append("-".repeat(width * 2 + 1)).append("\n");

        for (int y = 0; y < height; y++) {
            sb.append(y).append(" | ");
            for (int x = 0; x < width; x++) {
                sb.append(tiles[x][y].toString()).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- DEBUG BOARD VIEW ---\n");
        sb.append("    ");
        for (int x = 0; x < width; x++) {
            sb.append(x).append(" ");
        }
        sb.append("\n");
        sb.append("   ").append("-".repeat(width * 2 + 1)).append("\n");

        for (int y = 0; y < height; y++) {
            sb.append(y).append(" | ");
            for (int x = 0; x < width; x++) {
                sb.append(tiles[x][y].toDebugString()).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public static GridBuilder newGridBuilder(TileFactory tileFactory) {
        return new GridBuilder(tileFactory);
    }

    private void calculateAllAdjacentMines() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                calculateAdjacentMinesForTile(x, y);
            }
        }
    }

    private void calculateAdjacentMinesForTile(int x, int y) {
        Tile current = tiles[x][y];
        if (current.isMine()) return;

        int mineCount = 0;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                if (offsetX == 0 && offsetY == 0) continue;

                int neighborX = x + offsetX;
                int neighborY = y + offsetY;

                if (neighborX >= 0 && neighborX < width && neighborY >= 0 && neighborY < height) {
                    if (tiles[neighborX][neighborY].isMine()) {
                        mineCount++;
                    }
                }
            }
        }
        current.setNumOfAdjacentMines(mineCount);
    }

    // TODO: this'll be of more use when the actual UI comes into play
    public void toggleFlagTile(int x, int y) {
        validateCoordinates(x, y);
        tiles[x][y].toggleFlag();
    }

    public boolean revealIfTileIsSafe(int x, int y) {
        validateCoordinates(x, y);
        return tiles[x][y].revealIsSafe();
    }

    private void validateCoordinates(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IllegalArgumentException("Coordinates out of bounds: (" + x + ", " + y + ")");
        }
    }

    public Tile getTile(int x, int y) {
        validateCoordinates(x, y);
        return tiles[x][y];
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public int getNumOfMines() {
        int mineCount = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (tiles[col][row].isMine()) {
                    mineCount++;
                }
            }
        }
        return mineCount;
    }

    public int getNumOfPowerUps() {
        int powerUpCount = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (tiles[col][row].hasPowerUp()) {
                    powerUpCount++;
                }
            }
        }
        return powerUpCount;
    }

    public static class GridBuilder {
        static Logger logger = LoggerFactory.getLogger(GridBuilder.class);

        private final TileFactory tileFactory;
        final Grid grid = new Grid();

        private GridBuilder(TileFactory tileFactory) { this.tileFactory = tileFactory; }

        public GridBuilder createNxMGridWithMines(int n, int m, int numMines) { return createTiles(n, m).addRandomlyDispersedMines(numMines); }

        public GridBuilder createBeginnerGrid() { return createNxMGridWithMines(9, 9, 10); }
        public GridBuilder createIntermediateGrid() { return createNxMGridWithMines(16, 16, 40); }
        public GridBuilder createExpertGrid() { return createNxMGridWithMines(30, 16, 99); }

        public GridBuilder createTiles(int width, int height) {
            Tile[][] tileGrid = new Tile[width][height];

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    tileGrid[x][y] = TileFactory.createTile(false, x, y);
                }
            }

            grid.width = width;
            grid.height = height;
            grid.tiles = tileGrid;

            return this;
        }

        public GridBuilder addMineAt(int x, int y) {
            Tile tile = grid.getTile(x, y);

            if (tile.isMine()) {
                throw new IllegalStateException("There is already a mine at (" + x + ", " + y + ")");
            }
            if (tile.hasPowerUp()) {
                throw new IllegalStateException("Cannot place a mine on a power-up at (" + x + ", " + y + ")");
            }

            tile.setIsMine(true);
            return this;
        }

        public GridBuilder addRandomlyDispersedMines(int numOfMines) {
            int totalNumOfTiles = grid.width * grid.height;
            int existingPowerUps = grid.getNumOfPowerUps();
            int maxAvailableForMines = totalNumOfTiles - existingPowerUps;

            if (numOfMines < 0 || numOfMines > maxAvailableForMines) {
                throw new IllegalArgumentException(
                        "Invalid mine count (" + numOfMines + ") for " + maxAvailableForMines + " available tiles."
                );
            }

            List<int[]> availableCoords = collectAvailableCoords(false, false);
            Collections.shuffle(availableCoords, random); // randomizes coords

            for (int i = 0; i < numOfMines; i++) {
                int[] coords = availableCoords.get(i);
                int x = coords[0];
                int y = coords[1];
                grid.getTile(x, y).setIsMine(true);
            }

            return this;
        }

        public GridBuilder addRandomlyDispersedPowerUps(List<IPowerUp> powerUps) {
            if (powerUps == null || powerUps.isEmpty()) {
                return this;
            }

            int totalNumOfTiles = grid.width * grid.height;
            int availableSafeTiles = totalNumOfTiles - grid.getNumOfMines() - grid.getNumOfPowerUps();
            if (powerUps.size() > availableSafeTiles) {
                throw new IllegalArgumentException(
                        "Cannot place " + powerUps.size() + " power-ups. Only " + availableSafeTiles + " empty non-mine tiles available."
                );
            }

            List<int[]> availableCoords = collectAvailableCoords(false, false);
            Collections.shuffle(availableCoords, random);

            for (int i = 0; i < powerUps.size(); i++) {
                IPowerUp powerUpToPlace = powerUps.get(i);
                int[] coords = availableCoords.get(i);
                int x = coords[0];
                int y = coords[1];
                grid.getTile(x, y).setPowerUp(powerUpToPlace);
            }

            return this;
        }

        private List<int[]> collectAvailableCoords(boolean allowMines, boolean allowExistingPowerUps) {
            List<int[]> available = new ArrayList<>();
            for (int x = 0; x < grid.width; x++) {
                for (int y = 0; y < grid.height; y++) {
                    Tile tile = grid.getTile(x,y);
                    boolean mineOk = allowMines || !tile.isMine();
                    boolean powerUpOk = allowExistingPowerUps || !tile.hasPowerUp();
                    if (mineOk && powerUpOk) {
                        available.add(new int[]{x,y});
                    }
                }
            }
            return available;
        }

//        private Tile findRandomTileInGrid() {
//            int x = random.nextInt(grid.width);
//            int y = random.nextInt(grid.height);
//            return grid.getTile(x, y);
//        }

        // TODO: probably need to fix this
        public Grid build() {
            if (grid.tiles == null || grid.width <= 0 || grid.height <= 0) {
                throw new IllegalStateException("Grid must have positive dimensions and initialized tiles before building");
            }
            grid.calculateAllAdjacentMines();
            return grid;
        }
    }
}
