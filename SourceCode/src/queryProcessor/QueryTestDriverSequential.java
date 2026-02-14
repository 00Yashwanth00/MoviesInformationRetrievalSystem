package queryProcessor;

import invertedIndex.*;

import java.util.*;

public class QueryTestDriverSequential {

    private static final int RUNS = 50;

    private static Map<Integer, String> ID_TO_MOVIE;

    public static void main(String[] args) {

        /* =====================================================
           BUILD / LOAD INDEXES (ONLY ONCE)
           ===================================================== */

        long programStart = System.nanoTime();

        ID_TO_MOVIE = IndexPersistence.load("/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/movies.idx");

        Map<String, List<Integer>> nonPosIndex =
                NonPositionalIndexing.buildIndexTable();

        Map<String, Node> positionalIndex =
                PositionalIndexing.buildIndexTableWithSkipList();

        Map<String, Node> nlpIndex =
                NLP.buildNlpInvertedIndex();

        BPlusTree vocabularyTree = BPlusTree.buildTree(positionalIndex, 4);
        BPlusTreeQuery bptQuery = new BPlusTreeQuery(vocabularyTree);

        NLP_Processor nlpProcessor = new NLP_Processor();

        /* =====================================================
           TEST QUERY PAIRS
           ===================================================== */

        List<String[]> testPairs = List.of(
                new String[]{"christopher", "nolan"},
                new String[]{"dark", "knight"},
                new String[]{"science", "fiction"},
                new String[]{"action", "adventure"},
                new String[]{"comedy", "drama"}
        );

        /* =====================================================
           RESULT STORAGE
           ===================================================== */

        Map<String, List<Long>> results = new LinkedHashMap<>();
        results.put("AND no skip", new ArrayList<>());
        results.put("AND skip", new ArrayList<>());
        results.put("Phrase query", new ArrayList<>());
        results.put("NLP AND", new ArrayList<>());
        results.put("B+Tree tolerant", new ArrayList<>());

        /* =====================================================
           RUN BENCHMARKS
           ===================================================== */

        for (String[] pair : testPairs) {

            String t1 = pair[0];
            String t2 = pair[1];

            System.out.println("\n========================================");
            System.out.println("QUERY: " + t1 + " AND " + t2);
            System.out.println("========================================");

            long noSkipTime = benchmarkAndNoSkip(nonPosIndex, t1, t2);
            long skipTime = benchmarkAndWithSkip(positionalIndex, t1, t2);
            long phraseTime = benchmarkPhraseWithSkip(positionalIndex, t1, t2);

            String nlpT1 = safeNlpToken(nlpProcessor, t1);
            String nlpT2 = safeNlpToken(nlpProcessor, t2);

            long nlpTime = 0;
            if (nlpT1 != null && nlpT2 != null) {
                nlpTime = benchmarkNlpAndWithSkip(nlpIndex, nlpT1, nlpT2);
            }

            long tolerantTime = benchmarkBPlusTreeAnd(bptQuery, t1.substring(0, t1.length() - 1), t2.substring(1), 2);

            results.get("AND no skip").add(noSkipTime);
            results.get("AND skip").add(skipTime);
            results.get("Phrase query").add(phraseTime);
            results.get("NLP AND").add(nlpTime);
            results.get("B+Tree tolerant").add(tolerantTime);
        }

        /* =====================================================
           FINAL COMPARISON
           ===================================================== */

        System.out.println("\n\n=========== FINAL COMPARISON (Average ns) ===========");

        results.forEach((strategy, times) -> {
            long avg = times.stream().mapToLong(Long::longValue).sum() / times.size();
            System.out.printf("%-20s : %d ns\n", strategy, avg);
        });

        long programEnd = System.nanoTime();
        long totalTime = programEnd - programStart;

        System.out.println("\nTOTAL PROGRAM EXECUTION TIME:");
        System.out.println(totalTime + " ns");
        System.out.println((totalTime / 1_000_000) + " ms");
        System.out.println((totalTime / 1_000_000_000.0) + " seconds");
    }

    /* =====================================================
       BENCHMARK METHODS
       ===================================================== */

    private static long benchmarkAndNoSkip(
            Map<String, List<Integer>> index,
            String t1, String t2) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            System.out.println("No results");
            return 0;
        }

        List<Integer> result =
                AND_Query.andNoSkip(index.get(t1), index.get(t2));

        printMovies(result);

        warmup(() -> AND_Query.andNoSkip(index.get(t1), index.get(t2)));

        long time = time(() ->
                AND_Query.andNoSkip(index.get(t1), index.get(t2)));

        System.out.println("AND (NO SKIP)          : " + time + " ns");
        return time;
    }

    private static long benchmarkAndWithSkip(
            Map<String, Node> index,
            String t1, String t2) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            System.out.println("No results");
            return 0;
        }

        List<Integer> result =
                AND_Query.andSkip(index.get(t1), index.get(t2));

        printMovies(result);

        warmup(() -> AND_Query.andSkip(index.get(t1), index.get(t2)));

        long time = time(() ->
                AND_Query.andSkip(index.get(t1), index.get(t2)));

        System.out.println("AND (WITH SKIP)        : " + time + " ns");
        return time;
    }

    private static long benchmarkPhraseWithSkip(
            Map<String, Node> index,
            String t1, String t2) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            System.out.println("No results");
            return 0;
        }

        List<Integer> result =
                PhraseQuery.phraseQueryWithSkipList(
                        index.get(t1), index.get(t2));

        printMovies(result);

        warmup(() -> PhraseQuery.phraseQueryWithSkipList(
                index.get(t1), index.get(t2)));

        long time = time(() ->
                PhraseQuery.phraseQueryWithSkipList(
                        index.get(t1), index.get(t2)));

        System.out.println("PHRASE QUERY           : " + time + " ns");
        return time;
    }

    private static long benchmarkNlpAndWithSkip(
            Map<String, Node> index,
            String t1, String t2) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            System.out.println("No results");
            return 0;
        }

        List<Integer> result =
                AND_Query.andSkip(index.get(t1), index.get(t2));

        printMovies(result);

        warmup(() -> AND_Query.andSkip(index.get(t1), index.get(t2)));

        long time = time(() ->
                AND_Query.andSkip(index.get(t1), index.get(t2)));

        System.out.println("NLP AND (WITH SKIP)    : " + time + " ns");
        return time;
    }

    private static long benchmarkBPlusTreeAnd(
            BPlusTreeQuery bptQuery,
            String t1, String t2, int k) {

        List<Integer> result =
                bptQuery.andWithSkip(t1, t2, k);

        printMovies(result);

        warmup(() -> bptQuery.andWithSkip(t1, t2, k));

        long time = time(() ->
                bptQuery.andWithSkip(t1, t2, k));

        System.out.println("B+TREE TOLERANT AND    : " + time + " ns");
        return time;
    }

    /* =====================================================
       PRINT MOVIE RESULTS
       ===================================================== */

    private static void printMovies(List<Integer> docIds) {

        if (docIds == null || docIds.isEmpty()) {
            System.out.println("Results: None");
            return;
        }

        System.out.println("Results:");

        for (int id : docIds) {
            String name = ID_TO_MOVIE.getOrDefault(id, "UNKNOWN");
            System.out.println(" • " + name);
        }
    }

    /* =====================================================
       TIMING UTILITIES
       ===================================================== */

    private static void warmup(Runnable task) {
        for (int i = 0; i < 5; i++) task.run();
    }

    private static long time(Runnable task) {
        long total = 0;
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            task.run();
            long end = System.nanoTime();
            total += (end - start);
        }
        return total / RUNS;
    }

    /* =====================================================
       NLP SAFETY
       ===================================================== */

    private static String safeNlpToken(NLP_Processor processor, String word) {
        List<String> tokens = processor.process(word);
        return tokens.isEmpty() ? null : tokens.get(0);
    }
}
