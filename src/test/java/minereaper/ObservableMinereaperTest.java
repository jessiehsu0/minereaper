package minereaper;

import minereaper.player.ComputerPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.PlayerStrategyFactory;
import minereaper.powerup.PowerUpFactory;
import minereaper.tile.TileFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ObservableMinereaperTest {
    TileFactory tileFactory = new TileFactory();
    PowerUpFactory powerUpFactory = new PowerUpFactory();
    PlayerStrategyFactory strategyFactory = new PlayerStrategyFactory();
    @Test
    void testGameWithObserver() {
        Grid humanGrid = Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(9, 9, 10)
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(2))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(2))
                .build();

        Grid computerGrid = Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(9, 9, 10)
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(2))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(2))
                .build();

        HumanPlayerStrategy human = (HumanPlayerStrategy) strategyFactory.createHumanPlayerStrategy("Player 1", humanGrid);
        ComputerPlayerStrategy computer = strategyFactory.createEasyComputerPlayerStrategy(computerGrid);

        ObservableMinereaper game = new ObservableMinereaper(human, computer);

        TestObserver testObserver = new TestObserver();
        game.addObserver(testObserver);

        human.setPendingMove(0, 0);
        game.stepTurn("Player 1 clicked (0, 0)");

        assertTrue(testObserver.getBoardUpdateCount() > 0);
        assertTrue(humanGrid.getTile(0, 0).isRevealed());
        System.out.println(humanGrid);
    }
}
