package minereaper;

import minereaper.player.*;
import minereaper.powerup.PowerUpFactory;
import minereaper.tile.TileFactory;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GridTest {
    private static final Random random = new Random();
    static Logger logger = org.slf4j.LoggerFactory.getLogger(Minereaper.class);

    private final TileFactory tileFactory = new TileFactory();
    private final PowerUpFactory powerUpFactory = new PowerUpFactory();
    private static final PlayerStrategyFactory playerStrategyFactory = new PlayerStrategyFactory();

    @Test
    void testPlayerDefeatedOnHitMine() {
        Grid oneByOneGrid = Grid.newGridBuilder(tileFactory)
                .createTiles(1, 1)
                .addRandomlyDispersedMines(1)
                .build();
        ComputerPlayerStrategy computerPlayer = playerStrategyFactory.createMediumComputerPlayerStrategy(oneByOneGrid);
        PlayerStrategy humanPlayer = playerStrategyFactory.createHumanPlayerStrategy("Human", oneByOneGrid);
        humanPlayer.makeMove(computerPlayer);
        assertTrue(humanPlayer.isDefeated());
    }

    @Test
    void testToString() {
        Grid oneByOneGrid = Grid.newGridBuilder(tileFactory)
                .createTiles(2, 2)
                .addRandomlyDispersedMines(1)
                .build();
        MediumComputerPlayerStrategy computerPlayer = new MediumComputerPlayerStrategy(oneByOneGrid);
        HumanPlayerStrategy humanPlayer = new HumanPlayerStrategy("Human", oneByOneGrid);
        humanPlayer.makeMove(computerPlayer);
        String gridString = oneByOneGrid.toString();
        logger.info(gridString);

        assertTrue(gridString.contains("*") || gridString.contains("1"));
    }

    @Test
    void testRevealTile() {
        Grid oneByOneGrid = Grid.newGridBuilder(tileFactory)
                .createTiles(3, 3)
                .addRandomlyDispersedMines(0)
                .build();
        int randomX = random.nextInt(3);
        int randomY = random.nextInt(3);
        assertTrue(oneByOneGrid.revealIfTileIsSafe(randomX, randomY));
    }

    @Test
    void testHasMines() {
        Grid grid = Grid.newGridBuilder(tileFactory)
                .createTiles(3, 3)
                .addRandomlyDispersedMines(2)
                .build();
        assertEquals(2, grid.getNumOfMines());
    }

    @Test
    void testHasPowerUps() {
        Grid grid = Grid.newGridBuilder(tileFactory)
                .createTiles(3, 3)
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(2))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(3))
                .build();
        logger.info(grid.toDebugString());
        assertEquals(5, grid.getNumOfPowerUps());
    }
}
