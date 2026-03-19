package IntList;

import static org.junit.Assert.*;
import org.junit.Test;

public class SquarePrimesTest {

    /**
     * Here is a test for isPrime method. Try running it.
     * It passes, but the starter code implementation of isPrime
     * is broken. Write your own JUnit Test to try to uncover the bug!
     */
    @Test
    public void testSquarePrimesSimple() {
        IntList lst = IntList.of(14, 15, 16, 17, 18);
        boolean changed = IntListExercises.squarePrimes(lst);
        assertEquals("14 -> 15 -> 16 -> 289 -> 18", lst.toString());
        assertTrue(changed);
    }

    /** Another test to test squarePrimes */
    @Test
    public void testSquarePrimes1() {
        IntList lst = IntList.of(13, 19, 22, 23, 25, 29);
        boolean changed = IntListExercises.squarePrimes(lst);
        assertEquals("169 -> 361 -> 22 -> 529 -> 25 -> 841", lst.toString());
        assertTrue(changed);
    }

    /** A test to test if the boolean "changed" changes */
    @Test
    public void testSquarePrimes2() {
        IntList lst = IntList.of(4, 6, 9, 99, 100);
        boolean changed = IntListExercises.squarePrimes(lst);
        assertEquals("4 -> 6 -> 9 -> 99 -> 100", lst.toString());
        assertFalse(changed);
    }

}
