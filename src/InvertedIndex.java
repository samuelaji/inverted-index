import java.util.HashMap;
import java.util.TreeSet;
import java.util.Map;

public class InvertedIndex {

    // HashMap sebagai dictionary
    // TreeSet untuk menyimpan ID dokumen
    private HashMap<String, TreeSet<Integer>> index;

    // Constructor
    public InvertedIndex() {
        index = new HashMap<>();
    }

    // Menambahkan kata dan ID dokumen
    public void addWord(String word, int documentId) {

        word = word.toLowerCase();

        // Jika kata belum ada, buat TreeSet baru
        if (!index.containsKey(word)) {
            index.put(word, new TreeSet<Integer>());
        }

        // Masukkan ID dokumen ke dalam TreeSet
        index.get(word).add(documentId);
    }

    // Menampilkan seluruh Inverted Index
    public void displayIndex() {

        System.out.println("=== INVERTED INDEX ===");

        for (Map.Entry<String, TreeSet<Integer>> entry
                : index.entrySet()) {

            System.out.println(
                entry.getKey() + " : " + entry.getValue()
            );
        }
    }

    // Mengambil daftar dokumen berdasarkan kata
    public TreeSet<Integer> searchWord(String word) {

        word = word.toLowerCase();

        if (index.containsKey(word)) {
            return new TreeSet<>(index.get(word));
        }

        return new TreeSet<Integer>();
    }
}
