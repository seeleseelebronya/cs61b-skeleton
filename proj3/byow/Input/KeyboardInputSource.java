package byow.Input;

import edu.princeton.cs.algs4.StdDraw;

public class KeyboardInputSource implements InputSource {
    @Override
    public char getNextKey() {
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                return StdDraw.nextKeyTyped();
            }
        }
    }

    @Override
    public boolean possibleNextInput() {
        return true;
    }
}
