package bstmap;

import static org.junit.Assert.*;
import org.junit.Test;

public class TestBSTMapIterator {
    @Test
    public void testBSTMapIterator() {
        int N = 10;

        BSTMap<Integer, Integer> M = new BSTMap<>();
        M.put(N, 1);
        for (int i = 1; i <= N; i += 1) {
            M.put(N + i, 1);
            M.put(N - i, 1);
        }
        System.out.println(M);
        Integer expect = 0;
        for (Integer actual : M) {
            assertEquals("Two elements are not equal.", expect, actual);
            expect++;
        }
    }
}
