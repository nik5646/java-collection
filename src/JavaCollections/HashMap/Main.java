package JavaCollections.HashMap;

import java.util.Iterator;

public class Main {
    static void main() {
        MyHashMap<String, String> map = new MyHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");

        for (MyHashMap.Entry<String, String> e : map) {
            System.out.println(e.key + "->" + e.value);
        }

        Iterator<MyHashMap.Entry<String, String>> iterator = map.iterator();

        while (iterator.hasNext()) {
            MyHashMap.Entry<String, String> e = iterator.next();
            System.out.println(e.key + "->" + e.value);
        }
    }
}
