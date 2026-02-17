# Parallel Article Metadata Processor

This Java application is designed to process large-scale article data in parallel. It focuses on high-performance JSON parsing, duplicate detection, and metadata extraction using advanced multithreading techniques.

## Personal Feedback
This project involved a significant focus on optimization and class organization, which were challenging but rewarding aspects of the development process.

## Parallelization Strategy

### Work Distribution
The program operates in a single stage with integrated processing:
* **JSON Parsing**: Each thread retrieves a file from a shared queue and parses it.
* **Duplicate Counting**: Threads track UUIDs and titles for all read articles.
* **Filtering**: Duplicates are eliminated based on unique UUID and title combinations.
* **Metadata Processing**: Unique articles are analyzed to count authors, languages, and categories, and to extract keywords.

Threads are initialized once at the start and handle all processing stages.

### Synchronization Mechanisms
To ensure thread safety and efficiency, the following mechanisms are utilized:
* **CyclicBarrier**: Used to synchronize threads between processing stages, ensuring all threads complete one phase before moving to the next.
* **Collections.synchronizedList()**: Used for the article list to provide synchronized access to shared data structures.
* **ConcurrentHashMap with AtomicInteger**: Used for all counters (UUIDs, titles, authors, languages, and categories) to ensure atomic operations without external synchronization.
* **BlockingQueue**: Used for fair distribution of files among threads.

### Design Integrity
* **Correctness**: Achieved through single-instance thread creation, proper synchronization, and the elimination of race conditions to produce consistent results.
* **Efficiency**: Maximized through uniform task distribution, parallel execution to minimize wait times, and scalability without creating excessive threads.

## Performance and Scalability Analysis

### Testing Conditions
* **CPU**: 10 Physical Cores, 20 Logical Threads.
* **Memory**: 7.6GB RAM.
* **System**: Ubuntu (WSL2).
* **Java**: OpenJDK 11.0.29.

### Scalability Results (Test 5)
Performance was measured using the largest test set (test_5) across various thread counts.

| Threads | Average Time (s) | Speedup |
| :--- | :--- | :--- |
| 1 | 12.35 | 1.00x |
| 2 | 7.64 | 1.61x |
| 4 | 5.63 | 2.19x |
| 8 | 5.15 | 2.39x |
| 20 | 4.90 | 2.52x |

### Observations and Conclusions
The speedup increases with the number of threads but is not strictly linear, stabilizing after 8 threads. Performance is primarily limited by:
* **I/O Operations**: JSON file reading speed is restricted by I/O throughput.
* **Synchronization Points**: The CyclicBarrier creates mandatory wait points.
* **Shared Data Access**: Contention for common data structures.
* **Thread Overhead**: Increased management costs at higher thread counts.

For the tested system, 4 threads represent the optimal configuration, achieving a 2.19x speedup.

## Project Structure
* **src/**: Source code containing Java files and the lib/ directory with Jackson extensions.
* **checker/**: Includes input/, output/, and checker.sh for verification.
* **Makefile**: Build script for compiling the application.
* **README.md**: Documentation.

## Usage

### Compilation
```bash
make

### Running Checker
./checker.sh