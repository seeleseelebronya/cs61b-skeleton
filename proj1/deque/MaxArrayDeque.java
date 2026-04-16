package deque;

import java.util.Comparator;

public class MaxArrayDeque<T> extends ArrayDeque<T> {
    private Comparator<T> _comparator;

    /** Create a new MaxArrayDeque with the given Comparator. */
    public MaxArrayDeque(Comparator<T> c) {
        _comparator = c;
    }

    /**
     * Find the maximum item in the deque.
     * @return Returns the maximum element in the deque as governed by the previously
     * given Comparator.
     * If the MaxArrayDeque is empty, returns `null`.
     */
    public T max() {
    }

    /**
     * Find the maximum item in the deque with given Comparator.
     * @param c The given Comparator.
     * @return Returns the maximum element in the deque as governed by the parameter
     * `Comparator c`.
     * If the MaxArrayDeque is empty, returns `null`.
     */
    public T max(Comparator<T> c) {

    }
}
