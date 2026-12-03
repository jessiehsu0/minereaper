package minereaper.powerup;

import minereaper.Grid;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.PlayerStrategy;
import minereaper.tile.Tile;
import minereaper.tile.TileFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HideTilesPowerUpTest {

    private Grid opponentGrid;
    private PlayerStrategy user;
    private PlayerStrategy opponent;
    private HideTilesPowerUp powerUp;

    @BeforeEach
    void setUp() {
        Grid userGrid = Grid.newGridBuilder(new TileFactory()).createTiles(8, 8).build();
        opponentGrid = Grid.newGridBuilder(new TileFactory()).createTiles(8, 8).build();

        user = new HumanPlayerStrategy("User", userGrid);
        opponent = new HumanPlayerStrategy("Opponent", opponentGrid);
        powerUp = new HideTilesPowerUp();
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
    void hidesRevealedNonMineTilesOnOpponentGrid() {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                opponentGrid.getTile(x, y).setIsRevealed(true);
            }
        }
        opponentGrid.getTile(5, 5).setIsRevealed(true);
        opponentGrid.getTile(6, 6).setIsMine(true);
        opponentGrid.getTile(6, 6).setIsRevealed(true);

        long initialRevealedSafe = countRevealedNonMines(opponentGrid);
        assertEquals(10, initialRevealedSafe);

        PowerUpEvent event = powerUp.execute(user, opponent);

        assertEquals("Fog Bomb", powerUp.getName());
        assertEquals("Fog Bomb", event.powerUpName());
        assertSame(opponentGrid, event.affectedGrid());
        assertEquals(user, event.user());
        assertEquals(opponent, event.opponent());

        assertTrue(event.affectedTiles().size() >= 2);
        assertTrue(opponentGrid.getTile(6, 6).isRevealed());

        Set<Tile> hiddenSet = new HashSet<>(event.affectedTiles());
        assertEquals(event.affectedTiles().size(), hiddenSet.size());
        for (Tile hidden : hiddenSet) {
            assertFalse(hidden.isRevealed());
            assertFalse(hidden.isMine());
        }
        assertEquals(initialRevealedSafe - hiddenSet.size(), countRevealedNonMines(opponentGrid));
    }

    @Test
    void doesNothingWhenNoRevealedSafeTilesExist() {
        opponentGrid.getTile(2, 2).setIsMine(true);
        opponentGrid.getTile(2, 2).setIsRevealed(true);

        PowerUpEvent event = powerUp.execute(user, opponent);

        assertTrue(event.affectedTiles().isEmpty());
        assertTrue(opponentGrid.getTile(2, 2).isRevealed());
        assertEquals(0, countRevealedNonMines(opponentGrid));
    }

    @Test
    void handlesSingleRevealedSafeTile() {
        Tile onlyRevealedSafe = opponentGrid.getTile(1, 2);
        onlyRevealedSafe.setIsRevealed(true);

        PowerUpEvent event = powerUp.execute(user, opponent);
        List<Tile> hiddenTiles = event.affectedTiles();

        assertEquals(1, hiddenTiles.size());
        assertSame(onlyRevealedSafe, hiddenTiles.get(0));
        assertFalse(onlyRevealedSafe.isRevealed());
    }
}
