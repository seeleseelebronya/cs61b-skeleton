package byow.Core;

public enum Direction {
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
