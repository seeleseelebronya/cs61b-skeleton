package byow.Core;

import byow.TileEngine.Tileset;
import static byow.Core.RandomUtils.*;

public class Hallway {
    /*
     *      ^        ·
     *      |       #·#
     *  direction   #·#
     *              #·#
     *      (x,y) <- ·
     */

    private final int _x;
    private final int _y;
    private final int _length;
    private final Direction _direction;

    public Hallway(int x, int y, int length, Direction direction) {
        _x = x;
        _y = y;
        _length = length;
        _direction = direction;
    }

    /** Sets the tiles of the hallway in the world. */
    public void setTiles(World world) {
        int dx = _direction._dx;
        int dy = _direction._dy;
        int x = _x + dx;
        int y = _y + dy;
        for (int i = 0; i < _length; i += 1) {
            world.setTilesSafe(x, y, Tileset.FLOOR);
            if (dx == 0) {
                world.setTilesSafe(x - 1, y, Tileset.WALL);
                world.setTilesSafe(x + 1, y, Tileset.WALL);
            } else {
                world.setTilesSafe(x, y - 1, Tileset.WALL);
                world.setTilesSafe(x, y + 1, Tileset.WALL);
            }
            x += dx;
            y += dy;
        }

        world.setTilesSafe(_x, _y, Tileset.FLOOR);
        int d = _length + 1;
        world.setTilesSafe(_x + d * dx, _y + d * dy, Tileset.FLOOR);
    }

    /** Connects two given rooms with hallway. */
    public static void connect(World world, Room r1, Room r2) {
        if (r1.intersectXInside(r2)) {
            genVertex(world, r1, r2);
            return;
        }

        if (r1.intersectYInside(r2)) {
            genHorizonal(world, r1, r2);
            return;
        }

        Room turn = Room.genTurn(world, r1, r2);
        world.rooms().add(turn);
        connect(world, turn, r1);
        connect(world, turn, r2);
    }

    /** Generates a vertex hallway to connect two rooms */
    private static void genVertex(World world, Room r1, Room r2) {
        Room down, up;
        if (r1.down() < r2.down()) {
            down = r1;
            up = r2;
        } else {
            down = r2;
            up = r1;
        }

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

    /** Generates a horizonal hallway to connect two rooms */
    private static void genHorizonal(World world, Room r1, Room r2) {
        Room left, right;
        if (r1.left() < r2.left()) {
            left = r1;
            right = r2;
        } else {
            left = r2;
            right =r1;
        }

        int length = right.left() - left.right() - 1;
        int down = Math.max(left.down(), right.down());
        int up = Math.min(left.up(), right.up());
        if (down >= up) {
            throw new IllegalArgumentException("Can't generate a horizonal "
                                               + "hallway");
        }

        int x = left.right();
        int y = uniform(world.seed(), down + 1, up);
        world.hallways().add(new Hallway(x, y, length, Direction.RIGHT));
    }
}
