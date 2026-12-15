import java.io.*;

public class DocumentCollection {

    private Document[] docs = new Document[4];
    private int count = 0;

    // Increase array size
    private void grow() {

        Document[] newDocs = new Document[docs.length * 2];

        for (int i = 0; i < count; i++) {
            newDocs[i] = docs[i];
        }

        docs = newDocs;
    }

    // Add document
    public boolean addDocument(String path) {

        String content = "";

        try {

            BufferedReader reader = new BufferedReader(new FileReader(path));

            String line = reader.readLine();

            while (line != null) {
                content = content + line + "\n";
                line = reader.readLine();
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Cannot open file: " + path);
            return false;
        }

        if (count == docs.length) {
            grow();
        }

        docs[count] = new Document(count + 1, path, content);
        count++;

        return true;
    }

    // Load documents from list file
    public int loadFromListFile(String listFile) {

        int loaded = 0;

        try {

            BufferedReader reader = new BufferedReader(new FileReader(listFile));

            String path = reader.readLine();

            while (path != null) {

                path = path.trim();

                if (!path.isEmpty()) {
                    if (addDocument(path)) {
                        loaded++;
                    }
                }

                path = reader.readLine();
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Cannot open list file");
        }

        return loaded;
    }

    // Save metadata
    public boolean saveMetadata(String file) {

        try {

            PrintWriter writer = new PrintWriter(new FileWriter(file));

            for (int i = 0; i < count; i++) {

                writer.println(
                        docs[i].getId() + "|" +
                                docs[i].getPath() + "|" +
                                docs[i].getWordCount());
            }

            writer.close();
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    // Load metadata
    public boolean loadMetadata(String file) {

        File f = new File(file);

        if (!f.exists()) {
            return false;
        }

        int loaded = 0;

        try {

            BufferedReader reader = new BufferedReader(new FileReader(file));

            String line = reader.readLine();

            while (line != null) {

                int p1 = line.indexOf('|');
                int p2 = line.lastIndexOf('|');

                if (p1 != -1 && p2 != p1) {

                    String path = line.substring(p1 + 1, p2);

                    if (addDocument(path)) {
                        loaded++;
                    }
                }

                line = reader.readLine();
            }

            reader.close();

            return loaded > 0;

        } catch (IOException e) {
            return false;
        }
    }

    // Get collection size
    public int size() {
        return count;
    }

    // Get document by index
    public Document at(int i) {

        if (i < 0 || i >= size()) {
            return null;
        }

        return docs[i];
    }

    // Get document by ID
    public Document getById(int id) {
        if (id < 1 || id > count) {
            return null;
        }
        return docs[id - 1];
    }
}