package tolerantRetrieval;

import toleranceRetrieval.ToleranceRetriever;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class LevenshteinDistanceRetriever implements ToleranceRetriever {

    private final Set<String> vocabulary;

    public LevenshteinDistanceRetriever(Set<String> vocabulary) {
        this.vocabulary = vocabulary;
    }

    public List<String> getCandidates(String term, int k) {

        List<Candidate> candidates = new ArrayList<>();

        for (String v : vocabulary) {
            int dist = editDistance(term, v);
            if (dist <= k) {
                candidates.add(new Candidate(v, dist));
            }
        }

        // 🔹 SORT by distance, then lexicographically
        candidates.sort(
                Comparator
                        .comparingInt(Candidate::distance)
                        .thenComparing(Candidate::term)
        );

        // return only terms
        List<String> result = new ArrayList<>();
        for (Candidate c : candidates) {
            result.add(c.term());
        }

        return result;
    }

    // Standard Levenshtein distance
    private int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1))
                    dp[i][j] = dp[i - 1][j - 1];
                else
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j - 1],
                            Math.min(dp[i - 1][j], dp[i][j - 1])
                    );
            }
        }
        return dp[a.length()][b.length()];
    }


}

class Candidate {
    String term;
    int distance;

    public Candidate(String term, int distance) {
        this.term = term;
        this.distance = distance;
    }

    public String term() {
        return term;
    }

    public int distance() {
        return distance;
    }
}