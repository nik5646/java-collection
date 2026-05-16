package JavaCollections.ConcurrentHashMap;

import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

public class MyConcurrentHashMap<K, V> {
    static class Node<K, V> {
        final K key; // immutable
        final int hash; // immutable

        volatile V value; //thread visibility
        volatile Node<K, V> next; //thread visibility

        public Node(K key, int hash, V value, Node<K, V> next) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private volatile Node<K, V>[] buckets;

    //locks per bucket
    private final ReentrantLock[] locks;

    private volatile int size;
    private int capacity = 16;

    public MyConcurrentHashMap() {
        buckets = new Node[capacity];
        locks = new ReentrantLock[capacity];

        for(int i=0; i<capacity; i++) {
            locks[i] = new ReentrantLock();
        }
    }

    private int hash(K key) {
        int h = (key == null) ? 0 : key.hashCode();
        return h ^ (h >>> 16);
    }


// locking one bucket provides concurrent writes
    public void put(K key, V value) {
        int hash = hash(key);
        int index = (capacity-1) & hash;

        ReentrantLock lock = locks[index];

        lock.lock();

        try {
            Node<K, V> newNode = new Node<>(key, hash, value, null);
            Node<K, V> current = buckets[index];

            if(current == null){
                buckets[index] = newNode;
                size++;
                return;
            }

            while(true) {
                if(current.hash == hash && Objects.equals(current.key, key)) {
                    current.value = value;
                    return;
                }

                if(current.next == null) {
                    break;
                }

                current = current.next;
            }

            current.next = newNode;
            size++;
        }
        finally {
            lock.unlock();
        }
    }


    //lock free
    public V get(K key) {
        int hash = hash(key);
        int index = (capacity - 1) & hash;

        Node<K, V> current = buckets[index];
        while (current != null) {
            if (current.hash == hash &&
                    Objects.equals(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public V remove(K key) {
        int hash = hash(key);
        int index = (capacity - 1) & hash;
        ReentrantLock lock = locks[index];

        lock.lock();

        try {
            Node<K, V> current = buckets[index];
            Node<K, V> prev = null;

            while (current != null) {
                if (current.hash == hash &&
                        Objects.equals(current.key, key)) {

                    // remove head
                    if (prev == null) {
                        buckets[index] = current.next;
                    } else {
                        prev.next = current.next;
                    }
                    size--;

                    return current.value;
                }

                prev = current;
                current = current.next;
            }
            return null;

        } finally {
            lock.unlock();
        }
    }
}
