package byow.Core;

import java.util.Random;

import static byow.Core.RandomUtils.*;

public class RoomGenerator {
    private enum Direction {
        UP(0, 1),
        DOWN(0, -1),
        LEFT(-1, 0),
        RIGHT(0, 1);

        final int _dx;
        final int _dy;

        Direction(int dx, int dy) {
            _dx = dx;
            _dy = dy;
        }
    }

    public static boolean generate(World world) {
        for (Room room : world.rooms()) {
            switch (randomSide(world.seed())) {
                case UP:
                    break;
                case DOWN:
                    break;
                case LEFT:
                    break;
                case RIGHT:
                    break;
                default:
                    break;
            }
        }
        return false;
    }

    /** Returns a random side. */
    private static Direction randomSide(Random random) {
        int side = uniform(random, 4);
        switch (side) {
            case 0:
                return Direction.UP;
            case 1:
                return Direction.DOWN;
            case 2:
                return Direction.LEFT;
            case 4:
                return Direction.RIGHT;
            default:
                return null;
        }
    }

    /** Generate a room on the upside of the given room. */
    private boolean genRoom(World world, Room room, Direction side) {
        //int steps = uniform(world.seed(), Hallway.MIN_LENGTH,
        //                   Hallway.MAX_LENGTH + 1);
        return false;
    }
}
