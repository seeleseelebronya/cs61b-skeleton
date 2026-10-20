package byow.Core;

import byow.TileEngine.TETile;

import java.security.InvalidParameterException;
import java.util.HashSet;
import java.util.Set;

/**
 * This class represent a single room in a world.
 */
public class Room {
    private final int[] _coordinate;
    private final int _width;
    private final int _height;

    /**
     * The constructor of a Room.
     *
     * @param coordinate The coordinate (x, y) of the down left corner of
     *                   this Room.
     * @param width      The width of the room.
     * @param height     The height of the room.
     *
     * @throws InvalidParameterException Throws it if the coordinate's
     *                                   length is not 2.
     */
    public Room(int[] coordinate, int width, int height) {
        if (coordinate.length != 2) {
            throw new InvalidParameterException();
        }
        _coordinate = coordinate;
        _width = width;
        _height = height;
    }

    /** Returns the x coordinate of the room. */
    public int xCoordinate() {
        return _coordinate[0];
    }

    /** Returns the y coordinate of the room. */
    public int yCoordinate() {
        return _coordinate[1];
    }

    /** Returns the coordinate of center of the room. */
    public int[] center() {
        int x = xCoordinate() + _width / 2;
        int y = yCoordinate() + _height / 2;
        return new int[]{x, y};
    }

    /** Returns whether the room is inside the specified world. */
    public boolean isInside(World world) {
        return upRightCoordinateOfX() < world.width()
               && upRightCoordinateOfY() < world.height();
    }

    /** Returns the x coordinate of up right corner of the room. */
    private int upRightCoordinateOfX() {
        return xCoordinate() + _width - 1;
    }

    /** Returns the y coordinate of up right corner of the room. */
    private int upRightCoordinateOfY() {
        return yCoordinate() + _height - 1;
    }

    /**
     * Get a set view of the coordinates of edges of the room.
     *
     * @return A HashSet contains coordinates of edges.
     */
    public Set<int[]> edgeCoordinates() {
        HashSet<int[]> edgeCoordinates = new HashSet<>();
        for (int i = 0; i < _width; i += 1) {
            edgeCoordinates.add(new int[]{xCoordinate() + i, yCoordinate()});
            edgeCoordinates.add(
                    new int[]{xCoordinate() + i, upRightCoordinateOfY()});
        }
        for (int j = 1; j < _height; j += 1) {
            edgeCoordinates.add(new int[]{xCoordinate(), yCoordinate() + j});
            edgeCoordinates.add(
                    new int[]{upRightCoordinateOfX(), yCoordinate() + j});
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
        for (int i = xCoordinate() + 1; i < upRightCoordinateOfX(); i += 1) {
            for (int j = yCoordinate() + 1; j < upRightCoordinateOfY();
                 j += 1) {
                insideTilesCoordinates.add(new int[]{i, j});
            }
        }
        return insideTilesCoordinates;
    }
}
