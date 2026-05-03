package JavaCollections.LinkedList;

public class Main {
    public static void main() {
        MyLinkedList<Integer> list = new MyLinkedList<>();

        list.addFirst(1);
        list.addLast(2);

//        list.print();
        System.out.println(list.getIndex(1));
    }
}
