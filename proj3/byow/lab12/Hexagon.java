package byow.lab12;

import byow.TileEngine.TETile;
import static byow.TileEngine.Tileset.NOTHING;

public class Hexagon {
    private final int _width;
    private final int _x;
    private final int _y;
    private TETile _type;

    public Hexagon(int width, int x, int y, TETile type) {
        _width = width;
        _x = x;
        _y = y;
        _type = type;
    }

    public void print(TETile[][] world) {
        printLowerPart(world);
        printUpperPart(world);
    }

    public void clear(TETile[][] world) {
        _type = NOTHING;
        print(world);
    }

    private void printLowerPart(TETile[][] world) {
        int x = _x + _width - 1;
        int y = _y;
        int lineCharacters = _width;
        for (int i = 0; i < _width; i += 1) {
            for (int j = 0; j < lineCharacters; j += 1) {
                printLine(world, x, y, lineCharacters);
            }
            x -= 1;
            y += 1;
            lineCharacters += 2;
        }
    }

    private void printUpperPart(TETile[][] world) {
        int x = _x + _width - 1;
        int y = _y + 2 * _width - 1;
        int lineCharacters = _width;
        for (int i = 0; i < _width; i += 1) {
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
}
