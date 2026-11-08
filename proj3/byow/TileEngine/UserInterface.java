package byow.TileEngine;

import edu.princeton.cs.introcs.StdDraw;

import java.awt.*;

public class UserInterface extends TERenderer {
    private int _tilesWidth;
    private int _tilesHeight;
    private double _yOfHUD;

    public void initialize(int tilesWidth, int tilesHeight) {
        super.initialize(tilesWidth, tilesHeight + 1);
        _tilesWidth = tilesWidth;
        _tilesHeight = tilesHeight;
        _yOfHUD = tilesHeight + 0.5;
    }

    public void renderFrame(TETile[][] world) {
        super.renderFrame(world);
        renderHUD(world);
    }

    private void renderHUD(TETile[][] world) {
        TETile currentTile;
        int x = (int)StdDraw.mouseX();
        int y = (int)StdDraw.mouseY();
        if (x < 0 || x >= _tilesWidth || y < 0 || y >= _tilesHeight) {
            currentTile = Tileset.NOTHING;
        } else {
            currentTile = world[x][y];
        }
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.textLeft(0, _yOfHUD, currentTile.description());
        StdDraw.show();
    }
}
