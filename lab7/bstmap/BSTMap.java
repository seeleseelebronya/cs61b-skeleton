package bstmap;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;

public class BSTMap<K extends Comparable<K>, V> implements Map61B<K, V> {
    private BSTNode<K, V> _root;
    private int _size;

    private static class BSTNode<K, V> {
        K _key;
        V _value;
        BSTNode<K, V> _left;
        BSTNode<K, V> _right;

        BSTNode(K key, V value, BSTNode<K, V> left, BSTNode<K, V> right) {
            _key = key;
            _value = value;
            _left = left;
            _right = right;
        }
    }

    public BSTMap() {
        _root = null;
        _size = 0;
    }

    /** Removes all of the mappings from this map. */
    @Override
    public void clear() {
        _root = null;
        _size = 0;
    }

    /**
     * Returns true if this map contains a mapping for the specified
     * {@code key}, otherwise false.
     * @param key The specified key.
     */
    @Override
    public boolean containsKey(K key) {
        return containsKey(_root, key);
    }

    /**
     * Get the specified value of the specified key.
     * @param key The given key.
     * @return The value to which the specified {@code key} is mapped,
     * or {@code null} if this map contains no mapping for the key.
     */
    @Override
    public V get(K key) {
        return get(_root, key);
    }

    /** Returns the size of the map. */
    @Override
    public int size() {
        return _size;
    }

    /**
     * Associates the specified key and value into the map.
     * If the key is already contained, the value will be overridden by the
     * given value.
     * @param key The specified key.
     * @param value The specified value.
     */
    @Override
    public void put(K key, V value) {
        _root = put(_root, key, value);
    }

    /** Returns a {@code Set} view of keys contains in this map. */
    @Override
    public Set<K> keySet() {
        Set<K> returnSet = new HashSet<>();
        addKeys(returnSet, _root);
        return returnSet;
    }

    /**
     * Removes the mapping for the specified {@code key} from the map if
     * present.
     * @param key The specified key.
     * @return The specified value of the specified {@code key}. If the key is
     * not contained, returns {@code null}.
     */
    @Override
    public V remove(K key) {
        V value = get(key);
        if (value == null) {
            return null;
        }

        _root = remove(_root, key);
        _size -= 1;
        return value;
    }

    /**
     * Removes the entry for the specified key only if it is currently mapped
     * to the specified value.
     * @param key The specified key.
     * @param value The specified value.
     * @return The specified value of the specified {@code key} or {@code null}
     * if the {@code key} is not contained or the value of {@code key} is not
     * matched to the specified {@value}.
     */
    @Override
    public V remove(K key, V value) {
        if (value != get(key)) {
            return null;
        }

        _root = remove(_root, key);
        _size -= 1;
        return value;
    }

    @Override
    public Iterator<K> iterator() {
        return new BSTMapIterator();
    }

    /* ---------------------- Private methods ---------------------- */

    /**
     * Helper method for {@link #containsKey(Comparable)} to find the
     * specified {@code key} in subtree recursively.
     * @param <K> The {@link Comparable} key type.
     * @param <V> The value type.
     * @param node The specified node of the BST map.
     * @param key The specified key.
     * @return True if the {@code map} contains a mapping for the specified
     * {@code key}, otherwise false.
     */
    private static <K extends Comparable<K>, V>
            boolean containsKey(BSTNode<K, V> node, K key) {
        if (node == null) {
            return false;
        }

        if (key.compareTo(node._key) == 0) {
            return true;
        } else if (key.compareTo(node._key) < 0) {
            return containsKey(node._left, key);
        } else {
            return containsKey(node._right, key);
        }
    }


    /**
     * Helper method for {@link #get(Comparable)}. Get the specified value of
     * the specified key.
     * @param <K> The {@link Comparable} key type.
     * @param <V> The value type.
     * @param node The specified node of the BST map.
     * @param key The specified key.
     * @return The value to which the specified {@code key} is mapped,
     * or {@code null} if this map contains no mapping for the key.
     */
    private static <K extends Comparable<K>, V>
            V get(BSTNode<K, V> node, K key) {
        if (node == null) {
            return null;
        }

        if (key.compareTo(node._key) == 0) {
            return node._value;
        } else if (key.compareTo(node._key) < 0) {
            return get(node._left, key);
        } else {
            return get(node._right, key);
        }
    }

    /**
     * Helper method for {@link #put(Comparable, Object)}.
     * Associates the specified key and value into the map.
     * If the key is already contained, the value will be overridden by the
     * given value.
     * @param node The specified node of BST map.
     * @param key The specified key.
     * @param value The specified value.
     */
    private BSTNode<K, V> put(BSTNode<K, V> node, K key, V value) {
        if (node == null) {
            _size += 1;
            return new BSTNode<>(key, value, null, null);
        }

        if (key.compareTo(node._key) == 0) {
            node._value = value;
        } else if (key.compareTo(node._key) < 0) {
            node._left = put(node._left, key, value);
        } else {
            node._right = put(node._right, key, value);
        }
        return node;
    }

    /**
     * Helper method for {@link #keySet()}.
     * Add all keys in specified node and it's subnodes to the given set.
     * @param <K> The type of key.
     * @param <V> The type of value.
     * @param set The given set.
     * @param node The specified node.
     */
    private static <K, V> void addKeys(Set<K> set, BSTNode<K, V> node) {
        if (node == null) {
            return;
        }

        set.add(node._key);
        addKeys(set, node._left);
        addKeys(set, node._right);
    }

    /**
     * Helper method for {@link #remove(Comparable)} and
     * {@link #remove(Comparable, Object)}.
     * Removes the mapping for the specified {@code key} from the
     * {@code node} if present.
     * @param <K> The type of key.
     * @param <V> The type of value.
     * @param node The specified node.
     * @param key The specified key.
     * @return The updated {@code node}, where the (sub)node has the specified
     * {@code key} is deleted.
     * If the specified {@code node} is {@code null}, returns {@code null}.
     * If the {@code key} is not matched, nothing will be changed.
     */
    private static <K extends Comparable<K>, V>
            BSTNode<K, V> remove(BSTNode<K, V> node, K key) {
        if (node == null) {
            return null;
        }

        if (key.compareTo(node._key) < 0) {
            node._left =  remove(node._left, key);
        } else if (key.compareTo(node._key) > 0) {
            node._right = remove(node._right, key);
        } else {
            if (node._left == null) {
                return node._right;
            }
            if (node._right == null) {
                return node._left;
            }

            BSTNode<K, V> min = findMin(node._right);
            node._right = removeMin(node._right);
            min._left = node._left;
            min._right = node._right;
            node = min;
        }
        return node;
    }

    /**
     * Find the node has the minimum {@code key} in the specified {@code node}
     * and it's subnodes.
     * @param <K> The type of key.
     * @param <V> The type of value.
     * @param node The specified node.
     * @return The node has the min {@code key}.
     */
    private static <K, V> BSTNode<K, V> findMin(BSTNode<K, V> node) {
        if (node._left == null) {
            return node;
        }
        return findMin(node._left);
    }

    /**
     * Find and remove the node has the minimum {@code key} in the specified
     * {@code node} and it's subnodes.
     * @param <K> The type of key.
     * @param <V> The type of value.
     * @param node The specified node.
     * @return The updated {@code node}, which's minimum (sub)node is removed.
     */
    private static <K, V> BSTNode<K, V> removeMin(BSTNode<K, V> node) {
        if (node._left == null) {
            return node._right;
        }
        return removeMin(node._left);
    }

    /** Iterate {@code key}s in BSTMap from small to big. */
    private class BSTMapIterator implements Iterator<K> {
        BSTNode<K, V> _current;
        LinkedList<BSTNode<K, V>> _nodeStack;

        BSTMapIterator() {
            _nodeStack = new LinkedList<>();
            pushLeft(_root);
            _current = pop();
        }

        @Override
        public boolean hasNext() {
            return _current == null;
        }

        @Override
        public K next() {
            pushLeft(_current._right);
            BSTNode<K, V> tmp = _current;
            _current = pop();
            return tmp._key;
        }

        /**
         * Push nodes at left side of the specified node recursively.
         * @param node The specified node.
         */
        private void pushLeft(BSTNode<K, V> node) {
            if (node == null) {
                return;
            }

            _nodeStack.push(node);
            pushLeft(node._left);
        }

        /**
         * Pops an element (removes the first item) in the node stack.
         * @return The popped element in the node stack.
         * If there is no element in the node stack, returns null.
         */
        private BSTNode<K, V> pop() {
            if (_nodeStack.isEmpty()) {
                return null;
            }
            return _nodeStack.pop();
        }
    }
}
