# Modular Search Engine (Java)

A modular search engine built in Java combining document indexing, query queuing, relevance ranking, undo support, and search history navigation.

## Key Features
- **Document Loading & Metadata:** Loads document lists from `documents.txt`, manages documents via `DocumentCollection`, and exports metadata to `metadata.txt`.
- **Inverted Index & Text Processing:** Maps terms to document IDs and term frequencies (`Map<String, Map<Integer, Integer>>`) with tokenization, case normalization, and optional stop-word filtering.
- **Relevance Ranking & Top-K Extraction:** Scores matching documents using term frequency (TF) combined with a unique query-term coverage bonus, extracting the top 5 results using a size-bounded Min-Heap (`PriorityQueue`).
- **Interactive Query & History Controls:**
  - **Queue (FIFO):** Enqueues incoming search queries and processes them in order.
  - **Stack (LIFO):** Supports undoing recent searches while keeping history state synchronized.
  - **Doubly Linked List:** Enables navigating backward (`Back`) and forward (`Forward`) through search history.

## Project Structure
- `Main.java` — Interactive CLI driver for loading documents, running queries, navigating history, undoing searches, and saving metadata.
- `InvertedIndex.java` — Builds and queries the inverted index from `DocumentCollection` with stop-word support.
- `MazenSearchProcessor.java` — Handles query queuing, scoring, Top-5 Min-Heap ranking, undo stack, and history navigation.
- `Document.java` / `DocumentCollection.java` — Manages individual documents, collection access, list loading, and metadata saving.
- `SearchRecord.java` / `SearchResult.java` — Encapsulates search queries, ranked result lists, document IDs, titles, and scores.

## How to Run

1. Prepare `documents.txt` in the project root listing your `.txt` files (one per line):
   ```text
   doc1.txt
   doc2.txt
