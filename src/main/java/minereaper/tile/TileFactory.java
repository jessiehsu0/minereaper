package minereaper.tile;

public class TileFactory {
    public static Tile createTile(boolean isMine, int x, int y) { return new Tile(isMine, x, y); }
}
