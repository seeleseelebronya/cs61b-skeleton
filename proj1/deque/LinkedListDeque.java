package deque;

import java.util.Iterator;

public class LinkedListDeque<T> implements Deque<T>, Iterable<T> {
    private final Node<T> _sentinel;
    private int _size;

    private static class Node<T> {
        T _item;
        Node<T> _prev;
        Node<T> _next;

        Node(T item) {
            _item = item;
            _prev = this;
            _next = this;
        }
    }

    /** Creates an empty linked list deque */
    public LinkedListDeque() {
        _sentinel = new Node<T>(null);
        _size = 0;
    }

    /**
     * A helper method for {@link #addFirst} and {@link #addLast}.
     * Adds an Item of type {@code T} after the given Node<T>.
     * After the new {@code Node<T>} is added, {@code _size} will plus 1.
     * @param item The item you want to add.
     * @param prev The {@code Node<T>} before the new {@code Node<T>}.
     */
    private void add(T item, Node<T> prev) {
        Node<T> next = prev._next;

        Node<T> newNode = new Node<T>(item);
        newNode._prev = prev;
        newNode._next = next;

        prev._next = newNode;
        next._prev = newNode;
        _size += 1;
    }

    /**
     * Adds an Item of type {@code T} to the front of the deque.
     * Assume that the item is not {@code null}.
     * @param item the item you want to add.
     */
    @Override
    public void addFirst(T item) {
        add(item, _sentinel);
    }

    /**
     * Adds an item of type {@code T} to the back of the deque.
     * Assume that the item is not {@code null}.
     * @param item the item you want to add.
     */
    @Override
    public void addLast(T item) {
        add(item, _sentinel._prev);
    }

    /**
     * Returns the number of items in the deque.
     * @return The number of items in the deque.
     */
    @Override
    public int size() {
        return _size;
    }

    /** Prints the items in the deque from first to last, separated by a space. */
    @Override
    public void printDeque() {
        for (Node<T> p = _sentinel._next; p._next != _sentinel; p = p._next) {
            System.out.print(p._item + " ");
        }
        System.out.println("\b");
    }

    /**
     * A helper method for {@link #removeFirst()} and {@link #removeLast()}.
     * Remove the parameter {@code Node<T>} from the deque.
     * If the {@code Node<T>} is removed success, {@code _size} will be subtracted by 1.
     * @param node The node you want to remove.
     * @return The item in the removed node.
     * If no node exist, returns {@code null}.
     */
    private T remove(Node<T> node) {
        if (_size == 0) {
            return null;
        }

        T item = node._item;
        node._next._prev = node._prev;
        node._prev._next = node._next;
        _size -= 1;
        return item;
    }

    /**
     * Removes and returns the first item of the deque.
     * @return The item at the front of the deque.
     * If no such item exist, returns {@code null}.
     */
    @Override
    public T removeFirst() {
        Node<T> first = _sentinel._next;
        return remove(first);
    }

    /**
     * Removes and returns the last item of the deque.
     * @return The item at the back of the deque.
     * If no such item exist, returns {@code null}.
     */
    @Override
    public T removeLast() {
        Node<T> last = _sentinel._prev;
        return remove(last);
    }

    /**
     * Get the item at the given index, where 0 is te front, 1 is the _next item,
     * and so forth.
     * @param index The given index.
     * @return The item at the given index.
     * If no such item exist, returns {@code null}.
     */
    @Override
    public T get(int index) {
        if (index < 0 || index >= _size) {
            return null;
        }

        Node<T> p = _sentinel._next;
        for (int i = 0; i < index; i += 1) {
            p = p._next;
        }
        return p._item;
    }

    /**
     * Same as {@link #get}, but uses recursion.
     * @param index the given index.
     * @return The item at the given index.
     * If no such item exist, returns {@code null}.
     */
    public T getRecursive(int index) {
        if (index < 0 || index >= _size) {
            return null;
        }
        return getNode(index)._item;
    }

    /**
     * A helper method for {@link #getRecursive}.
     * Get the ith {@code Node<T>} of the deque.
     * @param index The given index.
     * @return The ith {@code Node<T>} after sentinel.
     */
    private Node<T> getNode(int index) {
        if (index == 0) {
            return _sentinel._next;
        }
        return getNode(index - 1)._next;
    }

    /**
     * Returns an iterator of the LinkedListDeque.
     * @return Iterator of the LinkedListDeque.
     */
    @Override
    public Iterator<T> iterator() {
        return new LinkedListIterator();
    }

    private class LinkedListIterator implements Iterator<T> {
        Node<T> _seer;

        LinkedListIterator() {
            _seer = _sentinel._next;
        }

        /**
         * Returns if it has next item.
         * @return {@code true}if it has next item, otherwise {@code false}.
         */
        @Override
        public boolean hasNext() {
            return _seer != _sentinel;
        }

        /**
         * Returns the current item and move to the next {@code Node<T>}
         * @return The current item.
         */
        @Override
        public T next() {
            T returnItem = _seer._item;
            _seer = _seer._next;
            return returnItem;
        }
    }

    /**
     * Returns whether or not the parameter {@code o} is equal to the Deque.
     * @param o Another Deque you want to compare to.
     * @return  Whether or not the parameter {@code o} is equal to the Deque.
     * {@code o} is considered equal if it is a Deque and if it contains the same contents
     * (as governed by the generic {@code T}’s equals method) in the same order.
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
            Node<T> current = _sentinel._next;
            for (int i = 0; i < this.size(); i += 1) {
                if (!current._item.equals(d.get(i))) {
                    return false;
                }
                current = current._next;
            }
        }
        return true;
    }
}
