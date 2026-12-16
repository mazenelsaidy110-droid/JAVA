import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        DocumentCollection collection = new DocumentCollection();

        // Load documents at the beginning
        int loaded = collection.loadFromListFile("documents.txt");
        System.out.println("Documents loaded: " + loaded);

        InvertedIndex invertedIndex = new InvertedIndex();
        invertedIndex.buildFromCollection(collection);
        System.out.println("Indexed unique terms: " + invertedIndex.getUniqueTermsCount());

        MazenSearchProcessor processor = new MazenSearchProcessor(invertedIndex, collection);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Search Menu (Pending in Queue: " + processor.getPendingQueriesCount() + ") ---");
            System.out.println("1. Enqueue Query (Add to Queue)");
            System.out.println("2. Process Next Query (FIFO)");
            System.out.println("3. Process All Queued Queries");
            System.out.println("4. Undo Last Search (LIFO)");
            System.out.println("5. History Back");
            System.out.println("6. History Forward");
            System.out.println("7. Show History");
            System.out.println("8. Show Pending Queue");
            System.out.println("9. Undo Last Pending Enqueue (Queue)");
            System.out.println("0. Exit & Save Metadata");
            System.out.print("Choose: ");

            String choice = scanner.nextLine().trim();
            boolean shouldExit = false;

            switch (choice) {
                case "1":
                    System.out.print("Enter search query: ");
                    processor.enqueueQuery(scanner.nextLine());
                    System.out.println("Added. Pending in Queue: " + processor.getPendingQueriesCount());
                    break;

                case "2":
                    printRecord(processor.processNextQuery());
                    break;

                case "3":
                    List<SearchRecord> batch = processor.processAllPendingQueries();
                    if (batch.isEmpty()) {
                        System.out.println("Queue is empty.");
                    } else {
                        for (SearchRecord rec : batch) {
                            printRecord(rec);
                        }
                    }
                    break;

                case "4":
                    SearchRecord undone = processor.undo();
                    if (undone == null) {
                        System.out.println("Nothing to undo.");
                    } else {
                        System.out.println("Undone query: \"" + undone.getQuery() + "\"");
                        SearchRecord current = processor.getCurrentSearch();
                        System.out.println("Current active search: "
                                + (current != null ? "\"" + current.getQuery() + "\"" : "None"));
                    }
                    break;

                case "5":
                    SearchRecord prev = processor.back();
                    if (prev == null) {
                        System.out.println("Already at the first search.");
                    } else {
                        printRecord(prev);
                    }
                    break;

                case "6":
                    SearchRecord next = processor.forward();
                    if (next == null) {
                        System.out.println("Already at the latest search.");
                    } else {
                        printRecord(next);
                    }
                    break;

                case "7":
                    System.out.println("History: " + processor.getAllSearchHistoryQueries());
                    break;

                case "8":
                    List<String> pending = processor.getPendingQueries();
                    if (pending.isEmpty()) {
                        System.out.println("Pending queue is empty.");
                    } else {
                        System.out.println("Pending queue: " + pending);
                    }
                    break;

                case "9":
                    String undonePending = processor.undoEnqueue();
                    if (undonePending == null) {
                        System.out.println("No pending query to undo.");
                    } else {
                        System.out.println("Removed pending query: \"" + undonePending + "\"");
                        System.out.println("Pending in Queue: " + processor.getPendingQueriesCount());
                    }
                    break;

                case "0":
                    shouldExit = true;
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

            if (shouldExit) {
                break;
            }
        }

        scanner.close();

        // Save metadata at the end
        boolean saved = collection.saveMetadata("metadata.txt");
        if (saved) {
            System.out.println("Metadata saved successfully");
        } else {
            System.out.println("Saving failed");
        }
    }

    private static void printRecord(SearchRecord record) {
        if (record == null) {
            System.out.println("No search record to show.");
            return;
        }
        System.out.println("\n=== Results for: \"" + record.getQuery() + "\" ===");
        if (record.getResults().isEmpty()) {
            System.out.println("No matching documents.");
            return;
        }
        int rank = 1;
        for (SearchResult res : record.getResults()) {
            System.out.println(rank++ + ". " + res);
        }
    }
}