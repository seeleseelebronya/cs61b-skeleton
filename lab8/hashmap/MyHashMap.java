package hashmap;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 *  A hash table-backed Map implementation. Provides amortized constant time
 *  access to elements via get(), remove(), and put() in the best case.
 *
 *  Assumes null keys will never be inserted, and does not resize down upon remove().
 *  @author seeleseelebronya
 */
public class MyHashMap<K, V> implements Map61B<K, V> {
    public static final int DEFAULT_INITIAL_SIZE = 16;
    public static final double DEFAULT_LOAD_FACTOR = 0.75;

    /**
     * Protected helper class to store key/value pairs
     * The protected qualifier allows subclass access
     */
    protected class Node {
        K key;
        V value;

        Node(K k, V v) {
            key = k;
            value = v;
        }
    }

    /* Instance Variables */
    private Collection<Node>[] buckets;
    private int size;
    private double loadFactor;

    /** Constructors */
    public MyHashMap() {
        buckets = createTable(DEFAULT_INITIAL_SIZE);
        size = 0;
        loadFactor = DEFAULT_LOAD_FACTOR;
    }

    public MyHashMap(int initialSize) {
        buckets = createTable(DEFAULT_INITIAL_SIZE);
        size = 0;
        loadFactor = DEFAULT_LOAD_FACTOR;
    }

    /**
     * MyHashMap constructor that creates a backing array of initialSize.
     * The load factor (# items / # buckets) should always be <= loadFactor
     *
     * @param initialSize initial size of backing array
     * @param maxLoad maximum load factor
     */
    public MyHashMap(int initialSize, double maxLoad) {
        buckets = createTable(initialSize);
        size = 0;
        loadFactor = maxLoad;
    }

    /**
     * Returns a new node to be placed in a hash table bucket
     */
    private Node createNode(K key, V value) {
        return new Node(key, value);
    }

    /**
     * Returns a data structure to be a hash table bucket
     *
     * The only requirements of a hash table bucket are that we can:
     *  1. Insert items (`add` method)
     *  2. Remove items (`remove` method)
     *  3. Iterate through items (`iterator` method)
     *
     * Each of these methods is supported by java.util.Collection,
     * Most data structures in Java inherit from Collection, so we
     * can use almost any data structure as our buckets.
     *
     * Override this method to use different data structures as
     * the underlying bucket type
     *
     * BE SURE TO CALL THIS FACTORY METHOD INSTEAD OF CREATING YOUR
     * OWN BUCKET DATA STRUCTURES WITH THE NEW OPERATOR!
     */
    protected Collection<Node> createBucket() {
        return new HashSet<>();
    }

    /**
     * Returns a table to back our hash table. As per the comment
     * above, this table can be an array of Collection objects
     *
     * BE SURE TO CALL THIS FACTORY METHOD WHEN CREATING A TABLE SO
     * THAT ALL BUCKET TYPES ARE OF JAVA.UTIL.COLLECTION
     *
     * @param tableSize the size of the table to create
     */
    private Collection<Node>[] createTable(int tableSize) {
        Collection<Node>[] table = new Collection[tableSize];
        for (int i = 0; i < tableSize; i += 1) {
            table[i] = createBucket();
        }
        return table;
    }

    /**
     * Returns the position of the specified key.
     * (The module of key's hash code).
     */
    private int position(K key) {
        int length = buckets.length;
        return (key.hashCode() % length + length) % length;
    }

    /**
     * Resize the buckets with the given capacity.
     * @param capacity The new size of buckets.
     */
    private void resize(int capacity) {
        Collection<Node>[] newBuckets = createTable(capacity);
        for (Collection<Node> bucket : buckets) {
            for (Node node : bucket) {
                put(node, newBuckets);
            }
        }
        buckets = newBuckets;
    }

    /**
     * Put the specified node into the specified table (a.k.a. buckets).
     * @param node The specified node.
     * @param table The specified table.
     */
    private void put(Node node, Collection<Node>[] table) {
        table[position(node.key)].add(node);
    }

    /** Removes all of the mappings from this map. */
    @Override
    public void clear() {
        buckets = createTable(buckets.length);
        size = 0;
    }

    /** Returns true if this map contains a mapping for the specified key. */
    @Override
    public boolean containsKey(K key) {
        for (Node node : buckets[position(key)]) {
            if (node.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the value to which the specified key is mapped, or null if this
     * map contains no mapping for the key.
     */
    @Override
    public V get(K key) {
        for (Node node : buckets[position(key)]) {
            if (node.key.equals(key)) {
                return node.value;
            }
        }
        return null;
    }

    /** Returns the number of key-value mappings in this map. */
    @Override
    public int size() {
        return size;
    }

    /**
     * Associates the specified value with the specified key in this map.
     * If the map previously contained a mapping for the key,
     * the old value is replaced (the size will not be changed).
     * After associates the mapping the size will be incremented by 1.
     * @param key The specified key.
     * @param value The specified value.
     */
    @Override
    public void put(K key, V value) {
        if (size > buckets.length * loadFactor) {
            resize(size * 2);
        }

        for (Node node : buckets[position(key)]) {
            if (node.key.equals(key)) {
                node.value = value;
                return;
            }
        }

        Node newNode = createNode(key, value);
        put(newNode, buckets);
        size++;
    }

    /** Returns a Set view of the keys contained in this map. */
    @Override
    public Set<K> keySet() {
        Set<K> returnSet = new HashSet<>();
        for (K key : this) {
            returnSet.add(key);
        }
        return returnSet;
    }

    /**
     * Removes the mapping for the specified key from this map if present.
     * @param key The specified key.
     * @return The specified value of the key or null if the key is not
     * matched.
     */
    @Override
    public V remove(K key) {
        for (Node node : buckets[position(key)]) {
            if (node.key.equals(key)) {
                V value = node.value;
                buckets[position(key)].remove(node);
                return value;
            }
        }
        return null;
    }

    /**
     * Removes the entry for the specified key only if it is currently mapped to
     * the specified value.
     * @param key The specified key.
     * @param value The specified value.
     * @return The specified value of the key or null if the key is not
     * contained or the key is not currently mapped to the specified value.
     */
    @Override
    public V remove(K key, V value) {
        for (Node node : buckets[position(key)]) {
            if (node.key.equals(key)) {
                if (!node.value.equals(value)) {
                    break;
                }
                buckets[position(key)].remove(node);
                return value;
            }
        }
        return null;
    }

    @Override
    public Iterator<K> iterator() {
        return new MyHashMapIterator();
    }

    /** The iterator for keys in MyHashMap. */
    private class MyHashMapIterator implements Iterator<K> {
        int currentBucketIndex;
        Iterator<Node> nodeIterator;

        MyHashMapIterator() {
            currentBucketIndex = 0;
            nodeIterator = buckets[currentBucketIndex].iterator();
        }

        @Override
        public boolean hasNext() {
            if (nodeIterator.hasNext()) {
                return true;
            }

            currentBucketIndex++;
            if (currentBucketIndex >= buckets.length) {
                return false;
            }

            nodeIterator = buckets[currentBucketIndex].iterator();
            return hasNext();
        }

        @Override
        public K next() {
            return nodeIterator.next().key;
        }
    }
}
