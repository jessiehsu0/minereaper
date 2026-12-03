package minereaper.player;

import minereaper.Grid;

public class PlayerStrategyFactory {
    public PlayerStrategy createHumanPlayerStrategy(String name, Grid grid) {
        return new HumanPlayerStrategy(name, grid);
    }

    public ComputerPlayerStrategy createEasyComputerPlayerStrategy(Grid grid) {
        return new EasyComputerPlayerStrategy(grid);
    }

    public ComputerPlayerStrategy createMediumComputerPlayerStrategy(Grid grid) {
        return new MediumComputerPlayerStrategy(grid);
    }

    public ComputerPlayerStrategy createHardComputerPlayerStrategy(Grid grid) {
        return new HardComputerPlayerStrategy(grid);
    }
}
