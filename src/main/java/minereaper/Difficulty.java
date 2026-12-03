package minereaper;

import minereaper.player.ComputerPlayerStrategy;
import minereaper.player.EasyComputerPlayerStrategy;
import minereaper.player.HardComputerPlayerStrategy;
import minereaper.player.MediumComputerPlayerStrategy;

public enum Difficulty {
    EASY("Easy", 9, 9, 10, 2),
    MEDIUM("Medium", 12, 12, 22, 4),
    HARD("Hard", 16, 16, 45, 6);

    private final String label;
    private final int width;
    private final int height;
    private final int mineCount;
    private final int powerUpsPerType;

    Difficulty(String label, int width, int height, int mineCount, int powerUpsPerType) {
        this.label = label;
        this.width = width;
        this.height = height;
        this.mineCount = mineCount;
        this.powerUpsPerType = powerUpsPerType;
    }

    public String getLabel() {
        return label;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getMineCount() {
        return mineCount;
    }

    public int getPowerUpsPerType() {
        return powerUpsPerType;
    }

    public ComputerPlayerStrategy createComputerStrategy(Grid computerGrid) {
        return switch (this) {
            case EASY -> new EasyComputerPlayerStrategy(computerGrid);
            case MEDIUM -> new MediumComputerPlayerStrategy(computerGrid);
            case HARD -> new HardComputerPlayerStrategy(computerGrid);
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
