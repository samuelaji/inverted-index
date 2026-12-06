import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class InvertedIndex {

    private final Map<String, TreeSet<String>> index = new HashMap<>();

    public void bangunIndex(Map<String, List<String>> semuaDokumen) {
        for (Map.Entry<String, List<String>> entri : semuaDokumen.entrySet()) {
            String idDokumen = entri.getKey();

            for (String term : entri.getValue()) {
                if (!index.containsKey(term)) {
                    index.put(term, new TreeSet<>());
                }
                index.get(term).add(idDokumen);
            }
        }
    }

    public Set<String> cariDokumen(List<String> kataQuery, String mode) {
        Set<String> hasil = new TreeSet<>();

        if ("OR".equalsIgnoreCase(mode)) {
            for (String term : kataQuery) {
                if (index.containsKey(term)) {
                    hasil.addAll(index.get(term));
                }
            }
        } else {
            String kataPertama = kataQuery.get(0);
            if (!index.containsKey(kataPertama)) {
                return hasil;
            }
            hasil.addAll(index.get(kataPertama));

            for (int i = 1; i < kataQuery.size(); i++) {
                String kataBerikut = kataQuery.get(i);
                if (!index.containsKey(kataBerikut)) {
                    hasil.clear();
                    return hasil;
                }
                hasil.retainAll(index.get(kataBerikut));
            }
        }
        return hasil;
    }

    public Set<String> getPostingList(String term) {
        if (index.containsKey(term)) {
            return index.get(term);
        }
        return new TreeSet<>();
    }

    public int getJumlahTerm() {
        return index.size();
    }

    public Map<String, Set<String>> getSampelIndex(int batas) {
        Map<String, Set<String>> sampel = new TreeMap<>();
        for (String term : new TreeSet<>(index.keySet())) {
            sampel.put(term, index.get(term));
            if (sampel.size() >= batas) {
                break;
            }
        }
        return sampel;
    }
}