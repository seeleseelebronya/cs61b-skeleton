import org.junit.Test;
import static org.junit.Assert.*;

public class TestSort {
    @Test
    public void testFindSmallest() {
        String[] input = {"I", "have", "an", "egg"};
        String expected = "an";

        String actual = input[Sort.smallestIndex(input, 0)];
        assertEquals(expected, actual);
    }

    @Test
    public void testSort() {
        String[] input = {"I", "have", "an", "egg"};
        String[] expected = {"an", "egg", "have", "I"};

        Sort.sort(input, 0);
        assertArrayEquals(expected, input);
    }

    @Test
    public void testSwap() {
        String[] input = {"I", "have", "an", "egg"};
        String[] expected = {"I", "egg", "an", "have"};

        Sort.swap(input, 1, 3);
        assertArrayEquals(expected, input);
    }
}
