package minereaper;

public class TileFactory {
    public static

    Tile createTile(boolean isMine, int x, int y) { return new Tile(isMine, x, y); }

//    Tile createTile() { return createTile(false); } //ummmmmm idk
}
