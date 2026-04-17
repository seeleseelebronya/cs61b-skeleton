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

        String sequence = "";
        for (int i = 0; i < N; i += 1) {
            int operationNumber = StdRandom.uniform(0, maxCase + 1);
            switch (operationNumber) {
                case 0: {
                    // Call addFirst
                    int randomNumber = StdRandom.uniform(-100, 100);
                    studentAD.addFirst(randomNumber);
                    solution.addFirst(randomNumber);
                    sequence += "addFirst(" + randomNumber + ")\n";
                    break;
                }
                case 1: {
                    // Call addLast
                    int randomNumber = StdRandom.uniform(100, 200);
                    studentAD.addLast(randomNumber);
                    solution.addLast(randomNumber);
                    sequence += "addLast(" + randomNumber + ")\n";
                    break;
                }
                case 2: {
                    if (solution.isEmpty()) {
                        continue;
                    }

                    // Call removeFirst
                    Integer expect = solution.removeFirst();
                    Integer actual = studentAD.removeFirst();
                    sequence += "removeFirst(" + expect + ")\n";
                    assertEquals(sequence, expect, actual);
                    break;
                }
                case 3: {
                    if (solution.isEmpty()) {
                        continue;
                    }

                    // Call removeLast
                    Integer expect = solution.removeLast();
                    Integer actual = studentAD.removeLast();
                    sequence += "removeLast(" + expect + ")\n";
                    assertEquals(sequence, expect, actual);
                    break;
                }
                default:
                    break;
            }
        }
    }
}
