//package minereaper.player;
//
//import minereaper.Grid;
//import minereaper.Tile;
//
//import java.util.Arrays;
//
//public class ComputerPlayerStrategy extends PlayerStrategy {
//    public ComputerPlayerStrategy(String computerName, Grid grid) {
//        super(computerName, grid);
//    }
//
//    public void syncWithGrid() {
//        for (int[] row : adjacentTiles) {
//            Arrays.fill(row, UNEXPLORED_TILE_PLACEHOLDER);
//        }
//        revealedTiles.clear();
//
//        boolean anyRevealed = false;
//        for (int x = 0; x < grid.getWidth(); x++) {
//            for (int y = 0; y < grid.getHeight(); y++) {
//                Tile tile = grid.getTile(x, y);
//                if (tile.isRevealed() && !tile.isMine()) {
//                    anyRevealed = true;
//                    revealedTiles.add(tile);
//                    addAdjacentTiles(x, y);
//                }
//            }
//        }
//
//        firstTurn = !anyRevealed;
//        recomputeLeastBombTile();
//    }
//}
