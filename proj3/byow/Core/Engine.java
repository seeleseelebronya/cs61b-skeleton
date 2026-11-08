package byow.Core;

import byow.Input.KeyboardInputSource;
import byow.Input.StringInputSource;
import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;

import java.io.IOException;

public class Engine {
    TERenderer ter = new TERenderer();
    /* Feel free to change the width and height. */
    public static final int WIDTH = 80;
    public static final int HEIGHT = 30;

    private TETile[][] world;
    private User user;

    /** The input string to create world and move, e.g. "N123SWASD". */
    private StringBuilder worldAndMovements = new StringBuilder();

    private boolean exit = false;

    /**
     * Method used for exploring a fresh world. This method should handle all inputs,
     * including inputs from the main menu.
     */
    public void interactWithKeyboard() {
        KeyboardInputSource inputSource = new KeyboardInputSource();
        char key = inputSource.getNextKey();
        if (key != 'n' && key != 'N') {
            interactWithInputString(Character.toString(key));
        }
    }

    /** Returns whether the game should exit. */
    public boolean shouldExit() {
        return exit;
    }

    /**
     * Method used for autograding and testing your code. The input string will be a series
     * of characters (for example, "n123sswwdasdassadwas", "n123sss:q", "lwww". The engine should
     * behave exactly as if the user typed these characters into the engine using
     * interactWithKeyboard.
     *
     * Recall that strings ending in ":q" should cause the game to quite save. For example,
     * if we do interactWithInputString("n123sss:q"), we expect the game to run the first
     * 7 commands (n123sss) and then quit and save. If we then do
     * interactWithInputString("l"), we should be back in the exact same state.
     *
     * In other words, both of these calls:
     *   - interactWithInputString("n123sss:q")
     *   - interactWithInputString("lww")
     *
     * should yield the exact same world state as:
     *   - interactWithInputString("n123sssww")
     *
     * @param input the input string to feed to your program
     * @return the 2D TETile[][] representing the state of the world
     */
    public TETile[][] interactWithInputString(String input) {
        // TODO: Fill out this method so that it run the engine using the input
        // passed in as an argument, and return a 2D tile representation of the
        // world that would have been drawn if the same inputs had been given
        // to interactWithKeyboard().
        //
        // See proj3.byow.InputDemo for a demo of how you can make a nice clean interface
        // that works for many different input types.
        input = input.toUpperCase();
        StringInputSource inputSource = new StringInputSource(input);
        while (inputSource.possibleNextInput()) {
            switch (inputSource.getNextKey()) {
                case 'N': {
                    if (inputSource.currentIndex() != 1) {
                        throw new IllegalArgumentException(
                                "'N' should be the first char of input string");
                    }
                    long seed = getSeed(inputSource);
                    world = genWorldAndUser(seed);
                    worldAndMovements.append('N').append(seed).append('S');
                    break;
                }
                case 'W':
                    user.move(world, Direction.UP);
                    worldAndMovements.append('W');
                    break;
                case 'A':
                    user.move(world, Direction.LEFT);
                    worldAndMovements.append('A');
                    break;
                case 'S':
                    user.move(world, Direction.DOWN);
                    worldAndMovements.append('S');
                    break;
                case 'D':
                    user.move(world, Direction.RIGHT);
                    worldAndMovements.append('D');
                    break;
                case 'L':
                    tryLoadGame(inputSource);
                    break;
                case ':':
                    trySaveGame(inputSource);
                    break;
                default:
                    break;
            }
        }
        return world;
    }

    /** Get the seed between 'N' and 'S'. */
    private long getSeed(StringInputSource inputSource) {
        StringBuilder sb = new StringBuilder();
        while (inputSource.possibleNextInput()) {
            char nextKey = inputSource.getNextKey();
            if (nextKey == 'S') {
                break;
            }

            sb.append(nextKey);
        }
        return Long.parseLong(sb.toString());
    }

    /** Generate the world and user. */
    private TETile[][] genWorldAndUser(long seed) {
        World world = new World(WIDTH, HEIGHT, seed);
        world.generate();
        genUser(world);
        return world.tiles();
    }

    /** Generate a user in the world. */
    private void genUser(World world) {
        int[] center = world.rooms().get(0).center();
        int centerX = center[0];
        int centerY = center[1];
        user = new User(world.tiles(), centerX, centerY);
    }

    private void tryLoadGame(StringInputSource inputSource) {
        if (inputSource.currentIndex() != 1) {
            throw new IllegalArgumentException(
                    "'L' should be the first char of input string");
        }

        try {
            interactWithInputString(Persistence.load());
        } catch (IOException e) {
            System.out.println("No game saved yet.");
        }
    }

    private void trySaveGame(StringInputSource inputSource) {
        if (!inputSource.possibleNextInput()) {
            throw new IllegalArgumentException(
                    "Invalid operation ':'.");
        }

        char key = inputSource.getNextKey();
        if (Character.toUpperCase(key) != 'Q') {
            throw new IllegalArgumentException(
                    "Invalid operation ':" + key + "'.");
        }

        try {
            Persistence.save(worldAndMovements.toString());
        } catch (IOException e) {
            System.out.println("Fail to save game.");
        }
        exit = true;
    }
}
