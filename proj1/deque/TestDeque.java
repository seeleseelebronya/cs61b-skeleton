package deque;

import org.junit.Test;
import static org.junit.Assert.*;

public class TestDeque {
    /** Test equals method. */
    @Test
    public void testEquals() {
        Deque<Integer> D1 = new ArrayDeque<>();
        Deque<Integer> D2 = new LinkedListDeque<>();

        for (int i = 4; i < 10; i += 1) {
            D1.addLast(i);
            D2.addLast(i);
        }

        boolean expect = true;
        boolean actual = D1.equals(D2);
        assertEquals("Two deque are not equal.", expect, actual);

        D2.removeLast();
        expect = false;
        actual = D2.equals(D1);
        assertEquals("Two deque are equal.", expect, actual);
    }
}
