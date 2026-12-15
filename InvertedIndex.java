import java.util.*;

public class InvertedIndex implements MazenSearchProcessor.InvertedIndexService {

    // keyword -> (docId -> term frequency in that document)
    private final Map<String, Map<Integer, Integer>> index = new HashMap<>();
    private final boolean filterStopWords;

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
            "has", "he", "in", "is", "it", "its", "of", "on", "or", "that",
            "the", "to", "was", "were", "will", "with",
            "في", "من", "إلى", "على", "عن", "و", "او", "أو", "ثم", "هذا",
            "هذه", "ذلك", "التي", "الذي", "كان", "كانت", "مع", "كل");

    public InvertedIndex() {
        this(true);
    }

    public InvertedIndex(boolean filterStopWords) {
        this.filterStopWords = filterStopWords;
    }

    // Build inverted index from DocumentCollection
    public void buildFromCollection(DocumentCollection collection) {
        index.clear();
        if (collection == null) {
            return;
        }

        int size = collection.size();
        for (int i = 0; i < size; i++) {
            Document doc = collection.at(i);
            if (doc == null || doc.getContent() == null) {
                continue;
            }

            int docId = doc.getId();
            String[] tokens = tokenize(doc.getContent());

            for (String token : tokens) {
                if (token.isEmpty() || (filterStopWords && STOP_WORDS.contains(token))) {
                    continue;
                }
                Map<Integer, Integer> postings = index.computeIfAbsent(token, k -> new HashMap<>());
                postings.put(docId, postings.getOrDefault(docId, 0) + 1);
            }
        }
    }

    private String[] tokenize(String text) {
        return text.toLowerCase().split("[^a-z0-9\\u0600-\\u06FF]+");
    }

    @Override
    public Map<Integer, Integer> getPostings(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyMap();
        }
        String normalized = keyword.trim().toLowerCase();
        if (filterStopWords && STOP_WORDS.contains(normalized)) {
            return Collections.emptyMap();
        }
        return index.getOrDefault(normalized, Collections.emptyMap());
    }

    public int getUniqueTermsCount() {
        return index.size();
    }
}