package byow.Core;

import byow.TileEngine.Tileset;
import static byow.Core.RandomUtils.*;

import java.security.InvalidParameterException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class Hallway {
    /*
     *               ·
     *              #·#
     *              #·#
     *              #·#
     *     (x,y) <- #·#
     *  entrance <-  ·
     */

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 6;
    public static final int MIN_WIDTH = 1;
    public static final int MAX_WIDTH = 2;

    private final int _x;
    private final int _y;
    private final int _length;
    private final int _width;

    public Hallway(int x, int y, int length, int width) {
        if (length < MIN_LENGTH || length > MAX_LENGTH
            || width < MIN_WIDTH || width > MAX_WIDTH) {
            throw new InvalidParameterException();
        }

        _x = x;
        _y = y;
        _length = length;
        _width = width;
    }

    /** Returns the entrances of the hallway. */
    public Set<int[]> entrances() {
        Set<int[]> returnSet = new HashSet<>();
        for (int i = 1; i <= _width; i += 1) {
            int x = _x + i;
            returnSet.add(new int[]{ x, _y - 1 });
            returnSet.add(new int[]{ x, _y + _length});
        }
        return returnSet;
    }

    /** Sets the tiles of the hallway in the world. */
    public void setTiles(World world) {
        for (int j = 0; j < _length; j += 1) {
            int y = _y + j;
            world.tiles()[_x][y] = Tileset.WALL;
            for (int i = 0; i < _width; i += 1) {
                world.tiles()[_x + i + 1][y] = Tileset.FLOOR;
            }
            world.tiles()[_x + _width + 1][y] = Tileset.WALL;
        }
        for (int[] entrance : entrances()) {
            int x = entrance[0];
            int y = entrance[1];
            world.tiles()[x][y] = Tileset.FLOOR;
        }
    }

    /**
     * Generates a vertex hallway to connect two rooms (down and up).
     *
     * @param world     The target world.
     * @param down      The room at bottom.
     * @param up        The room at above.
     */
    public static void genVertex(World world, Room down, Room up) {
        int length = up.down() - down.up() - 1;
        int width = MIN_WIDTH;
        int left = Math.max(down.left(), up.left());
        int right = Math.min(down.right(), up.right());
        if (left >= right) {
            throw new IllegalArgumentException("Can't generate a vertex "
                                             + "hallway");
        }

        int x = uniform(world.seed(), left, right - width);
        int y = down.up() + 1;
        world.hallways().add(new Hallway(x, y, length, width));
    }

    /** Generates a random width. */
    private static int widthGenerator(Random random) {
        return uniform(random, MIN_WIDTH, MAX_WIDTH + 1);
    }
}
