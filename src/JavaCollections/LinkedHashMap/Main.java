package JavaCollections.LinkedHashMap;

import java.util.Iterator;

public class Main {
    static void main() {
        MyLinkedHashMap linkedHashMap = new MyLinkedHashMap<>();
        linkedHashMap.put("first", "1");
        linkedHashMap.put("second", "2");
        linkedHashMap.put("third", "3");

        linkedHashMap.print();

        Iterator<MyLinkedHashMap.Entry<String, String>> iterator = linkedHashMap.iterator();

        while (iterator.hasNext()) {
            MyLinkedHashMap.Entry<String, String> entry = iterator.next();
            System.out.println(entry.key + "->" + entry.value);
        }
    }
}
