import java.io.File;
import java.util.*;

public class MazenSearchProcessor {

    private static final int TOP_K = 5;
    private static final double UNIQUE_TERM_BONUS = 1.5;

    // Hook for inverted index implementation
    public interface InvertedIndexService {
        Map<Integer, Integer> getPostings(String keyword);
    }

    // Doubly Linked List node for Back / Forward navigation
    private static class HistoryNode {
        final SearchRecord record;
        HistoryNode prev;
        HistoryNode next;

        HistoryNode(SearchRecord record) {
            this.record = record;
        }
    }

    private final InvertedIndexService indexService;
    private final DocumentCollection documentCollection;

    // Req 4: FIFO queue for incoming search queries
    private final Deque<String> queryQueue = new ArrayDeque<>();

    // Separate LIFO stack for undoing pending query enqueues
    private final Deque<String> queueUndoStack = new ArrayDeque<>();

    // Req 3: LIFO stack for undoing recent searches
    private final Stack<SearchRecord> undoStack = new Stack<>();

    // Req 3: Doubly Linked List pointers for history navigation
    private HistoryNode historyHead = null;
    private HistoryNode historyTail = null;
    private HistoryNode currentHistoryNode = null;

    public MazenSearchProcessor(InvertedIndexService indexService,
            DocumentCollection documentCollection) {
        this.indexService = Objects.requireNonNull(indexService, "InvertedIndexService cannot be null");
        this.documentCollection = documentCollection;
    }

    private String resolveDocumentTitle(int docId) {
        if (documentCollection == null) {
            return null;
        }
        Document doc = documentCollection.getById(docId);
        if (doc == null || doc.getPath() == null || doc.getPath().isBlank()) {
            return null;
        }
        return new File(doc.getPath()).getName();
    }

    // Req 4: Enqueue normalized non-empty query and record it in queueUndoStack
    public void enqueueQuery(String query) {
        if (query == null || query.isBlank()) {
            return;
        }
        String normalized = query.trim();
        queryQueue.offerLast(normalized);
        queueUndoStack.push(normalized);
    }

    // Undo the most recent pending query enqueue if it hasn't been processed yet
    public String undoEnqueue() {
        while (!queueUndoStack.isEmpty()) {
            String lastAdded = queueUndoStack.pop();
            if (queryQueue.removeLastOccurrence(lastAdded)) {
                return lastAdded;
            }
        }
        return null;
    }

    public int getPendingQueriesCount() {
        return queryQueue.size();
    }

    public List<String> getPendingQueries() {
        return new ArrayList<>(queryQueue);
    }

    // Req 4 & Req 6: Process next query in FIFO order and return Top-5 ranked
    // results
    public SearchRecord processNextQuery() {
        String query = queryQueue.pollFirst();
        if (query == null) {
            return null;
        }

        List<SearchResult> topResults = executeRankingAndTopK(query);
        SearchRecord record = new SearchRecord(query, topResults);

        undoStack.push(record);
        appendToHistory(record);

        return record;
    }

    public List<SearchRecord> processAllPendingQueries() {
        List<SearchRecord> batchResults = new ArrayList<>();
        while (!queryQueue.isEmpty()) {
            SearchRecord rec = processNextQuery();
            if (rec != null) {
                batchResults.add(rec);
            }
        }
        return batchResults;
    }

    // Req 6: Score calculation and Top-5 extraction using a size-5 Min-Heap
    private List<SearchResult> executeRankingAndTopK(String query) {
        String[] rawTerms = query.toLowerCase().split("[^a-z0-9\\u0600-\\u06FF]+");

        Map<Integer, Double> termFrequencySum = new HashMap<>();
        Map<Integer, Set<String>> matchedUniqueTerms = new HashMap<>();

        for (String term : rawTerms) {
            if (term.isEmpty()) {
                continue;
            }

            Map<Integer, Integer> postings = indexService.getPostings(term);
            if (postings == null || postings.isEmpty()) {
                continue;
            }

            for (Map.Entry<Integer, Integer> entry : postings.entrySet()) {
                int docId = entry.getKey();
                int freq = entry.getValue();

                termFrequencySum.put(docId, termFrequencySum.getOrDefault(docId, 0.0) + freq);
                matchedUniqueTerms.computeIfAbsent(docId, k -> new HashSet<>()).add(term);
            }
        }

        if (termFrequencySum.isEmpty()) {
            return Collections.emptyList();
        }

        PriorityQueue<SearchResult> minHeap = new PriorityQueue<>(
                Comparator.comparingDouble(SearchResult::getScore)
                        .thenComparingInt(SearchResult::getDocId));

        for (Map.Entry<Integer, Double> entry : termFrequencySum.entrySet()) {
            int docId = entry.getKey();
            double tfScore = entry.getValue();
            int uniqueMatches = matchedUniqueTerms.get(docId).size();

            double finalScore = tfScore + (uniqueMatches * UNIQUE_TERM_BONUS);
            String title = resolveDocumentTitle(docId);

            SearchResult candidate = new SearchResult(docId, title, finalScore);

            if (minHeap.size() < TOP_K) {
                minHeap.offer(candidate);
            } else if (candidate.getScore() > minHeap.peek().getScore()) {
                minHeap.poll();
                minHeap.offer(candidate);
            }
        }

        List<SearchResult> top5 = new ArrayList<>(minHeap);
        top5.sort((a, b) -> {
            int scoreCmp = Double.compare(b.getScore(), a.getScore());
            return (scoreCmp != 0) ? scoreCmp : Integer.compare(a.getDocId(), b.getDocId());
        });
        return top5;
    }

    // Req 3: Undo and Back / Forward navigation
    private void appendToHistory(SearchRecord record) {
        HistoryNode newNode = new HistoryNode(record);

        if (historyHead == null) {
            historyHead = historyTail = currentHistoryNode = newNode;
            return;
        }

        if (currentHistoryNode != null && currentHistoryNode.next != null) {
            currentHistoryNode.next.prev = null;
            currentHistoryNode.next = null;
            historyTail = currentHistoryNode;
        }

        newNode.prev = historyTail;
        historyTail.next = newNode;
        historyTail = newNode;
        currentHistoryNode = newNode;
    }

    public SearchRecord undo() {
        if (undoStack.isEmpty()) {
            return null;
        }

        SearchRecord undoneRecord = undoStack.pop();

        if (historyTail != null) {
            boolean wasCurrent = (currentHistoryNode == historyTail);

            if (historyHead == historyTail) {
                historyHead = historyTail = currentHistoryNode = null;
            } else {
                HistoryNode prevNode = historyTail.prev;
                prevNode.next = null;
                historyTail.prev = null;
                historyTail = prevNode;

                if (wasCurrent) {
                    currentHistoryNode = historyTail;
                }
            }
        }

        return undoneRecord;
    }

    public SearchRecord back() {
        if (currentHistoryNode != null && currentHistoryNode.prev != null) {
            currentHistoryNode = currentHistoryNode.prev;
            return currentHistoryNode.record;
        }
        return null;
    }

    public SearchRecord forward() {
        if (currentHistoryNode != null && currentHistoryNode.next != null) {
            currentHistoryNode = currentHistoryNode.next;
            return currentHistoryNode.record;
        }
        return null;
    }

    public SearchRecord getCurrentSearch() {
        return (currentHistoryNode != null) ? currentHistoryNode.record : null;
    }

    public List<String> getAllSearchHistoryQueries() {
        List<String> queries = new ArrayList<>();
        HistoryNode temp = historyHead;
        while (temp != null) {
            queries.add(temp.record.getQuery());
            temp = temp.next;
        }
        return queries;
    }

    public static void main(String[] args) {
        DocumentCollection collection = new DocumentCollection();
        InvertedIndex invertedIndex = new InvertedIndex();
        invertedIndex.buildFromCollection(collection);

        MazenSearchProcessor processor = new MazenSearchProcessor(invertedIndex, collection);
        processor.enqueueQuery("java data structures");
        processor.enqueueQuery("search");

        for (SearchRecord rec : processor.processAllPendingQueries()) {
            System.out.println("Query: " + rec.getQuery());
            for (SearchResult r : rec.getResults()) {
                System.out.println("  " + r);
            }
        }
    }
}