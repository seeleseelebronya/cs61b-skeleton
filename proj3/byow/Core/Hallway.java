package byow.Core;

import byow.TileEngine.Tileset;
import static byow.Core.RandomUtils.*;

public class Hallway {
    /*
     *               ·
     *              #·#
     *              #·#
     *              #·#
     *      (x,y) <- ·
     */

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 6;

    private final int _x;
    private final int _y;
    private final int _length;
    private final Direction _direction;

    public Hallway(int x, int y, int length, Direction direction) {
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException();
        }

        _x = x;
        _y = y;
        _length = length;
        _direction = direction;
    }

    /** Sets the tiles of the hallway in the world. */
    public void setTiles(World world) {
        int x = _x + _direction._dx;
        int y = _y + _direction._dy;
        for (int i = 0; i < _length; i += 1) {
            world.tiles()[x][y] = Tileset.FLOOR;
            if (_direction._dx == 0) {
                world.tiles()[x - 1][y] = Tileset.WALL;
                world.tiles()[x + 1][y] = Tileset.WALL;
            } else {
                world.tiles()[x][y - 1] = Tileset.WALL;
                world.tiles()[x][y + 1] = Tileset.WALL;
            }
            x += _direction._dx;
            y += _direction._dy;
        }

        world.tiles()[_x][_y] = Tileset.FLOOR;
        world.tiles()[_x][_y + _length + 1] = Tileset.FLOOR;
    }

    /**
     * Generates a vertex hallway to connect two rooms (down and up).
     *
     * @param world     The target world.
     * @param down      The room at below.
     * @param up        The room at above.
     */
    public static void genVertex(World world, Room down, Room up) {
        int length = up.down() - down.up() - 1;
        int left = Math.max(down.left(), up.left());
        int right = Math.min(down.right(), up.right());
        if (left >= right) {
            throw new IllegalArgumentException("Can't generate a vertex "
                                             + "hallway");
        }

        int x = uniform(world.seed(), left + 1, right);
        int y = down.up();
        world.hallways().add(new Hallway(x, y, length, Direction.UP));
    }
}
