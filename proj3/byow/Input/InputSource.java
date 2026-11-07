package byow.Input;

/**
 * Usage:
 *
 * ```java
 * char key;
 * if (possibleNextInput()) {
 *     key = getNextKey();
 * }
 * ```
 */
public interface InputSource {
    /** Returns the next key from source. */
    char getNextKey();

    /** Returns whether it's possible to have next input. */
    boolean possibleNextInput();
}
