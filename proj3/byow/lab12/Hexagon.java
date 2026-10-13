package byow.lab12;

import byow.TileEngine.TETile;
import static byow.TileEngine.Tileset.*;

public class Hexagon {
    private final int _length;
    private final int _x;
    private final int _y;
    private TETile _type;

    public Hexagon(int length, int[] coordinate, TETile type) {
        _length = length;
        _x = coordinate[0];
        _y = coordinate[1];
        _type = type;
    }

    /**
     * Returns the coordinate of the hexagon above that tessellate with this
     * hexagon.
     */
    public int[] upCoordinate() {
        return new int[]{_x, _y + height()};
    }

    /**
     * Returns the coordinate of the hexagon on downside that tessellate with
     * this hexagon.
     */
    public int[] downCoordinate() {
        return new int[]{_x, _y - height()};
    }

    /**
     * Returns the coordinate of the hexagon at left up side tessellate with
     * this hexagon.
     */
    public int[] leftUpCoordinate() {
        return new int[]{_x - leftStep(), _y + _length};
    }

    /**
     * Returns the coordinate of the hexagon at right up side tessellate with
     * this hexagon.
     */
    public int[] rightUpCoordinate() {
        return new int[]{_x + leftStep(), _y + _length};
    }

    /**
     * Returns the coordinate of the hexagon at left down side tessellate with
     * this hexagon.
     */
    public int[] leftDownCoordinate() {
        return new int[]{_x - leftStep(), _y - _length};
    }

    /**
     * Returns the coordinate of the hexagon at right down side tessellate with
     * this hexagon.
     */
    public int[] rightDownCoordinate() {
        return new int[]{_x + leftStep(), _y - _length};
    }

    /**
     * Returns the distance from this hexagon to left/right up/down side of
     * this hexagon.
     */
    private int leftStep() {
        return 2 * _length - 1;
    }

    /** Returns the height of this hexagon. */
    private int height() {
        return 2 * _length;
    }

    /** Prints the hexagon. */
    public void print(TETile[][] world) {
        printLowerPart(world);
        printUpperPart(world);
    }

    public void clear(TETile[][] world) {
        _type = NOTHING;
        print(world);
    }

    private void printLowerPart(TETile[][] world) {
        int x = _x + _length - 1;
        int y = _y;
        int lineCharacters = _length;
        for (int i = 0; i < _length; i += 1) {
            for (int j = 0; j < lineCharacters; j += 1) {
                printLine(world, x, y, lineCharacters);
            }
            x -= 1;
            y += 1;
            lineCharacters += 2;
        }
    }

    private void printUpperPart(TETile[][] world) {
        int x = _x + _length - 1;
        int y = _y + 2 * _length - 1;
        int lineCharacters = _length;
        for (int i = 0; i < _length; i += 1) {
            for (int j = 0; j < lineCharacters; j += 1) {
                printLine(world, x, y, lineCharacters);
            }
            x -= 1;
            y -= 1;
            lineCharacters += 2;
        }
    }

    private void printLine(TETile[][] world, int x, int y, int length) {
        for (int i = 0; i < length; i += 1) {
            world[x][y] = _type;
            x += 1;
        }
    }

    public void printAround(TETile[][] world) {
        Hexagon up = new Hexagon(_length, upCoordinate(), WALL);
        up.print(world);
        Hexagon leftUp = new Hexagon(_length, leftUpCoordinate(), FLOOR);
        leftUp.print(world);
        Hexagon rightUp = new Hexagon(_length, rightUpCoordinate(), FLOWER);
        rightUp.print(world);
        Hexagon down = new Hexagon(_length, downCoordinate(), GRASS);
        down.print(world);
        Hexagon leftDown = new Hexagon(_length, leftDownCoordinate(), WATER);
        leftDown.print(world);
        Hexagon rightDown = new Hexagon(_length, rightDownCoordinate(), MOUNTAIN);
        rightDown.print(world);
    }
}
