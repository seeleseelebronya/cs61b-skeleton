package byow.Core;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import static byow.Core.RandomUtils.*;

/**
 * This class represent a world including rooms and hallways.
 * It can be stored in disk but then the information of rooms and hallways
 * will lose.
 */
public class World {
    private static final int MIN_ROOMS = 10;
    private static final int MAX_ROOMS = 20;

    private TETile[][] _tiles;
    private final int _width;
    private final int _height;
    private final Random _seed;
    private Set<Room> _rooms;
    private Set<Hallway> _hallways;

    /**
     * The constructor of a new, empty world.
     *
     * @param width     The width of the world.
     * @param height    The height of the world.
     */
    public World(int width, int height, long seed) {
        _width = width;
        _height = height;
        _seed = new Random(seed);
        _rooms = new HashSet<>();
        _hallways = new HashSet<>();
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

    /** Returns the reference of the tiles of world. */
    public TETile[][] tiles() {
        return _tiles;
    }

    /**
     * Sets the type of specified tile, or do nothing if the current type is
     * FLOOR (this is used for hallways intersected with rooms).
     */
    public void setTileSafe(int x, int y, TETile tileType) {
        if (_tiles[x][y] == Tileset.FLOOR) {
            return;
        }
        _tiles[x][y] = tileType;
    }

    /** Returns the reference of rooms in the world. */
    public Set<Room> rooms() {
        return _rooms;
    }

    /** Returns the reference of hallways of the world. */
    public Set<Hallway> hallways() {
        return _hallways;
    }

    /** Returns the seed of the world. */
    public Random seed() {
        return _seed;
    }

    /** Set the tiles of rooms and hallways in the world. */
    public void setTiles() {
        for (int x = 0; x < _width; x += 1) {
            for (int y = 0; y < _height; y += 1) {
                _tiles[x][y] = Tileset.NOTHING;
            }
        }

        for (Room room : _rooms) {
            room.setTiles(this);
        }

        for (Hallway hallway : _hallways) {
            hallway.setTiles(this);
        }
    }

    /** Render the world. */
    public void render(TERenderer ter) {
        ter.renderFrame(this._tiles);
    }

    public static void main(String[] args) {
        final int WIDTH = 80;
        final int HEIGHT = 45;

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT,99);

        world.generate();

        world.render(ter);
    }

    /**
     * Generates Rooms and connect the rooms with generated hallways.
     *
     * source:
     * <a href="https://mcrogueface.github.io/tutorial/part_03_dungeon_generation">...</a>
     */
    public void generate() {
        final int MAX_TRY = 100;

        int roomsCount = uniform(_seed, MIN_ROOMS, MAX_ROOMS);
        Room current = null;
        for (int i = 0; i < roomsCount; i += 1) {
            for (int j = 0; j < MAX_TRY; j += 1) {
                Room r = Room.genRoom(this);
                if (!r.isValid(this)) {
                    continue;
                }
                _rooms.add(r);
                if (current != null) {
                    Hallway.connect(this, r, current);
                }
                current = r;
                break;
            }
        }

        setTiles();
    }
}
