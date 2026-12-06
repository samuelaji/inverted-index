import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PreprocessingDokumen {

    private static final Pattern POLA_KATA = Pattern.compile("[a-z]{2,}");
    private static final Set<String> DAFTAR_STOPWORD = muatDaftarStopword();
    private static final Object OBJEK_STEMMER;
    private static final Method METHOD_STEM;

    static {
        Object objek = null;
        Method methodStem = null;
        try {
            Class<?> kelasStemmer = Class.forName("org.apache.lucene.analysis.id.IndonesianStemmer");
            Constructor<?> konstruktor = kelasStemmer.getDeclaredConstructor();
            konstruktor.setAccessible(true);
            objek = konstruktor.newInstance();

            methodStem = kelasStemmer.getDeclaredMethod("stem", char[].class, int.class, boolean.class);
            methodStem.setAccessible(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        OBJEK_STEMMER = objek;
        METHOD_STEM = methodStem;
    }

    private static Set<String> muatDaftarStopword() {
        Set<String> kumpulanStopword = new HashSet<>();
        try {
            InputStream aliranData = PreprocessingDokumen.class.getResourceAsStream("/org/apache/lucene/analysis/id/stopwords.txt");
            BufferedReader pembaca = new BufferedReader(new InputStreamReader(aliranData, StandardCharsets.UTF_8));
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                baris = baris.trim();
                if (!baris.isEmpty() && !baris.startsWith("#")) {
                    kumpulanStopword.add(baris);
                }
            }
            pembaca.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return kumpulanStopword;
    }

    private static String ubahKeKataDasar(String kata) throws Exception {
        char[] huruf = kata.toCharArray();
        int panjangBaru = (int) METHOD_STEM.invoke(OBJEK_STEMMER, huruf, huruf.length, true);
        return new String(huruf, 0, panjangBaru);
    }

    public static List<String> bersihkanDanTokenisasi(String teks) throws Exception {
        List<String> daftarKata = new ArrayList<>();
        Matcher pencocok = POLA_KATA.matcher(teks.toLowerCase());

        while (pencocok.find()) {
            String kata = pencocok.group();
            if (!DAFTAR_STOPWORD.contains(kata)) {
                daftarKata.add(ubahKeKataDasar(kata));
            }
        }
        return daftarKata;
    }

    public static Map<String, List<String>> muatSemuaDokumen(String pathFolder) throws Exception {
        Map<String, List<String>> semuaDokumen = new HashMap<>();
        File folder = new File(pathFolder);

        for (File file : folder.listFiles()) {
            String isiTeks = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            semuaDokumen.put(file.getName(), bersihkanDanTokenisasi(isiTeks));
        }
        return semuaDokumen;
    }
}