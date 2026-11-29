import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class InvertedIndex {

    private final Map<String, TreeSet<String>> index = new HashMap<>();
    private int documentCount = 0;

    public void buildIndex(Map<String, List<String>> documents) {
        index.clear();
        documentCount = documents.size();

        for (Map.Entry<String, List<String>> entry : documents.entrySet()) {
            String docId = entry.getKey();
            for (String term : entry.getValue()) {
                index.computeIfAbsent(term, k -> new TreeSet<>(PreprocessingDokumen.NATURAL_DOC_ORDER))
                        .add(docId);
            }
        }
    }

    public Set<String> searchSingleKeyword(String term) {
        Set<String> result = new TreeSet<>(PreprocessingDokumen.NATURAL_DOC_ORDER);
        if (term == null || term.isEmpty()) {
            return result;
        }
        TreeSet<String> posting = index.get(term);
        if (posting != null) {
            result.addAll(posting);
        }
        return result;
    }

    public Set<String> searchMultipleKeywords(List<String> queryTerms, String mode) {
        Set<String> result = new TreeSet<>(PreprocessingDokumen.NATURAL_DOC_ORDER);
        if (queryTerms == null || queryTerms.isEmpty()) {
            return result;
        }

        Set<String> uniqueTerms = new LinkedHashSet<>(queryTerms);
        boolean isAndMode = !"OR".equalsIgnoreCase(mode);

        if (isAndMode) {
            List<TreeSet<String>> postings = new ArrayList<>(uniqueTerms.size());
            for (String term : uniqueTerms) {
                TreeSet<String> posting = index.get(term);
                if (posting == null || posting.isEmpty()) {
                    return result; 
                }
                postings.add(posting);
            }
            postings.sort(Comparator.comparingInt(Set::size));

            result.addAll(postings.get(0));
            for (int i = 1; i < postings.size(); i++) {
                result.retainAll(postings.get(i)); 
                if (result.isEmpty()) {
                    break;
                }
            }
        } else {
            for (String term : uniqueTerms) {
                TreeSet<String> posting = index.get(term);
                if (posting != null) {
                    result.addAll(posting);
                }
            }
        }

        return result;
    }

    public Set<String> search(List<String> queryTerms, String mode) {
        Set<String> result = new TreeSet<>(PreprocessingDokumen.NATURAL_DOC_ORDER);
        if (queryTerms == null || queryTerms.isEmpty()) {
            return result;
        }

        Set<String> uniqueTerms = new LinkedHashSet<>(queryTerms);
        boolean isAndMode = !"OR".equalsIgnoreCase(mode);

        if (isAndMode) {
            List<TreeSet<String>> postings = new ArrayList<>(uniqueTerms.size());
            for (String term : uniqueTerms) {
                TreeSet<String> posting = index.get(term);
                if (posting == null || posting.isEmpty()) {
                    return result;
                }
                postings.add(posting);
            }

            postings.sort(Comparator.comparingInt(Set::size));

            result.addAll(postings.get(0));
            for (int i = 1; i < postings.size(); i++) {
                result.retainAll(postings.get(i));
                if (result.isEmpty()) {
                    break;
                }
            }
        } else {
            for (String term : uniqueTerms) {
                TreeSet<String> posting = index.get(term);
                if (posting != null) {
                    result.addAll(posting);
                }
            }
        }

        return result;
    }

    public Set<String> getPostingList(String term) {
        TreeSet<String> posting = index.get(term);
        return (posting == null) ? Collections.emptySet() : Collections.unmodifiableSet(posting);
    }

    public int getVocabularySize() {
        return index.size();
    }

    public int getDocumentCount() {
        return documentCount;
    }

    public Map<String, Set<String>> getSortedSample(int limit) {
        Map<String, Set<String>> sample = new TreeMap<>();
        int count = 0;
        for (String term : new TreeSet<>(index.keySet())) {
            sample.put(term, Collections.unmodifiableSet(index.get(term)));
            if (++count >= limit) {
                break;
            }
        }
        return sample;
    }
}