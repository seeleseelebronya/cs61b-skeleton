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
}
