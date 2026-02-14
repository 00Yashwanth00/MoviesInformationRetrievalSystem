package queryProcessor;

import invertedIndex.*;

import java.util.*;
import java.util.concurrent.*;

public class QueryTestDriver {

    private static final int RUNS = 50;
    private static Map<Integer, String> ID_TO_MOVIE;

    public static void main(String[] args) throws Exception {

        long programStart = System.nanoTime();
        /* =====================================================
           LOAD INDEXES
           ===================================================== */

        ID_TO_MOVIE = IndexPersistence.load(
                "/home/yashwanth-r/SixthSem/AIR/Exercises/src/indexes/movies.idx");

        Map<String, List<Integer>> nonPosIndex =
                NonPositionalIndexing.buildIndexTable();

        Map<String, Node> positionalIndex =
                PositionalIndexing.buildIndexTableWithSkipList();

        Map<String, Node> nlpIndex =
                NLP.buildNlpInvertedIndex();

        BPlusTree vocabularyTree =
                BPlusTree.buildTree(positionalIndex, 4);

        BPlusTreeQuery bptQuery =
                new BPlusTreeQuery(vocabularyTree);

        NLP_Processor nlpProcessor = new NLP_Processor();

        List<String[]> testPairs = List.of(
                new String[]{"christopher", "nolan"},
                new String[]{"dark", "knight"},
                new String[]{"science", "fiction"},
                new String[]{"action", "adventure"},
                new String[]{"comedy", "drama"}
        );

        Map<String, List<Long>> results = new LinkedHashMap<>();
        results.put("AND no skip", new ArrayList<>());
        results.put("AND skip", new ArrayList<>());
        results.put("Phrase query", new ArrayList<>());
        results.put("Parallel AND", new ArrayList<>());
        results.put("NLP AND", new ArrayList<>());
        results.put("B+Tree tolerant", new ArrayList<>());

        /* =====================================================
           PARALLEL QUERY EXECUTION
           ===================================================== */

        ExecutorService executor =
                Executors.newFixedThreadPool(
                        Runtime.getRuntime().availableProcessors());

        List<Future<?>> futures = new ArrayList<>();

        for (String[] pair : testPairs) {
            futures.add(executor.submit(new QueryTask(
                    pair[0], pair[1],
                    nonPosIndex,
                    positionalIndex,
                    nlpIndex,
                    bptQuery,
                    nlpProcessor,
                    results
            )));
        }

        for (Future<?> f : futures) f.get();
        executor.shutdown();

        /* =====================================================
           FINAL COMPARISON
           ===================================================== */

        System.out.println("\n\n=========== FINAL COMPARISON (Average ns) ===========");

        results.forEach((strategy, times) -> {
            long avg = times.stream().mapToLong(Long::longValue).sum() / times.size();
            System.out.printf("%-22s : %d ns\n", strategy, avg);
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
            String t1, String t2,
            StringBuilder out) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            out.append("No results\n\n");
            return 0;
        }

        List<Integer> result =
                AND_Query.andNoSkip(index.get(t1), index.get(t2));

        appendMovies(result, out);
        warmup(() -> AND_Query.andNoSkip(index.get(t1), index.get(t2)));

        return time(() ->
                AND_Query.andNoSkip(index.get(t1), index.get(t2)));
    }

    private static long benchmarkAndWithSkip(
            Map<String, Node> index,
            String t1, String t2,
            StringBuilder out) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            out.append("No results\n\n");
            return 0;
        }

        List<Integer> result =
                AND_Query.andSkip(index.get(t1), index.get(t2));

        appendMovies(result, out);
        warmup(() -> AND_Query.andSkip(index.get(t1), index.get(t2)));

        return time(() ->
                AND_Query.andSkip(index.get(t1), index.get(t2)));
    }

    private static long benchmarkPhraseWithSkip(
            Map<String, Node> index,
            String t1, String t2,
            StringBuilder out) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            out.append("No results\n\n");
            return 0;
        }

        List<Integer> result =
                PhraseQuery.phraseQueryWithSkipList(
                        index.get(t1), index.get(t2));

        appendMovies(result, out);
        warmup(() -> PhraseQuery.phraseQueryWithSkipList(
                index.get(t1), index.get(t2)));

        return time(() ->
                PhraseQuery.phraseQueryWithSkipList(
                        index.get(t1), index.get(t2)));
    }

    /* ========= STRATEGY 2: PARALLEL AND ========= */

    private static long benchmarkParallelAND(
            Map<String, Node> index,
            StringBuilder out,
            String... terms) throws Exception {

        List<Node> lists = new ArrayList<>();

        for (String term : terms) {
            Node n = index.get(term);
            if (n != null) lists.add(n);
        }

        if (lists.size() < 2) {
            out.append("Results: None\n\n");
            return 0;
        }

        List<Integer> result = ParallelAND.intersect(lists);
        appendMovies(result, out);

        warmup(() -> {
            try { ParallelAND.intersect(lists); } catch (Exception ignored) {}
        });

        return time(() -> {
            try { ParallelAND.intersect(lists); } catch (Exception ignored) {}
        });
    }

    private static long benchmarkNlpAndWithSkip(
            Map<String, Node> index,
            String t1, String t2,
            StringBuilder out) {

        if (!index.containsKey(t1) || !index.containsKey(t2)) {
            out.append("No results\n\n");
            return 0;
        }

        List<Integer> result =
                AND_Query.andSkip(index.get(t1), index.get(t2));

        appendMovies(result, out);
        warmup(() -> AND_Query.andSkip(index.get(t1), index.get(t2)));

        return time(() ->
                AND_Query.andSkip(index.get(t1), index.get(t2)));
    }

    private static long benchmarkBPlusTreeAnd(
            BPlusTreeQuery bptQuery,
            String t1, String t2, int k,
            StringBuilder out) {

        List<Integer> result =
                bptQuery.andWithSkip(t1, t2, k);

        appendMovies(result, out);
        warmup(() -> bptQuery.andWithSkip(t1, t2, k));

        return time(() ->
                bptQuery.andWithSkip(t1, t2, k));
    }

    /* =====================================================
       MOVIE OUTPUT
       ===================================================== */

    private static void appendMovies(List<Integer> docIds, StringBuilder out) {
        if (docIds == null || docIds.isEmpty()) {
            out.append("Results: None\n\n");
            return;
        }

        out.append("Results:\n");
        for (int id : docIds) {
            String name = ID_TO_MOVIE.getOrDefault(id, "UNKNOWN");
            out.append(" • ").append(name).append("\n");
        }
        out.append("\n");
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

    private static String safeNlpToken(NLP_Processor processor, String word) {
        List<String> tokens = processor.process(word);
        return tokens.isEmpty() ? null : tokens.get(0);
    }

    /* =====================================================
       PARALLEL QUERY TASK
       ===================================================== */

    private static class QueryTask implements Runnable {

        private final String t1, t2;
        private final Map<String, List<Integer>> nonPosIndex;
        private final Map<String, Node> positionalIndex;
        private final Map<String, Node> nlpIndex;
        private final BPlusTreeQuery bptQuery;
        private final NLP_Processor nlpProcessor;
        private final Map<String, List<Long>> results;

        public QueryTask(
                String t1, String t2,
                Map<String, List<Integer>> nonPosIndex,
                Map<String, Node> positionalIndex,
                Map<String, Node> nlpIndex,
                BPlusTreeQuery bptQuery,
                NLP_Processor nlpProcessor,
                Map<String, List<Long>> results) {

            this.t1 = t1;
            this.t2 = t2;
            this.nonPosIndex = nonPosIndex;
            this.positionalIndex = positionalIndex;
            this.nlpIndex = nlpIndex;
            this.bptQuery = bptQuery;
            this.nlpProcessor = nlpProcessor;
            this.results = results;
        }

        @Override
        public void run() {

            StringBuilder out = new StringBuilder();

            out.append("\n====================================================\n");
            out.append("THREAD: ").append(Thread.currentThread().getName()).append("\n");
            out.append("QUERY : ").append(t1).append(" AND ").append(t2).append("\n");
            out.append("====================================================\n\n");

            try {
                long noSkip = benchmarkAndNoSkip(nonPosIndex, t1, t2, out);
                long skip = benchmarkAndWithSkip(positionalIndex, t1, t2, out);
                long phrase = benchmarkPhraseWithSkip(positionalIndex, t1, t2, out);

                long parallelAnd = benchmarkParallelAND(
                        positionalIndex, out, t1, t2, "movie");

                String nlpT1 = safeNlpToken(nlpProcessor, t1);
                String nlpT2 = safeNlpToken(nlpProcessor, t2);

                long nlpTime = 0;
                if (nlpT1 != null && nlpT2 != null)
                    nlpTime = benchmarkNlpAndWithSkip(nlpIndex, nlpT1, nlpT2, out);

                long tolerant = benchmarkBPlusTreeAnd(
                        bptQuery,
                        t1.substring(0, t1.length() - 1),
                        t2.substring(1),
                        2,
                        out);

                out.append("Strategy Timings\n");
                out.append("------------------------------------\n");
                out.append(String.format("%-22s : %d ns\n", "AND (no skip)", noSkip));
                out.append(String.format("%-22s : %d ns\n", "AND (with skip)", skip));
                out.append(String.format("%-22s : %d ns\n", "Phrase query", phrase));
                out.append(String.format("%-22s : %d ns\n", "Parallel AND", parallelAnd));
                out.append(String.format("%-22s : %d ns\n", "NLP AND", nlpTime));
                out.append(String.format("%-22s : %d ns\n", "B+Tree tolerant", tolerant));
                out.append("====================================================\n");

                synchronized (System.out) {
                    System.out.print(out.toString());
                }

                synchronized (results) {
                    results.get("AND no skip").add(noSkip);
                    results.get("AND skip").add(skip);
                    results.get("Phrase query").add(phrase);
                    results.get("Parallel AND").add(parallelAnd);
                    results.get("NLP AND").add(nlpTime);
                    results.get("B+Tree tolerant").add(tolerant);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
