import java.util.List;

public class SearchRecord {

    private final String query;
    private final List<SearchResult> results;

    public SearchRecord(String query, List<SearchResult> results) {
        this.query = query;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public List<SearchResult> getResults() {
        return results;
    }
}