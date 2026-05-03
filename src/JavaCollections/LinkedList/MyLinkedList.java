package JavaCollections.LinkedList;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<T> implements Iterable<T> {

    private static class Node<T> {
        T data;
        Node<T> prev;
        Node<T> next;

        public Node(T data, Node<T> prev, Node<T> next) {
            this.data = data;
            this.prev = prev;
            this.next = next;
        }
    }
    private Node<T> head = null;
    private Node<T> tail = null;
    private int size=0;

    //Fail-fast iterator
    private int modCount = 0;

    //all methods

    //In addFirst Case previous is always gonna be null
    public void addFirst(T obj){
        Node<T> newNode = new Node<>(obj, null, head);
        if(head != null){
            head.prev = newNode;
        }
        else{
            tail = newNode;
        }

        head = newNode;
        size++;
        modCount++;
    }

    //In addLast Case next is always gonna be null
    // and prev would be tail always
    public void addLast(T obj){
        Node<T> newNode = new Node<>(obj, tail, null);
        if(tail != null){
            tail.next = newNode;
        }
        else{
            head = newNode;
        }
        tail = newNode;
        size++;
        modCount++;
    }

    public T removeFirst(){
        if(head == null){
            throw new NoSuchElementException("List is empty");
        }
        T data = head.data;
        Node<T> next = head.next;
        head.next = null;
        head.data = null;

        head = next;

        if(head != null){
            head.prev=null;
        }
        else {
            tail = null; // if list had size 1
        }

        size--;
        modCount++;
        return data;
    }

    public T removeLast(){
        if(tail == null){
            throw new NoSuchElementException("List is empty");
        }
        T data = tail.data;
        Node<T> prev = tail.prev;

        tail.data = null;
        tail.prev = null;

        tail = prev;

        if(tail != null){
            prev.next = null;
        }
        else {
            head = null;
        }

        size--;
        modCount++;
        return data;
    }

    //get any index data
    public T getIndex(int index){
        return getNode(index).data;
    }

    private void checkIndex(int index){
        if(index < 0 || index >= size){
            throw new IndexOutOfBoundsException();
        }
    }


    private Node<T> getNode(int index) {
        checkIndex(index);

        if(index < (size >> 1)){
            Node<T> temp = head;
            for(int i=0; i < index; i++){
                temp = temp.next;
            }
            return temp;
        }
        else {
            Node<T> temp = tail;
            for(int i = size - 1; i > index ; i--){
                temp = temp.prev;
            }
            return temp;
        }
    }

    public void add(int index, T data) {
        //add at the end
        if(index == size) {
            addLast(data);
        }

        Node<T> target = getNode(index);
        Node<T> prev = target.prev;

        Node<T> newNode = new Node<>(data, prev, target);
        target.prev = newNode;

        if(prev != null){
            prev.next = newNode;
        }
        else{
            head = newNode;
        }

        size++;
        modCount++;
    }

    public T remove(int index) {
        Node<T> target = getNode(index);
        return unlink(target);
    }

    private T unlink(Node<T> target) {
        T data = target.data;
        Node<T> prev = target.prev;
        Node<T> next = target.next;

        if(prev != null){
            prev.next = next;
        }
        else {
            head = next;
        }

        if(next != null){
            next.prev = prev;
        }
        else{
            tail = prev;
        }

        target.data = null;
        target.next = null;
        target.prev = null;

        size--;
        modCount++;
        return data;

    }

    public int size() {
        return size;
    }


    //Fail-Fast
    @Override
    public Iterator<T> iterator() {
        return new MyIterator();
    }

    private class MyIterator implements Iterator<T> {
        private Node<T> current = head;
        private int expectedModCount = modCount;

        public boolean hasNext() {
            return current != null;
        }

        public T next() {
            if(expectedModCount != modCount){
                throw new ConcurrentModificationException();
            }

            if(current ==  null){
                throw new NoSuchElementException("List is empty");
            }

            T data = current.data;
            current = current.next;
            return data;
        }
    }

    public void print() {
        for(T t : this){
            System.out.print(t + " ");
        }
        System.out.println();
    }

}