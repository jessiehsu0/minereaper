package minereaper.powerup;

import minereaper.player.PlayerStrategy;

public interface IPowerUp {
    String getName();
    void execute(PlayerStrategy user, PlayerStrategy opponent);
}
