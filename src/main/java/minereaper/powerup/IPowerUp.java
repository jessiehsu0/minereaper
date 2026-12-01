package minereaper.powerup;

import minereaper.player.Player;

public interface IPowerUp {
    String getName();
    PowerUpEvent execute(Player user, Player opponent);
}
