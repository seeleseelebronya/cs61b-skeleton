package flik;

import edu.princeton.cs.introcs.StdRandom;

import static org.junit.Assert.*;
import org.junit.Test;

public class TestFlik {
    // The bug is because two Integers are not "==" when
    // they are greater than or equals to 128.

    /** Buggy implementation. */
    public boolean sameBuggy(Integer a, Integer b) {
        return a == b;
    }

    /** Another implementation of Flik, but use {@code int}. */
    public boolean sameUseInt(int a, int b) {
        return a == b;
    }

    /** Another implementation of Flik, but use {@code equals}. */
    public boolean sameUseEquals(Integer a, Integer b) {
        return a.equals(b);
    }

    /** Test where the bug appear. */
    @Test
    public void testInt() {
        int N = 100000;
        for (int i = 0, j = 0; i < N; i += 1, j += 1) {
            if (!sameBuggy(i, j)) {
                System.out.println("i == " + i);
                System.out.println("j == " + j);
            }
            assertTrue("i is not equals to j", sameBuggy(i, j));
        }
    }

    /** Test if {@code int != Integer} leads to the bug. */
    @Test
    public void testInteger() {
        Integer N = 100000;
        for (Integer i = 0, j = 0; i < N; i += 1, j += 1) {
            if (!sameBuggy(i, j)) {
                System.out.println("i == " + i);
                System.out.println("j == " + j);
            }
            assertTrue("i is not equals to j", sameBuggy(i, j));
        }
    }

    /**
     * Test if two {@code Integer}s are not "{@code ==}"
     * when they greater than 128.
     */
    @Test
    public void testStartingAt129() {
        int N = 100000;
        for (int i = 129, j = 129; i < N; i += 1, j += 1) {
            assertTrue("i is equals to j", !sameBuggy(i, j));
        }
    }

    /** Randomized test version of {@link #testStartingAt129} */
    @Test
    public void randomizedTestLargerThan128() {
        int N = 100000;
        int minNumber = 129;
        int maxNumber = (int) Math.pow(2, 16);
        for (int i = 0; i < N; i += 1) {
            int testNumber = StdRandom.uniform(minNumber, maxNumber + 1);
            int copyOfTestNumber = testNumber;
            assertTrue(
                    "Two numbers are equal",
                    !sameBuggy(testNumber, copyOfTestNumber)
            );
        }
    }

    /** Test {@link #sameUseInt}  }. */
    @Test
    public void TestSameUseInt() {
        Integer N = 100000;
        for (Integer i = 0, j = 0; i < N; i += 1, j += 1) {
            if (!sameUseInt(i, j)) {
                System.out.println("i == " + i);
                System.out.println("j == " + j);
            }
            assertTrue("i is not equals to j", sameUseInt(i, j));
        }
    }

    /** Test {@link #sameUseEquals}  }. */
    @Test
    public void TestSameUseEquals() {
        Integer N = 100000;
        for (Integer i = 0, j = 0; i < N; i += 1, j += 1) {
            if (!sameUseEquals(i, j)) {
                System.out.println("i == " + i);
                System.out.println("j == " + j);
            }
            assertTrue("i is not equals to j", sameUseEquals(i, j));
        }
    }
}
