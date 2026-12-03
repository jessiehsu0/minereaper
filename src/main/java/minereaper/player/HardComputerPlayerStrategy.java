package minereaper.player;

import minereaper.Grid;
import minereaper.tile.Tile;

import java.util.ArrayList;
import java.util.List;

public class HardComputerPlayerStrategy extends ComputerPlayerStrategy{
    private static final String DEFAULT_COMPUTER_PLAYER_NAME = "EXTREME Puter";
//    protected final int[][] flaggedTiles = new int[grid.getWidth()][grid.getHeight()];

    public HardComputerPlayerStrategy(Grid grid) {
        super(DEFAULT_COMPUTER_PLAYER_NAME, grid);
    }

    @Override
    protected void leastBombTile() {
        super.leastBombTile(); //calls the other one but overrides it if smtns safe
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                if (adjacentTiles[x][y] == KNOWN_SAFE) {
                    targetTile = grid.getTile(x, y);
                }
            }
        }
    }

    @Override
    protected void analyzeBoard() {
        for (Tile tile : revealedTiles) {
            flagAllSurrounding(tile.getxCoord(), tile.getyCoord());
        }
        for (Tile tile : revealedTiles) {
            markNonFlaggedAsSafe(tile.getxCoord(), tile.getyCoord());
        }
    }

//    private boolean tileFlagged(Tile tile) {
//        int xCoord = tile.getxCoord();
//        int yCoord = tile.getyCoord();
//        return flaggedTiles[xCoord][yCoord] == 1;
//    }

//    private void setFlaggedTilesHigh() {
//        for (int x = 0; x < grid.getWidth(); x++) {
//            for (int y = 0; y < grid.getHeight(); y++) {
//                if (flaggedTiles[x][y] == 1) {
//                    adjacentTiles[x][y] = UNEXPLORED_TILE_PLACEHOLDER;
//                }
//            }
//        }
//    }

    private void flagAllSurrounding(int xCoord, int yCoord) { //flags tiles who have the same num of surrounding tiles and adjacent mines
        List<int[]> unknownsSurrounding = new ArrayList<>();
        for (int x = xCoord - 1; x <= xCoord + 1; x++) {
            for (int y = yCoord - 1; y <= yCoord + 1; y++) {
                boolean inBounds = (x >= 0) && (x < grid.getWidth()) && (y >= 0) && (y < grid.getHeight());
                if (inBounds && adjacentTiles[x][y] != -1) { // -1 = revealed
                    unknownsSurrounding.add(new int[]{x, y});
                }
            }
        }
        if (unknownsSurrounding.size() == grid.getTile(xCoord, yCoord).getAdjacentMines()) {
            for (int[] mines : unknownsSurrounding) {
                adjacentTiles[mines[0]][mines[1]] = KNOWN_MINE;
            }
        }
    }

    private void markNonFlaggedAsSafe(int xCoord, int yCoord) {
        int flags = 0;
        List<int[]> unflagged = new ArrayList<>();

        for (int x = xCoord - 1; x <= xCoord + 1; x++) {
            for (int y = yCoord - 1; y <= yCoord + 1; y++) {
                boolean inBounds = (x >= 0) && (x < grid.getWidth()) && (y >= 0) && (y < grid.getHeight());
                if (!inBounds) continue;
                if (adjacentTiles[x][y] == KNOWN_MINE) {
                    flags++;
                } else if (adjacentTiles[x][y] != -1) { // not yet revealed
                    unflagged.add(new int[]{x, y});
                }
            }
        }

        if (flags == grid.getTile(xCoord, yCoord).getAdjacentMines()) {
            for (int[] pos : unflagged) {
                adjacentTiles[pos[0]][pos[1]] = KNOWN_SAFE;
            }
        }
    }
}
