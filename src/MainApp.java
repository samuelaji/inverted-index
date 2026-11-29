import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class MainApp {

    private static final String FOLDER_DOKUMEN = "dokumen";

    public static void main(String[] args) {
        InvertedIndex invertedIndex = new InvertedIndex();

        try {
            Map<String, List<String>> documents = PreprocessingDokumen.loadDocuments(FOLDER_DOKUMEN);
            if (documents.isEmpty()) {
                System.out.println("Dokumen tidak ditemukan pada folder: " + FOLDER_DOKUMEN);
                return;
            }
            invertedIndex.buildIndex(documents);
        } catch (IOException e) {
            System.err.println("Gagal memuat dokumen: " + e.getMessage());
            return;
        }

        System.out.println("Sistem Pemerolehan Informasi (Inverted Index)");
        System.out.println("Jumlah Dokumen : " + invertedIndex.getDocumentCount());
        System.out.println("Jumlah Term    : " + invertedIndex.getVocabularySize());
        System.out.println("Stopword       : " + PreprocessingDokumen.getStopWordCount());
        System.out.println("Stemmer        : " + (PreprocessingDokumen.isStemmerReady() ? "IndonesianStemmer" : "Tidak aktif"));

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\nMenu");
                System.out.println("1. Pencarian Dokumen");
                System.out.println("2. Cek Posting List");
                System.out.println("3. Sampel Inverted Index");
                System.out.println("0. Keluar");
                System.out.print("Pilih: ");

                String pilihan = scanner.nextLine().trim();
                switch (pilihan) {
                    case "1":
                        jalankanPencarian(scanner, invertedIndex);
                        break;
                    case "2":
                        cekTerm(scanner, invertedIndex);
                        break;
                    case "3":
                        tampilkanSampel(invertedIndex);
                        break;
                    case "0":
                        System.out.println("Selesai.");
                        return;
                    default:
                        System.out.println("Menu tidak valid.");
                }
            }
        }
    }

    private static void jalankanPencarian(Scanner scanner, InvertedIndex index) {
        System.out.print("\nKeyword: ");
        String rawQuery = scanner.nextLine();

        List<String> queryTerms = PreprocessingDokumen.cleanAndTokenize(rawQuery);
        if (queryTerms.isEmpty()) {
            System.out.println("Tidak ada term valid pada query.");
            return;
        }

        List<String> uniqueTerms = new ArrayList<>(new LinkedHashSet<>(queryTerms));
        System.out.println("Term: " + uniqueTerms);

        if (uniqueTerms.size() == 1) {
            Set<String> hasil = index.searchSingleKeyword(uniqueTerms.get(0));
            tampilkanHasil("Hasil (1 Keyword)", hasil);
        } else {
            Set<String> hasilAnd = index.searchMultipleKeywords(uniqueTerms, "AND");
            Set<String> hasilOr = index.searchMultipleKeywords(uniqueTerms, "OR");
            tampilkanHasil("Hasil AND (>1 Keyword)", hasilAnd);
            tampilkanHasil("Hasil OR (>1 Keyword)", hasilOr);
        }
    }

    private static void tampilkanHasil(String label, Set<String> hasil) {
        if (hasil.isEmpty()) {
            System.out.println(label + " (0 dokumen): Tidak ditemukan.");
        } else {
            System.out.println(label + " (" + hasil.size() + " dokumen): " + hasil);
        }
    }

    private static void cekTerm(Scanner scanner, InvertedIndex index) {
        System.out.print("\nKata: ");
        List<String> terms = PreprocessingDokumen.cleanAndTokenize(scanner.nextLine());

        if (terms.isEmpty()) {
            System.out.println("Term tidak valid atau termasuk stopword.");
            return;
        }

        for (String term : new LinkedHashSet<>(terms)) {
            Set<String> posting = index.getPostingList(term);
            System.out.println("Term: " + term);
            if (posting.isEmpty()) {
                System.out.println("Posting List: kosong");
            } else {
                System.out.println("Posting List (" + posting.size() + " dokumen): " + posting);
            }
        }
    }

    private static void tampilkanSampel(InvertedIndex index) {
        System.out.println("\nSampel Inverted Index (15 term):");
        for (Map.Entry<String, Set<String>> entry : index.getSortedSample(15).entrySet()) {
            System.out.printf("%-16s : %s%n", entry.getKey(), entry.getValue());
        }
    }
}