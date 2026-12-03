package minereaper;

import minereaper.player.ComputerPlayerStrategy;
import minereaper.player.MediumComputerPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;
import minereaper.powerup.PowerUpFactory;
import minereaper.ui.GameResetAction;
import minereaper.ui.MinereaperFrame;

import javax.swing.*;

public class Main {
    private static Grid buildGridForDifficulty(
            TileFactory tileFactory,
            PowerUpFactory powerUpFactory,
            Difficulty difficulty
    ) {
        return Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(difficulty.getWidth(), difficulty.getHeight(), difficulty.getMineCount())
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(difficulty.getPowerUpsPerType()))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(difficulty.getPowerUpsPerType()))
                .build();
    }

    public static GameResetAction.GameSession createGameSession(Difficulty difficulty) {
        Difficulty selected = (difficulty != null) ? difficulty : Difficulty.EASY;
        TileFactory tileFactory = new TileFactory();
        PowerUpFactory powerUpFactory = new PowerUpFactory();

        Grid humanGrid = buildGridForDifficulty(tileFactory, powerUpFactory, selected);
        Grid computerGrid = buildGridForDifficulty(tileFactory, powerUpFactory, selected);

        HumanPlayerStrategy human = new HumanPlayerStrategy("Player", humanGrid);
        ComputerPlayerStrategy computer = selected.createComputerStrategy(computerGrid);
        ObservableMinereaper game = new ObservableMinereaper(human, computer);

        return new GameResetAction.GameSession(game, human, computer);
    }

    static void main(String[] args) {
        Difficulty initialDifficulty = Difficulty.EASY;
        GameResetAction.GameSession initialSession = createGameSession(initialDifficulty);

        SwingUtilities.invokeLater(() -> {
            MinereaperFrame frame = new MinereaperFrame(
                    initialSession.game(),
                    initialSession.human(),
                    initialSession.computer(),
                    Main::createGameSession
            );
            frame.setVisible(true);
            initialSession.game().notifyBoardUpdated("Game started (" + initialDifficulty.getLabel() + ")! Click a tile on your board to begin.");
        });
    }
}
