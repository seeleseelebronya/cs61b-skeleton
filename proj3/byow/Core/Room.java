package byow.Core;

import byow.TileEngine.Tileset;
import static byow.Core.RandomUtils.*;

import java.util.HashSet;
import java.util.Set;

/**
 * This class represent a single room in a world.
 */
public class Room {
    private static final int MIN_WIDTH = 5;
    private static final int MAX_WIDTH = 16;
    private static final int MIN_HEIGHT = 5;
    private static final int MAX_HEIGHT = 9;

    private final int _x;
    private final int _y;
    private final int _width;
    private final int _height;

    /**
     * The constructor of a Room.
     *
     * @param x          The x coordinate of the down left corner of
     *                   this Room.
     * @param y          The y coordinate of the down left corner of
     *                   this Room.
     * @param width      The width of the room.
     * @param height     The height of the room.
     */
    public Room(int x, int y, int width, int height) {
        _x = x;
        _y = y;
        _width = width;
        _height = height;
    }

    /** Returns the y coordinate of up edge of the room. */
    public int up() {
        return _y + _height - 1;
    }

    /** Returns the y coordinate of down edge of the room. */
    public int down() {
        return _y;
    }

    /** Returns the x coordinate of left edge of the room. */
    public int left() {
        return _x;
    }

    /** Returns the x coordinate of right edge of the room. */
    public int right() {
        return _x + _width - 1;
    }

    /** Returns the coordinate of the center of the room. */
    public int[] center() {
        int x = (left() + right()) / 2;
        int y = (up() + down()) / 2;
        return new int[]{x, y};
    }

    /**
     * Returns whether the room is valid (i.e. the room is inside the world
     * and not joint with the generated rooms).
     */
    public boolean isValid(World world) {
        if (!isInside(world)) {
            return false;
        }
        for (Room room : world.rooms()) {
            if (this.isJointWith(room)) {
                return false;
            }
        }
        return true;
    }

    /** Returns whether the room is inside the specified world. */
    private boolean isInside(World world) {
        return right() < world.width()
               && up() < world.height()
               && _x >= 0 && _y >= 0;
    }

    /** Returns whether this room is joint with another room. */
    private boolean isJointWith(Room another) {
        return intersectX(another) && intersectY(another);
    }

    private boolean intersectX(Room another) {
        return this.left() <= another.right() && this.right() >= another.left();
    }

    private boolean intersectY(Room another) {
        return this.down() <= another.up() && this.up() >= another.down();
    }

    public boolean intersectXInside(Room another) {
        return this.left() + 1 <= another.right() - 1
               && this.right() - 1 >= another.left() + 1;
    }

    public boolean intersectYInside(Room another) {
        return this.down() + 1 <= another.up() - 1
               && this.up() - 1 >= another.down() + 1;
    }

    /** Generates a random room. */
    public static Room genRoom(World world) {
        int x = uniform(world.seed(), 0, world.width());
        int y = uniform(world.seed(), 0, world.height());
        int width = uniform(world.seed(), MIN_WIDTH, MAX_WIDTH + 1);
        int height = uniform(world.seed(), MIN_HEIGHT, MAX_HEIGHT + 1);
        return new Room(x, y, width, height);
    }

    /** Renders the room in the world. */
    public void setTiles(World world) {
        for (int[] coordinate : edgeCoordinates()) {
            int x = coordinate[0];
            int y = coordinate[1];
            world.setTileSafe(x, y, Tileset.WALL);
        }
        for (int[] coordinate : insideTilesCoordinates()) {
            int x = coordinate[0];
            int y = coordinate[1];
            world.setTileSafe(x, y, Tileset.FLOOR);
        }
    }

    /**
     * Get a set view of the coordinates of edges of the room.
     *
     * @return A HashSet contains coordinates of edges.
     */
    private Set<int[]> edgeCoordinates() {
        HashSet<int[]> edgeCoordinates = new HashSet<>();
        for (int i = 0; i < _width; i += 1) {
            int x = _x + i;
            edgeCoordinates.add(new int[]{x, down()});
            edgeCoordinates.add(new int[]{x, up()});
        }
        for (int j = 0; j < _height; j += 1) {
            int y = _y + j;
            edgeCoordinates.add(new int[]{left(), y});
            edgeCoordinates.add(new int[]{right(), y});
        }
        return edgeCoordinates;
    }

    /**
     * Get a set view of the coordinates of tiles inside the room
     * (not including edges).
     *
     * @return A HashSet contains the coordinates of tiles inside.
     */
    private Set<int[]> insideTilesCoordinates() {
        HashSet<int[]> insideTilesCoordinates = new HashSet<>();
        for (int i = left() + 1; i < right(); i += 1) {
            for (int j = down() + 1; j < up(); j += 1) {
                insideTilesCoordinates.add(new int[]{i, j});
            }
        }
        return insideTilesCoordinates;
    }

    /** Generate a turn for L shape hallway generation. */
    public static Room genTurn(World world, Room r1, Room r2) {
        int width = 3;
        int height = 3;
        Room turn;
        if (uniform(world.seed(), 2) == 0) {
            int dx = uniform(world.seed(), 0, r1._width - 2);
            int dy = uniform(world.seed(), 0, r2._height - 2);
            turn = new Room(r1._x + dx, r2._y + dy, width, height);
        } else {
            int dx = uniform(world.seed(), 0, r2._width - 2);
            int dy = uniform(world.seed(), 0, r1._height - 2);
            turn = new Room(r2._x + dx, r1._y + dy, width, height);
        }
        return turn;
    }
}
