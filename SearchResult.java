public class SearchResult {

    private final int docId;
    private final String title;
    private final double score;

    public SearchResult(int docId, String title, double score) {
        this.docId = docId;
        this.title = title;
        this.score = score;
    }

    public int getDocId() {
        return docId;
    }

    public String getTitle() {
        return title;
    }

    public double getScore() {
        return score;
    }

    @Override
    public String toString() {
        String docLabel = (title != null && !title.isEmpty())
                ? "Doc #" + docId + " (" + title + ")"
                : "Doc #" + docId;
        return String.format("%-32s | Match Score: %.2f", docLabel, score);
    }
}