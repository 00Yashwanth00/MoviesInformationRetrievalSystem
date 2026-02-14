package queryProcessor;

import invertedIndex.BPlusTree;
import invertedIndex.Node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BPlusTreeQuery {

    private final BPlusTree vocabularyTree;

    public BPlusTreeQuery(BPlusTree vocabularyTree) {
        this.vocabularyTree = vocabularyTree;
    }

    /* =====================================================
       BOOLEAN AND USING B+ TREE + SKIP LIST
       ===================================================== */

    public List<Integer> andWithSkip(String term1, String term2, int k) {

        List<Integer> results = new ArrayList<>();

        List<Node> p1 = vocabularyTree.search(term1, k);
        List<Node> p2 = vocabularyTree.search(term2, k);

        if (p1.isEmpty() || p2.isEmpty())
            return Collections.emptyList();

        for(Node i : p1) {
            for(Node j : p2) {
                results.addAll(AND_Query.andSkip(i, j));
            }
        }

        // Reuse your existing logic
        return results;
    }

    /* =====================================================
       BOOLEAN AND USING B+ TREE (NO SKIP)
       ===================================================== */

    public List<Integer> andNoSkip(
            String term1,
            String term2,
            Map<String, List<Integer>> nonPositionalIndex
    ) {
        // Non-positional AND still uses list-based method
        List<Integer> p1 = nonPositionalIndex.get(term1);
        List<Integer> p2 = nonPositionalIndex.get(term2);

        if (p1 == null || p2 == null)
            return Collections.emptyList();

        return AND_Query.andNoSkip(p1, p2);
    }

}
