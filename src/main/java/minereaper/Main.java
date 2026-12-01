package minereaper;

import minereaper.player.ComputerPlayer;
import minereaper.player.HumanPlayer;
import minereaper.powerup.PowerUpFactory;
import minereaper.ui.GameResetAction;
import minereaper.ui.MinereaperFrame;

import javax.swing.*;

public class Main {
    public static GameResetAction.GameSession createGameSession() {
        TileFactory tileFactory = new TileFactory();
        PowerUpFactory powerUpFactory = new PowerUpFactory();

        Grid humanGrid = Grid.newGridBuilder(tileFactory)
                .createBeginnerGrid()
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(4))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(4))
                .build();

        Grid computerGrid = Grid.newGridBuilder(tileFactory)
                .createBeginnerGrid()
                .addRandomlyDispersedPowerUps(powerUpFactory.createRevealSafePowerUps(4))
                .addRandomlyDispersedPowerUps(powerUpFactory.createHideTilesPowerUps(4))
                .build();

        HumanPlayer human = new HumanPlayer("Player 1", humanGrid);
        ComputerPlayer computer = new ComputerPlayer(computerGrid);
        ObservableMinereaper game = new ObservableMinereaper(human, computer);

        return new GameResetAction.GameSession(game, human, computer);
    }

    static void main(String[] args) {
        GameResetAction.GameSession initialSession = createGameSession();

        SwingUtilities.invokeLater(() -> {
            MinereaperFrame frame = new MinereaperFrame(
                    initialSession.game(),
                    initialSession.human(),
                    initialSession.computer(),
                    Main::createGameSession
            );
            frame.setVisible(true);
            initialSession.game().notifyBoardUpdated("Game started! Click a tile on your board to begin.");
        });
    }
}
