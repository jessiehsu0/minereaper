package minereaper.player;

import minereaper.Grid;
import minereaper.tile.Tile;

public class EasyComputerPlayerStrategy extends ComputerPlayerStrategy{
    private static final String DEFAULT_COMPUTER_PLAYER_NAME = "Easy Puta";

    public EasyComputerPlayerStrategy(Grid grid) {
        super(DEFAULT_COMPUTER_PLAYER_NAME, grid);
    }

    @Override
    protected Tile calculateNextTarget() {
        return pickFallbackUnrevealedTile(); //random choice but skips the ones that were revealde
    }
}
