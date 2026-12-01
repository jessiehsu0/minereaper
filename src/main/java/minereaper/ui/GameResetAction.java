package minereaper.ui;

import minereaper.ObservableMinereaper;
import minereaper.player.ComputerPlayer;
import minereaper.player.HumanPlayer;

public interface GameResetAction {
    GameSession createNewGame();

    record GameSession(
            ObservableMinereaper game,
            HumanPlayer human,
            ComputerPlayer computer
    ) {}
}
