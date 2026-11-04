package byow.lab13;

import edu.princeton.cs.introcs.StdDraw;

import java.awt.Color;
import java.awt.Font;
import java.util.Random;

public class MemoryGame {
    /** The width of the window of this game. */
    private int width;
    /** The height of the window of this game. */
    private int height;
    /** The current round the user is on. */
    private int round;
    /** The Random object used to randomly generate Strings. */
    private Random rand;
    /** Whether or not the game is over. */
    private boolean gameOver;
    /** Whether or not it is the player's turn. Used in the last section of the
     * spec, 'Helpful UI'. */
    private boolean playerTurn;
    /** The characters we generate random Strings from. */
    private static final char[] CHARACTERS = "abcdefghijklmnopqrstuvwxyz".toCharArray();
    /** Encouraging phrases. Used in the last section of the spec, 'Helpful UI'. */
    private static final String[] ENCOURAGEMENT = {"You can do this!", "I believe in you!",
                                                   "You got this!", "You're a star!", "Go Bears!",
                                                   "Too easy for you!", "Wow, so impressive!"};
    private static final Font centerFont = new Font("Monaco", Font.BOLD, 30);
    private static final Font infoFont = new Font("Monaco", Font.BOLD, 20);

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Please enter a seed");
            return;
        }

        long seed = Long.parseLong(args[0]);
        MemoryGame game = new MemoryGame(40, 40, seed);
        game.startGame();
    }

    public MemoryGame(int width, int height, long seed) {
        /* Sets up StdDraw so that it has a width by height grid of 16 by 16 squares as its canvas
         * Also sets up the scale so the top left is (0,0) and the bottom right is (width, height)
         */
        this.width = width;
        this.height = height;
        StdDraw.setCanvasSize(this.width * 16, this.height * 16);
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setXscale(0, this.width);
        StdDraw.setYscale(0, this.height);
        StdDraw.clear(Color.BLACK);
        StdDraw.enableDoubleBuffering();
        rand = new Random(seed);
    }

    public String generateRandomString(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i += 1) {
            int randIndex = rand.nextInt(CHARACTERS.length);
            sb.append(CHARACTERS[randIndex]);
        }
        return sb.toString();
    }

    public void drawFrame(String s) {
        StdDraw.clear(Color.BLACK);
        drawCenter(s);
        if (!gameOver) {
            drawInfo();
        }
        StdDraw.show();
    }

    private void drawInfo() {
        String condition;
        if (playerTurn) {
            condition = "Type!";
        } else {
            condition = "Watch!";
        }
        StdDraw.setFont(infoFont);
        StdDraw.textLeft(0, this.height - 1, "Round: " + round);
        StdDraw.text(this.width / 2.0, this.height - 1, condition);
        StdDraw.textRight(this.width, this.height - 1, randEncouragement());
        StdDraw.line(0, this.height - 2, this.width, this.height - 2);
    }

    private String randEncouragement() {
        int randIndex = rand.nextInt(ENCOURAGEMENT.length);
        return ENCOURAGEMENT[randIndex];
    }

    private void drawCenter(String s) {
        StdDraw.setFont(centerFont);
        StdDraw.text(this.width / 2.0, this.height / 2.0, s);
    }

    public void flashSequence(String letters) {
        for (int i = 0; i < letters.length(); i += 1) {
            drawFrame(Character.toString(letters.charAt(i)));
            sleep(1000);
            drawFrame("");
            sleep(500);
        }
    }

    private void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            System.exit(0);
        }
    }

    public String solicitNCharsInput(int n) {
        while (StdDraw.hasNextKeyTyped()) {
            StdDraw.nextKeyTyped();
        }

        String s = "";
        while(s.length() < n) {
            if (StdDraw.hasNextKeyTyped()) {
                s += StdDraw.nextKeyTyped();
                drawFrame(s);
            }
        }
        return s;
    }

    public void startGame() {
        round = 1;
        gameOver = false;
        playerTurn = false;

        while (true) {
            drawFrame("Round " + round);
            sleep(1000);
            String key = generateRandomString(round);
            flashSequence(key);
            playerTurn = true;
            String answer = solicitNCharsInput(round);
            if (!answer.equals(key)) {
                drawFrame("Game Over! You made it to round: " + round);
                break;
            }

            round += 1;
        }
    }
}
