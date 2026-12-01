package minereaper.ui;

import minereaper.ObservableMinereaper;
import minereaper.player.MediumComputerPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;
import minereaper.player.MediumComputerPlayerStrategy;

public interface GameResetAction {
    GameSession createNewGame();

    record GameSession(
            ObservableMinereaper game,
            HumanPlayerStrategy human,
            MediumComputerPlayerStrategy computer
    ) {}
}
