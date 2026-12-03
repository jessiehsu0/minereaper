package minereaper.ui;

import minereaper.Difficulty;
import minereaper.ObservableMinereaper;
import minereaper.player.ComputerPlayerStrategy;
import minereaper.player.MediumComputerPlayerStrategy;
import minereaper.player.HumanPlayerStrategy;

public interface GameResetAction {
    GameSession createNewGame(Difficulty difficulty);

    record GameSession(
            ObservableMinereaper game,
            HumanPlayerStrategy human,
            ComputerPlayerStrategy computer
    ) {}
}
