package minereaper.powerup;

import minereaper.player.PlayerStrategy;

public interface IPowerUp {
    String getName();
    PowerUpEvent execute(PlayerStrategy user, PlayerStrategy opponent);
}
