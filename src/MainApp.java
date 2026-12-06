import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class MainApp {

    public static void main(String[] args) throws Exception {
        InvertedIndex invertedIndex = new InvertedIndex();
        Map<String, List<String>> semuaDokumen = PreprocessingDokumen.muatSemuaDokumen("dokumen");
        invertedIndex.bangunIndex(semuaDokumen);

        System.out.println("Sistem Pemerolehan Informasi (Inverted Index)");
        System.out.println("Jumlah Dokumen : " + semuaDokumen.size());
        System.out.println("Jumlah Term    : " + invertedIndex.getJumlahTerm());

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\nMenu");
            System.out.println("1. Pencarian Dokumen");
            System.out.println("2. Cek Posting List");
            System.out.println("3. Tampilkan Isi Inverted Index");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");

            String pilihan = scanner.nextLine().trim();
            if (pilihan.equals("1")) {
                jalankanPencarian(scanner, invertedIndex);
            } else if (pilihan.equals("2")) {
                cekTerm(scanner, invertedIndex);
            } else if (pilihan.equals("3")) {
                tampilkanSampel(invertedIndex);
            } else if (pilihan.equals("0")) {
                System.out.println("Selesai.");
                break;
            } else {
                System.out.println("Menu tidak valid.");
            }
        }
    }

    private static void jalankanPencarian(Scanner scanner, InvertedIndex index) throws Exception {
        System.out.print("\nKeyword: ");
        List<String> kataQuery = PreprocessingDokumen.bersihkanDanTokenisasi(scanner.nextLine());

        if (kataQuery.isEmpty()) {
            System.out.println("Tidak ada term valid pada query.");
            return;
        }

        List<String> kataUnik = new ArrayList<>(new LinkedHashSet<>(kataQuery));
        System.out.println("Term: " + kataUnik);

        if (kataUnik.size() == 1) {
            tampilkanHasil("Hasil", index.cariDokumen(kataUnik, "AND"));
        } else {
            tampilkanHasil("AND", index.cariDokumen(kataUnik, "AND"));
            tampilkanHasil("OR", index.cariDokumen(kataUnik, "OR"));
        }
    }

    private static void tampilkanHasil(String label, Set<String> hasil) {
        if (hasil.isEmpty()) {
            System.out.println(label + " (0 dokumen): Tidak ditemukan.");
        } else {
            System.out.println(label + " (" + hasil.size() + " dokumen): " + hasil);
        }
    }

    private static void cekTerm(Scanner scanner, InvertedIndex index) throws Exception {
        System.out.print("\nKata: ");
        List<String> daftarTerm = PreprocessingDokumen.bersihkanDanTokenisasi(scanner.nextLine());

        if (daftarTerm.isEmpty()) {
            System.out.println("Term tidak valid atau termasuk stopword.");
            return;
        }

        for (String term : new LinkedHashSet<>(daftarTerm)) {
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
        System.out.println("\nIsi Inverted Index:");
        for (Map.Entry<String, Set<String>> entri : index.getSampelIndex(15).entrySet()) {
            System.out.printf("%-16s : %s%n", entri.getKey(), entri.getValue());
        }
    }
}