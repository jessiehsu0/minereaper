package minereaper.player;

import minereaper.Grid;
import minereaper.tile.Tile;
import minereaper.tile.TileFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static minereaper.player.ComputerPlayerStrategy.KNOWN_SAFE;

public class ComputerPlayerStrategyTest {
    private static final PlayerStrategyFactory playerStrategyFactory = new PlayerStrategyFactory();
    private final TileFactory tileFactory = new TileFactory();

//    Grid basicGrid = Grid.newGridBuilder(tileFactory)
//            .createNxMGridWithMines(2,1,0)
//            .build();
//            .createBeginnerGrid()
//            .build();

    @Test
    void testEasyCalculateTarget() {
        Grid basicGrid = Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(2,1,0)
                .build();
        ComputerPlayerStrategy easyStrategy = playerStrategyFactory.createEasyComputerPlayerStrategy(basicGrid);

        Tile firstTile = easyStrategy.calculateNextTarget();
        firstTile.setIsRevealed(true);
        Tile secondTile = easyStrategy.calculateNextTarget();

        assertNotEquals(firstTile, secondTile);
    }

    @Test
    void testMediumCalculateTarget() {
        Grid basicGrid = Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(3,3,0)
                .addMineAt(0,0)
                .addMineAt(0,2)
                .addMineAt(2,0)
                .build();
        Tile middleTopTile = basicGrid.getTile(1,0);
        Tile middleBottomTile = basicGrid.getTile(1,2);
        Tile leftMiddleTile = basicGrid.getTile(0,1);
        Tile rightMiddleTile = basicGrid.getTile(2,1);
        middleTopTile.setIsRevealed(true);
        middleBottomTile.setIsRevealed(true);
        leftMiddleTile.setIsRevealed(true);
        rightMiddleTile.setIsRevealed(true);
        ComputerPlayerStrategy mediumStrategy = playerStrategyFactory.createMediumComputerPlayerStrategy(basicGrid);

        mediumStrategy.syncWithGrid();
        Tile firstTile = mediumStrategy.calculateNextTarget();

        assertEquals(basicGrid.getTile(2,2), firstTile);
    }

    @Test
    void testHardCalculateTarget() {
//        int SAFE_TILE =  -3;
        Grid basicGrid = Grid.newGridBuilder(tileFactory)
                .createNxMGridWithMines(4,2,0)
                .addMineAt(1,0)
                .addMineAt(1,1)
                .addMineAt(0,1)
                .build();

        ComputerPlayerStrategy hardStrategy = playerStrategyFactory.createHardComputerPlayerStrategy(basicGrid);
        Tile safeOneTile = basicGrid.getTile(0,0);
        Tile safeTwoTile = basicGrid.getTile(2,0);
        Tile bombOne = basicGrid.getTile(1,0);
        Tile bombTwo = basicGrid.getTile(1,1);
//        Tile middleBottomTile = basicGrid.getTile(3,0);
        safeOneTile.setIsRevealed(true);
        safeTwoTile.setIsRevealed(true);

        hardStrategy.syncWithGrid();
        hardStrategy.firstTurn = false;
        Tile firstTile = hardStrategy.calculateNextTarget();

        int safeTileNum = hardStrategy.adjacentTiles[2][1];
        assertEquals(safeTileNum, KNOWN_SAFE);
    }
}
