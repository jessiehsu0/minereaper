package minereaper.player;

import minereaper.Grid;
import minereaper.Minereaper;
import minereaper.Tile;

import minereaper.powerup.IPowerUp;
import org.slf4j.Logger;

public abstract class Player {
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);

    protected final String name;
    protected boolean isDefeated = false;
    protected Grid grid;

    public Player(String name, Grid grid) {
        this.name = name;
        this.grid = grid;
    }

    public abstract void makeMove(Player opponent);

    public void handleRevealTile(int x, int y, Player opponent) {
        if (isDefeated) return;

        Tile target = grid.getTile(x, y);
        boolean safe = target.revealIsSafe();

        if (!safe) {
            isDefeated = true;
            logger.info("KABOOM! " + name + " hit a mine at (" + x + ", " + y + ")");
            return;
        }

        onSafeTileRevealed(x, y, target, opponent);
    }

    protected void onSafeTileRevealed(int x, int y, Tile target, Player opponent) {
        logger.info(name + " revealed a safe tile at (" + x + ", " + y + ")");
        if (target.hasPowerUp()) {
            IPowerUp powerUp = target.getPowerUp();
            powerUp.execute(this, opponent);
            target.setPowerUp(null);
        }
    }

    public boolean isDefeated() { return isDefeated; }
    public Grid getGrid() { return grid; }
    public String getName() { return name; }
}
