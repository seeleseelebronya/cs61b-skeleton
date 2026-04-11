package deque;

import edu.princeton.cs.algs4.StdRandom;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestArrayDeque {
    /** Basic test to test add/remove last */
    @Test
    public void testThreeAddThreeMove() {
        AList<Integer> noResizingList = new AList<>();
        ArrayDeque<Integer> buggyList = new ArrayDeque<>();
        for (int i = 4; i <= 6; i += 1) {
            noResizingList.addLast(i);
            buggyList.addLast(i);
        }
        for (int i = 4; i <= 6; i += 1) {
            int expect = noResizingList.removeLast();
            int actual = buggyList.removeLast();
            assertEquals("buggyList removeLast incurrent", expect, actual);
        }
    }

    /** Basic randomized test to test add/remove last */
    @Test
    public void randomizedTest() {
        AList<Integer> L = new AList<>();
        ArrayDeque<Integer> buggyL = new ArrayDeque<>();

        int N = 10000;
        for (int i = 0; i < N; i += 1) {
            int operationNumber = StdRandom.uniform(0, 4);
            if (operationNumber == 0) {
                // addLast
                int randVal = StdRandom.uniform(0, 100);
                L.addLast(randVal);
                buggyL.addLast(randVal);
                // System.out.println("addLast(" + randVal + ")");
            } else if (operationNumber == 1) {
                // size
                int expect = L.size();
                int actual = buggyL.size();
                assertEquals("Size of two list is not equal", expect, actual);
            } else if (operationNumber == 2) {
                // getLast
                if (L.size() == 0) {
                    continue;
                }

                int expect = L.getLast();
                int actual = buggyL.get(buggyL.size() - 1);
                assertEquals("Last value incorrect", expect, actual);
            } else if (operationNumber == 3) {
                // removeLast
                if (L.size() == 0) {
                    continue;
                }

                int expect = L.removeLast();
                int actual = buggyL.removeLast();
                assertEquals("buggyList removeLast incorrect", expect, actual);
            }
        }
    }

    /** Advanced test to test add/remove first/last */
    @Test
    public void testDeque() {
        AList<Integer> D = new AList<>();
        ArrayDeque<Integer> BuggyD = new ArrayDeque<>();

        int N = 40;
        for (int i = 0; i < N; i += 1) {
            int randVal = StdRandom.uniform(0, 100);
            D.addFirst(randVal);
            BuggyD.addFirst(randVal);

            randVal = StdRandom.uniform(0, 100);
            D.addLast(randVal);
            BuggyD.addLast(randVal);
        }

        assertEquals("size not equal", D.size(), BuggyD.size());
        assertEquals("first not equal", D.get(0), BuggyD.get(0));
        assertEquals("last not equal", D.get(D.size() - 1), BuggyD.get(BuggyD.size() - 1));
    }

    /** Advanced randomized test to test add/remove first/last */
    @Test
    public void testDequeRandom() {
        AList<Integer> D = new AList<>();
        ArrayDeque<Integer> BuggyD = new ArrayDeque<>();

        int N = 5000;
        for (int i = 0; i < N; i += 1) {
            int operationNumber = StdRandom.uniform(0, 7);
            int randVal = StdRandom.uniform(0, 100);
            if (operationNumber == 0) {
                D.addLast(randVal);
                BuggyD.addLast(randVal);
            } else if (operationNumber == 1) {
                D.addFirst(randVal);
                BuggyD.addFirst(randVal);
            } else if (operationNumber == 2) {
                if (D.size() == 0) {
                    continue;
                }

                int expect = D.get(0);
                int actual = BuggyD.get(0);
            } else if (operationNumber == 3) {
                int expectSize = D.size();
                int actualSize = BuggyD.size();
                assertEquals("Size of two lists not equal", expectSize, actualSize);
            } else if (operationNumber == 4) {
                int size = D.size();
                if (size == 0) {
                    continue;
                }

                int expect = D.get(size - 1);
                int actual = BuggyD.get(size - 1);
                assertEquals("Value of last item in two list not equal", expect, actual);
            } else if (operationNumber == 5) {
                if (D.size() == 0) {
                    continue;
                }

                int expect = D.removeLast();
                int actual = BuggyD.removeLast();
                assertEquals("last item not equal", expect, actual);
            } else {
                if (D.size() == 0) {
                    continue;
                }

                int expect = D.removeFirst();
                int actual = BuggyD.removeFirst();
                assertEquals("first item not equal", expect, actual);
            }
        }
    }

    /** Test if size will be negative */
    @Test
    public void testNegative() {
        ArrayDeque<Integer> D = new ArrayDeque<>();
        for (int i = 0; i < 2; i++) {
            D.removeLast();
            D.removeFirst();
        }
        int expect = 0;
        int actual = D.size();
        assertEquals("Bad size returned when removing from empty deque.", expect, actual);
    }
}
