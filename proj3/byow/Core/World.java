package byow.Core;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import static byow.Core.RandomUtils.*;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * This class represent a world including rooms and hallways.
 * It can be stored in disk but then the information of rooms and hallways
 * will lose.
 */
public class World {
    private static final int MIN_WIDTH = 3;
    private static final int MAX_WIDTH = 7;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_HEIGHT = 7;
    private static final int MIN_ROOMS = 5;
    private static final int MAX_ROOMS = 8;

    private TETile[][] _tiles;
    private final int _width;
    private final int _height;
    private final Random _random;
    private Set<Room> _rooms;

    /**
     * The constructor of a new, empty world.
     *
     * @param width     The width of the world.
     * @param height    The height of the world.
     */
    public World(int width, int height, int seed) {
        _width = width;
        _height = height;
        _random = new Random(seed);
        _rooms = new HashSet<>();
        _tiles = new TETile[_width][_height];
    }

    /** Returns the width of the world. */
    public int width() {
        return _width;
    }

    /** Returns the height of the world. */
    public int height() {
        return _height;
    }

    /** Returns the tiles in the world. */
    public TETile[][] tiles() {
        return _tiles;
    }

    /** Returns the rooms generated in the world. */
    public Set<Room> rooms() {
        return _rooms;
    }

    /** Generates random count of rooms. */
    public void genRooms() {
        int roomsCount = uniform(_random, MIN_ROOMS, MAX_ROOMS);
        for (int i = 0; i < roomsCount; i += 1) {
            Room room;
            do {
                room = genRandRoom();
            } while (!room.isValid(this));
            _rooms.add(room);
        }
    }

    /** Returns a random room (might not valid). */
    private Room genRandRoom() {
        int x= uniform(_random, 0, _width - 1);
        int y= uniform(_random, 0, _height - 1);
        int width = uniform(_random, MIN_WIDTH, MAX_WIDTH);
        int height = uniform(_random, MIN_HEIGHT, MAX_HEIGHT);
        return new Room(new int[]{x, y}, width, height);
    }

    /** Render the world. */
    public void render(TERenderer ter) {
        for (int x = 0; x < _width; x += 1) {
            for (int y = 0; y < _height; y += 1) {
                _tiles[x][y] = Tileset.NOTHING;
            }
        }

        for (Room room : _rooms) {
            room.render(ter, this);
        }
    }

    public static void main(String[] args) {
        final int WIDTH = 80;
        final int HEIGHT = 30;

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT,99);
        world.genRooms();
        world.render(ter);
    }
}
