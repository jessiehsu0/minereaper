package minereaper.powerup;

import minereaper.Grid;
import minereaper.Minereaper;
import minereaper.tile.Tile;
import minereaper.player.PlayerStrategy;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RevealSafePowerUp implements IPowerUp {
    static Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);
    private static final Random random = new Random();
    private static final String REVEAL_SAFE_AREA_NAME = "Radar Scan";
    private static final int MIN_TILES_TO_REVEAL = 2;
    private static final double REVEAL_RATIO = 0.03;

    @Override
    public String getName() {
        return REVEAL_SAFE_AREA_NAME;
    }

    @Override
    public PowerUpEvent execute(PlayerStrategy user, PlayerStrategy opponent) {
        Grid grid = user.getGrid();
        int numTilesToReveal = calculateNumTilesToReveal(grid);

        List<Tile> targets = selectSafeTilesToReveal(grid, numTilesToReveal);
        for (Tile tile : targets) {
            tile.setIsRevealed(true);
        }

        String message = user.getName() + " used " + getName() + "! Uncovered " + targets.size() + " safe tile(s).";
        logger.info(message);

        return new PowerUpEvent(user, opponent, getName(), grid, targets, message);
    }

    private int calculateNumTilesToReveal(Grid grid) {
        int totalNumOfTiles = grid.getWidth() * grid.getHeight();
        return Math.max(MIN_TILES_TO_REVEAL, (int) (totalNumOfTiles * REVEAL_RATIO));
    }

    private List<Tile> selectSafeTilesToReveal(Grid grid, int numTilesToReveal) {
        List<Tile> availableTiles = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (!tile.isRevealed() && !tile.isMine()) {
                    availableTiles.add(tile);
                }
            }
        }
        Collections.shuffle(availableTiles, random);
        return availableTiles.subList(0, Math.min(numTilesToReveal, availableTiles.size()));
    }
}
