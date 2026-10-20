package byow.Core;

import byow.TileEngine.TETile;

/**
 * This class represent a world including rooms and hallways.
 * It can be stored in disk but then the information of rooms and hallways
 * will lose.
 */
public class World {
    private TETile[][] tiles;
    private final int _width;
    private final int _height;
    private final int _seed;

    /**
     * The constructor of a new, empty world.
     *
     * @param width     The width of the world.
     * @param height    The height of the world.
     */
    public World(int width, int height, int seed) {
        _width = width;
        _height = height;
        _seed = seed;
        tiles = new TETile[_width][_height];
    }

    /** Returns the width of the world. */
    public int width() {
        return _width;
    }

    /** Returns the height of the world. */
    public int height() {
        return _height;
    }
}
