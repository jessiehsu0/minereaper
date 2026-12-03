package minereaper;

import minereaper.player.PlayerStrategy;
import minereaper.powerup.PowerUpEvent;

import java.util.ArrayList;
import java.util.List;

public class TestObserver implements GameObserver {
    private final List<String> boardMessages = new ArrayList<>();
    private final List<PowerUpEvent> powerUpEvents = new ArrayList<>();
    private final List<String> gameOverSummaries = new ArrayList<>();
    private PlayerStrategy lastWinner;

    @Override
    public void onBoardUpdated(Minereaper observedGame, String eventMessage) {
        boardMessages.add(eventMessage);
        System.out.println(eventMessage);
    }

    @Override
    public void onPowerUpActivated(Minereaper observedGame, PowerUpEvent event) {
        powerUpEvents.add(event);
        System.out.println("[POWER-UP] " + event.message());
    }

    @Override
    public void onGameOver(Minereaper observedGame, PlayerStrategy winner, String summaryMessage) {
        lastWinner = winner;
        gameOverSummaries.add(summaryMessage);
        System.out.println("=== " + summaryMessage + " ===");
    }

    public int getBoardUpdateCount() {
        return boardMessages.size();
    }
}
