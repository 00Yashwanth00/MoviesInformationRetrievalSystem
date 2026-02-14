package queryProcessor;

import invertedIndex.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PhraseQuery {

    private static boolean hasPhrase(List<Integer> p1, List<Integer> p2) {
        int i = 0, j = 0;
        int m = p1.size(), n = p2.size();

        while(i < m && j < n) {
            int a = p1.get(i);
            int b = p2.get(j);

            if(b - a == 1) return true;
            else if(a < b) i++;
            else j++;
        }

        return false;
    }


    public static List<Integer> phraseQuery(Node p1, Node p2) {
        List<Integer> result = new ArrayList<>();

        while(p1 != null && p2 != null) {
            int a = p1.getDocID();
            int b = p2.getDocID();

            if(a == b) {
                if( hasPhrase(p1.getPositions(), p2.getPositions())) result.add(a);
                p1 = p1.getNext();
                p2 = p2.getNext();
            } else if(a > b) {
                p2 = p2.getNext();
            } else p1 = p1.getNext();
        }

        return result;
    }

    public static List<Integer> phraseQueryWithSkipList(Node p1, Node p2) {
        List<Integer> result = new ArrayList<>();

        while(p1 != null && p2 != null) {
            int a = p1.getDocID();
            int b = p2.getDocID();

            if(a == b) {
                if(hasPhrase(p1.getPositions(), p2.getPositions())) {
                    result.add(a);
                }
                p1 = p1.getNext();
                p2 = p2.getNext();
            } else if (a > b) {
                if (p2.getSkip() != null && p2.getSkip().getDocID() <= a)
                    p2 = p2.getSkip();
                else
                    p2 = p2.getNext();
            }
            else {
                if (p1.getSkip() != null && p1.getSkip().getDocID() <= b)
                    p1 = p1.getSkip();
                else
                    p1 = p1.getNext();
            }

        }
        return result;
    }

}
