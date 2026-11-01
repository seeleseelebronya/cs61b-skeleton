package byow.Core;

import byow.TileEngine.Tileset;
import static byow.Core.RandomUtils.*;

import java.util.HashSet;
import java.util.Random;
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

    public Room above;
    public Room below;
    public Room left;
    public Room right;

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
    public Room(int x, int y,int width, int height) {
        _x = x;
        _y = y;
        _width = width;
        _height = height;
    }

    /** Returns the coordinate of center of the room. */
    public int[] center() {
        int x = _x + _width / 2;
        int y = _y + _height / 2;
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
    public boolean isInside(World world) {
        return right() < world.width()
               && up() < world.height()
               && _x >= 0 && _y >= 0;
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

    /** Returns whether this room is joint with another room. */
    private boolean isJointWith(Room another) {
        return (this.up() < another.down() || another.up() < this.down())
               && (this.left() > another.right()
                  || this.right() < another.left());
    }

    /**
     * Get a set view of the coordinates of edges of the room.
     *
     * @return A HashSet contains coordinates of edges.
     */
    public Set<int[]> edgeCoordinates() {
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
    public Set<int[]> insideTilesCoordinates() {
        HashSet<int[]> insideTilesCoordinates = new HashSet<>();
        for (int i = left() + 1; i < right(); i += 1) {
            for (int j = down() + 1; j < up(); j += 1) {
                insideTilesCoordinates.add(new int[]{i, j});
            }
        }
        return insideTilesCoordinates;
    }

    /** Renders the room in the world. */
    public void setTiles(World world) {
        for (int[] coordinate : edgeCoordinates()) {
            int x = coordinate[0];
            int y = coordinate[1];
            world.tiles()[x][y] = Tileset.WALL;
        }
        for (int[] coordinate : insideTilesCoordinates()) {
            int x = coordinate[0];
            int y = coordinate[1];
            world.tiles()[x][y] = Tileset.FLOOR;
        }
    }

    /**
     * Generates a new room at above of this room.
     *
     * @param world The specified world.
     *
     * @return      The generated room, or null if there is no space in given
     *              world.
     */
    public Room genRoomAtAbove(World world) {
        if (world.height() - this.up() < MAX_HEIGHT) {
            return null;
        }

        int width = uniform(world.seed(), MIN_WIDTH, MAX_WIDTH + 1);
        int height = uniform(world.seed(), MIN_HEIGHT, MAX_HEIGHT + 1);
        int dx = uniform(world.seed(), 3 - width, _width - 2);
        int dy = uniform(world.seed(), _height + Hallway.MIN_LENGTH,
                      _height + Hallway.MAX_LENGTH);
        return new Room(_x + dx, _y + dy, width, height);
    }

    public Room genTurnAbove(World world, Room upRight) {
        int width = 3;
        int height = 3;
        int dx = uniform(world.seed(), 0, _width - 2);
        int dy = uniform(world.seed(), 0, upRight._height - 2);
        return new Room(_x + dx, upRight._y + dy, width, height);
    }
}
