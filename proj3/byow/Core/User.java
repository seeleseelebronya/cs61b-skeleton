package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

public class User {
    private int _x;
    private int _y;
    private TETile _covered;

    public User(TETile[][] world, int x, int y) {
        _x = x;
        _y = y;
        _covered = world[x][y];
        world[x][y] = Tileset.AVATAR;
    }

    /** Cover the tile in world and record it. */
    private void cover(TETile[][] world) {
        _covered = world[_x][_y];
        world[_x][_y] = Tileset.AVATAR;
    }

    /** Move one step forward the direction. */
    public void move(TETile[][] world, Direction direction) {
        int x = _x + direction._dx;
        int y = _y + direction._dy;
        if (world[x][y] != Tileset.WALL && world[x][y] != Tileset.NOTHING) {
            this.restore(world);
            _x = x;
            _y = y;
            this.cover(world);
        }
    }

    /** Restore the tile covered by AVATAR. */
    private void restore(TETile[][] world) {
        world[_x][_y] = _covered;
    }
}
