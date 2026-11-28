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
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PreprocessingDokumen {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("[a-z]{2,}");
    private static final Pattern NON_DIGITS_PATTERN = Pattern.compile("\\D+");

    public static final Comparator<String> NATURAL_DOC_ORDER = (a, b) -> {
        int numA = extractNumber(a);
        int numB = extractNumber(b);
        return (numA != numB) ? Integer.compare(numA, numB) : a.compareTo(b);
    };

    private static final Set<String> STOP_WORDS = loadStopWords();
    private static final Object STEMMER_INSTANCE;
    private static final Method STEM_METHOD;

    static {
        Object instance = null;
        Method method = null;
        try {
            Class<?> clazz = Class.forName("org.apache.lucene.analysis.id.IndonesianStemmer");
            Constructor<?> ctor = clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            instance = ctor.newInstance();
            method = clazz.getDeclaredMethod("stem", char[].class, int.class, boolean.class);
            method.setAccessible(true);
        } catch (Exception e) {
            System.err.println("Peringatan: IndonesianStemmer gagal dimuat. "
                    + "Pastikan lucene-analyzers-common-8.11.2.jar sudah ditambahkan sebagai Library.");
        }
        STEMMER_INSTANCE = instance;
        STEM_METHOD = method;
    }

    private static int extractNumber(String filename) {
        String digits = NON_DIGITS_PATTERN.matcher(filename).replaceAll("");
        return digits.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(digits);
    }

    private static Set<String> loadStopWords() {
        Set<String> set = new HashSet<>();
        try (InputStream is = PreprocessingDokumen.class.getResourceAsStream("/org/apache/lucene/analysis/id/stopwords.txt")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (!line.isEmpty() && !line.startsWith("#")) {
                            set.add(line);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal memuat stopwords: " + e.getMessage());
        }
        return Collections.unmodifiableSet(set);
    }

    private static String stem(String word) {
        if (STEMMER_INSTANCE == null || STEM_METHOD == null) {
            return word;
        }
        try {
            char[] chars = word.toCharArray();
            int newLength = (int) STEM_METHOD.invoke(STEMMER_INSTANCE, chars, chars.length, true);
            return new String(chars, 0, newLength);
        } catch (Exception e) {
            return word;
        }
    }

    public static List<String> cleanAndTokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return tokens;
        }

        Matcher matcher = TOKEN_PATTERN.matcher(text.toLowerCase());
        while (matcher.find()) {
            String word = matcher.group();
            if (!STOP_WORDS.contains(word)) {
                String stemmed = stem(word);
                if (!stemmed.isEmpty()) {
                    tokens.add(stemmed);
                }
            }
        }
        return tokens;
    }

    public static Map<String, List<String>> loadDocuments(String folderPath) throws IOException {
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            throw new IOException("Folder tidak ditemukan: " + folder.getAbsolutePath());
        }

        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (files == null || files.length == 0) {
            return Collections.emptyMap();
        }

        Arrays.sort(files, (f1, f2) -> NATURAL_DOC_ORDER.compare(f1.getName(), f2.getName()));

        Map<String, List<String>> documents = new LinkedHashMap<>(files.length);
        for (File file : files) {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String content = new String(bytes, StandardCharsets.UTF_8);
            documents.put(file.getName(), cleanAndTokenize(content));
        }
        return documents;
    }

    public static int getStopWordCount() {
        return STOP_WORDS.size();
    }

    public static boolean isStemmerReady() {
        return STEMMER_INSTANCE != null && STEM_METHOD != null;
    }
}