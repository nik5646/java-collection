package JavaCollections.ConcurrentHashMap;


/*

implementing a simplified ConcurrentHashMap teaches:

CAS
Bucket-level locking
Volatile visibility
Thread-safe resizing concepts
Concurrent reads/writes
🔷 🟢 1. Design Goals

ConcurrentHashMap achieves thread safety using fine-grained locking and lock-free reads.
Reads are mostly lock-free using volatile visibility, while writes synchronize only specific buckets,
allowing multiple threads to update different buckets concurrently

We want:

✅ Thread-safe reads
✅ Concurrent writes
✅ Better than Hashtable
✅ Bucket-level locking
✅ Fail-safe concurrent behavior

In this example we have not implemented CAS , its just simple implementation demonstrating lock free reads and bucket level locking for writes
 */
public class Main {
    static void main() {
        MyConcurrentHashMap<String, String> map = new MyConcurrentHashMap<>();

        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");

        System.out.println(
                map.get("B")
        );

        map.remove("B");
    }
}
