public class TestInvertedIndex {

    public static void main(String[] args) {

        InvertedIndex invertedIndex = new InvertedIndex();

        invertedIndex.addWord("java", 1);
        invertedIndex.addWord("program", 1);

        invertedIndex.addWord("java", 2);
        invertedIndex.addWord("database", 2);

        invertedIndex.addWord("program", 3);

        invertedIndex.displayIndex();

        System.out.println("\n=== HASIL PENCARIAN ===");
        System.out.println("Keyword: java");
        System.out.println(
            "Dokumen ditemukan: "
            + invertedIndex.searchWord("java")
        );
    }
}