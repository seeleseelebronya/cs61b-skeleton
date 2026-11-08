package byow.Core;

import java.io.*;

public class Persistence {
    static final String FILENAME = "savedGame.txt";

    public static void save(String worldAndMovements) throws IOException {
        PrintWriter outputStream = null;
        try {
            outputStream = new PrintWriter(new FileWriter(FILENAME,
                                                          false));
            outputStream.print(worldAndMovements);
        } finally {
            if (outputStream != null) {
                outputStream.close();
            }
        }
    }

    public static String load() throws IOException {
        BufferedReader inputStream = null;
        try {
            inputStream = new BufferedReader(new FileReader(FILENAME));
            return inputStream.readLine();
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }
}
