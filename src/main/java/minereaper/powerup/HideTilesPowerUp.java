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

public class HideTilesPowerUp implements IPowerUp{
    static Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);
    private static final Random random = new Random();
    private static final String OBSCURE_OPPONENT_TILES_NAME = "Fog Bomb";
    private static final int MIN_TILES_TO_HIDE = 2;
    private static final double HIDE_RATIO = 0.03;

    @Override
    public String getName() {
        return OBSCURE_OPPONENT_TILES_NAME;
    }

    @Override
    public PowerUpEvent execute(PlayerStrategy user, PlayerStrategy opponent) {
        Grid opponentGrid = opponent.getGrid();
        int numTilesToHide = calculateNumTilesToHide(opponentGrid);

        List<Tile> chosenTiles = selectTilesToHide(opponentGrid, numTilesToHide);
        for (Tile tile : chosenTiles) {
            tile.setIsRevealed(false);
        }

        String message = user.getName() + " launched " + getName() + "! Hid " + chosenTiles.size() + " tile(s) on " + opponent.getName() + "'s board.";
        logger.info(message);

        return new PowerUpEvent(user, opponent, getName(), opponentGrid, chosenTiles, message);
    }

    private int calculateNumTilesToHide(Grid grid) {
        int totalNumOfTiles = grid.getWidth() * grid.getHeight();
        return Math.max(MIN_TILES_TO_HIDE, (int) (totalNumOfTiles * HIDE_RATIO));
    }

    private List<Tile> selectTilesToHide(Grid grid, int tilesToHide) {
        List<Tile> hideableTiles = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (tile != null && tile.isRevealed() && !tile.isMine()) {
                    hideableTiles.add(tile);
                }
            }
        }
        Collections.shuffle(hideableTiles, random);
        return hideableTiles.subList(0, Math.min(tilesToHide, hideableTiles.size()));
    }
}
