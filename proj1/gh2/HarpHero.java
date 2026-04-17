package gh2;

import edu.princeton.cs.algs4.StdAudio;
import edu.princeton.cs.algs4.StdDraw;

public class HarpHero {
    public static final String keyboard = "q2we4r5ty7u8i9op-[=zxdcfvgbnjmk,.;/' ";
    public final Harp[] Harps;

    public HarpHero() {
        Harps = new Harp[keyboard.length()];
        for (int i = 0; i < keyboard.length(); i += 1) {
            Harps[i] = new Harp(frequency(i));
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
        for (int i = 0; i < keyboard.length(); i += 1) {
            if (key == keyboard.charAt(i)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        HarpHero harp = new HarpHero();

        while (true) {

            /* check if the user has typed a key; if so, process it */
            if (StdDraw.hasNextKeyTyped()) {
                char key = StdDraw.nextKeyTyped();
                int keyIndex = keyToIndex(key);
                if (0 <= keyIndex && keyIndex <= keyboard.length()) {
                    harp.Harps[keyIndex].pluck();
                }
            }

            /* compute the superposition of samples */
            double sample = 0;
            for (int i = 0; i < keyboard.length(); i += 1) {
                sample += harp.Harps[i].sample();
            }

            /* play the sample on standard audio */
            StdAudio.play(sample);

            /* advance the simulation of each harp string by one step */
            for (int i = 0; i < keyboard.length(); i += 1) {
                harp.Harps[i].tic();
            }
        }
    }
}
