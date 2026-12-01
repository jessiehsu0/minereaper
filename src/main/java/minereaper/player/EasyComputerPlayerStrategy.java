package minereaper.player;

import minereaper.Grid;
import minereaper.Tile;

import java.util.Arrays;

public class EasyComputerPlayerStrategy extends PlayerStrategy{
    private static final String DEFAULT_COMPUTER_PLAYER_NAME = "Easy Puta";

    public EasyComputerPlayerStrategy(Grid grid) {
        super(DEFAULT_COMPUTER_PLAYER_NAME, grid);
    }

    @Override
    public void makeMove(PlayerStrategy opponent) {
        if (isDefeated()) return;

        boolean moved = false;
        while (!moved) {
            int x = random.nextInt(grid.getWidth());
            int y = random.nextInt(grid.getHeight());

            Tile target = grid.getTile(x, y);

            if (!target.isRevealed()) {
                handleRevealTile(x, y, opponent);
                moved = true;
            }
        }
    }
}
