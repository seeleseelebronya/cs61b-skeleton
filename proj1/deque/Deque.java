package deque;

import java.util.Iterator;

public interface Deque<T> {
    /**
     * Adds an item of type `T` to the front of the deque.
     * Assume that the item is not `null`.
     * @param item the item you want to add.
     */
    void addFirst(T item);

    /**
     * Adds an item of type `T` to the back of the deque
     * Assume that the item is not `null`.
     * @param item the item you want to add.
     */
    void addLast(T item);

    /**
     * Returns if the deque is empty.
     * @return Returns `true` if deque is empty, `false` otherwise.
     */
    default boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Returns the number of items in the deque.
     * @return Returns the number of items in the deque.
     */
    int size();

    /** Prints the items in the deque from first to last, separated by a space. */
    void printDeque();

    /**
     * Removes and returns the item that at the front of the deque.
     * @return
     * Returns the item at the front of the deque.
     * If no such item exists, return `null`.
     */
    T removeFirst();

    /**
     * Removes and returns the item that at the back of the deque.
     * @return
     * Returns the item at the back of the deque.
     * If no such item exists, return `null`.
     */
    T removeLast();

    /**
     * Gets the item at the given index, where 0 is the front, 1 is the _next item,
     * and so force.
     * @param index the given index.
     * @return
     * Return the ith item of the deque.
     * If no such item exists, returns `null`.
     */
    T get(int index);

    /**
     * Returns whether or not `Object o` equals to `Deque d1`.
     * @param d1 The `Deque d1` with type `T`.
     * @param o Another `Object o`.
     * @return Returns whether or not `Object o` equals to `Deque d1`.
     * Two objects are equal if and only if o is a Deque and each element in two objects are equal.
     */
    static <T> boolean equals(Deque<T> d1, Object o) {
        if (d1 == o) {
            return true;
        }

        if (d1 == null || o == null) {
            return false;
        }

        if (!(o instanceof Deque d2)) {
            return false;
        }

        if (d1.size() != d2.size()) {
            return false;
        }

        if (d1 instanceof Iterable && d2 instanceof Iterable) {
            // Try to use Iterator to improve efficiency (O(n)).
            Iterator<T> iterator1 = ((Iterable) d1).iterator();
            Iterator<T> iterator2 = ((Iterable) d2).iterator();
            while (iterator1.hasNext()) {
                T item1 = iterator1.next();
                T item2 = iterator2.next();
                if (!item1.equals(item2)) {
                    return false;
                }
            }
        } else {
            // Fallback to get(i) method, but it's not effective (O(n^2)).
            for (int i = 0; i < d1.size(); i += 1) {
                if (!d1.get(i).equals(d2.get(i))) {
                    return false;
                }
            }
        }
        return true;
    }
}
