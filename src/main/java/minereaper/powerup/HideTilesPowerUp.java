package minereaper.powerup;

import minereaper.Grid;
import minereaper.Minereaper;
import minereaper.Tile;
import minereaper.player.Player;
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

    // TODO: extend functionality once we have player input functionality so player can choose which tiles to hide
    // TODO: also this power up is tweaking a little lowkey i need to debug this
    // lowkey also need to decompose
    @Override
    public void execute(Player user, Player opponent) {
        execute(user, opponent, List.of());
    }

    public void execute(Player user, Player opponent, List<Tile> chosenTargets) {
        Grid opponentGrid = opponent.getGrid();
        int tilesToHide = calculateTilesToHide(opponentGrid);

        int obscuredCount = 0;
        int attemptCount = 0;

        // TODO: make sure to cover edge case when tilesToHide > numRevealedTiles on opponent's board
        while (obscuredCount < tilesToHide && attemptCount < 50) {
            int x = random.nextInt(opponentGrid.getWidth());
            int y = random.nextInt(opponentGrid.getHeight());

            Tile tile = opponentGrid.getTile(x,y);
            if (tile.isRevealed() && !tile.isMine()) {
                tile.setIsRevealed(false);
                obscuredCount++;
            }
            attemptCount++;
        }

        logger.info(user.getName() + " launched " + getName() + "! Hid " + obscuredCount + " tiles on " + opponent.getName() + "'s board.");
    }

    private int calculateTilesToHide(Grid grid) {
        int totalNumOfTiles = grid.getWidth() * grid.getHeight();
        int tilesToHide = Math.max(MIN_TILES_TO_HIDE, (int) (totalNumOfTiles * HIDE_RATIO));
        return tilesToHide;
    }

    private List<Tile> selectTilesToHide(Grid grid, List<Tile> preferredTargets, int tilesToHide) {
        List<Tile> availableTiles = collectHideableTiles(grid);
        List<Tile> selected = new ArrayList<>();

        if (preferredTargets != null) {
            for (Tile target : preferredTargets) {
                if (selected.size() >= tilesToHide) break;
                if (isHideable(target) && !selected.contains(target)) {
                    selected.add(target);
                }
            }
        }

        availableTiles.removeAll(selected);
        Collections.shuffle(availableTiles, random);

        for (Tile tile : availableTiles) {
            if (selected.size() >= tilesToHide) break;
            selected.add(tile);
        }

        return selected;
    }

    private List<Tile> collectHideableTiles(Grid grid) {
        List<Tile> hideable = new ArrayList<>();
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (isHideable(tile)) {
                    hideable.add(tile);
                }
            }
        }
        return hideable;
    }

    private boolean isHideable(Tile tile) {
        return tile != null && tile.isRevealed() && !tile.isMine();
    }
}
