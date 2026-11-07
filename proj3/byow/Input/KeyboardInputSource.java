package byow.Input;

import edu.princeton.cs.introcs.StdDraw;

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
