package minereaper.player;

import minereaper.Grid;
import minereaper.tile.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HumanPlayerStrategy extends PlayerStrategy {
    private static final Random random = new Random();
//    private final Scanner scanner = new Scanner(System.in);
    private int[] pendingMove = null;

    public HumanPlayerStrategy(String name, Grid grid) {
        super(name, grid);
    }

    public void setPendingMove(int x, int y) {
        this.pendingMove = new int[]{x, y};
    }

//    public void clearPendingMove() {
//        this.pendingMove = null;
//    }
//
//    public boolean hasPendingMove() {
//        return pendingMove != null;
//    }

    @Override
    public void makeMove(PlayerStrategy opponent) {
        if (isDefeated()) return;

        if (pendingMove != null) {
            int x = pendingMove[0];
            int y = pendingMove[1];
            pendingMove = null;

            Tile target = grid.getTile(x, y);
            if (!target.isRevealed() && !target.isFlagged()) {
                handleRevealTile(x, y, opponent);
            }
            return;
        }

        int[] fallback = pickRandomUnrevealedTile();
        if (fallback != null) {
            handleRevealTile(fallback[0], fallback[1], opponent);
        }
    }

    private int[] pickRandomUnrevealedTile() {
        List<int[]> unrevealed = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (!tile.isRevealed() && !tile.isFlagged()) {
                    unrevealed.add(new int[]{x, y});
                }
            }
        }
        if (unrevealed.isEmpty()) {
            for (int x = 0; x < grid.getWidth(); x++) {
                for (int y = 0; y < grid.getHeight(); y++) {
                    if (!grid.getTile(x, y).isRevealed()) {
                        unrevealed.add(new int[]{x, y});
                    }
                }
            }
        }
        if (unrevealed.isEmpty()) return null;
        return unrevealed.get(random.nextInt(unrevealed.size()));
    }
}
