package minereaper.powerup;

import minereaper.Grid;
import minereaper.tile.Tile;
import minereaper.player.PlayerStrategy;

import java.util.List;

public record PowerUpEvent(
        PlayerStrategy user,
        PlayerStrategy opponent,
        String powerUpName,
        Grid affectedGrid,
        List<Tile> affectedTiles,
        String message) {
    public PowerUpEvent {
        affectedTiles = affectedTiles == null ? List.of() : List.copyOf(affectedTiles);
    }
}
