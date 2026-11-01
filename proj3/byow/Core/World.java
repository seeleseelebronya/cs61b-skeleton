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
    private static final int MIN_ROOMS = 5;
    private static final int MAX_ROOMS = 8;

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
    public World(int width, int height, int seed) {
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

    /** Returns the tiles in the world. */
    public TETile[][] tiles() {
        return _tiles;
    }

    /** Returns the rooms generated in the world. */
    public Set<Room> rooms() {
        return _rooms;
    }

    public Set<Hallway> hallways() {
        return _hallways;
    }

    /** Returns the seed of the world. */
    public Random seed() {
        return _seed;
    }

    /** Generates a new room in the empty world. */
    public Room genFirstRoom() {
        // TODO: refactor to random generation at center.
        Room first = new Room(0, 0, 5, 5);
        _rooms.add(first);
        return first;
    }

    /** Generates new rooms and hallways (minimum version). */
    public void genRooms() {
        Room current = genFirstRoom();
        while (true) {
            Room newRoom = current.genRoomAtAbove(this);
            if (newRoom == null) {
                break;
            }
            if (!newRoom.isValid(this)) {
                continue;
            }
            _rooms.add(newRoom);
            Hallway.genVertex(this, current, newRoom);
            current = newRoom;
        }
    }

    /** Render the world. */
    public void render(TERenderer ter) {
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

        ter.renderFrame(this._tiles);
    }

    public static void main(String[] args) {
        final int WIDTH = 80;
        final int HEIGHT = 45;

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT,99);
        genUprightTest(world);

        world.render(ter);
    }

    private static void genAbove() {
        final int WIDTH = 80;
        final int HEIGHT = 45;

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        World world = new World(WIDTH, HEIGHT,99);
        world.genRooms();

        world.render(ter);
    }

    public static void genUprightTest(World world) {
        Room first = world.genFirstRoom();
        Room upRight = new Room(6, 6, 5, 5);
        world.rooms().add(upRight);
        Room turn = first.genTurnAbove(world, upRight);
        world.rooms().add(turn);
        Hallway.genVertex(world, first, turn);
        Hallway.genHorizonal(world, turn, upRight);
    }
}
