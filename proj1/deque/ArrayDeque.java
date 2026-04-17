package deque;

import java.util.Iterator;

public class ArrayDeque<T> implements Deque<T>, Iterable<T> {
    private static final int INIT_MAX_SIZE = 100;

    private T[] _items;
    private int _size;
    private int _nextFront;
    private int _nextBack;

    private enum Side { LEFT, RIGHT }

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
            default:
                throw new IllegalArgumentException("Unexpected side value: " + side);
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
    @Override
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
    @Override
    public void addLast(T item) {
        if (_size >= _items.length) {
            resize(_size * 2);
        }

        add(item, _nextBack);
        _nextBack = move(_nextBack, Side.RIGHT);
    }

    /**
     * Returns the number of items in the deque.
     * @return Returns the number of items in the deque.
     */
    @Override
    public int size() {
        return _size;
    }

    /** Prints the items in the deque from first to last, separated by a space. */
    @Override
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
    @Override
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
    @Override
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
    @Override
    public T get(int i) {
        if (i < 0 || i >= _size) {
            return null;
        }

        int index = (_nextFront + 1 + i + _items.length) % _items.length;
        return _items[index];
    }

    /**
     * Returns an `Iterator` of the ArrayDeque.
     * @return Returns an `Iterator` of the ArrayDeque.
     */
    @Override
    public Iterator<T> iterator() {
        return new ArrayDequeIterator();
    }

    private class ArrayDequeIterator implements Iterator<T> {
        private int _wizPos = 0;

        public ArrayDequeIterator() {
            _wizPos = 0;
        }

        /**
         * Returns if `this` has next item.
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

    /**
     * Returns if the parameter o is equal to the Deque.
     * @param o Another Deque you want to compare to.
     * @return  Returns whether or not the parameter o is equal to the Deque.
     * o is considered equal if it is a Deque and if it contains the same contents
     * (as governed by the generic T’s equals method) in the same order.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null) {
            return false;
        }

        if (!(o instanceof Deque)) {
            return false;
        }

        Deque<?> d = (Deque<?>) o;
        if (this.size() != d.size()) {
            return false;
        }

        if (d instanceof Iterable) {
            // Try to use Iterator to improve efficiency (O(n)).
            Iterator<T> iterator1 = this.iterator();
            Iterator<T> iterator2 = ((Iterable) d).iterator();
            while (iterator1.hasNext()) {
                T item1 = iterator1.next();
                T item2 = iterator2.next();
                if (!item1.equals(item2)) {
                    return false;
                }
            }
        } else {
            // Fallback to get(i) method for d, but it maybe not effective (O(n^2)).
            for (int i = 0; i < this.size(); i += 1) {
                if (!this.get(i).equals(d.get(i))) {
                    return false;
                }
            }
        }
        return true;
    }
}
