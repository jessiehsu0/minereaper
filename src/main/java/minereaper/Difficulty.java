package minereaper;

import minereaper.player.*;

public enum Difficulty {
    EASY("Easy", 2),
    MEDIUM("Medium", 4),
    HARD("Hard", 6);

    private final String label;
    private final int powerUpsPerType;
    private static final PlayerStrategyFactory playerStrategyFactory = new PlayerStrategyFactory();

    Difficulty(String label, int powerUpsPerType) {
        this.label = label;
        this.powerUpsPerType = powerUpsPerType;
    }

    public String getLabel() {
        return label;
    }

    public int getPowerUpsPerType() {
        return powerUpsPerType;
    }

    public Grid.GridBuilder applyPreset(Grid.GridBuilder builder) {
        return switch (this) {
            case EASY -> builder.createBeginnerGrid();
            case MEDIUM -> builder.createIntermediateGrid();
            case HARD -> builder.createExpertGrid();
        };
    }

    public ComputerPlayerStrategy createComputerStrategy(Grid computerGrid) {
        return switch (this) {
            case EASY -> playerStrategyFactory.createEasyComputerPlayerStrategy(computerGrid);
            case MEDIUM -> playerStrategyFactory.createMediumComputerPlayerStrategy(computerGrid);
            case HARD -> playerStrategyFactory.createHardComputerPlayerStrategy(computerGrid);
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
