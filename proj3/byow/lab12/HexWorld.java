package byow.lab12;

import byow.lab12.Hexagon;
import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import static byow.TileEngine.Tileset.*;

/**
 * Draws a world consisting of hexagonal regions.
 */
public class HexWorld {
    private static final int WIDTH = 120;
    private static final int HEIGHT = 60;
    private static final int LENGTH = 5;

    public static void addHexagon(TETile[][] world, int x, int y, int length,
            TETile type) {
        Hexagon hexagon = new Hexagon(length, new int[]{x, y}, type);
        hexagon.print(world);
    }

    public static void main(String[] args) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        // initialize tiles
        TETile[][] world = new TETile[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x += 1) {
            for (int y = 0; y < HEIGHT; y += 1) {
                world[x][y] = Tileset.NOTHING;
            }
        }

        Hexagon h = new Hexagon(LENGTH, new int[]{60, 30}, TREE);
        Hexagon up = new Hexagon(LENGTH, h.upCoordinate(), WALL);
        up.printAround(world);
        Hexagon leftUp = new Hexagon(LENGTH, h.leftUpCoordinate(), FLOOR);
        leftUp.printAround(world);
        Hexagon rightUp = new Hexagon(LENGTH, h.rightUpCoordinate(), FLOWER);
        rightUp.printAround(world);
        Hexagon down = new Hexagon(LENGTH, h.downCoordinate(), GRASS);
        down.printAround(world);
        Hexagon leftDown = new Hexagon(LENGTH, h.leftDownCoordinate(), WATER);
        leftDown.printAround(world);
        Hexagon rightDown = new Hexagon(LENGTH, h.rightDownCoordinate(),
                MOUNTAIN);
        rightDown.printAround(world);

        ter.renderFrame(world);
    }
}
