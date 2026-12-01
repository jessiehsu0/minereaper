package minereaper;

import minereaper.player.PlayerStrategy;
import minereaper.powerup.PowerUpEvent;

public interface GameObserver {
    void onBoardUpdated(Minereaper game, String eventMessage);
    void onPowerUpActivated(Minereaper game, PowerUpEvent event);
    void onGameOver(Minereaper game, PlayerStrategy winner, String summaryMessage);
}