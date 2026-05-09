package JavaCollections.LinkedHashMap;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedHashMap<K, V> implements Iterable<MyLinkedHashMap.Entry<K, V>> {

    static class Entry<K, V> {
        final K key;
        V value;
        final int hash;

        //HashMap chaining
        Entry<K,V> next;

        //Doubly linked list for maintaining insertion order
        Entry<K, V> after;
        Entry<K, V> before;

        public Entry(K key, V value, int hash, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;
    private int capacity = 16;

    //Doubly linked list head and tail
    private Entry<K, V> head;
    private Entry<K, V> tail;

    private int modCount;

    public MyLinkedHashMap() {
        buckets = new Entry[capacity];
    }

    private int hash(K key) {
        int h = (key == null) ? 0 : key.hashCode();
        return h ^ (h >>> 16);
    }

    public void put(K key, V value) {
        int hash = hash(key);
        int index = (capacity-1) & hash;

        Entry<K, V> current = buckets[index];
        Entry<K, V> newNode = new Entry<>(key, value, hash, null);

        if (current==null) {
            buckets[index] = newNode;
            //link at the last of linked list
            linkLast(newNode);
        }
        else {
            while(true) {
                if (Objects.equals(current.key, key)){
                    current.value = value;
                    return;
                }

                if(current.next == null){
                    break;
                }

                current = current.next;
            }

            current.next = newNode;

            //add to doubly linked list
            linkLast(newNode);
        }

        size++;
        modCount++;

    }

    public V get(K key) {
        int hash = hash(key);
        int index = (capacity-1) & hash;

        Entry<K, V> current = buckets[index];

        while (current != null){

            if(current.hash == hash && Objects.equals(current.key, key)) {
                return current.value;
            }

            current = current.next;
        }

        return null;
    }

    public V remove(K key) {
        int hash = hash(key);
        int index = (capacity - 1) & hash;

        Entry<K, V> current = buckets[index];
        Entry<K, V> prev = null;

        while(current != null) {
            if(current.hash == hash && Objects.equals(current.key, key)) {
                if(prev == null) {
                    buckets[index] = current.next;
                }

                else {
                    prev.next = current.next;
                }
                
                unlink(current);
                size--;
                modCount++;

                return current.value;
            }

            prev = current;
            current = current.next;
        }

        return  null;
    }

    private void linkLast(Entry<K,V> newNode) {
       Entry<K, V> last = tail;
       tail = newNode;

       if(last == null) {
           head = newNode;
       }
       else{
           last.after = newNode;
           newNode.before = last;
       }
    }

    private void unlink(Entry<K,V> current) {
        Entry<K, V> before = current.before;
        Entry<K, V> after = current.after;

        if(before == null){
            head = after;
        }
        else {
            before.after = after;
        }

        if(after == null){
            tail = before;
        }

        else {
            after.before = before;
        }

        current.before = null;
        current.after = null;
    }

    public void print() {
        Entry<K, V> current = head;

        while(current != null) {
            System.out.println(current.key + "->" + current.value);
            current = current.after;
        }
    }

    @Override
    public Iterator<Entry<K, V>> iterator() {
        return new MyIterator();
    }

    private class MyIterator
            implements Iterator<Entry<K, V>> {

        Entry<K, V> current = head;
        int expectedModCount = modCount;

        public boolean hasNext() {
            return current != null;
        }

        public Entry<K, V> next() {

            if (expectedModCount != modCount)
                throw new ConcurrentModificationException();

            if (current == null)
                throw new NoSuchElementException();

            Entry<K, V> temp = current;
            current = current.after;

            return temp;
        }
    }

}
