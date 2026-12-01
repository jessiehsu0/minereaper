package minereaper.player;

import minereaper.Grid;
import minereaper.Minereaper;
import minereaper.Tile;

import minereaper.powerup.IPowerUp;
import minereaper.powerup.PowerUpEvent;
import minereaper.powerup.PowerUpListener;
import org.slf4j.Logger;

import java.util.Random;

public abstract class PlayerStrategy {
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);
    protected static final Random random = new Random();

    protected final String name;
    protected boolean isDefeated = false;
    protected Grid grid;
    private PowerUpListener powerUpListener;

    private int[] lastMoveCoords = null;

    public PlayerStrategy(String name, Grid grid) {
        this.name = name;
        this.grid = grid;
    }

    public void setPowerUpListener(PowerUpListener powerUpListener) {
        this.powerUpListener = powerUpListener;
    }

    public int[] getLastMoveCoords() {
        return lastMoveCoords == null ? null : new int[]{lastMoveCoords[0], lastMoveCoords[1]};
    }

    public abstract void makeMove(PlayerStrategy opponent);

    public void handleRevealTile(int x, int y, PlayerStrategy opponent) {
        if (isDefeated) return;

        this.lastMoveCoords = new int[]{x, y};
        Tile target = grid.getTile(x, y);
        boolean safe = target.revealIsSafe();

        if (!safe) {
            isDefeated = true;
            logger.info("KABOOM! " + name + " hit a mine at (" + x + ", " + y + ")");
            return;
        }

        onSafeTileRevealed(x, y, target, opponent);
    }

    protected void onSafeTileRevealed(int x, int y, Tile target, PlayerStrategy opponent) {
        logger.info(name + " revealed a safe tile at (" + x + ", " + y + ")");
        if (target.hasPowerUp()) {
            IPowerUp powerUp = target.getPowerUp();
            PowerUpEvent event = powerUp.execute(this, opponent);
            target.setPowerUp(null);

            if (opponent instanceof MediumComputerPlayerStrategy comp && event.affectedGrid() == comp.getGrid()) {
                comp.syncWithGrid();
            }
            if (this instanceof MediumComputerPlayerStrategy comp && event.affectedGrid() == comp.getGrid()) {
                comp.syncWithGrid();
            }
            //TODO: REMEMBER TO FIX THIS

            if (powerUpListener != null) {
                powerUpListener.onPowerUpActivated(event);
            }
        }
    }

    public boolean isDefeated() { return isDefeated; }
    public Grid getGrid() { return grid; }
    public String getName() { return name; }
}
