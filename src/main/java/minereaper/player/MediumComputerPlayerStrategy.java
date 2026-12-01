package minereaper.player;

import minereaper.Grid;
import minereaper.Tile;

public class MediumComputerPlayerStrategy extends ComputerPlayerStrategy {
    protected static final String DEFAULT_COMPUTER_PLAYER_NAME = "Computa";

    public MediumComputerPlayerStrategy(Grid grid) {
        super(DEFAULT_COMPUTER_PLAYER_NAME, grid);
    }
}
