package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

public class User {
    private int _x;
    private int _y;

    public User(int x, int y) {
        _x = x;
        _y = y;
    }

    /** Move one step forward the direction. */
    public void move(TETile[][] world, Direction direction) {
        int x = _x + direction._dx;
        int y = _y + direction._dy;
        if (world[x][y] != Tileset.WALL && world[x][y] != Tileset.NOTHING) {
            _x = x;
            _y = y;
        }
    }
}
