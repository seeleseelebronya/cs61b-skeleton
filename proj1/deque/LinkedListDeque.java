package deque;

public class LinkedListDeque<T> {
    private Node sentinel;
    private int size;

    public class Node {
        public T item;
        public Node prev;
        public Node next;

        public Node(T item) {
            this.item = item;
            prev = this;
            next = this;
        }
    }

    /** Creates an empty linked list deque */
    public LinkedListDeque() {
        sentinel = new Node(null);
        size = 0;
    }

    /**
     * Adds an Item of type `T` to the front of the deque.
     * Assume that the item is not null.
     */
    public void addFirst(T item) {
        Node newNode = new Node(item);
        newNode.prev = sentinel;
        newNode.next = sentinel.next;

        sentinel.next.prev = newNode;
        sentinel.next = newNode;
        size += 1;
    }

    /**
     * Adds an item of type `T` to the back of the deque.
     * Assume that the item is not null.
     */
    public void addLast(T item) {
        Node newNode = new Node(item);
        newNode.prev = sentinel.prev;
        newNode.next = sentinel;

        sentinel.prev.next = newNode;
        sentinel.prev = newNode;
        size += 1;
    }

    /** Returns `true` if deque is empty, `false` otherwise. */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Returns the number of items in the deque */
    public int size() {
        return size;
    }

    /** Prints the items in the deque from first to last, separated by a space. */
    public void printDeque() {
        for (Node p = sentinel.next; p.next != sentinel; p = p.next) {
            System.out.print(p.item + " ");
        }
        System.out.println("\b");
    }

    /** Remove the Node from the deque */
    private void remove(Node node) {
        node.next.prev = node.prev;
        node.prev.next = node.next;
    }

    /**
     * Removes and returns the item at the front of the deque.
     * If no such item exist, returns `null`.
     */
    public T removeFirst() {
        Node first = sentinel.next;
        T item = first.item;

        this.remove(first);
        return item;
    }

    /**
     * Removes and returns the item at the back of the deque.
     * If no such item exist, returns `null`.
     */
    public T removeLast() {
        Node last = sentinel.prev;
        T item = last.item;

        this.remove(last);
        return item;
    }

    /**
     * Get the item at the given index, where 0 is te front, 1 is the next item,
     * and so forth.
     * If no such item exist, returns `null`.
     */
    public T get(int index) {
       if (index < 0 || index >= size) {
           return null;
       }

       Node p = sentinel.next;
       for (int i = 0; i < index; i += 1) {
           p = p.next;
       }
       return p.item;
    }

    /** Same as `get`, but uses recursion */
    public T getRecursive(int index) {
        return getNode(index).item;
    }

    /** Get the ith Node of the deque */
    private Node getNode(int index) {
        if (index == 0) {
            return sentinel.next;
        }
        return getNode(index - 1).next;
    }
}
