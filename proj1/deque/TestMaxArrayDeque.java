package deque;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class TestMaxArrayDeque {
    /** Compare elements as int. */
    public static class compareAsInt<T> implements Comparator<T> {
        @Override
        public int compare(T a, T b) {
            return (int) a - (int) b;
        }
    }

    /** Compare elements as String. */
    public static class compareAsString<T> implements Comparator<T> {
        @Override
        public int compare(T a, T b) {
            return a.toString().compareTo(b.toString());
        }
    }

    @Test
    public void testComparators() {
        Comparator<Integer> integerComparator = new compareAsInt<>();

        MaxArrayDeque<Integer> maxAD = new MaxArrayDeque<>(integerComparator);
        maxAD.addFirst(61);
        maxAD.addFirst(50);
        maxAD.addLast(18);

        int expect = 61;
        int actual = maxAD.max();
        assertEquals("Find wrong max value", expect, actual);

        Comparator<Integer> stringComparator = new compareAsString<>();
        actual = maxAD.max(stringComparator);
        assertEquals("Find wrong max value", expect, actual);
    }
}
