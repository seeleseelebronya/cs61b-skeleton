package deque;

import java.util.Iterator;

public class ArrayDeque<T> implements Iterable<T> {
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
                break;
        }
        return pointer;
    }

    /**
     * Add an item of type `T` at the given index.
     * Assume the given index is not out of index.
     * After the item is added, the `_size` will plus 1.
     * @param index the given index.
     */
    private void add(T item, int index) {
        _items[index] = item;
        _size += 1;
    }

    /**
     * Adds an item of type `T` to the front of the deque.
     * Assume that the item is not `null`.
     * If the array is fulled, the array will be resized.
     * @param item the item you want to add.
     */
    public void addFirst(T item) {
        if (_size >= _items.length) {
            resize(_size * 2);
        }

        add(item, _nextFront);
        _nextFront = move(_nextFront, Side.LEFT);
    }

    /**
     * Adds an item of type `T` to the back of the deque
     * Assume that the item is not `null`.
     * If the array is fulled, the array will be resized.
     * @param item the item you want to add.
     */
    public void addLast(T item) {
        if (_size >= _items.length) {
            resize(_size * 2);
        }

        add(item, _nextBack);
        _nextBack = move(_nextBack, Side.RIGHT);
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
            System.out.print(get(i) + " ");
        }
        System.out.println("\b");
    }

    /**
     * Removes and returns the item at the given index.
     * Assume that the given index is not out of index.
     * @param index the given index.
     * @return Returns the item at the given index.
     * If no such item exists, return `null`.
     */
    private T remove(int index) {
        T item = _items[index];
        _items[index] = null;
        _size -= 1;
        return item;
    }

    /**
     * Removes and returns the item that at the front of the deque.
     * If the item is removed success, `_size` will be subtracted by 1.
     * If the count of used boxes over the count of all boxes less than 0.25,
     * the array will be shrunk.
     * @return
     * Returns the item at the front of the deque.
     * If no such item exists, return `null`.
     */
    public T removeFirst() {
        if (_size == 0) {
            return null;
        }

        if (_size < _items.length / 4 && _size > 4) {
            resize(_items.length / 2);
        }

        _nextFront = move(_nextFront, Side.RIGHT);
        return remove(_nextFront);
    }

    /**
     * Removes and returns the item that at the back of the deque.
     * If the item is removed success, `_size` will be subtracted by 1.
     * If the count of used boxes over the count of all boxes less than 0.25,
     * the array will be shrunk.
     * @return
     * Returns the item at the back of the deque.
     * If no such item exists, return `null`.
     */
    public T removeLast() {
        if (_size == 0) {
            return null;
        }

        if (_size < _items.length / 4 && _size > 4) {
            resize(_items.length / 2);
        }

        _nextBack = move(_nextBack, Side.LEFT);
        return remove(_nextBack);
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

    /**
     * @return Returns the `Iterator` of the ArrayDeque.
     */
    public Iterator<T> iterator() {
        return new ArrayDequeIterator();
    }

    private class ArrayDequeIterator implements Iterator<T> {
        private int _wizPos = 0;

        public ArrayDequeIterator() {
            _wizPos = 0;
        }

        /**
         * @return Returns `true` if it has next element, otherwise false.
         */
        @Override
        public boolean hasNext() {
            return _wizPos < _size;
        }

        /**
         * Returns the element in this position and move to the next position.
         * @return Returns the element in this position.
         */
        @Override
        public T next() {
            T returnItem = get(_wizPos);
            _wizPos += 1;
            return returnItem;
        }
    }
}
