public class Document {

    private int id;
    private String path;
    private String content;

    public Document(int id, String path, String content) {
        this.id = id;
        this.path = path;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public String getPath() {
        return path;
    }

    public String getContent() {
        return content;
    }

    public int getWordCount() {

        int count = 0;

        String[] words = content.trim().split("\\s+");

        if (content.trim().isEmpty()) {
            return 0;
        }

        for (int i = 0; i < words.length; i++) {
            count++;
        }

        return count;
    }
}