package deque;

public class ArrayDeque<T> {
    private static final int INIT_MAX_SIZE = 100;

    private T[] _items;
    private int _size;
    private int _nextFront;
    private int _nextBack;

    private enum Side {LEFT, RIGHT}

    /** Create an empty array deque */
    public ArrayDeque() {
        _items = (T[]) new Object[INIT_MAX_SIZE];
        _size = 0;
        _nextFront = INIT_MAX_SIZE - 1;
        _nextBack = 0;
    }

    /**
     * Resize the array deque to the length of `cap`.
     * @param cap the new length of array.
     */
    private void resize(int cap) {
        T[] newDeque = this.dequeCopy(cap);
        _nextFront = cap - 1;
        _nextBack = _size;
        _items = newDeque;
    }

    /**
     * Copy the deque to an AList.
     * @param size size of returned AList.
     * @return Returns an AList, which's start at front of deque, end at back of deque.
     * Other elements is `null`.
     */
    private T[] dequeCopy(int size) {
        T[] L = (T[]) new Object[size];
        for (int i = 0; i < _size; i += 1) {
            L[i] = get(i);
        }
        return L;
    }

    /**
     * Move pointer 1 step left or right.
     * @param side the side pointer will move.
     * @return Returns the new index of pointer.
     */
    private int move(int pointer, Side side) {
        switch (side) {
            case LEFT:
                pointer = (pointer + _items.length - 1) % _items.length;
                break;
            case RIGHT:
                pointer = (pointer + 1) % _items.length;
        }
        return pointer;
    }

    /**
     * Adds an item of type `T` to the front of the deque.
     * Assume that the item is not `null`.
     * @param item the item you want to add.
     */
    public void addFirst(T item) {
        if (_size >= _items.length) {
            resize(_size * 2);
        }

        _items[_nextFront] = item;
        _nextFront = move(_nextFront, Side.LEFT);
        _size += 1;
    }

    /**
     * Adds an item of type `T` to the back of the deque
     * Assume that the item is not `null`.
     * @param item the item you want to add.
     */
    public void addLast(T item) {
        if (_size >= _items.length) {
            resize(_size * 2);
        }

        _items[_nextBack] = item;
        _nextBack = move(_nextBack, Side.RIGHT);
        _size += 1;
    }

    /** @return Returns `true` if deque is empty, `false` otherwise */
    public boolean isEmpty() {
        return _size == 0;
    }

    /** @return Returns the number of items in the deque. */
    public int size() {
        return _size;
    }

    /** Prints the items in the deque from first to last, separated by a space. */
    public void printDeque() {
        for (int i = 0; i < _size; i += 1) {
            System.out.print(_items[i] + " ");
        }
        System.out.println("\b");
    }

    /**
     * Removes and returns the item that at the front of the deque.
     * @return
     * Returns the item at the front of the deque.
     * If no such item exists, return `null`.
     */
    public T removeFirst() {
        if (_size < _items.length / 4) {
            resize(_items.length / 2);
        }

        _nextFront = move(_nextFront, Side.RIGHT);
        T item = _items[_nextFront];
        _items[_nextFront]= null;
        return item;
    }

    /**
     * Removes and returns the item that at the back of the deque.
     * @return
     * Returns the item at the back of the deque.
     * If no such item exists, return `null`.
     */
    public T removeLast() {
        if (_size < _items.length / 4) {
            resize(_items.length / 2);
        }

        _nextBack = move(_nextBack, Side.LEFT);
        T item = _items[_nextBack];
        _items[_nextBack] = null;
        return item;
    }

    /**
     * Gets the item at the given index, where 0 is the front, 1 is the _next item,
     * and so force.
     * @param i the given index.
     * @return
     * Return the ith item of the deque.
     * If no such item exists, returns `null`.
     */
    public T get(int i) {
        if (i < 0 || i >= _size) {
            return null;
        }

        int index = (_nextFront + 1 + i + _items.length) % _items.length;
        return _items[index];
    }
}
