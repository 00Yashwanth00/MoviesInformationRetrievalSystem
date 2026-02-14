package tolerantRetrieval;

import java.util.List;

public interface ToleranceRetriever {
    List<String> getCandidates(String term, int k);
}
