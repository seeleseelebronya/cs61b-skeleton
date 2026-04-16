package deque;

public interface Deque<T> {
    /**
     * Adds an item of type `T` to the front of the deque.
     * Assume that the item is not `null`.
     * If the array is fulled, the array will be resized.
     * @param item the item you want to add.
     */
    public void addFirst(T item);

    /**
     * Adds an item of type `T` to the back of the deque
     * Assume that the item is not `null`.
     * If the array is fulled, the array will be resized.
     * @param item the item you want to add.
     */
    public void addLast(T item);

    /** @return Returns `true` if deque is empty, `false` otherwise */
    public boolean isEmpty();

    /** @return Returns the number of items in the deque. */
    public int size();

    /** Prints the items in the deque from first to last, separated by a space. */
    public void printDeque();

    /**
     * Removes and returns the item that at the front of the deque.
     * If the item is removed success, `_size` will be subtracted by 1.
     * If the count of used boxes over the count of all boxes less than 0.25,
     * the array will be shrunk.
     * @return
     * Returns the item at the front of the deque.
     * If no such item exists, return `null`.
     */
    public T removeFirst();

    /**
     * Removes and returns the item that at the back of the deque.
     * If the item is removed success, `_size` will be subtracted by 1.
     * If the count of used boxes over the count of all boxes less than 0.25,
     * the array will be shrunk.
     * @return
     * Returns the item at the back of the deque.
     * If no such item exists, return `null`.
     */
    public T removeLast();

    /**
     * Gets the item at the given index, where 0 is the front, 1 is the _next item,
     * and so force.
     * @param index the given index.
     * @return
     * Return the ith item of the deque.
     * If no such item exists, returns `null`.
     */
    public T get(int index);
}
