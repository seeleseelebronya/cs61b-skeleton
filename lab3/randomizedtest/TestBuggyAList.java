package randomizedtest;

import edu.princeton.cs.algs4.StdRandom;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Created by hug.
 */
public class TestBuggyAList {
  // YOUR TESTS HERE
    @Test
    public void testThreeAddThreeMove() {
        AListNoResizing<Integer> noResizingList = new AListNoResizing<>();
        BuggyAList<Integer> buggyList = new BuggyAList<>();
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

    @Test
    public void randomizedTest() {
        AListNoResizing<Integer> L = new AListNoResizing<>();
        BuggyAList<Integer> buggyL = new BuggyAList<>();

        int N = 5000;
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
                int actual = buggyL.getLast();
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
}
