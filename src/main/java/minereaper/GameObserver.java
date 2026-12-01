package minereaper;

import minereaper.player.Player;
import minereaper.powerup.PowerUpEvent;

public interface GameObserver {
    void onBoardUpdated(Minereaper game, String eventMessage);
    void onPowerUpActivated(Minereaper game, PowerUpEvent event);
    void onGameOver(Minereaper game, Player winner, String summaryMessage);
}