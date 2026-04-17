package tester;

import edu.princeton.cs.introcs.StdRandom;

import static org.junit.Assert.*;
import org.junit.Test;
import student.StudentArrayDeque;

public class TestArrayDequeEC {
    /** Randomized test for ArrayDeque */
    @Test
    public void randomizedTestForArrayDeque() {
        final int N = 100000;
        final int maxCase = 3;

        StudentArrayDeque<Integer> studentAD = new StudentArrayDeque<>();
        ArrayDequeSolution<Integer> solution = new ArrayDequeSolution<>();

        for (int i = 0; i < N; i += 1) {
            // Check if the size of two deque are equal.
            assertEquals("The return values of size() of two deque are not equal!",
                    solution.size(), studentAD.size());

            int operationNumber = StdRandom.uniform(0, maxCase + 1);
            switch (operationNumber) {
                case 0: {
                    // Call addFirst
                    int randomNumber = StdRandom.uniform(-100, 100);
                    studentAD.addFirst(randomNumber);
                    solution.addFirst(randomNumber);
                    break;
                }
                case 1: {
                    // Call addLast
                    int randomNumber = StdRandom.uniform(100, 200);
                    studentAD.addLast(randomNumber);
                    solution.addLast(randomNumber);
                    break;
                }
                case 2: {
                    if (solution.isEmpty()) {
                        continue;
                    }

                    // Call removeFirst
                    Integer expect = solution.removeFirst();
                    Integer actual = studentAD.removeFirst();
                    assertEquals(
                            "The return values of removeFirst() of two deque are not equal!",
                            expect, actual
                    );
                    break;
                }
                case 3: {
                    if (solution.isEmpty()) {
                        continue;
                    }

                    // Call removeLast
                    Integer expect = solution.removeLast();
                    Integer actual = studentAD.removeLast();
                    assertEquals(
                            "The return values of removeLast() of two deque are not equal!",
                            expect, actual
                    );
                    break;
                }
                // Optional. To activate this part,
                // please change the maxCase (on the top of this method) to 4.
                case 4: {
                    if (solution.isEmpty()) {
                        continue;
                    }

                    // Test if each item of two deque are equal.
                    for (int j = 0; j < solution.size(); j += 1) {
                        Integer expect = solution.get(j);
                        Integer actual = studentAD.get(j);
                        assertEquals(
                                "The return values of get(i) of two deque are not equal!",
                                expect, actual
                        );
                    }
                    break;
                }
                default:
                    break;
            }
        }
    }
}
