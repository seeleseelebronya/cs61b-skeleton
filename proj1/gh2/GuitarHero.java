package gh2;

import edu.princeton.cs.algs4.StdAudio;
import edu.princeton.cs.algs4.StdDraw;

public class GuitarHero {
    public static final String KEYBOARD = "q2we4r5ty7u8i9op-[=zxdcfvgbnjmk,.;/' ";
    private final GuitarString[] guitarStrings;

    public GuitarHero() {
        guitarStrings = new GuitarString[KEYBOARD.length()];
        for (int i = 0; i < KEYBOARD.length(); i += 1) {
            guitarStrings[i] = new GuitarString(frequency(i));
        }
    }

    /**
     * Returns the corresponding frequency of the given key index.
     * Formula: 440 * 2^((`keyIndex` - 24) / 12).
     * @param keyIndex The given key index.
     * @return Returns the corresponding frequency of the key index.
     */
    public static double frequency(int keyIndex) {
        return 440 * Math.pow(2, (keyIndex - 24) / 12.0);
    }

    /**
     * Returns the position of a key in the `keyboard`.
     * @param key The given key.
     * @return Returns the position of a key in the `keyboard`.
     * If the key is not matched, returns -1.
     */
    public static int keyToIndex(char key) {
        for (int i = 0; i < KEYBOARD.length(); i += 1) {
            if (key == KEYBOARD.charAt(i)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        GuitarHero guitar = new GuitarHero();

        while (true) {

            /* check if the user has typed a key; if so, process it */
            if (StdDraw.hasNextKeyTyped()) {
                char key = StdDraw.nextKeyTyped();
                int keyIndex = keyToIndex(key);
                if (0 <= keyIndex && keyIndex <= KEYBOARD.length()) {
                    guitar.guitarStrings[keyIndex].pluck();
                }
            }

            /* compute the superposition of samples */
            double sample = 0;
            for (int i = 0; i < KEYBOARD.length(); i += 1) {
                sample += guitar.guitarStrings[i].sample();
            }

            /* play the sample on standard audio */
            StdAudio.play(sample);

            /* advance the simulation of each guitar string by one step */
            for (int i = 0; i < KEYBOARD.length(); i += 1) {
                guitar.guitarStrings[i].tic();
            }
        }
    }
}
