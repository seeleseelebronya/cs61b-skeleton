package byow.lab12;

import byow.lab12.Hexagon;
import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import static byow.TileEngine.Tileset.WALL;

/**
 * Draws a world consisting of hexagonal regions.
 */
public class HexWorld {
    private static final int WIDTH = 60;
    private static final int HEIGHT = 30;
    private static final int LENGTH = 5;

    public static void addHexagon(TETile[][] world, int x, int y, int length,
            TETile type) {
        Hexagon hexagon = new Hexagon(length, x, y, type);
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

        addHexagon(world, 0, 0, LENGTH, WALL);

        ter.renderFrame(world);
    }
}
