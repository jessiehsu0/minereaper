package minereaper.powerup;

import minereaper.Grid;
import minereaper.Tile;
import minereaper.player.Player;

import java.util.List;

public record PowerUpEvent(
        Player user,
        Player opponent,
        String powerUpName,
        Grid affectedGrid,
        List<Tile> affectedTiles,
        String message) {
    public PowerUpEvent {
        affectedTiles = affectedTiles == null ? List.of() : List.copyOf(affectedTiles);
    }
}
