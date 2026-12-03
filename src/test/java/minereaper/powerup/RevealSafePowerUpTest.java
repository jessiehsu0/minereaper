package minereaper.powerup;

import minereaper.Grid;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.PlayerStrategy;
import minereaper.tile.Tile;
import minereaper.tile.TileFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RevealSafePowerUpTest {

    private PlayerStrategy opponent;
    private RevealSafePowerUp powerUp;

    @BeforeEach
    void setUp() {
        Grid opponentGrid = Grid.newGridBuilder(new TileFactory()).createTiles(8, 8).build();
        opponent = new HumanPlayerStrategy("Opponent", opponentGrid);
        powerUp = new RevealSafePowerUp();
    }

    private int countRevealedNonMines(Grid grid) {
        int count = 0;
        for (int x = 0; x < grid.getWidth(); x++) {
            for (int y = 0; y < grid.getHeight(); y++) {
                Tile tile = grid.getTile(x, y);
                if (tile.isRevealed() && !tile.isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    void revealsAtLeastMinimumSafeTilesOnUserGrid() {
        Grid userGrid = Grid.newGridBuilder(new TileFactory())
                .createTiles(8, 8)
                .addMineAt(0, 0)
                .addMineAt(1, 1)
                .build();
        PlayerStrategy user = new HumanPlayerStrategy("User", userGrid);

        PowerUpEvent event = powerUp.execute(user, opponent);

        assertEquals("Radar Scan", powerUp.getName());
        assertEquals("Radar Scan", event.powerUpName());
        assertSame(userGrid, event.affectedGrid());
        assertEquals(user, event.user());
        assertEquals(opponent, event.opponent());

        assertTrue(event.affectedTiles().size() >= 2);
        assertFalse(userGrid.getTile(0, 0).isRevealed());
        assertFalse(userGrid.getTile(1, 1).isRevealed());

        for (Tile revealed : event.affectedTiles()) {
            assertTrue(revealed.isRevealed());
            assertFalse(revealed.isMine());
        }
        assertEquals(event.affectedTiles().size(), countRevealedNonMines(userGrid));
    }

    @Test
    void handlesFewerAvailableSafeTilesThanTarget() {
        Grid userGrid = Grid.newGridBuilder(new TileFactory())
                .createTiles(4, 4)
                .addMineAt(3, 3)
                .build();
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 4; y++) {
                if (!(x == 3 && y == 3) && !(x == 0 && y == 0) && !(x == 0 && y == 1)) {
                    userGrid.getTile(x, y).setIsRevealed(true);
                }
            }
        }
        PlayerStrategy user = new HumanPlayerStrategy("User", userGrid);

        PowerUpEvent event = powerUp.execute(user, opponent);

        assertEquals(2, event.affectedTiles().size());
        assertTrue(userGrid.getTile(0, 0).isRevealed());
        assertTrue(userGrid.getTile(0, 1).isRevealed());
        assertFalse(userGrid.getTile(3, 3).isRevealed());
    }

    @Test
    void returnsEmptyAffectedTilesWhenAllSafeTilesAlreadyRevealed() {
        Grid userGrid = Grid.newGridBuilder(new TileFactory())
                .createTiles(3, 3)
                .addMineAt(2, 2)
                .build();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if (!(x == 2 && y == 2)) {
                    userGrid.getTile(x, y).setIsRevealed(true);
                }
            }
        }
        PlayerStrategy user = new HumanPlayerStrategy("User", userGrid);

        PowerUpEvent event = powerUp.execute(user, opponent);

        assertTrue(event.affectedTiles().isEmpty());
        assertFalse(userGrid.getTile(2, 2).isRevealed());
        assertEquals(8, countRevealedNonMines(userGrid));
    }
}
