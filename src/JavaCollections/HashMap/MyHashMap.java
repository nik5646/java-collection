package JavaCollections.HashMap;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyHashMap<K, V> implements Iterable<MyHashMap.Entry<K, V>> {

    //Entry Node
    static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;
        final int hash;

        public Entry(K key, V value, int hash, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
            this.hash = hash;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;
    private int capacity;
    private final float loadFactor = 0.75f;
    private int threshold;

    //Fail fast
    private int modCount;


    //constructor
    public MyHashMap() {
       capacity = 16;
       buckets = new Entry[capacity];
       threshold = (int) (capacity*loadFactor);
    }

    private int hash(K key) {
       int h = (key == null) ? 0 : key.hashCode();
       return h ^ (h >>> 16); //spread bits to avoid collision and better distribution
    }

    public void put(K key, V value) {
        int hash = hash(key);
        int index = (capacity-1) & hash;

        Entry<K, V> head = buckets[index];

        if(head == null){
            buckets[index] = new Entry<>(key, value, hash, null);
        }
        else {
            Entry<K, V> current = head;

            while(true){
                if(Objects.equals(current.key, key)) {
                    current.value = value;
                    return;
                }

                if(current.next == null){
                    break;
                }
                current = current.next;
            }

            current.next = new Entry<>(key, value, hash, null);
        }

        size++;
        modCount++;

        if(size > threshold) {
            resize();
        }

    }

    public V get(K key){
        int hash = hash(key);
        int index = (capacity-1) & hash;

        Entry<K, V> current = buckets[index];

        while(current != null) {
            if(current.hash == hash && Objects.equals(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }

        return null;
    }

    public V remove(K key){
        int hash = hash(key);
        int index = (capacity-1) & hash;

        Entry<K, V> current = buckets[index];
        Entry<K, V> prev = null;

        while(current != null){
            if(current.hash == hash && Objects.equals(current.key, key)) {
                if(prev == null){
                    buckets[index] = current.next;
                }
                else {
                    prev.next = current.next;
                }
                size--;
                modCount++;
                return current.value;
            }

            prev = current;
            current = current.next;
        }
      return null;
    }

    //Java 7 logic not thread safe
    private void resize() {
        int newCapacity = capacity * 2;
        Entry<K, V>[] newbuckets = new Entry[newCapacity];

        for (int i = 0; i < capacity; i++) {
            Entry<K, V> current = buckets[i];

            while (current != null) {
                Entry<K, V> next = current.next;

                int newIndex = (newCapacity - 1) & current.hash;

                // insert at head (re-hash)
                current.next = newbuckets[newIndex];
                newbuckets[newIndex] = current;

                current = next;
            }
        }

        buckets = newbuckets;
        capacity = newCapacity;
        threshold = (int) (capacity * loadFactor);
    }

    public int size() {
        return size;
    }

    @Override
    public Iterator<Entry<K, V>> iterator() {
        return new MyIterator();
    }

    private class MyIterator implements Iterator<Entry<K, V>> {

        private int bucketIndex = 0;
        private Entry<K, V> current = null;
        private int expectedModCount = modCount;

        public boolean hasNext() {
            if (current != null && current.next != null) {
                return true;
            }

            while (bucketIndex < capacity) {
                if (buckets[bucketIndex] != null) {
                    return true;
                }
                bucketIndex++;
            }
            return false;
        }

        public Entry<K, V> next() {
            if (expectedModCount != modCount)
                throw new ConcurrentModificationException();

            if (current != null && current.next != null) {
                current = current.next;
                return current;
            }

            while (bucketIndex < capacity) {
                if (buckets[bucketIndex] != null) {
                    current = buckets[bucketIndex++];
                    return current;
                }
                bucketIndex++;
            }

            throw new NoSuchElementException();
        }
    }

}
