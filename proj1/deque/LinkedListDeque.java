package deque;

public class LinkedListDeque<T> {
    private Node _sentinel;
    private int _size;

    public class Node {
        public T _item;
        public Node _prev;
        public Node _next;

        public Node(T item) {
            _item = item;
            _prev = this;
            _next = this;
        }
    }

    /** Creates an empty linked list deque */
    public LinkedListDeque() {
        _sentinel = new Node(null);
        _size = 0;
    }

    /**
     * Adds an Item of type `T` to the front of the deque.
     * Assume that the item is not null.
     * @param item the item you want to add.
     */
    public void addFirst(T item) {
        Node newNode = new Node(item);
        newNode._prev = _sentinel;
        newNode._next = _sentinel._next;

        _sentinel._next._prev = newNode;
        _sentinel._next = newNode;
        _size += 1;
    }

    /**
     * Adds an item of type `T` to the back of the deque.
     * Assume that the item is not null.
     * @param item the item you want to add.
     */
    public void addLast(T item) {
        Node newNode = new Node(item);
        newNode._prev = _sentinel._prev;
        newNode._next = _sentinel;

        _sentinel._prev._next = newNode;
        _sentinel._prev = newNode;
        _size += 1;
    }

    /**
     * @return Returns `true` if deque is empty, `false` otherwise.
     */
    public boolean isEmpty() {
        return _size == 0;
    }

    /**
     * @return Returns the number of items in the deque
     */
    public int size() {
        return _size;
    }

    /** Prints the items in the deque from first to last, separated by a space. */
    public void printDeque() {
        for (Node p = _sentinel._next; p._next != _sentinel; p = p._next) {
            System.out.print(p._item + " ");
        }
        System.out.println("\b");
    }

    /**
     * Remove the Node from the deque.
     * @param node The node you want to remove.
     */
    private void remove(Node node) {
        node._next._prev = node._prev;
        node._prev._next = node._next;
    }

    /**
     * @return
     * Removes and returns the item at the front of the deque.
     * If no such item exist, returns `null`.
     */
    public T removeFirst() {
        Node first = _sentinel._next;
        T item = first._item;

        this.remove(first);
        return item;
    }

    /**
     * @return
     * Removes and returns the item at the back of the deque.
     * If no such item exist, returns `null`.
     */
    public T removeLast() {
        Node last = _sentinel._prev;
        T item = last._item;

        this.remove(last);
        return item;
    }

    /**
     * Get the item at the given index, where 0 is te front, 1 is the _next item,
     * and so forth.
     * @param index the given index.
     * @return Returns the item at the given index.
     * If no such item exist, returns `null`.
     */
    public T get(int index) {
       if (index < 0 || index >= _size) {
           return null;
       }

       Node p = _sentinel._next;
       for (int i = 0; i < index; i += 1) {
           p = p._next;
       }
       return p._item;
    }

    /**
     * Same as `get`, but uses recursion.
     * @param index the given index.
     * @return Returns the item at the given index.
     * If no such item exist, returns `null`.
     */
    public T getRecursive(int index) {
        if (index < 0 || index >= _size) {
            return null;
        }
        return getNode(index)._item;
    }

    /**
     * Get the ith Node of the deque.
     * @param index the given index.
     * @return Returns the ith Node after sentinel.
     */
    private Node getNode(int index) {
        if (index == 0) {
            return _sentinel._next;
        }
        return getNode(index - 1)._next;
    }
}
